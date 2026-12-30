package com.elysha.petcare.viewmodel;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.elysha.petcare.bin.DeletedItem;
import com.elysha.petcare.bin.RecycleBinRepository;
import com.elysha.petcare.data.model.Expense;
import com.elysha.petcare.data.repository.*;
import com.elysha.petcare.expenses.Money;
import com.elysha.petcare.utils.AppPreferences;
import com.elysha.petcare.utils.Resource;
import com.google.android.gms.tasks.Tasks;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.time.LocalDate;
import java.util.*;

public class ExpenseViewModelTest {
    @Rule public InstantTaskExecutorRule rule = new InstantTaskExecutorRule();

    private static final LocalDate DAY = LocalDate.of(2026, 12, 30);
    private final MutableLiveData<Resource<List<Expense>>> expenses = new MutableLiveData<>();
    private final ExpenseRepository repo = mock(ExpenseRepository.class);
    private final RecycleBinRepository bin = mock(RecycleBinRepository.class);
    private final AppPreferences prefs = mock(AppPreferences.class);
    private ExpenseViewModel vm;

    @Before public void setUp() {
        when(repo.observeExpenses()).thenReturn(expenses);
        when(repo.saveExpense(any())).thenReturn(Tasks.forResult(null));
        when(bin.delete(any())).thenReturn(Tasks.forResult(null));
        PetRepository pets = mock(PetRepository.class);
        when(pets.observePets()).thenReturn(new MutableLiveData<>());
        TaskRepository tasks = mock(TaskRepository.class);
        when(tasks.observeTasks()).thenReturn(new MutableLiveData<>());
        vm = new ExpenseViewModel(repo, pets, tasks, bin, prefs, e -> { });
        vm.getSummary().observeForever(s -> { });
    }

    private static Expense expense(String id, long minor, String currency, String pet) {
        Expense e = new Expense();
        e.setId(id);
        e.setTitle("Food");
        e.setAmountMinor(minor);
        e.setCurrency(currency);
        e.setCategory("FOOD");
        e.setDate(new Date());
        e.setPetIds(Collections.singletonList(pet));
        return e;
    }

    private ExpenseViewModel.Errors check(String title, String amount, String category, List<String> pets, LocalDate date, LocalDate start, LocalDate end, LocalDate next) {
        return vm.validate(title, amount, "USD", category, pets, date, start, end, next);
    }

    @Test public void theFormNeedsTitleAmountCategoryDateAndPet() {
        ExpenseViewModel.Errors e = check(" ", "", null, Collections.emptyList(), null, null, null, null);
        assertTrue(e.title != 0 && e.amount == Money.EMPTY && e.noCategory && e.noPet && e.noDate);
        assertFalse(check("Food", "12.50", "FOOD", Collections.singletonList("p1"), DAY, null, null, null).any());
    }

    @Test public void datesMustBeInOrder() {
        List<String> pet = Collections.singletonList("p1");
        assertTrue(check("Pills", "5", "MEDICATION", pet, DAY, DAY, DAY.minusDays(1), null).endBeforeStart);
        assertFalse("one day is fine", check("Pills", "5", "MEDICATION", pet, DAY, DAY, DAY, null).any());
        assertTrue(check("Vet", "5", "VETERINARY", pet, DAY, null, null, DAY).nextBeforeDate);
        assertFalse(check("Vet", "5", "VETERINARY", pet, DAY, null, null, DAY.plusDays(1)).any());
    }

    @Test public void loadingAndErrorsReachTheScreen() {
        expenses.setValue(Resource.loading());
        assertTrue(vm.getSummary().getValue().isLoading());
        expenses.setValue(Resource.error(new RuntimeException("offline")));
        assertTrue(vm.getSummary().getValue().isError());
    }

    @Test public void theCurrencyOfTheNewestExpenseIsShownUntilAnotherIsChosen() {
        expenses.setValue(Resource.success(Arrays.asList(expense("1", 100, "THB", "p1"), expense("2", 700, "USD", "p1"))));
        assertEquals("THB", vm.getSummary().getValue().data.currency);
        vm.setCurrency("USD");
        assertEquals(700, vm.getSummary().getValue().data.total);
    }

    @Test public void onePetsPageUsesOnlyThatPetsExpenses() {
        vm.setPet("p2");
        expenses.setValue(Resource.success(Arrays.asList(expense("1", 100, "THB", "p1"), expense("2", 700, "USD", "p2"))));
        assertEquals("USD", vm.getSummary().getValue().data.currency);
        assertEquals(700, vm.getSummary().getValue().data.total);
        assertEquals(Collections.singletonList("USD"), vm.currenciesInUse());
    }

    @Test public void savingRemembersTheCurrencyAndDeletingUsesTheBin() {
        Expense e = expense("1", 100, "THB", "p1");
        vm.save(e);
        verify(repo).saveExpense(e);
        verify(prefs).setCurrency("THB");
        vm.delete(e);
        verify(bin).delete(argThat(i -> i.type == DeletedItem.Type.EXPENSE && i.id.equals("1")));
    }
}
