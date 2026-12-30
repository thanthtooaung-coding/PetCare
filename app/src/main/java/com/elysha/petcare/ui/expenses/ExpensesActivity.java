package com.elysha.petcare.ui.expenses;

import android.content.Context;
import android.content.Intent;
import android.icu.text.CompactDecimalFormat;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.Expense;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.expenses.ExpenseCategory;
import com.elysha.petcare.expenses.ExpenseSummary;
import com.elysha.petcare.expenses.Money;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.ui.common.CategoryStyle;
import com.elysha.petcare.ui.common.EmptyView;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.ExpenseViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Spending overview: totals, months, categories, pets and the expenses themselves. Opened for one pet it shows only
 * that pet's part, and its last vet visit, medication, grooming and food instead of the comparison of pets.
 */
public class ExpensesActivity extends BaseActivity {
    private static final String EXTRA_PET = "pet_id";
    private static final int RECENT = 5;

    /** {@code petId} null shows all pets. */
    public static Intent intent(Context c, @Nullable String petId) {
        return new Intent(c, ExpensesActivity.class).putExtra(EXTRA_PET, petId);
    }

    private ExpenseViewModel vm;
    private String petId;
    private ExpenseAdapter adapter;
    private MaterialButtonToggleGroup range;
    private boolean showAll;
    private final Map<String, String> petNames = new HashMap<>();

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_expenses);
        applyInsets();
        petId = state == null ? getIntent().getStringExtra(EXTRA_PET) : state.getString(EXTRA_PET);
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());
        vm = viewModel(ExpenseViewModel.class);
        vm.setPet(petId);

        adapter = new ExpenseAdapter(e -> startActivity(ExpenseEditActivity.intent(this, e.getId(), null)));
        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        list.setItemAnimator(null);
        range = findViewById(R.id.range);
        range.addOnButtonCheckedListener((g, id, checked) -> { if (checked) render(); });
        findViewById(R.id.fab).setOnClickListener(v -> add());
        findViewById(R.id.show_all).setOnClickListener(v -> {
            showAll = !showAll;
            render();
        });
        vm.getPets().observe(this, r -> {
            if (r == null || !r.isSuccess()) return;
            for (Pet p : r.data) petNames.put(p.getId(), p.getName());
            renderPetChoice(r.data);
            render();
        });
        vm.getSummary().observe(this, r -> render());
    }

    private void add() { startActivity(ExpenseEditActivity.intent(this, null, petId)); }

    private void render() {
        Resource<ExpenseSummary> r = vm.getSummary().getValue();
        if (r == null) return;
        EmptyView empty = new EmptyView(findViewById(R.id.empty));
        findViewById(R.id.loading).setVisibility(r.isLoading() ? View.VISIBLE : View.GONE);
        boolean has = r.isSuccess() && !r.data.expenses.isEmpty();
        findViewById(R.id.content).setVisibility(has ? View.VISIBLE : View.GONE);
        if (r.isError()) empty.show(R.drawable.ic_cloud_off, R.string.error_title, ErrorMapper.message(r.error), 0, null);
        else if (r.isSuccess() && !has) empty.show(R.drawable.ic_wallet, R.string.exp_empty_title, petId == null ? R.string.exp_empty_message : R.string.exp_empty_pet_message, R.string.exp_add, v -> add());
        else empty.hide();
        String shown = petId == null ? null : petNames.get(petId);
        ((MaterialToolbar) findViewById(R.id.toolbar)).setTitle(shown == null ? getString(R.string.exp_title) : getString(R.string.exp_pet_title, shown));
        if (!has) return;
        ExpenseSummary s = r.data;
        for (Expense e : s.expenses) {
            for (int i = 0; i < e.getPetIds().size() && i < e.getPetNames().size(); i++) petNames.putIfAbsent(e.getPetIds().get(i), e.getPetNames().get(i));
        }
        renderCurrencies(s.currency);
        setText(R.id.month_total, Money.format(s.thisMonth, s.currency));
        setText(R.id.all_total, getString(R.string.exp_all_time_fmt, Money.format(s.total, s.currency)));
        CompactDecimalFormat compact = CompactDecimalFormat.getInstance(Locale.getDefault(), CompactDecimalFormat.CompactStyle.SHORT);
        ((MonthBarsView) findViewById(R.id.chart)).show(s.monthly,
                v -> compact.format(Double.parseDouble(Money.plain(v, s.currency))), v -> Money.format(v, s.currency));

        boolean month = range.getCheckedButtonId() == R.id.range_month;
        ViewGroup categories = findViewById(R.id.categories);
        categories.removeAllViews();
        Map<ExpenseCategory, Long> byCategory = month ? s.byCategoryThisMonth : s.byCategory;
        long rangeTotal = month ? s.thisMonth : s.total;
        for (Map.Entry<ExpenseCategory, Long> e : byCategory.entrySet()) {
            View row = addBar(categories, getString(e.getKey().label), e.getValue(), rangeTotal, s.currency);
            CategoryStyle.apply((ImageView) row.findViewById(R.id.bar_icon), e.getKey().style);
        }
        findViewById(R.id.categories_empty).setVisibility(byCategory.isEmpty() ? View.VISIBLE : View.GONE);

        findViewById(R.id.pets_section).setVisibility(petId == null ? View.VISIBLE : View.GONE);
        findViewById(R.id.care_section).setVisibility(petId == null ? View.GONE : View.VISIBLE);
        if (petId == null) renderPets(month ? s.byPetThisMonth : s.byPet, rangeTotal, s.currency);
        else renderCare();

        boolean more = s.expenses.size() > RECENT;
        adapter.show(showAll ? s.expenses : new ArrayList<>(s.expenses.subList(0, Math.min(RECENT, s.expenses.size()))), petId);
        MaterialButton all = findViewById(R.id.show_all);
        all.setVisibility(more ? View.VISIBLE : View.GONE);
        all.setText(showAll ? getString(R.string.exp_show_less) : getString(R.string.exp_show_all_fmt, s.expenses.size()));
    }

    /** "All pets" and one chip per pet; not shown while there is no pet to choose. */
    private void renderPetChoice(List<Pet> pets) {
        ChipGroup group = findViewById(R.id.pet_chips);
        findViewById(R.id.pet_choice).setVisibility(pets.isEmpty() ? View.GONE : View.VISIBLE);
        group.removeAllViews();
        addPetChip(group, null, getString(R.string.filter_all_pets));
        for (Pet p : pets) addPetChip(group, p.getId(), p.getName());
    }

    private void addPetChip(ChipGroup group, @Nullable String id, String label) {
        Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.view_filter_chip, group, false);
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setChecked(java.util.Objects.equals(id, petId));
        chip.setOnClickListener(v -> {
            petId = id;
            showAll = false;
            vm.setPet(id);
            render();
        });
        group.addView(chip);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(EXTRA_PET, petId);
    }

    /** Only with more than one currency: amounts in different currencies are never added up. */
    private void renderCurrencies(String selected) {
        ChipGroup group = findViewById(R.id.currencies);
        List<String> used = vm.currenciesInUse();
        findViewById(R.id.currency_section).setVisibility(used.size() > 1 ? View.VISIBLE : View.GONE);
        group.setOnCheckedStateChangeListener(null);
        group.removeAllViews();
        for (String code : used) {
            Chip chip = (Chip) LayoutInflater.from(this).inflate(R.layout.view_filter_chip, group, false);
            chip.setId(View.generateViewId());
            chip.setText(code);
            chip.setChecked(code.equals(selected));
            chip.setOnClickListener(v -> vm.setCurrency(code));
            group.addView(chip);
        }
    }

    private void renderPets(Map<String, Long> byPet, long total, String currency) {
        ViewGroup box = findViewById(R.id.pets);
        box.removeAllViews();
        for (Map.Entry<String, Long> e : byPet.entrySet()) {
            String name = petNames.get(e.getKey());
            View row = addBar(box, name == null ? getString(R.string.exp_deleted_pet) : name, e.getValue(), total, currency);
            ImageView icon = row.findViewById(R.id.bar_icon);
            CategoryStyle.apply(icon, "GROOMING"); // lavender, the colour of everything about pets
            icon.setImageResource(R.drawable.ic_pets);
            row.setBackgroundResource(selectableBackground());
            row.setOnClickListener(v -> startActivity(intent(this, e.getKey())));
        }
    }

    private int selectableBackground() {
        android.util.TypedValue v = new android.util.TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, v, true);
        return v.resourceId;
    }

    private View addBar(ViewGroup parent, String name, long value, long total, String currency) {
        View row = LayoutInflater.from(this).inflate(R.layout.item_spending_bar, parent, false);
        ((TextView) row.findViewById(R.id.bar_name)).setText(name);
        ((TextView) row.findViewById(R.id.bar_amount)).setText(Money.format(value, currency));
        int percent = total == 0 ? 0 : Math.round(100f * value / total);
        ((TextView) row.findViewById(R.id.bar_percent)).setText(getString(R.string.percent_fmt, percent));
        ((LinearProgressIndicator) row.findViewById(R.id.bar)).setProgressCompat(percent, false);
        parent.addView(row);
        return row;
    }

    /** The newest record of each kind of care, in any currency. */
    private void renderCare() {
        Resource<List<Expense>> r = vm.getExpenses().getValue();
        if (r == null || !r.isSuccess()) return;
        ViewGroup box = findViewById(R.id.care);
        box.removeAllViews();
        for (ExpenseCategory c : new ExpenseCategory[]{ExpenseCategory.VETERINARY, ExpenseCategory.MEDICATION, ExpenseCategory.GROOMING, ExpenseCategory.FOOD}) {
            Expense last = null;
            for (Expense e : r.data) {
                if (e.getPetIds().contains(petId) && ExpenseCategory.of(e.getCategory()) == c && (last == null || e.getDate().after(last.getDate()))) last = e;
            }
            View row = LayoutInflater.from(this).inflate(R.layout.item_care_record, box, false);
            CategoryStyle.apply((ImageView) row.findViewById(R.id.care_icon), c.style);
            ((TextView) row.findViewById(R.id.care_title)).setText(c.label);
            ((TextView) row.findViewById(R.id.care_text)).setText(last == null ? getString(R.string.exp_care_none) : CareRecordText.of(this, c, last));
            box.addView(row);
        }
    }

    private void setText(int id, String text) { ((TextView) findViewById(id)).setText(text); }
}
