package com.elysha.petcare.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.bin.DeletedItem;
import com.elysha.petcare.bin.RecycleBinRepository;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Expense;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.repository.ExpenseRepository;
import com.elysha.petcare.data.repository.PetRepository;
import com.elysha.petcare.data.repository.TaskRepository;
import com.elysha.petcare.expenses.ExpenseSummary;
import com.elysha.petcare.expenses.Money;
import com.elysha.petcare.utils.AppPreferences;
import com.elysha.petcare.utils.ErrorSink;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.utils.Validators;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

/** State of the expense overview (all pets or one pet) and the expense form. */
public class ExpenseViewModel extends ViewModel {
    /** What is wrong with the form; OK (0) per field. */
    public static final class Errors {
        public int title;
        /** A {@link Money} code. */
        public int amount;
        public boolean noPet;
        public boolean noCategory;
        public boolean noDate;
        public boolean endBeforeStart;
        public boolean nextBeforeDate;

        public boolean any() {
            return title != Validators.OK || amount != Money.OK || noPet || noCategory || noDate || endBeforeStart || nextBeforeDate;
        }
    }

    private final ExpenseRepository repo;
    private final RecycleBinRepository bin;
    private final AppPreferences prefs;
    private final ErrorSink errors;
    private final LiveData<Resource<List<Expense>>> expenses;
    private final LiveData<Resource<List<Pet>>> pets;
    private final LiveData<Resource<List<CareTask>>> tasks;
    private final MutableLiveData<String> currency = new MutableLiveData<>(null);
    private final MediatorLiveData<Resource<ExpenseSummary>> summary = new MediatorLiveData<>();
    private String petId;

    public ExpenseViewModel(ExpenseRepository repo, PetRepository pets, TaskRepository tasks, RecycleBinRepository bin,
                            AppPreferences prefs, ErrorSink errors) {
        this.repo = repo;
        this.bin = bin;
        this.prefs = prefs;
        this.errors = errors;
        this.expenses = repo.observeExpenses();
        this.pets = pets.observePets();
        this.tasks = tasks.observeTasks();
        summary.addSource(expenses, r -> recompute());
        summary.addSource(currency, c -> recompute());
    }

    private void recompute() {
        Resource<List<Expense>> r = expenses.getValue();
        if (r == null) return;
        if (!r.isSuccess()) {
            summary.setValue(r.isError() ? Resource.error(r.error) : Resource.loading());
            return;
        }
        List<Expense> mine = ofPet(r.data);
        List<String> used = ExpenseSummary.currencies(mine);
        String chosen = currency.getValue();
        // The first currency shown is the one of the newest expense.
        if (chosen == null || !used.contains(chosen)) chosen = mine.isEmpty() ? defaultCurrency() : mine.get(0).getCurrency();
        summary.setValue(Resource.success(ExpenseSummary.of(mine, chosen, petId, LocalDate.now(), ZoneId.systemDefault())));
    }

    private List<Expense> ofPet(List<Expense> all) {
        if (petId == null) return all;
        List<Expense> out = new ArrayList<>();
        for (Expense e : all) if (e.getPetIds().contains(petId)) out.add(e);
        return out;
    }

    /** Limits the overview to one pet; null shows all pets. Call before observing. */
    public void setPet(String petId) {
        this.petId = petId;
        recompute();
    }

    public LiveData<Resource<ExpenseSummary>> getSummary() { return summary; }
    public LiveData<Resource<List<Expense>>> getExpenses() { return expenses; }
    public LiveData<Resource<List<Pet>>> getPets() { return pets; }
    public LiveData<Resource<List<CareTask>>> getTasks() { return tasks; }
    public void setCurrency(String code) { currency.setValue(code); }

    public List<String> currenciesInUse() {
        Resource<List<Expense>> r = expenses.getValue();
        return r != null && r.isSuccess() ? ExpenseSummary.currencies(ofPet(r.data)) : new ArrayList<>();
    }

    /** The one used last on this device, else the one of the device's region, else US dollars. */
    public String defaultCurrency() {
        String saved = prefs.currency();
        if (saved != null) return saved;
        try {
            Currency c = Currency.getInstance(Locale.getDefault());
            return c == null ? "USD" : c.getCurrencyCode();
        } catch (IllegalArgumentException e) {
            return "USD";
        }
    }

    public Expense find(String id) {
        Resource<List<Expense>> r = expenses.getValue();
        if (r == null || !r.isSuccess() || id == null) return null;
        for (Expense e : r.data) if (id.equals(e.getId())) return e;
        return null;
    }

    public Errors validate(String title, String amount, String currency, String category, List<String> petIds,
                           LocalDate date, LocalDate start, LocalDate end, LocalDate next) {
        Errors e = new Errors();
        e.title = Validators.name(title);
        e.amount = Money.validate(amount, currency);
        e.noCategory = category == null;
        e.noPet = petIds.isEmpty();
        e.noDate = date == null;
        e.endBeforeStart = start != null && end != null && end.isBefore(start);
        e.nextBeforeDate = next != null && date != null && !next.isAfter(date);
        return e;
    }

    public void save(Expense e) {
        prefs.setCurrency(e.getCurrency());
        repo.saveExpense(e).addOnFailureListener(Runnable::run, errors::report);
    }

    public void delete(Expense e) {
        bin.delete(new DeletedItem(DeletedItem.Type.EXPENSE, e.getId(), e.getTitle())).addOnFailureListener(Runnable::run, errors::report);
    }
}
