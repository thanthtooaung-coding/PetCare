package com.elysha.petcare.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.TaskCompletion;
import com.elysha.petcare.data.repository.PetRepository;
import com.elysha.petcare.data.repository.RoutineGenerator;
import com.elysha.petcare.data.repository.RoutineRepository;
import com.elysha.petcare.data.repository.TaskRepository;
import com.elysha.petcare.utils.ErrorSink;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.utils.Validators;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RoutineViewModel extends ViewModel {
    private final RoutineRepository repo;
    private final TaskRepository taskRepo;
    private final LiveData<Resource<List<CareRoutine>>> routines;
    private final LiveData<Resource<List<CareTask>>> tasks;
    private final LiveData<Resource<List<Pet>>> pets;
    private final MediatorLiveData<Boolean> generation = new MediatorLiveData<>();
    private final ErrorSink errors;

    public RoutineViewModel(RoutineRepository repo, TaskRepository taskRepo, PetRepository petRepo, ErrorSink errors) {
        this.repo = repo;
        this.taskRepo = taskRepo;
        this.errors = errors;
        this.routines = repo.observeRoutines();
        this.tasks = taskRepo.observeTasks();
        this.pets = petRepo.observePets();
        generation.addSource(routines, r -> generateIfReady());
        generation.addSource(tasks, r -> generateIfReady());
    }

    /** Keep this observed while the main screen is open; it creates the next days' tasks. */
    public LiveData<Boolean> getGeneration() { return generation; }

    /**
     * Creates tasks for the next days that do not exist yet. Ids are deterministic, so running
     * this many times never produces a duplicate.
     */
    void generateIfReady() {
        Resource<List<CareRoutine>> r = routines.getValue();
        Resource<List<CareTask>> t = tasks.getValue();
        if (r == null || t == null || !r.isSuccess() || !t.isSuccess()) return;
        Set<String> ids = new HashSet<>();
        for (CareTask task : t.data) ids.add(task.getId());
        ZoneId zone = ZoneId.systemDefault();
        List<CareTask> missing = RoutineGenerator.missingTasks(r.data, ids, LocalDate.now(zone), RoutineGenerator.HORIZON_DAYS, zone);
        if (missing.isEmpty()) return;
        taskRepo.saveGenerated(missing).addOnFailureListener(Runnable::run, errors::report);
        generation.setValue(true);
    }

    public LiveData<Resource<List<CareRoutine>>> getRoutines() { return routines; }
    public LiveData<Resource<List<Pet>>> getPets() { return pets; }
    public LiveData<Resource<List<TaskCompletion>>> history(String routineId) { return taskRepo.observeHistory(routineId); }

    public CareRoutine getRoutineById(String id) {
        Resource<List<CareRoutine>> r = routines.getValue();
        if (r == null || !r.isSuccess() || id == null) return null;
        for (CareRoutine x : r.data) if (id.equals(x.getId())) return x;
        return null;
    }

    public List<Pet> petsNow() {
        Resource<List<Pet>> r = pets.getValue();
        return r != null && r.isSuccess() ? r.data : new ArrayList<>();
    }

    public FormErrors validate(String title, String petId, String frequency, List<Long> days) {
        FormErrors e = new FormErrors();
        e.title = Validators.name(title);
        e.pet = Validators.isBlank(petId) ? Validators.EMPTY : Validators.OK;
        if (CareRoutine.WEEKLY.equals(frequency) && (days == null || days.isEmpty())) e.days = Validators.EMPTY;
        return e;
    }

    public void save(CareRoutine routine) {
        repo.saveRoutine(routine).addOnFailureListener(Runnable::run, errors::report);
    }

    public void setActive(CareRoutine routine, boolean active) {
        repo.setActive(routine, active).addOnFailureListener(Runnable::run, errors::report);
    }

    public void delete(CareRoutine routine) {
        repo.deleteRoutine(routine).addOnFailureListener(Runnable::run, errors::report);
    }
}
