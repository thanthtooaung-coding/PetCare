package com.elysha.petcare.expenses;

import static org.junit.Assert.*;

import com.elysha.petcare.data.model.Expense;
import com.elysha.petcare.utils.DateUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;

public class ExpensesTest {
    private static final ZoneId ZONE = ZoneId.of("Asia/Yangon");
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 15);

    private static Expense expense(long minor, String currency, ExpenseCategory c, LocalDate day, String... pets) {
        Expense e = new Expense();
        e.setAmountMinor(minor);
        e.setCurrency(currency);
        e.setCategory(c.name());
        e.setDate(DateUtils.startOfDay(day, ZONE));
        e.setPetIds(Arrays.asList(pets));
        return e;
    }

    // ---- Amounts ----

    @Test public void amountsAreCheckedAgainstTheCurrency() {
        assertEquals(Money.EMPTY, Money.validate("  ", "USD"));
        assertEquals(Money.INVALID, Money.validate("12a", "USD"));
        assertEquals(Money.INVALID, Money.validate("1.2.3", "USD"));
        assertEquals(Money.NOT_POSITIVE, Money.validate("0", "USD"));
        assertEquals(Money.NOT_POSITIVE, Money.validate("-3", "USD"));
        assertEquals(Money.TOO_LARGE, Money.validate("1000000001", "USD"));
        assertEquals(Money.OK, Money.validate("1000000000", "USD"));
        assertEquals("a cent can't be split", Money.INVALID, Money.validate("1.005", "USD"));
        assertEquals("yen has no decimals", Money.INVALID, Money.validate("10.5", "JPY"));
        assertEquals(Money.OK, Money.validate("10.00", "JPY"));
    }

    @Test public void amountsAreStoredExactly() {
        assertEquals(1999, Money.parse("19.99", "USD"));
        assertEquals("comma as decimal sign", 450, Money.parse("4,5", "EUR"));
        assertEquals(1200, Money.parse("1200", "JPY"));
        assertEquals("19.99", Money.plain(1999, "USD"));
        assertEquals("$1,234.50", Money.format(123450, "USD", Locale.US));
        assertEquals("an unknown code still shows the amount", "5.00 QQQ", Money.format(500, "QQQ", Locale.US));
    }

    // ---- Totals ----

    @Test public void totalsForThisMonthAndEachCategory() {
        ExpenseSummary s = ExpenseSummary.of(Arrays.asList(
                expense(1000, "USD", ExpenseCategory.FOOD, LocalDate.of(2027, 1, 1), "p1"),
                expense(500, "USD", ExpenseCategory.FOOD, LocalDate.of(2026, 12, 31), "p1"),
                expense(4500, "USD", ExpenseCategory.VETERINARY, LocalDate.of(2027, 1, 31), "p2")), "USD", null, TODAY, ZONE);
        assertEquals(6000, s.total);
        assertEquals("31 December is not in January", 5500, s.thisMonth);
        assertEquals(1500L, (long) s.byCategory.get(ExpenseCategory.FOOD));
        assertEquals(1000L, (long) s.byCategoryThisMonth.get(ExpenseCategory.FOOD));
        assertFalse("no row for a category without spending", s.byCategory.containsKey(ExpenseCategory.TOYS));
        assertEquals("highest first", Arrays.asList("p2", "p1"), new ArrayList<>(s.byPet.keySet()));
        assertEquals("newest first", LocalDate.of(2027, 1, 31), DateUtils.toLocalDate(s.expenses.get(0).getDate(), ZONE));
    }

    @Test public void monthsWithoutSpendingAreShownAsZeroAlsoAcrossAYear() {
        ExpenseSummary s = ExpenseSummary.of(Arrays.asList(
                expense(700, "USD", ExpenseCategory.OTHER, LocalDate.of(2026, 8, 1), "p1"),
                expense(900, "USD", ExpenseCategory.OTHER, LocalDate.of(2026, 7, 31), "p1")), "USD", null, TODAY, ZONE);
        assertEquals(Arrays.asList(YearMonth.of(2026, 8), YearMonth.of(2026, 9), YearMonth.of(2026, 10), YearMonth.of(2026, 11),
                YearMonth.of(2026, 12), YearMonth.of(2027, 1)), new ArrayList<>(s.monthly.keySet()));
        assertEquals(Arrays.asList(700L, 0L, 0L, 0L, 0L, 0L), new ArrayList<>(s.monthly.values()));
        assertEquals("older months still count in the total", 1600, s.total);
    }

    @Test public void aSharedPurchaseIsSplitWithoutLosingOrDoublingACent() {
        Expense shared = expense(1000, "USD", ExpenseCategory.FOOD, TODAY, "p1", "p2", "p3");
        assertEquals(334, ExpenseSummary.share(shared, "p1"));
        assertEquals(333, ExpenseSummary.share(shared, "p2"));
        assertEquals(333, ExpenseSummary.share(shared, "p3"));
        assertEquals("not part of it", 0, ExpenseSummary.share(shared, "p4"));

        List<Expense> all = Arrays.asList(shared, expense(501, "USD", ExpenseCategory.TOYS, TODAY, "p2", "p1"));
        ExpenseSummary s = ExpenseSummary.of(all, "USD", null, TODAY, ZONE);
        assertEquals(1501, s.total);
        long pets = 0;
        for (String id : Arrays.asList("p1", "p2", "p3")) {
            long own = ExpenseSummary.of(all, "USD", id, TODAY, ZONE).total;
            assertEquals("overview and pet page agree", (long) s.byPet.get(id), own);
            pets += own;
        }
        assertEquals("the pets add up to the total", s.total, pets);
    }

    @Test public void aPetsPageLeavesOtherPetsOut() {
        ExpenseSummary s = ExpenseSummary.of(Arrays.asList(expense(100, "USD", ExpenseCategory.FOOD, TODAY, "p1"),
                expense(900, "USD", ExpenseCategory.FOOD, TODAY, "p2")), "USD", "p1", TODAY, ZONE);
        assertEquals(100, s.total);
        assertEquals(1, s.expenses.size());
    }

    @Test public void currenciesAreNeverAddedUp() {
        List<Expense> all = Arrays.asList(expense(100, "USD", ExpenseCategory.FOOD, TODAY, "p1"), expense(900000, "MMK", ExpenseCategory.FOOD, TODAY, "p1"));
        assertEquals(Arrays.asList("MMK", "USD"), ExpenseSummary.currencies(all));
        assertEquals(100, ExpenseSummary.of(all, "USD", null, TODAY, ZONE).total);
    }

    @Test public void noExpensesGiveZeros() {
        ExpenseSummary s = ExpenseSummary.of(new ArrayList<>(), "USD", null, TODAY, ZONE);
        assertEquals(0, s.total);
        assertTrue(s.byCategory.isEmpty());
        assertEquals(6, s.monthly.size());
    }

    @Test public void anUnknownCategoryCountsAsOther() {
        assertEquals(ExpenseCategory.OTHER, ExpenseCategory.of("SPACE_TRAVEL"));
        assertEquals(ExpenseCategory.OTHER, ExpenseCategory.of(null));
        assertEquals(ExpenseCategory.VETERINARY, ExpenseCategory.of("VETERINARY"));
    }
}
