package com.elysha.petcare.ui.common;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.elysha.petcare.AppContainer;
import com.elysha.petcare.PetCareApp;
import com.elysha.petcare.viewmodel.ViewModelFactory;

public abstract class BaseFragment extends Fragment {
    protected AppContainer container() {
        return PetCareApp.container(requireContext());
    }

    /** ViewModel scoped to the hosting activity so tabs share the same live data. */
    protected <T extends ViewModel> T sharedViewModel(Class<T> cls) {
        return new ViewModelProvider(requireActivity(), new ViewModelFactory(container())).get(cls);
    }
}
