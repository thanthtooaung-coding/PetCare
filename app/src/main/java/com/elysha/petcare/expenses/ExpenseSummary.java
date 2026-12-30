package com.elysha.petcare.expenses;

import com.elysha.petcare.data.model.Expense;
import com.elysha.petcare.utils.DateUtils;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * The figures of the expense screens, for one currency and either all pets or one pet. A purchase for several pets is
 * split equally between them, so the pets' totals add up to the overall total and nothing is counted twice.
 */
public final class ExpenseSummary {
    public static final int MONTHS_SHOWN = 6;

    public final String currency;
    public final long total;
    public final long thisMonth;
    /** Only categories with spending, in the fixed category order. */
    public final Map<ExpenseCategory, Long> byCategory;
    public final Map<ExpenseCategory, Long> byCategoryThisMonth;
    /** Pet id to amount, highest first. */
    public final Map<String, Long> byPet;
    public final Map<String, Long> byPetThisMonth;
    /** The last six months, oldest first, including months without spending. */
    public final Map<YearMonth, Long> monthly;
    /** Newest first. */
    public final List<Expense> expenses;

    private ExpenseSummary(String currency, long total, long thisMonth, Map<ExpenseCategory, Long> byCategory,
                           Map<ExpenseCategory, Long> byCategoryThisMonth, Map<String, Long> byPet, Map<String, Long> byPetThisMonth,
                           Map<YearMonth, Long> monthly, List<Expense> expenses) {
        this.currency = currency;
        this.total = total;
        this.thisMonth = thisMonth;
        this.byCategory = byCategory;
        this.byCategoryThisMonth = byCategoryThisMonth;
        this.byPet = byPet;
        this.byPetThisMonth = byPetThisMonth;
        this.monthly = monthly;
        this.expenses = expenses;
    }

    /** {@code petId} null means every pet. */
    public static ExpenseSummary of(List<Expense> all, String currency, String petId, LocalDate today, ZoneId zone) {
        YearMonth current = YearMonth.from(today);
        long total = 0;
        long month = 0;
        Map<ExpenseCategory, Long> cat = new EnumMap<>(ExpenseCategory.class);
        Map<ExpenseCategory, Long> catMonth = new EnumMap<>(ExpenseCategory.class);
        Map<String, Long> pet = new LinkedHashMap<>();
        Map<String, Long> petMonth = new LinkedHashMap<>();
        Map<YearMonth, Long> monthly = new LinkedHashMap<>();
        for (int i = MONTHS_SHOWN - 1; i >= 0; i--) monthly.put(current.minusMonths(i), 0L);
        List<Expense> list = new ArrayList<>();
        for (Expense e : all) {
            if (e.getDate() == null || !currency.equals(e.getCurrency())) continue;
            if (petId != null && !e.getPetIds().contains(petId)) continue;
            list.add(e);
            long amount = petId == null ? e.getAmountMinor() : share(e, petId);
            YearMonth ym = YearMonth.from(DateUtils.toLocalDate(e.getDate(), zone));
            ExpenseCategory c = ExpenseCategory.of(e.getCategory());
            boolean inMonth = ym.equals(current);
            total += amount;
            cat.merge(c, amount, Long::sum);
            if (monthly.containsKey(ym)) monthly.merge(ym, amount, Long::sum);
            if (inMonth) {
                month += amount;
                catMonth.merge(c, amount, Long::sum);
            }
            for (String id : e.getPetIds()) {
                if (petId != null && !petId.equals(id)) continue;
                pet.merge(id, share(e, id), Long::sum);
                if (inMonth) petMonth.merge(id, share(e, id), Long::sum);
            }
        }
        Collections.sort(list, (a, b) -> b.getDate().compareTo(a.getDate()));
        return new ExpenseSummary(currency, total, month, cat, catMonth, highestFirst(pet), highestFirst(petMonth), monthly, list);
    }

    /**
     * What one pet's part of the purchase is. Cents that can't be split go to the first pets, one each, so the parts
     * always add up to the amount.
     */
    public static long share(Expense e, String petId) {
        int index = e.getPetIds().indexOf(petId);
        if (index < 0) return 0;
        int n = e.getPetIds().size();
        return e.getAmountMinor() / n + (index < e.getAmountMinor() % n ? 1 : 0);
    }

    private static Map<String, Long> highestFirst(Map<String, Long> in) {
        List<Map.Entry<String, Long>> entries = new ArrayList<>(in.entrySet());
        Collections.sort(entries, (a, b) -> Long.compare(b.getValue(), a.getValue()));
        Map<String, Long> out = new LinkedHashMap<>();
        for (Map.Entry<String, Long> e : entries) out.put(e.getKey(), e.getValue());
        return out;
    }

    /** The currencies in use, alphabetically. */
    public static List<String> currencies(List<Expense> all) {
        TreeSet<String> out = new TreeSet<>();
        for (Expense e : all) if (e.getCurrency() != null) out.add(e.getCurrency());
        return new ArrayList<>(out);
    }

    /** The newest expense of a category, for "last visit"; null when there is none. */
    public Expense latest(ExpenseCategory c) {
        for (Expense e : expenses) if (ExpenseCategory.of(e.getCategory()) == c) return e;
        return null;
    }
}
