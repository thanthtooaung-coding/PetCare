package com.elysha.petcare.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.elysha.petcare.AppContainer;

/** Builds ViewModels with their repositories; no dependency-injection framework needed. */
public class ViewModelFactory implements ViewModelProvider.Factory {
    private final AppContainer c;

    public ViewModelFactory(AppContainer container) {
        this.c = container;
    }

    @SuppressWarnings("unchecked")
    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> cls) {
        if (cls.isAssignableFrom(AuthViewModel.class)) return (T) new AuthViewModel(c.authRepository);
        if (cls.isAssignableFrom(PetViewModel.class)) {
            return (T) new PetViewModel(c.petRepository, c.recycleBin, c.authRepository, c.cloudinary, c.appContext, c.io, c::reportError);
        }
        if (cls.isAssignableFrom(TaskViewModel.class)) {
            return (T) new TaskViewModel(c.taskRepository, c.petRepository, c.routineRepository, c.recycleBin, c::reportError);
        }
        if (cls.isAssignableFrom(RoutineViewModel.class)) {
            return (T) new RoutineViewModel(c.routineRepository, c.taskRepository, c.petRepository, c.recycleBin, c.authRepository,
                    c.cloudinary, c.appContext, c.io, c::reportError);
        }
        if (cls.isAssignableFrom(DashboardViewModel.class)) {
            return (T) new DashboardViewModel(c.taskRepository, c.petRepository, c.authRepository);
        }
        if (cls.isAssignableFrom(PlacePickerViewModel.class)) return (T) new PlacePickerViewModel(c.geocoder, c.io);
        if (cls.isAssignableFrom(PlaceViewModel.class)) return (T) new PlaceViewModel(c.placeRepository, c.petRepository, c.recycleBin, c::reportError);
        if (cls.isAssignableFrom(PlaceFormViewModel.class)) return (T) new PlaceFormViewModel(c.placeRepository, c.petRepository, c.geocoder, c.io);
        if (cls.isAssignableFrom(RecycleBinViewModel.class)) return (T) new RecycleBinViewModel(c.recycleBin);
        if (cls.isAssignableFrom(ExpenseViewModel.class)) {
            return (T) new ExpenseViewModel(c.expenseRepository, c.petRepository, c.taskRepository, c.recycleBin, c.prefs, c::reportError);
        }
        if (cls.isAssignableFrom(SettingsViewModel.class)) return (T) new SettingsViewModel(c);
        throw new IllegalArgumentException("Unknown ViewModel " + cls);
    }
}
