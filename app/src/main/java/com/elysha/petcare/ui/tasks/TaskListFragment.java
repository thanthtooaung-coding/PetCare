package com.elysha.petcare.ui.tasks;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.TaskStatus;
import com.elysha.petcare.schedule.SchedulePeriod;
import com.elysha.petcare.schedule.ScheduleRow;
import com.elysha.petcare.ui.common.BaseFragment;
import com.elysha.petcare.ui.common.EmptyView;
import com.elysha.petcare.ui.common.Motion;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.TaskViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskListFragment extends BaseFragment {
    private TaskViewModel vm;
    private TaskAdapter adapter;
    private ScheduleAdapter scheduleAdapter;
    private boolean scrollToToday;
    private LocalDate weekDay; // the day marked in the weekly strip
    private final List<String> petIds = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_task_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        super.onViewCreated(v, state);
        UiUtils.applyTopInset(v);
        vm = sharedViewModel(TaskViewModel.class);
        RecyclerView list = v.findViewById(R.id.list);
        EmptyView empty = new EmptyView(v.findViewById(R.id.empty));
        View loading = v.findViewById(R.id.loading);

        ScheduleAdapter.Listener listener = new ScheduleAdapter.Listener() {
            @Override
            public void onOpenRoutine(String routineId) {
                startActivity(com.elysha.petcare.ui.routines.RoutineEditActivity.intent(requireContext(), routineId));
            }

            @Override
            public void onOpen(CareTask task) {
                startActivity(TaskEditActivity.intent(requireContext(), task.getId(), null));
            }

            @Override
            public void onToggle(CareTask task, boolean completed) {
                vm.setCompleted(task, completed);
            }
        };
        adapter = new TaskAdapter(listener);
        scheduleAdapter = new ScheduleAdapter(listener);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);
        TaskSwipeCallback.attach(list, new TaskSwipeCallback.Actions() {
            @Override
            public CareTask taskAt(int position) {
                if (position < 0 || position >= list.getAdapter().getItemCount()) return null;
                return listMode() ? adapter.taskAt(position) : scheduleAdapter.taskAt(position);
            }

            @Override
            public void onSwipeComplete(CareTask task) {
                vm.setCompleted(task, true);
            }

            @Override
            public void onSwipeDelete(CareTask task) {
                new MaterialAlertDialogBuilder(requireContext(), R.style.PetCare_Dialog_Destructive)
                        .setTitle(R.string.delete_task_title)
                        .setMessage(getString(R.string.delete_task_message, task.getTitle()))
                        .setPositiveButton(R.string.delete, (d, w) -> vm.delete(task))
                        .setNegativeButton(R.string.cancel, null)
                        .show();
            }
        });

        MaterialToolbar toolbar = v.findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_share) {
                startActivity(new Intent(requireContext(), SmsDelegationActivity.class));
                return true;
            }
            return false;
        });
        v.findViewById(R.id.fab).setOnClickListener(x -> addTask());

        TextInputEditText search = v.findViewById(R.id.search);
        search.setText(vm.getQuery()); // the search stays active on another tab, so show it again
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                vm.setQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        if (getResources().getConfiguration().screenWidthDp >= 600) putFiltersInOneRow(v);
        ChipGroup chips = v.findViewById(R.id.status_chips);
        TaskStatus current = vm.getStatusFilter();
        chips.check(current == null ? R.id.chip_all : current == TaskStatus.PENDING ? R.id.chip_pending
                : current == TaskStatus.COMPLETED ? R.id.chip_completed : R.id.chip_overdue);
        chips.setOnCheckedStateChangeListener((group, ids) -> {
            int id = ids.isEmpty() ? R.id.chip_all : ids.get(0);
            vm.setStatusFilter(id == R.id.chip_pending ? TaskStatus.PENDING : id == R.id.chip_completed ? TaskStatus.COMPLETED
                    : id == R.id.chip_overdue ? TaskStatus.OVERDUE : null);
        });

        AutoCompleteTextView petFilter = v.findViewById(R.id.pet_filter);
        vm.getPets().observe(getViewLifecycleOwner(), r -> {
            if (r == null || !r.isSuccess()) return;
            petIds.clear();
            petIds.add(null);
            List<String> labels = new ArrayList<>();
            labels.add(getString(R.string.filter_all_pets));
            for (Pet p : r.data) {
                petIds.add(p.getId());
                labels.add(p.getName());
            }
            String[] arr = labels.toArray(new String[0]);
            UiUtils.setupDropdown(petFilter, arr);
            UiUtils.select(petFilter, arr[Math.max(0, petIds.indexOf(vm.getPetFilter()))]);
            petFilter.setOnItemClickListener((parent, view, pos, id) -> vm.setPetFilter(petIds.get(pos)));
        });

        vm.getFilteredTasks().observe(getViewLifecycleOwner(), r -> {
            if (r == null || !listMode()) return;
            loading.setVisibility(r.isLoading() ? View.VISIBLE : View.GONE);
            if (r.isError()) {
                adapter.submitList(null);
                empty.show(R.drawable.ic_cloud_off, R.string.error_title, ErrorMapper.message(r.error), 0, null);
                return;
            }
            if (!r.isSuccess()) return;
            if (adapter.getItemCount() == 0 && !r.data.isEmpty()) Motion.staggerOnce(list);
            adapter.submitList(r.data);
            if (r.data.isEmpty()) {
                empty.show(R.drawable.ic_tasks, R.string.empty_tasks_title, R.string.empty_tasks_message, 0, null);
            } else {
                empty.hide();
            }
        });
        setUpSchedule(v, list, empty, loading);
    }

    private boolean listMode() { return vm.periodNow().mode == SchedulePeriod.Mode.LIST; }

    /** In the daily view a new task starts on the day that is shown. */
    private void addTask() {
        SchedulePeriod p = vm.periodNow();
        startActivity(p.mode == SchedulePeriod.Mode.DAY ? TaskEditActivity.intentForDay(requireContext(), p.anchor)
                : TaskEditActivity.intent(requireContext(), null, null));
    }

    private void setUpSchedule(View v, RecyclerView list, EmptyView empty, View loading) {
        MaterialButtonToggleGroup modes = v.findViewById(R.id.view_mode);
        SchedulePeriod.Mode now = vm.periodNow().mode;
        modes.check(now == SchedulePeriod.Mode.DAY ? R.id.mode_day : now == SchedulePeriod.Mode.WEEK ? R.id.mode_week : R.id.mode_list);
        modes.addOnButtonCheckedListener((g, id, checked) -> {
            if (checked) vm.setMode(id == R.id.mode_day ? SchedulePeriod.Mode.DAY : id == R.id.mode_week ? SchedulePeriod.Mode.WEEK : SchedulePeriod.Mode.LIST);
        });
        v.findViewById(R.id.period_previous).setOnClickListener(x -> vm.showPrevious());
        v.findViewById(R.id.period_next).setOnClickListener(x -> vm.showNext());
        v.findViewById(R.id.period_today).setOnClickListener(x -> vm.showDate(LocalDate.now()));
        TextView label = v.findViewById(R.id.period_label);
        label.setOnClickListener(x -> UiUtils.pickDate(getChildFragmentManager(), vm.periodNow().anchor, true, vm::showDate));

        vm.getPeriod().observe(getViewLifecycleOwner(), p -> {
            boolean listMode = p.mode == SchedulePeriod.Mode.LIST;
            boolean day = p.mode == SchedulePeriod.Mode.DAY;
            v.findViewById(R.id.search_layout).setVisibility(listMode ? View.VISIBLE : View.GONE);
            v.findViewById(R.id.period_bar).setVisibility(listMode ? View.GONE : View.VISIBLE);
            v.findViewById(R.id.day_strip).setVisibility(listMode ? View.GONE : View.VISIBLE);
            RecyclerView.Adapter<?> wanted = listMode ? adapter : scheduleAdapter;
            if (list.getAdapter() != wanted) list.setAdapter(wanted);
            if (listMode) {
                vm.refreshList();
                return;
            }
            LocalDate today = LocalDate.now();
            label.setText(day ? (p.anchor.equals(today) ? getString(R.string.schedule_today_fmt, UiUtils.formatWeekday(p.anchor)) : UiUtils.formatWeekday(p.anchor) + ", " + p.anchor.getYear())
                    : getString(R.string.schedule_range_fmt, UiUtils.formatDay(p.start()), UiUtils.formatDay(p.end().minusDays(1))));
            v.findViewById(R.id.period_today).setVisibility(p.contains(today) ? View.INVISIBLE : View.VISIBLE);
            v.findViewById(R.id.period_previous).setContentDescription(getString(day ? R.string.schedule_previous_day : R.string.schedule_previous_week));
            v.findViewById(R.id.period_next).setContentDescription(getString(day ? R.string.schedule_next_day : R.string.schedule_next_week));
            scrollToToday = true;
            weekDay = p.contains(today) ? today : p.start();
            showStrip(v, list, null);
        });
        vm.getSchedule().observe(getViewLifecycleOwner(), r -> {
            if (r == null || listMode()) return;
            loading.setVisibility(r.isLoading() ? View.VISIBLE : View.GONE);
            if (r.isError()) {
                scheduleAdapter.submitList(null);
                empty.show(R.drawable.ic_cloud_off, R.string.error_title, ErrorMapper.message(r.error), 0, null);
                return;
            }
            if (!r.isSuccess()) {
                scheduleAdapter.submitList(null);
                empty.hide();
                return;
            }
            showStrip(v, list, r.data);
            // The rows of another period arrive after the period itself, so the jump waits for them.
            scheduleAdapter.submitList(r.data, () -> {
                if (!scrollToToday) return;
                scrollToToday = false;
                scrollTo(list, r.data, LocalDate.now());
            });
            // The weekly view says "nothing planned" under each day, so only an empty day needs the big message.
            if (r.data.isEmpty()) {
                empty.show(R.drawable.ic_event, R.string.schedule_empty_title, R.string.schedule_empty_message, 0, null);
            } else {
                empty.hide();
            }
        });
    }

    private void showStrip(View v, RecyclerView list, @Nullable List<ScheduleRow> rows) {
        SchedulePeriod p = vm.periodNow();
        boolean day = p.mode == SchedulePeriod.Mode.DAY;
        DayStrip.show(v.findViewById(R.id.day_strip), day ? p.anchor : weekDay, day ? null : rows, picked -> {
            if (day) {
                vm.showDate(picked);
                return;
            }
            weekDay = picked;
            showStrip(v, list, rows);
            if (rows != null) scrollTo(list, rows, picked);
        });
    }

    /** Puts the header of {@code day} at the top; stays at the first row when the period doesn't contain it. */
    private static void scrollTo(RecyclerView list, List<ScheduleRow> rows, LocalDate day) {
        int top = 0;
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).type == ScheduleRow.Type.DAY && rows.get(i).day.equals(day)) top = i;
        }
        ((LinearLayoutManager) list.getLayoutManager()).scrollToPositionWithOffset(top, -list.getPaddingTop());
    }

    /** A landscape tablet is wide but low, so the two filters share a row and leave the height to the list. */
    private static void putFiltersInOneRow(View v) {
        ((LinearLayout) v.findViewById(R.id.filters)).setOrientation(LinearLayout.HORIZONTAL);
        for (int id : new int[]{R.id.status_scroll, R.id.pet_filter_layout}) {
            View filter = v.findViewById(id);
            LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) filter.getLayoutParams();
            p.width = 0;
            p.weight = id == R.id.status_scroll ? 3 : 2;
            filter.setLayoutParams(p);
        }
    }
}
