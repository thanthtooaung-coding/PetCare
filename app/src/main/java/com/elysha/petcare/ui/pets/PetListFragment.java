package com.elysha.petcare.ui.pets;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.common.BaseFragment;
import com.elysha.petcare.ui.common.EmptyView;
import com.elysha.petcare.ui.common.Motion;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.PetViewModel;
import com.google.android.material.textfield.TextInputEditText;

public class PetListFragment extends BaseFragment {
    private static final String STATE_SELECTED = "selected_pet";
    private boolean twoPane;
    private String selectedId;
    private PetAdapter adapter;

    /** Keeps the detail pane valid: first pet when nothing is selected, hint when the selection disappeared. */
    private void syncSelection(java.util.List<com.elysha.petcare.data.model.Pet> pets) {
        boolean found = false;
        for (com.elysha.petcare.data.model.Pet p : pets) if (p.getId().equals(selectedId)) found = true;
        if (!found) selectedId = null;
        if (selectedId == null && !pets.isEmpty()) selectedId = pets.get(0).getId();
        showDetail();
    }

    private void select(String petId) {
        selectedId = petId;
        showDetail();
    }

    private void showDetail() {
        View root = getView();
        if (root == null) return;
        adapter.setSelectedId(selectedId);
        root.findViewById(R.id.detail_hint).setVisibility(selectedId == null ? View.VISIBLE : View.GONE);
        androidx.fragment.app.Fragment current = getChildFragmentManager().findFragmentById(R.id.detail_container);
        if (selectedId == null) {
            if (current != null) getChildFragmentManager().beginTransaction().remove(current).commitNowAllowingStateLoss();
            return;
        }
        if (current instanceof PetDetailFragment && selectedId.equals(current.requireArguments().getString("pet_id"))) return;
        getChildFragmentManager().beginTransaction()
                .replace(R.id.detail_container, PetDetailFragment.newInstance(selectedId, true))
                .commitNowAllowingStateLoss();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(STATE_SELECTED, selectedId);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_pet_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        super.onViewCreated(v, state);
        View listPane = v.findViewById(R.id.list_pane);
        UiUtils.applyTopInset(listPane != null ? listPane : v);
        PetViewModel vm = sharedViewModel(PetViewModel.class);
        RecyclerView list = v.findViewById(R.id.list);
        EmptyView empty = new EmptyView(v.findViewById(R.id.empty));
        View loading = v.findViewById(R.id.loading);

        // Tablets (layout-sw600dp) show the list and the selected pet's details side by side.
        twoPane = v.findViewById(R.id.detail_container) != null;
        if (state != null) selectedId = state.getString(STATE_SELECTED);
        adapter = new PetAdapter(container().imageLoader, pet -> {
            if (twoPane) select(pet.getId());
            else startActivity(PetDetailActivity.intent(requireContext(), pet.getId()));
        });
        list.setLayoutManager(new GridLayoutManager(requireContext(), twoPane ? 1 : getResources().getInteger(R.integer.pet_columns)));
        list.setAdapter(adapter);

        v.findViewById(R.id.fab).setOnClickListener(x -> startActivity(PetEditActivity.intent(requireContext(), null)));

        TextInputEditText search = v.findViewById(R.id.search);
        search.setText(vm.getQuery());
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

        vm.getFilteredPets().observe(getViewLifecycleOwner(), r -> {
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
            if (twoPane) syncSelection(r.data);
            if (r.data.isEmpty()) {
                if (vm.getQuery().isEmpty()) {
                    empty.show(R.drawable.ic_pets, R.string.empty_pets_title, R.string.empty_pets_message, R.string.add_pet,
                            x -> startActivity(PetEditActivity.intent(requireContext(), null)));
                } else {
                    empty.show(R.drawable.ic_search, R.string.empty_search_title, R.string.empty_search_message, 0, null);
                }
            } else {
                empty.hide();
            }
        });
    }
}
