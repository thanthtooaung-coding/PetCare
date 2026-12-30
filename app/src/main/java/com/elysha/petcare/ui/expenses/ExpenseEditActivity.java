package com.elysha.petcare.ui.expenses;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Expense;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.expenses.ExpenseCategory;
import com.elysha.petcare.expenses.ExpenseSummary;
import com.elysha.petcare.expenses.Money;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.ui.common.DateField;
import com.elysha.petcare.utils.ModelCopy;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.ExpenseViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Adds, shows and changes one expense. The category decides which extra fields are visible. */
public class ExpenseEditActivity extends BaseActivity {
    private static final String EXTRA_ID = "expense_id";
    private static final String EXTRA_PET = "pet_id";
    private static final String STATE_PETS = "pets";
    private static final String STATE_TASK = "task";
    private static final String STATE_CATEGORY = "category";

    public static Intent intent(Context c, @Nullable String expenseId, @Nullable String presetPetId) {
        return new Intent(c, ExpenseEditActivity.class).putExtra(EXTRA_ID, expenseId).putExtra(EXTRA_PET, presetPetId);
    }

    private ExpenseViewModel vm;
    private String expenseId;
    private Expense editing;
    private boolean loadedForm;
    /** Ids in the order they were chosen or saved. */
    private final Set<String> chosenPets = new LinkedHashSet<>();
    private final Map<String, String> petNames = new LinkedHashMap<>();
    private final List<CareTask> tasks = new ArrayList<>();
    private String careTaskId;
    private ExpenseCategory category;

    private AutoCompleteTextView currency;
    private AutoCompleteTextView categoryField;
    private AutoCompleteTextView taskField;
    private ChipGroup petChips;
    private DateField date;
    private DateField start;
    private DateField end;
    private DateField next;

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_expense_edit);
        applyInsets();
        vm = viewModel(ExpenseViewModel.class);
        expenseId = getIntent().getStringExtra(EXTRA_ID);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        currency = findViewById(R.id.currency);
        categoryField = findViewById(R.id.category);
        taskField = findViewById(R.id.care_task);
        petChips = findViewById(R.id.pet_chips);
        date = new DateField(this, findViewById(R.id.date_layout), true);
        start = new DateField(this, findViewById(R.id.start_layout), true);
        end = new DateField(this, findViewById(R.id.end_layout), true);
        next = new DateField(this, findViewById(R.id.next_layout), true);

        Set<String> codes = new LinkedHashSet<>();
        codes.add(vm.defaultCurrency());
        codes.addAll(Arrays.asList(Money.CURRENCIES));
        UiUtils.setupDropdown(currency, codes.toArray(new String[0]));
        currency.setOnItemClickListener((p, v, pos, id) -> showSplit());
        String[] categories = new String[ExpenseCategory.values().length];
        for (int i = 0; i < categories.length; i++) categories[i] = getString(ExpenseCategory.values()[i].label);
        UiUtils.setupDropdown(categoryField, categories);
        categoryField.setOnItemClickListener((p, v, pos, id) -> showCategory(ExpenseCategory.values()[pos]));
        ((TextInputEditText) findViewById(R.id.amount)).setOnFocusChangeListener((v, focused) -> { if (!focused) showSplit(); });

        if (state != null) {
            loadedForm = true;
            chosenPets.addAll(state.getStringArrayList(STATE_PETS));
            careTaskId = state.getString(STATE_TASK);
            for (DateField f : new DateField[]{date, start, end, next}) f.restore(state);
            String c = state.getString(STATE_CATEGORY);
            showCategory(c == null ? null : ExpenseCategory.of(c));
        } else if (expenseId == null) {
            UiUtils.select(currency, vm.defaultCurrency());
            date.set(LocalDate.now());
            String preset = getIntent().getStringExtra(EXTRA_PET);
            if (preset != null) chosenPets.add(preset);
            showCategory(null);
        }

        findViewById(R.id.save).setOnClickListener(v -> save());
        findViewById(R.id.delete).setOnClickListener(v -> confirmDelete());
        if (expenseId != null) {
            toolbar.setTitle(R.string.exp_edit);
            findViewById(R.id.delete).setVisibility(View.VISIBLE);
            vm.getExpenses().observe(this, r -> {
                if (editing != null || r == null || !r.isSuccess()) return;
                Expense e = vm.find(expenseId);
                if (e == null) return;
                editing = ModelCopy.of(e);
                for (int i = 0; i < e.getPetIds().size() && i < e.getPetNames().size(); i++) {
                    petNames.putIfAbsent(e.getPetIds().get(i), e.getPetNames().get(i));
                }
                if (!loadedForm) fill(e);
                showPets();
            });
        }
        vm.getPets().observe(this, r -> {
            if (r == null || !r.isSuccess()) return;
            for (Pet p : r.data) petNames.put(p.getId(), p.getName());
            // A new expense for the only pet needs no choice.
            if (expenseId == null && r.data.size() == 1) chosenPets.add(r.data.get(0).getId());
            showPets();
        });
        vm.getTasks().observe(this, r -> {
            if (r == null || !r.isSuccess()) return;
            tasks.clear();
            for (CareTask t : r.data) {
                // Feeding and walks are not appointments; a link that already exists is always kept.
                if ("VET".equals(t.getCategory()) || "GROOMING".equals(t.getCategory()) || "MEDICATION".equals(t.getCategory())
                        || t.getId().equals(careTaskId)) tasks.add(t);
            }
            showTasks();
        });
    }

    private void fill(Expense e) {
        loadedForm = true;
        put(R.id.title, e.getTitle());
        put(R.id.amount, Money.plain(e.getAmountMinor(), e.getCurrency()));
        UiUtils.select(currency, e.getCurrency());
        date.set(e.getDate());
        chosenPets.clear();
        chosenPets.addAll(e.getPetIds());
        put(R.id.notes, e.getNotes());
        put(R.id.product, e.getProduct());
        put(R.id.purpose, e.getPurpose());
        put(R.id.provider, e.getProvider());
        put(R.id.dosage, e.getDosage());
        start.set(e.getStartDate());
        end.set(e.getEndDate());
        next.set(e.getNextDate());
        careTaskId = e.getCareTaskId();
        showCategory(ExpenseCategory.of(e.getCategory()));
        showTasks();
    }

    private void showPets() {
        petChips.removeAllViews();
        for (Map.Entry<String, String> p : petNames.entrySet()) {
            Chip chip = new Chip(this, null, com.google.android.material.R.attr.chipStyle);
            chip.setText(p.getValue());
            chip.setCheckable(true);
            chip.setChecked(chosenPets.contains(p.getKey()));
            chip.setTag(p.getKey());
            chip.setOnCheckedChangeListener((b, checked) -> {
                if (checked) chosenPets.add(p.getKey());
                else chosenPets.remove(p.getKey());
                findViewById(R.id.pets_error).setVisibility(View.GONE);
                showSplit();
            });
            petChips.addView(chip);
        }
        findViewById(R.id.no_pets).setVisibility(petNames.isEmpty() ? View.VISIBLE : View.GONE);
        showSplit();
    }

    /** Says how a shared purchase is divided before it is saved. */
    private void showSplit() {
        TextView note = findViewById(R.id.split_note);
        String amount = text(R.id.amount);
        String code = currency.getText().toString();
        boolean shared = chosenPets.size() > 1;
        note.setVisibility(shared ? View.VISIBLE : View.GONE);
        if (!shared) return;
        if (Money.validate(amount, code) != Money.OK) {
            note.setText(R.string.exp_split);
            return;
        }
        Expense e = new Expense();
        e.setAmountMinor(Money.parse(amount, code));
        e.setPetIds(new ArrayList<>(chosenPets));
        note.setText(getString(R.string.exp_split_fmt, chosenPets.size(),
                Money.format(ExpenseSummary.share(e, chosenPets.iterator().next()), code)));
    }

    private void showCategory(@Nullable ExpenseCategory c) {
        category = c;
        if (c != null) UiUtils.select(categoryField, getString(c.label));
        showField(R.id.product_layout, c == null ? 0 : c.productHint);
        showField(R.id.purpose_layout, c == null ? 0 : c.purposeHint);
        showField(R.id.provider_layout, c == null ? 0 : c.providerHint);
        showField(R.id.next_layout, c == null ? 0 : c.nextDateHint);
        int course = c != null && c.hasCourse() ? View.VISIBLE : View.GONE;
        for (int id : new int[]{R.id.dosage_layout, R.id.start_layout, R.id.end_layout, R.id.medication_note}) findViewById(id).setVisibility(course);
    }

    private void showField(int layoutId, int hint) {
        TextInputLayout layout = findViewById(layoutId);
        layout.setVisibility(hint == 0 ? View.GONE : View.VISIBLE);
        if (hint != 0) layout.setHint(getString(hint));
    }

    private void showTasks() {
        String[] names = new String[tasks.size() + 1];
        names[0] = getString(R.string.exp_no_task);
        String selected = names[0];
        for (int i = 0; i < tasks.size(); i++) {
            CareTask t = tasks.get(i);
            names[i + 1] = getString(R.string.exp_task_fmt, t.getTitle(), t.getPetName(), UiUtils.formatDate(this, t.getDueAt()));
            if (t.getId().equals(careTaskId)) selected = names[i + 1];
        }
        UiUtils.setupDropdown(taskField, names);
        UiUtils.select(taskField, selected);
        taskField.setOnItemClickListener((p, v, pos, id) -> careTaskId = pos == 0 ? null : tasks.get(pos - 1).getId());
    }

    private void save() {
        UiUtils.hideKeyboard(categoryField);
        String code = currency.getText().toString();
        String amount = text(R.id.amount);
        boolean course = category != null && category.hasCourse();
        boolean hasNext = category != null && category.nextDateHint != 0;
        ExpenseViewModel.Errors errs = vm.validate(text(R.id.title), amount, code, category == null ? null : category.name(),
                new ArrayList<>(chosenPets), date.get(), course ? start.get() : null, course ? end.get() : null, hasNext ? next.get() : null);
        error(R.id.title_layout, errs.title != 0 ? R.string.error_title_required : 0);
        error(R.id.amount_layout, errs.amount == Money.OK ? 0 : errs.amount == Money.EMPTY ? R.string.error_amount_required
                : errs.amount == Money.NOT_POSITIVE ? R.string.error_amount_positive
                : errs.amount == Money.TOO_LARGE ? R.string.error_amount_large : R.string.error_amount_invalid);
        error(R.id.category_layout, errs.noCategory ? R.string.error_category_required : 0);
        error(R.id.date_layout, errs.noDate ? R.string.error_expense_date_required : 0);
        error(R.id.end_layout, errs.endBeforeStart ? R.string.error_end_before_start : 0);
        error(R.id.next_layout, errs.nextBeforeDate ? R.string.error_next_before_date : 0);
        findViewById(R.id.pets_error).setVisibility(errs.noPet ? View.VISIBLE : View.GONE);
        if (errs.any()) {
            UiUtils.showFirstError(findViewById(R.id.root), findViewById(R.id.pets_error));
            return;
        }
        Expense e = editing != null ? editing : new Expense();
        e.setTitle(text(R.id.title));
        e.setAmountMinor(Money.parse(amount, code));
        e.setCurrency(code);
        e.setCategory(category.name());
        e.setDate(date.asDate());
        List<String> names = new ArrayList<>();
        for (String id : chosenPets) names.add(petNames.getOrDefault(id, ""));
        e.setPetIds(new ArrayList<>(chosenPets));
        e.setPetNames(names);
        e.setNotes(text(R.id.notes));
        e.setCareTaskId(careTaskId);
        // Only what the category uses, so a changed category leaves nothing hidden behind.
        e.setProduct(category.productHint == 0 ? null : text(R.id.product));
        e.setPurpose(category.purposeHint == 0 ? null : text(R.id.purpose));
        e.setProvider(category.providerHint == 0 ? null : text(R.id.provider));
        e.setDosage(course ? text(R.id.dosage) : null);
        e.setStartDate(course ? start.asDate() : null);
        e.setEndDate(course ? end.asDate() : null);
        e.setNextDate(hasNext ? next.asDate() : null);
        vm.save(e);
        finish();
    }

    private void error(int layoutId, int message) {
        TextInputLayout layout = findViewById(layoutId);
        if (message == 0) layout.setError(null);
        else UiUtils.showError(layout, getString(message));
    }

    private void confirmDelete() {
        if (editing == null) return;
        new MaterialAlertDialogBuilder(this, R.style.PetCare_Dialog_Destructive)
                .setTitle(R.string.exp_delete_title)
                .setMessage(getString(R.string.exp_delete_message, editing.getTitle()))
                .setPositiveButton(R.string.delete, (d, w) -> {
                    finish(); // first, so the Undo message goes to the screen that stays
                    vm.delete(editing);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private String text(int id) {
        CharSequence s = ((TextView) findViewById(id)).getText();
        return s == null ? "" : s.toString().trim();
    }

    private void put(int id, String value) { ((TextView) findViewById(id)).setText(value); }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putStringArrayList(STATE_PETS, new ArrayList<>(chosenPets));
        out.putString(STATE_TASK, careTaskId);
        if (category != null) out.putString(STATE_CATEGORY, category.name());
        for (DateField f : new DateField[]{date, start, end, next}) f.save(out);
    }
}
