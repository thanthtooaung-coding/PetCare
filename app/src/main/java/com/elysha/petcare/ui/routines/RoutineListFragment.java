package com.elysha.petcare.ui.routines;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.ui.common.BaseFragment;
import com.elysha.petcare.ui.common.EmptyView;
import com.elysha.petcare.ui.common.Motion;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.RoutineViewModel;

public class RoutineListFragment extends BaseFragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_routine_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        super.onViewCreated(v, state);
        UiUtils.applyTopInset(v);
        RoutineViewModel vm = sharedViewModel(RoutineViewModel.class);
        RecyclerView list = v.findViewById(R.id.list);
        EmptyView empty = new EmptyView(v.findViewById(R.id.empty));
        View loading = v.findViewById(R.id.loading);

        RoutineAdapter adapter = new RoutineAdapter(container().imageLoader, new RoutineAdapter.Listener() {
            @Override
            public void onOpen(CareRoutine r) {
                startActivity(RoutineEditActivity.intent(requireContext(), r.getId()));
            }

            @Override
            public void onHistory(CareRoutine r) {
                startActivity(RoutineHistoryActivity.intent(requireContext(), r.getId(), r.getTitle()));
            }

            @Override
            public void onActiveChanged(CareRoutine r, boolean active) {
                if (r.isActive() != active) vm.setActive(r, active);
            }
        });
        list.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(requireContext(), getResources().getInteger(com.elysha.petcare.R.integer.pet_columns)));
        list.setAdapter(adapter);
        list.setItemAnimator(null);
        v.findViewById(R.id.fab).setOnClickListener(x -> startActivity(RoutineEditActivity.intent(requireContext(), null)));

        vm.getRoutines().observe(getViewLifecycleOwner(), r -> {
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
                empty.show(R.drawable.ic_routines, R.string.empty_routines_title, R.string.empty_routines_message, R.string.add_routine,
                        x -> startActivity(RoutineEditActivity.intent(requireContext(), null)));
            } else {
                empty.hide();
            }
        });
    }
}
