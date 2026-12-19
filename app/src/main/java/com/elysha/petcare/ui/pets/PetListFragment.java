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
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.PetViewModel;
import com.google.android.material.textfield.TextInputEditText;

public class PetListFragment extends BaseFragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_pet_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        super.onViewCreated(v, state);
        UiUtils.applyTopInset(v);
        PetViewModel vm = sharedViewModel(PetViewModel.class);
        RecyclerView list = v.findViewById(R.id.list);
        EmptyView empty = new EmptyView(v.findViewById(R.id.empty));
        View loading = v.findViewById(R.id.loading);

        PetAdapter adapter = new PetAdapter(container().imageLoader,
                pet -> startActivity(PetDetailActivity.intent(requireContext(), pet.getId())));
        list.setLayoutManager(new GridLayoutManager(requireContext(), getResources().getInteger(R.integer.pet_columns)));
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
            adapter.submitList(r.data);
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
