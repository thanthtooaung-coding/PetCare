package com.elysha.petcare.ui.tasks;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.TaskStatus;
import com.elysha.petcare.ui.common.BaseFragment;
import com.elysha.petcare.ui.common.EmptyView;
import com.elysha.petcare.ui.common.Motion;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.TaskViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class TaskListFragment extends BaseFragment {
    private TaskViewModel vm;
    private TaskAdapter adapter;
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

        adapter = new TaskAdapter(new TaskAdapter.Listener() {
            @Override
            public void onOpen(CareTask task) {
                startActivity(TaskEditActivity.intent(requireContext(), task.getId(), null));
            }

            @Override
            public void onToggle(CareTask task, boolean completed) {
                vm.setCompleted(task, completed);
            }
        });
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        list.setAdapter(adapter);
        new ItemTouchHelper(new TaskSwipeCallback(requireContext(), new TaskSwipeCallback.Actions() {
            @Override
            public CareTask taskAt(int position) {
                return position >= 0 && position < adapter.getItemCount() ? adapter.taskAt(position) : null;
            }

            @Override
            public void onSwipeComplete(CareTask task) {
                vm.setCompleted(task, true);
            }

            @Override
            public void onSwipeDelete(CareTask task) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.delete_task_title)
                        .setMessage(getString(R.string.delete_task_message, task.getTitle()))
                        .setPositiveButton(R.string.delete, (d, w) -> vm.delete(task))
                        .setNegativeButton(R.string.cancel, null)
                        .show();
            }
        })).attachToRecyclerView(list);

        MaterialToolbar toolbar = v.findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_share) {
                startActivity(new Intent(requireContext(), SmsDelegationActivity.class));
                return true;
            }
            return false;
        });
        v.findViewById(R.id.fab).setOnClickListener(x -> startActivity(TaskEditActivity.intent(requireContext(), null, null)));

        TextInputEditText search = v.findViewById(R.id.search);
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
            UiUtils.select(petFilter, arr[0]);
            petFilter.setOnItemClickListener((parent, view, pos, id) -> vm.setPetFilter(petIds.get(pos)));
        });

        vm.getFilteredTasks().observe(getViewLifecycleOwner(), r -> {
            if (r == null) return;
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
                empty.show(R.drawable.ic_tasks, R.string.empty_tasks_title, R.string.empty_tasks_message, R.string.add_task,
                        x -> startActivity(TaskEditActivity.intent(requireContext(), null, null)));
            } else {
                empty.hide();
            }
        });
    }
}
