package com.elysha.petcare.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.ui.MainActivity;
import com.elysha.petcare.ui.common.BaseFragment;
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.DateFormat;
import java.util.Date;

public class DashboardFragment extends BaseFragment {
    private DashboardViewModel vm;
    private TaskViewModel taskVm;
    private TaskAdapter todayAdapter;
    private TaskAdapter upcomingAdapter;
    private CompletionAdapter recentAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        super.onViewCreated(v, state);
        UiUtils.applyTopInset(v);
        vm = sharedViewModel(DashboardViewModel.class);
        taskVm = sharedViewModel(TaskViewModel.class);

        ((TextView) v.findViewById(R.id.date_line)).setText(DateFormat.getDateInstance(DateFormat.FULL).format(new Date()));
        // Adjacent tiles differ in colour and corner shape (expressive shape system).
        setStat(v, R.id.stat_pets, R.string.stat_pets, com.google.android.material.R.attr.colorPrimaryContainer, com.google.android.material.R.attr.colorOnPrimaryContainer, R.style.ShapeAppearance_PetCare_Tile);
        setStat(v, R.id.stat_today, R.string.stat_today, com.google.android.material.R.attr.colorSecondaryContainer, com.google.android.material.R.attr.colorOnSecondaryContainer, R.style.ShapeAppearance_PetCare_Tile_Alt);
        setStat(v, R.id.stat_done, R.string.stat_done, com.google.android.material.R.attr.colorTertiaryContainer, com.google.android.material.R.attr.colorOnTertiaryContainer, R.style.ShapeAppearance_PetCare_Tile_Alt);
        setStat(v, R.id.stat_pending, R.string.stat_pending, com.google.android.material.R.attr.colorErrorContainer, com.google.android.material.R.attr.colorOnErrorContainer, R.style.ShapeAppearance_PetCare_Tile);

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
        // The swipe list keeps RecyclerView's default animator: ItemTouchHelper relies on it to reset swiped rows.
        ((RecyclerView) v.findViewById(R.id.today_list)).setItemAnimator(new androidx.recyclerview.widget.DefaultItemAnimator());
        attachSwipe(v.findViewById(R.id.today_list), todayAdapter);

        v.findViewById(R.id.action_add_pet).setOnClickListener(x -> startActivity(PetEditActivity.intent(requireContext(), null)));
        v.findViewById(R.id.action_add_task).setOnClickListener(x -> startActivity(TaskEditActivity.intent(requireContext(), null, null)));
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
        new ItemTouchHelper(new TaskSwipeCallback(requireContext(), new TaskSwipeCallback.Actions() {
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
        })).attachToRecyclerView(list);
    }

    private void confirmDelete(CareTask task) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_task_title)
                .setMessage(getString(R.string.delete_task_message, task.getTitle()))
                .setPositiveButton(R.string.delete, (d, w) -> taskVm.delete(task))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void setStat(View root, int id, int labelRes, int bgAttr, int onAttr, int shapeStyle) {
        View tile = root.findViewById(id);
        TextView label = tile.findViewById(R.id.stat_label);
        TextView value = tile.findViewById(R.id.stat_value);
        label.setText(labelRes);
        int on = com.google.android.material.color.MaterialColors.getColor(tile, onAttr);
        label.setTextColor(on);
        value.setTextColor(on);
        com.google.android.material.card.MaterialCardView card = (com.google.android.material.card.MaterialCardView) tile;
        card.setCardBackgroundColor(com.google.android.material.color.MaterialColors.getColor(tile, bgAttr));
        card.setShapeAppearanceModel(com.google.android.material.shape.ShapeAppearanceModel.builder(requireContext(), shapeStyle, 0).build());
    }

    private void setValue(View root, int id, int value) {
        ((TextView) root.findViewById(id).findViewById(R.id.stat_value)).setText(String.valueOf(value));
    }

    private void render(View v, DashboardViewModel.State s) {
        if (s == null) return;
        String name = vm.displayName();
        ((TextView) v.findViewById(R.id.greeting)).setText(name.isEmpty()
                ? getString(R.string.welcome_generic) : getString(R.string.welcome_fmt, name));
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
