package com.elysha.petcare.ui.pets;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Choices;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.ui.common.BaseActivity;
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

public class PetDetailActivity extends BaseActivity {
    private static final String EXTRA_ID = "pet_id";

    public static Intent intent(Context c, String petId) {
        return new Intent(c, PetDetailActivity.class).putExtra(EXTRA_ID, petId);
    }

    private PetViewModel petVm;
    private TaskViewModel taskVm;
    private String petId;
    private Pet pet;
    private TaskAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_pet_detail);
        applyInsets();
        petId = getIntent().getStringExtra(EXTRA_ID);
        petVm = viewModel(PetViewModel.class);
        taskVm = viewModel(TaskViewModel.class);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.inflateMenu(R.menu.menu_pet_detail);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_edit && pet != null) {
                startActivity(PetEditActivity.intent(this, pet.getId()));
                return true;
            }
            return false;
        });

        RecyclerView list = findViewById(R.id.task_list);
        adapter = new TaskAdapter(new TaskAdapter.Listener() {
            @Override
            public void onOpen(CareTask task) {
                startActivity(TaskEditActivity.intent(PetDetailActivity.this, task.getId(), null));
            }

            @Override
            public void onToggle(CareTask task, boolean completed) {
                taskVm.setCompleted(task, completed);
            }
        });
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        list.setItemAnimator(null);

        findViewById(R.id.add_task).setOnClickListener(v -> startActivity(TaskEditActivity.intent(this, null, petId)));
        findViewById(R.id.delete_pet).setOnClickListener(v -> confirmDelete());

        petVm.getPets().observe(this, r -> {
            if (r == null || !r.isSuccess()) return;
            Pet p = petVm.getPetById(petId);
            if (p == null) {
                finish(); // deleted here or on another device
                return;
            }
            pet = p;
            render(p);
        });
        taskVm.getTasks().observe(this, r -> {
            if (r == null || !r.isSuccess()) return;
            List<CareTask> mine = new ArrayList<>();
            for (CareTask t : r.data) if (petId.equals(t.getPetId())) mine.add(t);
            adapter.submitList(mine);
            findViewById(R.id.tasks_empty).setVisibility(mine.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void render(Pet p) {
        ((TextView) findViewById(R.id.name)).setText(p.getName());
        ((MaterialToolbar) findViewById(R.id.toolbar)).setTitle(p.getName());
        String breed = p.getBreed() == null || p.getBreed().trim().isEmpty() ? "" : " · " + p.getBreed();
        ((TextView) findViewById(R.id.summary)).setText((p.getSpecies() == null ? "" : p.getSpecies()) + breed);
        ImageView photo = findViewById(R.id.photo);
        photo.setImageResource(R.drawable.ic_pet_placeholder);
        container.imageLoader.load(photo, p.getPhotoPath(), 560);

        StringBuilder sb = new StringBuilder();
        String age = DateUtils.ageText(p.getBirthday(), LocalDate.now(), ZoneId.systemDefault());
        sb.append(getString(R.string.detail_age, age == null || age.isEmpty() ? getString(R.string.age_unknown) : age)).append('\n');
        sb.append(getString(R.string.detail_gender, getString(Choices.genderLabel(p.getGender())))).append('\n');
        if (p.getBirthday() != null) sb.append(getString(R.string.detail_birthday, UiUtils.formatDate(this, p.getBirthday()))).append('\n');
        if (p.getWeight() != null) sb.append(getString(R.string.detail_weight, p.getWeight())).append('\n');
        if (p.getDescription() != null && !p.getDescription().trim().isEmpty()) {
            sb.append(getString(R.string.detail_notes, p.getDescription()));
        }
        ((TextView) findViewById(R.id.details)).setText(sb.toString().trim());
    }

    private void confirmDelete() {
        if (pet == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.delete_pet_title, pet.getName()))
                .setMessage(getString(R.string.delete_pet_message, pet.getName()))
                .setPositiveButton(R.string.delete, (d, w) -> {
                    petVm.deletePet(pet);
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
