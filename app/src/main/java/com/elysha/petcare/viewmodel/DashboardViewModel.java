package com.elysha.petcare.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.TaskCompletion;
import com.elysha.petcare.data.repository.AuthRepository;
import com.elysha.petcare.data.repository.PetRepository;
import com.elysha.petcare.data.repository.TaskRepository;
import com.elysha.petcare.utils.DashboardStats;
import com.elysha.petcare.utils.Resource;
import com.google.firebase.auth.FirebaseUser;

import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class DashboardViewModel extends ViewModel {
    /** Everything the dashboard shows. {@code loading} is true until the first data arrives. */
    public static final class State {
        public final boolean loading;
        public final Exception error;
        public final int petCount;
        /** Empty until the pets are loaded. */
        public final List<Pet> pets;
        public final DashboardStats stats;
        public final List<TaskCompletion> recent;

        State(boolean loading, Exception error, List<Pet> pets, DashboardStats stats, List<TaskCompletion> recent) {
            this.loading = loading;
            this.error = error;
            this.pets = pets;
            this.petCount = pets.size();
            this.stats = stats;
            this.recent = recent;
        }
    }

    private static final int RECENT_SHOWN = 10;

    private final AuthRepository auth;
    private final LiveData<Resource<List<Pet>>> pets;
    private final LiveData<Resource<List<CareTask>>> tasks;
    private final LiveData<Resource<List<TaskCompletion>>> recent;
    private final MediatorLiveData<State> state = new MediatorLiveData<>();

    public DashboardViewModel(TaskRepository taskRepo, PetRepository petRepo, AuthRepository auth) {
        this.auth = auth;
        this.pets = petRepo.observePets();
        this.tasks = taskRepo.observeTasks();
        this.recent = taskRepo.observeRecentCompletions();
        state.addSource(pets, r -> recompute());
        state.addSource(tasks, r -> recompute());
        state.addSource(recent, r -> recompute());
    }

    private void recompute() {
        Resource<List<Pet>> p = pets.getValue();
        Resource<List<CareTask>> t = tasks.getValue();
        Resource<List<TaskCompletion>> c = recent.getValue();
        if (p == null || t == null) return;
        if (p.isError() || t.isError()) {
            state.setValue(new State(false, p.isError() ? p.error : t.error, Collections.emptyList(), null, null));
            return;
        }
        if (!p.isSuccess() || !t.isSuccess()) {
            state.setValue(new State(true, null, Collections.emptyList(), null, null));
            return;
        }
        DashboardStats stats = DashboardStats.of(t.data, new Date(), ZoneId.systemDefault());
        state.setValue(new State(false, null, p.data, stats, c != null && c.isSuccess() ? c.data.subList(0, Math.min(RECENT_SHOWN, c.data.size())) : null));
    }

    public LiveData<State> getState() { return state; }

    /** First name for the greeting, falling back to the part of the email before the @. */
    public String displayName() {
        FirebaseUser u = auth.currentUser();
        if (u == null) return "";
        String n = u.getDisplayName();
        if (n != null && !n.trim().isEmpty()) return n.trim().split("\\s+")[0];
        String email = u.getEmail();
        return email == null ? "" : email.split("@")[0];
    }
}
