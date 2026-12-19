package com.elysha.petcare.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.TaskStatus;
import com.elysha.petcare.data.repository.AuthRepository;
import com.elysha.petcare.data.repository.PetRepository;
import com.elysha.petcare.data.repository.RoutineRepository;
import com.elysha.petcare.data.repository.TaskRepository;
import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.ErrorSink;
import com.elysha.petcare.utils.Event;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.utils.TaskFilter;
import com.elysha.petcare.utils.UiMessage;
import com.elysha.petcare.utils.Validators;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TaskViewModel extends ViewModel {
    private final TaskRepository repo;
    private final ErrorSink errors;

    private final LiveData<Resource<List<CareTask>>> tasks;
    private final LiveData<Resource<List<Pet>>> pets;
    private final MutableLiveData<String> query = new MutableLiveData<>("");
    private final MutableLiveData<TaskStatus> statusFilter = new MutableLiveData<>(null);
    private final MutableLiveData<String> petFilter = new MutableLiveData<>(null);
    private final MediatorLiveData<Resource<List<CareTask>>> filtered = new MediatorLiveData<>();
    private final MutableLiveData<Event<UiMessage>> messages = new MutableLiveData<>();

    public TaskViewModel(TaskRepository repo, PetRepository petRepo, RoutineRepository routines, AuthRepository auth, ErrorSink errors) {
        this.repo = repo;
        this.errors = errors;
        this.tasks = repo.observeTasks();
        this.pets = petRepo.observePets();
        filtered.addSource(tasks, r -> recompute());
        filtered.addSource(query, q -> recompute());
        filtered.addSource(statusFilter, s -> recompute());
        filtered.addSource(petFilter, p -> recompute());
    }

    private void recompute() {
        Resource<List<CareTask>> r = tasks.getValue();
        if (r == null) return;
        if (!r.isSuccess()) {
            filtered.setValue(r);
            return;
        }
        filtered.setValue(Resource.success(
                TaskFilter.apply(r.data, query.getValue(), statusFilter.getValue(), petFilter.getValue(), new Date())));
    }

    public LiveData<Resource<List<CareTask>>> getTasks() { return tasks; }
    public LiveData<Resource<List<CareTask>>> getFilteredTasks() { return filtered; }
    public LiveData<Resource<List<Pet>>> getPets() { return pets; }
    public LiveData<Event<UiMessage>> getMessages() { return messages; }

    public void setQuery(String q) { query.setValue(q == null ? "" : q); }
    public void setStatusFilter(TaskStatus s) { statusFilter.setValue(s); }
    public void setPetFilter(String petId) { petFilter.setValue(petId); }
    public TaskStatus getStatusFilter() { return statusFilter.getValue(); }

    public CareTask getTaskById(String id) {
        Resource<List<CareTask>> r = tasks.getValue();
        if (r == null || !r.isSuccess() || id == null) return null;
        for (CareTask t : r.data) if (id.equals(t.getId())) return t;
        return null;
    }

    public List<Pet> petsNow() {
        Resource<List<Pet>> r = pets.getValue();
        return r != null && r.isSuccess() ? r.data : new ArrayList<>();
    }

    public FormErrors validate(String title, String petId, LocalDate date, Integer hour) {
        FormErrors e = new FormErrors();
        e.title = Validators.name(title);
        e.pet = Validators.isBlank(petId) ? Validators.EMPTY : Validators.OK;
        e.date = date == null ? Validators.EMPTY : Validators.OK;
        e.time = hour == null ? Validators.EMPTY : Validators.OK;
        return e;
    }

    public void save(CareTask task) {
        repo.saveTask(task).addOnFailureListener(Runnable::run, errors::report);
    }

    public void delete(CareTask task) {
        repo.deleteTask(task, ZoneId.systemDefault()).addOnFailureListener(Runnable::run, errors::report);
        messages.setValue(new Event<>(new UiMessage(R.string.task_deleted, null)));
    }

    public void setCompleted(CareTask task, boolean done) {
        if (task.isCompleted() == done) {
            if (done) messages.setValue(new Event<>(new UiMessage(R.string.task_already_completed, task.getTitle())));
            return;
        }
        repo.setCompleted(task, done).addOnFailureListener(Runnable::run, errors::report);
        messages.setValue(new Event<>(new UiMessage(done ? R.string.task_completed_msg : R.string.task_incomplete_msg,
                task.getTitle(), task, !done)));
    }

    /** Completed tasks due today: exactly what "reset today's checklist" would change. */
    public List<CareTask> completedToday() {
        List<CareTask> out = new ArrayList<>();
        Resource<List<CareTask>> r = tasks.getValue();
        if (r == null || !r.isSuccess()) return out;
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);
        for (CareTask t : r.data) {
            if (t.isCompleted() && DateUtils.isOnDay(t.getDueAt(), today, zone)) out.add(t);
        }
        return out;
    }

    public void resetToday() {
        List<CareTask> list = completedToday();
        if (list.isEmpty()) {
            messages.setValue(new Event<>(new UiMessage(R.string.reset_nothing, null)));
            return;
        }
        repo.resetTasks(list).addOnFailureListener(Runnable::run, errors::report);
        messages.setValue(new Event<>(new UiMessage(R.string.reset_done, null)));
    }
}
