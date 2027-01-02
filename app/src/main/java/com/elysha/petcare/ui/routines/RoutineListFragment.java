package com.elysha.petcare.ui.routines;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.schedule.RoutinePlanner;
import com.elysha.petcare.schedule.ScheduleRow;
import com.elysha.petcare.schedule.SchedulePeriod;
import com.elysha.petcare.ui.common.BaseFragment;
import com.elysha.petcare.ui.common.EmptyView;
import com.elysha.petcare.ui.tasks.TaskEditActivity;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.RecurrenceCalculator;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.RoutineViewModel;
import com.elysha.petcare.viewmodel.TaskViewModel;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class RoutineListFragment extends BaseFragment implements RoutineAdapter.Listener {
    private final RoutineFilters filters = new RoutineFilters();
    private LocalDate day = LocalDate.now();
    private boolean calendar;
    private RoutineViewModel vm;
    private TaskViewModel tasks;
    private RoutineCalendar dates;
    private RecyclerView list;
    private RoutineAdapter routines;
    private RoutineAgendaAdapter agenda;
    private EmptyView empty;
    private LocalDate loadedWeek;
    private LiveData<Resource<List<CareTask>>> occurrences;

    private final Runnable clock = new Runnable() {
        @Override public void run() {
            render();
            list.postDelayed(this, 60000 - System.currentTimeMillis() % 60000);
        }
    };

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_routine_list, parent, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        super.onViewCreated(v, state);
        UiUtils.applyTopInset(v);
        if (state != null) {
            calendar = state.getBoolean("calendar");
            day = LocalDate.parse(state.getString("day", LocalDate.now().toString()));
            filters.restore(state);
        }
        vm = sharedViewModel(RoutineViewModel.class);
        tasks = sharedViewModel(TaskViewModel.class);
        dates = new RoutineCalendar(v, this::select);
        empty = new EmptyView(v.findViewById(R.id.empty));
        routines = new RoutineAdapter(container().imageLoader, this);
        agenda = new RoutineAgendaAdapter(this::openTask, tasks::setCompleted);
        list = v.findViewById(R.id.list);
        list.setLayoutManager(new GridLayoutManager(requireContext(), getResources().getInteger(R.integer.pet_columns)));
        list.setItemAnimator(null);
        list.setAdapter(calendar ? agenda : routines);
        MaterialButtonToggleGroup modes = v.findViewById(R.id.routine_modes);
        modes.check(calendar ? R.id.routine_calendar : R.id.routine_manage);
        modes.addOnButtonCheckedListener((group, id, checked) -> {
            if (!checked) return;
            calendar = id == R.id.routine_calendar;
            list.setAdapter(calendar ? agenda : routines);
            refresh();
        });
        v.findViewById(R.id.routine_filter).setOnClickListener(x ->
                filters.show(requireContext(), vm.petsNow(), this::refresh));
        v.findViewById(R.id.routine_overview).setOnClickListener(x -> {
            day = LocalDate.now();
            modes.check(R.id.routine_calendar);
        });
        v.findViewById(R.id.routine_month).setOnClickListener(x ->
                UiUtils.pickDate(getChildFragmentManager(), day, true, this::select));
        v.findViewById(R.id.routine_jump).setOnClickListener(x -> select(LocalDate.now()));
        v.findViewById(R.id.routine_previous_week).setOnClickListener(x -> select(day.minusWeeks(1)));
        v.findViewById(R.id.routine_next_week).setOnClickListener(x -> select(day.plusWeeks(1)));
        v.findViewById(R.id.fab).setOnClickListener(x ->
                startActivity(RoutineEditActivity.intent(requireContext(), null)));
        vm.getPets().observe(getViewLifecycleOwner(), r -> filters.chips(v, vm.petsNow(), this::refresh));
        vm.getRoutines().observe(getViewLifecycleOwner(), r -> render());
    }

    @Override public void onStart() {
        super.onStart();
        clock.run();
    }

    @Override public void onStop() {
        list.removeCallbacks(clock);
        super.onStop();
    }

    private void select(LocalDate date) {
        day = date;
        refresh();
    }

    private void refresh() {
        if (getView() == null) return;
        filters.chips(requireView(), vm.petsNow(), this::refresh);
        ((AppBarLayout) requireView().findViewById(R.id.routine_bar)).setExpanded(true, false);
        list.scrollToPosition(0);
        render();
    }

    private void render() {
        LocalDate anchor = calendar ? day : LocalDate.now();
        LocalDate monday = new SchedulePeriod(SchedulePeriod.Mode.WEEK, anchor).start();
        if (!monday.equals(loadedWeek)) {
            loadedWeek = monday;
            LiveData<Resource<List<CareTask>>> source = vm.tasksForWeek(monday);
            if (source != occurrences) {
                if (occurrences != null) occurrences.removeObservers(getViewLifecycleOwner());
                occurrences = source;
                occurrences.observe(getViewLifecycleOwner(), result -> show());
                if (occurrences.getValue() != null) return;
            }
        }
        show();
    }

    private void show() {
        View root = requireView();
        LocalDate anchor = calendar ? day : LocalDate.now();
        Resource<List<CareRoutine>> series = vm.getRoutines().getValue();
        Resource<List<CareTask>> entries = occurrences.getValue();
        boolean ready = entries != null && entries.isSuccess();
        boolean waiting = series == null || series.isLoading() || (calendar && (entries == null || entries.isLoading()));
        Exception error = series != null && series.isError() ? series.error
                : calendar && entries != null && entries.isError() ? entries.error : null;
        root.findViewById(R.id.loading).setVisibility(waiting && error == null ? View.VISIBLE : View.GONE);
        View overview = root.findViewById(R.id.routine_overview);
        root.findViewById(R.id.routine_week).setVisibility(calendar ? View.VISIBLE : View.GONE);
        if (waiting || error != null || calendar || !ready) overview.setVisibility(View.GONE);
        if (calendar && (waiting || error != null)) dates.clear(anchor);
        empty.hide();
        list.setVisibility(waiting || error != null ? View.GONE : View.VISIBLE);
        if (error != null) {
            empty.show(R.drawable.ic_cloud_off, R.string.error_title, ErrorMapper.message(error), 0, null);
            return;
        }
        if (waiting) return;

        List<CareRoutine> selected = filters.planner.select(series.data);
        if (!calendar) routines.submitList(selected);
        boolean noRows = selected.isEmpty();
        if (ready) {
            Date now = new Date();
            List<ScheduleRow> week = RoutinePlanner.week(selected, entries.data, anchor, now, ZoneId.systemDefault());
            List<ScheduleRow> rows = dates.show(week, anchor, calendar, now);
            if (calendar) {
                agenda.submitList(rows);
                noRows = rows.isEmpty();
            } else overview.setVisibility(noRows ? View.GONE : View.VISIBLE);
        }
        if (!noRows) return;
        if (filters.planner.filtered() && selected.isEmpty()) {
            empty.show(R.drawable.ic_search, R.string.routine_filtered_empty, R.string.routine_filtered_hint,
                    R.string.routine_clear, v -> filters.clear(this::refresh));
        } else if (calendar) {
            empty.show(R.drawable.ic_event, R.string.schedule_nothing, R.string.routine_no_day, 0, null);
        } else {
            empty.show(R.drawable.onboarding_daily_care, R.string.routine_first, R.string.routine_first_hint,
                    R.string.add_routine, v -> root.findViewById(R.id.fab).performClick());
        }
    }

    private void openTask(ScheduleRow row) {
        CareTask task = row.task;
        boolean planned = row.type == ScheduleRow.Type.PLANNED;
        String message = getString(R.string.routine_day_label, task.getPetName(), UiUtils.formatDateTime(requireContext(), task.getDueAt()));
        if (task.getDescription() != null && !task.getDescription().isEmpty()) message += "\n\n" + task.getDescription();
        if (planned) message += "\n\n" + getString(R.string.routine_plan_hint);
        MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(task.getTitle()).setMessage(message)
                .setNegativeButton(R.string.edit_routine, (d, w) ->
                        startActivity(RoutineEditActivity.intent(requireContext(), task.getRoutineId())));
        if (!planned) {
            // The shared task editor can only resolve IDs from its current feed.
            if (tasks.getTaskById(task.getId()) != null) {
                dialog.setPositiveButton(R.string.routine_edit_one, (d, w) ->
                        startActivity(TaskEditActivity.intent(requireContext(), task.getId(), null)));
            } else {
                dialog.setPositiveButton(R.string.view_history, (d, w) ->
                        startActivity(RoutineHistoryActivity.intent(requireContext(), task.getRoutineId(), task.getTitle())));
            }
            // The bin records the due date. A moved task belongs to a different recurrence slot.
            if (!task.isCompleted() && RecurrenceCalculator.taskId(task.getRoutineId(), row.day).equals(task.getId())) {
                dialog.setNeutralButton(R.string.routine_skip, (d, w) -> confirmSkip(task));
            }
        }
        dialog.show();
    }

    private void confirmSkip(CareTask task) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.routine_skip_title, task.getTitle()))
                .setMessage(getString(R.string.routine_skip_message, UiUtils.formatDateTime(requireContext(), task.getDueAt())))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.routine_skip, (d, w) -> tasks.delete(task)).show();
    }

    @Override public void onOpen(CareRoutine r) {
        startActivity(RoutineEditActivity.intent(requireContext(), r.getId()));
    }

    @Override public void onDuplicate(CareRoutine r) {
        startActivity(RoutineEditActivity.duplicate(requireContext(), r.getId()));
    }

    @Override public void onHistory(CareRoutine r) {
        startActivity(RoutineHistoryActivity.intent(requireContext(), r.getId(), r.getTitle()));
    }

    @Override public void onActiveChanged(CareRoutine r, boolean active) {
        if (r.isActive() != active) vm.setActive(r, active);
    }

    @Override public void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("day", day.toString());
        out.putBoolean("calendar", calendar);
        filters.save(out);
    }

    @Override public void onDestroyView() {
        list.setAdapter(null);
        list = null;
        occurrences = null;
        loadedWeek = null;
        dates = null;
        agenda = null;
        routines = null;
        empty = null;
        super.onDestroyView();
    }
}
