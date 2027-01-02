package com.elysha.petcare.viewmodel;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.bin.DeletedItem;
import com.elysha.petcare.bin.RecycleBinRepository;
import com.elysha.petcare.data.cloud.CloudinaryClient;
import com.elysha.petcare.data.cloud.PhotoCodec;
import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.TaskCompletion;
import com.elysha.petcare.data.repository.AuthRepository;
import com.elysha.petcare.data.repository.PetRepository;
import com.elysha.petcare.data.repository.RoutineGenerator;
import com.elysha.petcare.data.repository.RoutineRepository;
import com.elysha.petcare.data.repository.TaskRepository;
import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.ErrorSink;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.utils.Validators;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;

public class RoutineViewModel extends ViewModel {
    private final RoutineRepository repo;
    private final RecycleBinRepository bin;
    private final TaskRepository taskRepo;
    private final LiveData<Resource<List<CareRoutine>>> routines;
    private final LiveData<Resource<List<CareTask>>> tasks;
    private final LiveData<Resource<List<Pet>>> pets;
    private final MediatorLiveData<Boolean> generation = new MediatorLiveData<>();
    private final ErrorSink errors;
    private final AuthRepository auth;
    private final CloudinaryClient cloud;
    private final android.content.Context context;
    private final ExecutorService io;
    private final MutableLiveData<Resource<Boolean>> saveState = new MutableLiveData<>();

    public RoutineViewModel(RoutineRepository repo, TaskRepository taskRepo, PetRepository petRepo,
                            RecycleBinRepository bin, AuthRepository auth,
                            CloudinaryClient cloud, android.content.Context context, ExecutorService io, ErrorSink errors) {
        this.bin = bin;
        this.auth = auth;
        this.cloud = cloud;
        this.context = context;
        this.io = io;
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
        if (RoutineGenerator.missingTasks(r.data, ids, LocalDate.now(zone), RoutineGenerator.HORIZON_DAYS, zone).isEmpty()) return;
        // The two lists arrive separately. After a delete the routine list can still be the old one, and its tasks
        // would be written again, so the routines are read once more before anything is saved.
        repo.currentRoutines().addOnFailureListener(errors::report).addOnSuccessListener(now -> {
            List<CareTask> missing = RoutineGenerator.missingTasks(now, ids, LocalDate.now(zone), RoutineGenerator.HORIZON_DAYS, zone);
            if (missing.isEmpty()) return;
            taskRepo.saveGenerated(missing).addOnFailureListener(Runnable::run, errors::report);
            generation.setValue(true);
        });
    }

    public LiveData<Resource<List<CareRoutine>>> getRoutines() { return routines; }
    public LiveData<Resource<List<Pet>>> getPets() { return pets; }
    public LiveData<Resource<List<TaskCompletion>>> history(String routineId) { return taskRepo.observeHistory(routineId); }

    /** Reuse the live feed unless part of this week falls outside its rolling window. */
    public LiveData<Resource<List<CareTask>>> tasksForWeek(LocalDate monday) {
        ZoneId zone = ZoneId.systemDefault();
        if (!monday.isBefore(LocalDate.now(zone).minusDays(TaskRepository.WINDOW_DAYS - 1))) return tasks;
        return taskRepo.observeRange(DateUtils.startOfDay(monday, zone), DateUtils.startOfDay(monday.plusWeeks(1), zone));
    }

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

    public LiveData<Resource<Boolean>> getSaveState() { return saveState; }

    /**
     * Saves the routine. A new image is uploaded first, as for pet photos, so a routine never points at an image
     * that does not exist. Only an image change needs a connection; anything else is saved at once.
     */
    public void save(CareRoutine routine, Uri newImage, boolean removeImage) {
        boolean isNew = routine.getId() == null;
        if (newImage == null && !(removeImage && routine.getImageUrl() != null)) {
            write(routine, isNew);
            saveState.setValue(Resource.success(true));
            return;
        }
        saveState.setValue(Resource.loading());
        io.execute(() -> {
            try {
                String uid = auth.uid();
                if (uid == null) throw new IllegalStateException("Not signed in");
                String id = isNew ? repo.newId() : routine.getId();
                if (newImage != null) {
                    byte[] jpeg = PhotoCodec.toUploadJpeg(context, newImage);
                    routine.setImageUrl(cloud.upload(jpeg, CloudinaryClient.routinePublicId(uid, id)));
                } else {
                    cloud.deleteImage(CloudinaryClient.routinePublicId(uid, id));
                    routine.setImageUrl(null);
                }
                routine.setId(id);
                write(routine, isNew);
                saveState.postValue(Resource.success(true));
            } catch (Exception e) {
                saveState.postValue(Resource.error(e));
            }
        });
    }

    private void write(CareRoutine routine, boolean isNew) {
        repo.saveRoutine(routine, isNew).addOnFailureListener(Runnable::run, errors::report);
    }

    public void setActive(CareRoutine routine, boolean active) {
        repo.setActive(routine, active).addOnFailureListener(Runnable::run, errors::report);
    }

    /** Moves the routine to the Recycle Bin and removes its upcoming unfinished tasks. */
    public void delete(CareRoutine routine) {
        bin.delete(new DeletedItem(DeletedItem.Type.ROUTINE, routine.getId(), routine.getTitle()))
                .addOnFailureListener(Runnable::run, errors::report);
    }
}
