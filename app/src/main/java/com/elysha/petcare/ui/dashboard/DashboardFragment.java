package com.elysha.petcare.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.ui.common.BaseFragment;
import com.elysha.petcare.ui.pets.PetDetailActivity;
import com.elysha.petcare.ui.pets.PetEditActivity;
import com.elysha.petcare.ui.routines.CompletionAdapter;
import com.elysha.petcare.ui.routines.RoutineEditActivity;
import com.elysha.petcare.ui.tasks.SmsDelegationActivity;
import com.elysha.petcare.ui.tasks.TaskAdapter;
import com.elysha.petcare.ui.tasks.TaskEditActivity;
import com.elysha.petcare.ui.tasks.TaskSwipeCallback;
import com.elysha.petcare.utils.DashboardStats;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.DashboardViewModel;
import com.elysha.petcare.viewmodel.TaskViewModel;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends BaseFragment {
    private DashboardViewModel vm;
    private TaskViewModel taskVm;
    private TaskAdapter todayAdapter;
    private TaskAdapter upcomingAdapter;
    private CompletionAdapter recentAdapter;
    private List<Pet> shownPets;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        super.onViewCreated(v, state);
        shownPets = null;
        UiUtils.applyTopInset(v);
        vm = sharedViewModel(DashboardViewModel.class);
        taskVm = sharedViewModel(TaskViewModel.class);

        ((TextView) v.findViewById(R.id.date_line)).setText(DateFormat.getDateInstance(DateFormat.FULL).format(new Date()));
        setStat(v, R.id.stat_pets, R.string.stat_pets, R.color.primary_container, R.color.on_primary_container);
        setStat(v, R.id.stat_today, R.string.stat_today, R.color.tertiary_container, R.color.on_tertiary_container);
        setStat(v, R.id.stat_done, R.string.stat_done, R.color.success_container, R.color.on_success_container);
        setStat(v, R.id.stat_pending, R.string.stat_pending, R.color.warning_container, R.color.on_warning_container);
        v.findViewById(R.id.profile_button).setOnClickListener(x -> startActivity(new android.content.Intent(requireContext(), com.elysha.petcare.ui.settings.ProfileActivity.class)));

        TaskAdapter.Listener listener = new TaskAdapter.Listener() {
            @Override
            public void onOpen(CareTask task) {
                startActivity(TaskEditActivity.intent(requireContext(), task.getId(), null));
            }

            @Override
            public void onToggle(CareTask task, boolean completed) {
                taskVm.setCompleted(task, completed);
            }
        };
        todayAdapter = new TaskAdapter(listener);
        upcomingAdapter = new TaskAdapter(listener);
        recentAdapter = new CompletionAdapter();
        setupList(v.findViewById(R.id.today_list), todayAdapter);
        setupList(v.findViewById(R.id.upcoming_list), upcomingAdapter);
        setupList(v.findViewById(R.id.recent_list), recentAdapter);
        // The swipe list animates its rows when a task changes.
        ((RecyclerView) v.findViewById(R.id.today_list)).setItemAnimator(new androidx.recyclerview.widget.DefaultItemAnimator());
        attachSwipe(v.findViewById(R.id.today_list), todayAdapter);

        v.findViewById(R.id.action_add_pet).setOnClickListener(x -> startActivity(PetEditActivity.intent(requireContext(), null)));
        v.findViewById(R.id.action_add_task).setOnClickListener(x -> startActivity(TaskEditActivity.intent(requireContext(), null, null)));
        v.findViewById(R.id.action_expenses).setOnClickListener(x -> startActivity(com.elysha.petcare.ui.expenses.ExpensesActivity.intent(requireContext(), null)));
        v.findViewById(R.id.action_places).setOnClickListener(x -> startActivity(com.elysha.petcare.ui.places.PlacesActivity.intent(requireContext())));
        v.findViewById(R.id.action_add_routine).setOnClickListener(x -> startActivity(RoutineEditActivity.intent(requireContext(), null)));
        v.findViewById(R.id.action_share).setOnClickListener(x -> startActivity(new android.content.Intent(requireContext(), SmsDelegationActivity.class)));

        vm.getState().observe(getViewLifecycleOwner(), s -> render(v, s));
    }

    private void setupList(RecyclerView list, RecyclerView.Adapter<?> adapter) {
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);
        list.setItemAnimator(null);
    }

    private void attachSwipe(RecyclerView list, TaskAdapter adapter) {
        TaskSwipeCallback.attach(list, new TaskSwipeCallback.Actions() {
            @Override
            public CareTask taskAt(int position) {
                return position >= 0 && position < adapter.getItemCount() ? adapter.taskAt(position) : null;
            }

            @Override
            public void onSwipeComplete(CareTask task) {
                taskVm.setCompleted(task, true);
            }

            @Override
            public void onSwipeDelete(CareTask task) {
                confirmDelete(task);
            }
        });
    }

    private void confirmDelete(CareTask task) {
        new MaterialAlertDialogBuilder(requireContext(), R.style.PetCare_Dialog_Destructive)
                .setTitle(R.string.delete_task_title)
                .setMessage(getString(R.string.delete_task_message, task.getTitle()))
                .setPositiveButton(R.string.delete, (d, w) -> taskVm.delete(task))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void setStat(View root, int id, int labelRes, int background, int ink) {
        MaterialCardView tile = root.findViewById(id);
        TextView label = tile.findViewById(R.id.stat_label);
        label.setText(labelRes);
        int on = ContextCompat.getColor(requireContext(), ink);
        label.setTextColor(on);
        ((TextView) tile.findViewById(R.id.stat_value)).setTextColor(on);
        tile.setCardBackgroundColor(ContextCompat.getColor(requireContext(), background));
    }

    /** The user's own pets as a row of photos; a tap opens the details. */
    private void showPets(View v, List<Pet> pets) {
        v.findViewById(R.id.pets_section).setVisibility(pets.isEmpty() ? View.GONE : View.VISIBLE);
        if (pets.equals(shownPets)) return; // the state also changes with every task
        shownPets = pets;
        ViewGroup row = v.findViewById(R.id.pets_row);
        row.removeAllViews();
        for (Pet p : pets) {
            View cell = LayoutInflater.from(requireContext()).inflate(R.layout.view_home_pet, row, false);
            ((TextView) cell.findViewById(R.id.home_pet_name)).setText(p.getName());
            ImageView photo = cell.findViewById(R.id.home_pet_photo);
            photo.setImageResource(R.drawable.ic_pet_placeholder);
            container().imageLoader.load(photo, p.getPhotoUrl(), 160);
            cell.setOnClickListener(x -> startActivity(PetDetailActivity.intent(requireContext(), p.getId())));
            row.addView(cell);
        }
    }

    private void setValue(View root, int id, int value) {
        ((TextView) root.findViewById(id).findViewById(R.id.stat_value)).setText(String.valueOf(value));
    }

    private void render(View v, DashboardViewModel.State s) {
        if (s == null) return;
        String name = vm.displayName();
        ((TextView) v.findViewById(R.id.greeting)).setText(name.isEmpty()
                ? getString(R.string.welcome_generic) : getString(R.string.welcome_fmt, name));
        ((TextView) v.findViewById(R.id.profile_button)).setText(name.isEmpty() ? "" : name.substring(0, 1).toUpperCase(Locale.getDefault()));
        v.findViewById(R.id.loading).setVisibility(s.loading ? View.VISIBLE : View.GONE);
        TextView err = v.findViewById(R.id.error_text);
        if (s.error != null) {
            err.setText(ErrorMapper.message(s.error));
            err.setVisibility(View.VISIBLE);
        } else {
            err.setVisibility(View.GONE);
        }
        if (s.stats == null) return;
        DashboardStats st = s.stats;
        showPets(v, s.pets);
        setValue(v, R.id.stat_pets, s.petCount);
        setValue(v, R.id.stat_today, st.todayTotal);
        setValue(v, R.id.stat_done, st.todayDone);
        setValue(v, R.id.stat_pending, st.todayPending);
        ((TextView) v.findViewById(R.id.progress_label)).setText(st.todayTotal == 0
                ? getString(R.string.progress_none)
                : getString(R.string.progress_fmt, st.todayDone, st.todayTotal));
        ((TextView) v.findViewById(R.id.progress_percent)).setText(getString(R.string.percent_fmt, st.progressPercent()));
        ((LinearProgressIndicator) v.findViewById(R.id.progress_bar)).setProgressCompat(st.progressPercent(), true);
        todayAdapter.submitList(st.todayTasks);
        upcomingAdapter.submitList(st.upcoming);
        v.findViewById(R.id.today_empty).setVisibility(st.todayTasks.isEmpty() ? View.VISIBLE : View.GONE);
        v.findViewById(R.id.upcoming_empty).setVisibility(st.upcoming.isEmpty() ? View.VISIBLE : View.GONE);
        boolean noRecent = s.recent == null || s.recent.isEmpty();
        recentAdapter.submitList(s.recent);
        v.findViewById(R.id.recent_empty).setVisibility(noRecent ? View.VISIBLE : View.GONE);
    }
}
