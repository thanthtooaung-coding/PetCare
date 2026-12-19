package com.elysha.petcare.ui.pets;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Choices;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.ui.common.BaseFragment;
import com.elysha.petcare.ui.tasks.TaskAdapter;
import com.elysha.petcare.ui.tasks.TaskEditActivity;
import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.PetViewModel;
import com.elysha.petcare.viewmodel.TaskViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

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
        container().imageLoader.load(photo, p.getPhotoPath(), 560);

        StringBuilder sb = new StringBuilder();
        String age = DateUtils.ageText(p.getBirthday(), LocalDate.now(), ZoneId.systemDefault());
        sb.append(requireContext().getString(R.string.detail_age, age == null || age.isEmpty() ? requireContext().getString(R.string.age_unknown) : age)).append('\n');
        sb.append(requireContext().getString(R.string.detail_gender, requireContext().getString(Choices.genderLabel(p.getGender())))).append('\n');
        if (p.getBirthday() != null) sb.append(requireContext().getString(R.string.detail_birthday, UiUtils.formatDate(requireContext(), p.getBirthday()))).append('\n');
        if (p.getWeight() != null) sb.append(requireContext().getString(R.string.detail_weight, p.getWeight())).append('\n');
        if (p.getDescription() != null && !p.getDescription().trim().isEmpty()) {
            sb.append(requireContext().getString(R.string.detail_notes, p.getDescription()));
        }
        ((TextView) root.findViewById(R.id.details)).setText(sb.toString().trim());
    }

    private void confirmDelete() {
        if (pet == null) return;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(requireContext().getString(R.string.delete_pet_title, pet.getName()))
                .setMessage(requireContext().getString(R.string.delete_pet_message, pet.getName()))
                .setPositiveButton(R.string.delete, (d, w) -> {
                    petVm.deletePet(pet);
                    if (!embedded) requireActivity().finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
