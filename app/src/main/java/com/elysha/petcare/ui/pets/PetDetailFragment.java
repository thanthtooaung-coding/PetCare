package com.elysha.petcare.ui.pets;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Choices;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.expenses.Money;
import com.elysha.petcare.ui.common.BaseFragment;
import com.elysha.petcare.ui.expenses.ExpensesActivity;
import com.elysha.petcare.ui.tasks.TaskAdapter;
import com.elysha.petcare.ui.tasks.TaskEditActivity;
import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.ExpenseViewModel;
import com.elysha.petcare.viewmodel.PetViewModel;
import com.elysha.petcare.viewmodel.TaskViewModel;
import com.elysha.petcare.viewmodel.ViewModelFactory;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * Pet details: photo, summary, this pet's tasks, edit and delete. Hosted by {@link PetDetailActivity} on phones and
 * embedded in the Pets tab as the right-hand pane on tablets (two-pane list-detail).
 */
public class PetDetailFragment extends BaseFragment {
    private static final String ARG_ID = "pet_id";
    private static final String ARG_EMBEDDED = "embedded";

    public static PetDetailFragment newInstance(String petId, boolean embedded) {
        PetDetailFragment f = new PetDetailFragment();
        Bundle b = new Bundle();
        b.putString(ARG_ID, petId);
        b.putBoolean(ARG_EMBEDDED, embedded);
        f.setArguments(b);
        return f;
    }

    private PetViewModel petVm;
    private TaskViewModel taskVm;
    private String petId;
    private Pet pet;
    private TaskAdapter adapter;
    private boolean embedded;
    private View root;
    private HealthSection allergies;
    private HealthSection vaccinations;
    private HealthSection toys;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_pet_detail, parent, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        super.onViewCreated(v, state);
        root = v;
        petId = requireArguments().getString(ARG_ID);
        embedded = requireArguments().getBoolean(ARG_EMBEDDED);
        petVm = sharedViewModel(PetViewModel.class);
        taskVm = sharedViewModel(TaskViewModel.class);

        MaterialToolbar toolbar = v.findViewById(R.id.toolbar);
        if (embedded) {
            // Right-hand pane: no back arrow, and it must clear the status bar itself.
            toolbar.setNavigationIcon(null);
            UiUtils.applyTopInset(v);
        } else {
            toolbar.setNavigationOnClickListener(x -> requireActivity().finish());
        }
        toolbar.inflateMenu(R.menu.menu_pet_detail);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_edit && pet != null) {
                startActivity(PetEditActivity.intent(requireContext(), pet.getId()));
                return true;
            }
            return false;
        });

        RecyclerView list = v.findViewById(R.id.task_list);
        adapter = new TaskAdapter(new TaskAdapter.Listener() {
            @Override
            public void onOpen(CareTask task) {
                startActivity(TaskEditActivity.intent(requireContext(), task.getId(), null));
            }

            @Override
            public void onToggle(CareTask task, boolean completed) {
                taskVm.setCompleted(task, completed);
            }
        });
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);
        list.setItemAnimator(null);

        v.findViewById(R.id.add_task).setOnClickListener(x -> startActivity(TaskEditActivity.intent(requireContext(), null, petId)));
        v.findViewById(R.id.delete_pet).setOnClickListener(x -> confirmDelete());

        allergies = new HealthSection(v.findViewById(R.id.allergies), R.drawable.ic_allergy, R.string.health_allergies);
        vaccinations = new HealthSection(v.findViewById(R.id.vaccinations), R.drawable.ic_vaccines, R.string.health_vaccinations);
        toys = new HealthSection(v.findViewById(R.id.toys), R.drawable.ic_toys, R.string.health_toys);

        ExpenseViewModel expenses = new ViewModelProvider(this, new ViewModelFactory(container())).get(ExpenseViewModel.class);
        expenses.setPet(petId);
        v.findViewById(R.id.open_spending).setOnClickListener(x -> startActivity(ExpensesActivity.intent(requireContext(), petId)));
        expenses.getSummary().observe(getViewLifecycleOwner(), r -> {
            if (r == null || !r.isSuccess()) return;
            ((TextView) v.findViewById(R.id.spending_month)).setText(Money.format(r.data.thisMonth, r.data.currency));
            ((TextView) v.findViewById(R.id.spending_total)).setText(getString(R.string.exp_all_time_fmt, Money.format(r.data.total, r.data.currency)));
        });

        petVm.getPets().observe(getViewLifecycleOwner(), r -> {
            if (r == null || !r.isSuccess()) return;
            Pet p = petVm.getPetById(petId);
            if (p == null) {
                // Deleted here or on another device: a phone leaves the screen, a tablet pane is replaced by the list.
                if (!embedded) requireActivity().finish();
                return;
            }
            pet = p;
            render(p);
        });
        taskVm.getTasks().observe(getViewLifecycleOwner(), r -> {
            if (r == null || !r.isSuccess()) return;
            List<CareTask> mine = new ArrayList<>();
            for (CareTask t : r.data) if (petId.equals(t.getPetId())) mine.add(t);
            adapter.submitList(mine);
            root.findViewById(R.id.tasks_empty).setVisibility(mine.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void render(Pet p) {
        ((TextView) root.findViewById(R.id.name)).setText(p.getName());
        ((MaterialToolbar) root.findViewById(R.id.toolbar)).setTitle(p.getName());
        String breed = p.getBreed() == null || p.getBreed().trim().isEmpty() ? "" : " · " + p.getBreed();
        ((TextView) root.findViewById(R.id.summary)).setText((p.getSpecies() == null ? "" : p.getSpecies()) + breed);
        ImageView photo = root.findViewById(R.id.photo);
        photo.setImageResource(R.drawable.ic_pet_placeholder);
        container().imageLoader.load(photo, p.getPhotoUrl(), 560);

        ViewGroup facts = root.findViewById(R.id.details);
        facts.removeAllViews();
        String age = DateUtils.ageText(p.getBirthday(), LocalDate.now(), ZoneId.systemDefault());
        addFact(facts, R.string.fact_age, age == null || age.isEmpty() ? getString(R.string.age_unknown) : age);
        addFact(facts, R.string.fact_gender, getString(Choices.genderLabel(p.getGender())));
        if (p.getBirthday() != null) addFact(facts, R.string.fact_birthday, UiUtils.formatDate(requireContext(), p.getBirthday()));
        if (p.getWeight() != null) addFact(facts, R.string.fact_weight, getString(R.string.fact_weight_fmt, NumberFormat.getInstance().format(p.getWeight())));
        if (p.getDescription() != null && !p.getDescription().trim().isEmpty()) addFact(facts, R.string.fact_notes, p.getDescription().trim());

        HealthText text = new HealthText(requireContext());
        allergies.show(p.getAllergies(), text::allergy, null, null);
        vaccinations.show(p.getVaccinations(), text::vaccination, null, null);
        toys.show(p.getFavouriteToys(), text::toy, null, null);
    }

    private void addFact(ViewGroup box, int label, String value) {
        View row = LayoutInflater.from(requireContext()).inflate(R.layout.item_fact, box, false);
        ((TextView) row.findViewById(R.id.fact_label)).setText(label);
        ((TextView) row.findViewById(R.id.fact_value)).setText(value);
        box.addView(row);
    }

    private void confirmDelete() {
        if (pet == null) return;
        new MaterialAlertDialogBuilder(requireContext(), R.style.PetCare_Dialog_Destructive)
                .setTitle(requireContext().getString(R.string.delete_pet_title, pet.getName()))
                .setMessage(requireContext().getString(R.string.delete_pet_message, pet.getName()))
                .setPositiveButton(R.string.delete, (d, w) -> {
                    if (!embedded) requireActivity().finish(); // first, so the Undo message goes to the screen that stays
                    petVm.deletePet(pet);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
