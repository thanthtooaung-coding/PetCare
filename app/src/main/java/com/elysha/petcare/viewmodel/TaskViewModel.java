package com.elysha.petcare.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.R;
import com.elysha.petcare.bin.DeletedItem;
import com.elysha.petcare.bin.RecycleBinRepository;
import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.TaskStatus;
import com.elysha.petcare.data.repository.PetRepository;
import com.elysha.petcare.data.repository.RoutineRepository;
import com.elysha.petcare.data.repository.TaskRepository;
import com.elysha.petcare.schedule.ScheduleBuilder;
import com.elysha.petcare.schedule.SchedulePeriod;
import com.elysha.petcare.schedule.ScheduleRow;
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
    private final RecycleBinRepository bin;
    private final ErrorSink errors;

    private final LiveData<Resource<List<CareTask>>> tasks;
    private final LiveData<Resource<List<Pet>>> pets;
    private final MutableLiveData<String> query = new MutableLiveData<>("");
    private final MutableLiveData<TaskStatus> statusFilter = new MutableLiveData<>(null);
    private final MutableLiveData<String> petFilter = new MutableLiveData<>(null);
    private final MediatorLiveData<Resource<List<CareTask>>> filtered = new MediatorLiveData<>();
    private final LiveData<Resource<List<CareRoutine>>> routines;
    private final MutableLiveData<SchedulePeriod> period = new MutableLiveData<>(new SchedulePeriod(SchedulePeriod.Mode.LIST, LocalDate.now()));
    private final LiveData<Resource<List<CareTask>>> periodTasks;
    private final MediatorLiveData<Resource<List<ScheduleRow>>> schedule = new MediatorLiveData<>();
    private final MutableLiveData<Event<UiMessage>> messages = new MutableLiveData<>();

    public TaskViewModel(TaskRepository repo, PetRepository petRepo, RoutineRepository routines, RecycleBinRepository bin, ErrorSink errors) {
        this.bin = bin;
        this.repo = repo;
        this.errors = errors;
        this.tasks = repo.observeTasks();
        this.pets = petRepo.observePets();
        filtered.addSource(tasks, r -> recompute());
        filtered.addSource(query, q -> recompute());
        filtered.addSource(statusFilter, s -> recompute());
        filtered.addSource(petFilter, p -> recompute());
        this.routines = routines.observeRoutines();
        periodTasks = Transformations.switchMap(period, this::tasksOf);
        schedule.addSource(periodTasks, r -> rebuildSchedule());
        schedule.addSource(period, p -> rebuildSchedule());
        schedule.addSource(this.routines, r -> rebuildSchedule());
        schedule.addSource(statusFilter, s -> rebuildSchedule());
        schedule.addSource(petFilter, p -> rebuildSchedule());
    }

    // ---- Daily and weekly schedule ----

    public LiveData<SchedulePeriod> getPeriod() { return period; }
    public LiveData<Resource<List<ScheduleRow>>> getSchedule() { return schedule; }
    public SchedulePeriod periodNow() { return period.getValue(); }

    /** Daily and Weekly keep the selected date; the list has no date, so coming back starts at today. */
    public void setMode(SchedulePeriod.Mode mode) {
        SchedulePeriod now = periodNow();
        if (now.mode != mode) period.setValue(new SchedulePeriod(mode, now.mode == SchedulePeriod.Mode.LIST ? LocalDate.now() : now.anchor));
    }

    public void showDate(LocalDate day) { period.setValue(new SchedulePeriod(periodNow().mode, day)); }
    public void showNext() { period.setValue(periodNow().next()); }
    public void showPrevious() { period.setValue(periodNow().previous()); }

    /** The list already holds the last 30 days and everything later; only an older period needs its own query. */
    private LiveData<Resource<List<CareTask>>> tasksOf(SchedulePeriod p) {
        if (!p.start().isBefore(LocalDate.now().minusDays(TaskRepository.WINDOW_DAYS - 1))) return tasks;
        ZoneId zone = ZoneId.systemDefault();
        return repo.observeRange(DateUtils.startOfDay(p.start(), zone), DateUtils.startOfDay(p.end(), zone));
    }

    private void rebuildSchedule() {
        Resource<List<CareTask>> t = periodTasks.getValue();
        Resource<List<CareRoutine>> r = routines.getValue();
        if (t == null || periodNow().mode == SchedulePeriod.Mode.LIST) return;
        if (t.isError() || t.isLoading()) {
            schedule.setValue(t.isError() ? Resource.error(t.error) : Resource.loading());
            return;
        }
        schedule.setValue(Resource.success(ScheduleBuilder.build(periodNow(), t.data,
                r != null && r.isSuccess() ? r.data : new ArrayList<>(), statusFilter.getValue(), petFilter.getValue(),
                new Date(), ZoneId.systemDefault())));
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

    public String getQuery() { return query.getValue() == null ? "" : query.getValue(); }
    public void setQuery(String q) { query.setValue(q == null ? "" : q); }
    public void setStatusFilter(TaskStatus s) { statusFilter.setValue(s); }
    public String getPetFilter() { return petFilter.getValue(); }
    /** Shows the list again after the schedule used the same screen. */
    public void refreshList() { recompute(); }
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

    /** Moves the task to the Recycle Bin; the bin announces it, with Undo. */
    public void delete(CareTask task) {
        bin.delete(new DeletedItem(DeletedItem.Type.TASK, task.getId(), task.getTitle())).addOnFailureListener(Runnable::run, errors::report);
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
