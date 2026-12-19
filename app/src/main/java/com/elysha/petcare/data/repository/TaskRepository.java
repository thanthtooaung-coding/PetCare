package com.elysha.petcare.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.elysha.petcare.data.firebase.ChunkedBatch;
import com.elysha.petcare.data.firebase.FirestoreRefs;
import com.elysha.petcare.data.firebase.QueryLiveData;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.TaskCompletion;
import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.Resource;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;

import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Care tasks and their completion history. Every change is one batch so the task, its
 * completion record and its reminder always move together, online or offline.
 */
public class TaskRepository {
    /** Tasks older than this are not loaded into the lists (they stay in Firestore). */
    public static final int WINDOW_DAYS = 30;

    private final FirebaseFirestore db;
    private final AuthRepository auth;
    private final ReminderRepository reminders;
    private final QueryLiveData.ErrorHook errorHook;
    private QueryLiveData<CareTask> tasksLive;
    private QueryLiveData<TaskCompletion> recentLive;
    private String liveUid;

    public TaskRepository(FirebaseFirestore db, AuthRepository auth, ReminderRepository reminders, QueryLiveData.ErrorHook errorHook) {
        this.db = db;
        this.auth = auth;
        this.reminders = reminders;
        this.errorHook = errorHook;
    }

    public void resetSession() {
        tasksLive = null;
        recentLive = null;
        liveUid = null;
    }

    private void ensureLive(String uid) {
        if (tasksLive != null && uid.equals(liveUid)) return;
        Date from = new Date(System.currentTimeMillis() - WINDOW_DAYS * 24L * 3600_000L);
        Query q = FirestoreRefs.sub(db, uid, FirestoreRefs.TASKS).whereGreaterThanOrEqualTo("dueAt", from).orderBy("dueAt");
        tasksLive = new QueryLiveData<>(q, CareTask.class, errorHook);
        recentLive = new QueryLiveData<>(FirestoreRefs.sub(db, uid, FirestoreRefs.COMPLETIONS)
                .orderBy("completedAt", Query.Direction.DESCENDING).limit(10), TaskCompletion.class, errorHook);
        liveUid = uid;
    }

    public LiveData<Resource<List<CareTask>>> observeTasks() {
        String uid = auth.uid();
        if (uid == null) return new MutableLiveData<>(Resource.loading());
        ensureLive(uid);
        return tasksLive;
    }

    public LiveData<Resource<List<TaskCompletion>>> observeRecentCompletions() {
        String uid = auth.uid();
        if (uid == null) return new MutableLiveData<>(Resource.loading());
        ensureLive(uid);
        return recentLive;
    }

    public LiveData<Resource<List<TaskCompletion>>> observeHistory(String routineId) {
        String uid = auth.uid();
        if (uid == null) return new MutableLiveData<>(Resource.loading());
        return new QueryLiveData<>(FirestoreRefs.sub(db, uid, FirestoreRefs.COMPLETIONS).whereEqualTo("routineId", routineId),
                TaskCompletion.class, errorHook);
    }

    private CollectionReference tasks(String uid) { return FirestoreRefs.sub(db, uid, FirestoreRefs.TASKS); }
    private DocumentReference completion(String uid, String taskId) { return FirestoreRefs.sub(db, uid, FirestoreRefs.COMPLETIONS).document(taskId); }

    public String newId() {
        String uid = auth.uid();
        return uid == null ? null : tasks(uid).document().getId();
    }

    /** Creates or updates a task and keeps its reminder in step. */
    public Task<Void> saveTask(CareTask task) {
        String uid = auth.uid();
        if (uid == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        DocumentReference ref = task.getId() == null ? tasks(uid).document() : tasks(uid).document(task.getId());
        task.setId(ref.getId());
        task.setOwnerUid(uid);
        task.setUpdatedAt(null);
        WriteBatch batch = db.batch();
        batch.set(ref, task);
        reminders.addToBatch(batch, uid, task, new Date());
        return batch.commit();
    }

    public Task<Void> setCompleted(CareTask task, boolean done) {
        String uid = auth.uid();
        if (uid == null || task.getId() == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        WriteBatch batch = db.batch();
        batch.update(tasks(uid).document(task.getId()), statusUpdate(done));
        if (done) {
            batch.set(completion(uid, task.getId()), toCompletion(uid, task));
        } else {
            batch.delete(completion(uid, task.getId()));
        }
        boolean old = task.isCompleted();
        task.setCompleted(done);
        reminders.addToBatch(batch, uid, task, new Date());
        task.setCompleted(old);
        return batch.commit();
    }

    private Map<String, Object> statusUpdate(boolean done) {
        Map<String, Object> m = new HashMap<>();
        m.put("completed", done);
        m.put("completedAt", done ? FieldValue.serverTimestamp() : FieldValue.delete());
        m.put("updatedAt", FieldValue.serverTimestamp());
        return m;
    }

    private TaskCompletion toCompletion(String uid, CareTask t) {
        TaskCompletion c = new TaskCompletion();
        c.setOwnerUid(uid);
        c.setTaskId(t.getId());
        c.setRoutineId(t.getRoutineId());
        c.setPetId(t.getPetId());
        c.setPetName(t.getPetName());
        c.setTitle(t.getTitle());
        c.setDueAt(t.getDueAt());
        return c;
    }

    /**
     * Deletes a task, its completion record and its reminder. For a routine task the day is added
     * to the routine's skipped dates, so the routine does not recreate it.
     */
    public Task<Void> deleteTask(CareTask task, ZoneId zone) {
        String uid = auth.uid();
        if (uid == null || task.getId() == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        String routineId = task.getRoutineId();
        if (routineId == null || task.getDueAt() == null) return commitDelete(uid, task, null);
        DocumentReference routineRef = FirestoreRefs.sub(db, uid, FirestoreRefs.ROUTINES).document(routineId);
        String dayKey = DateUtils.dayKey(DateUtils.toLocalDate(task.getDueAt(), zone));
        return routineRef.get().continueWithTask(t -> {
            boolean exists = t.isSuccessful() && t.getResult() != null && t.getResult().exists();
            return commitDelete(uid, task, exists ? new Object[]{routineRef, dayKey} : null);
        });
    }

    private Task<Void> commitDelete(String uid, CareTask task, Object[] skip) {
        WriteBatch batch = db.batch();
        batch.delete(tasks(uid).document(task.getId()));
        batch.delete(completion(uid, task.getId()));
        reminders.addDeleteToBatch(batch, uid, task.getId());
        if (skip != null) batch.update((DocumentReference) skip[0], "skippedDates", FieldValue.arrayUnion((String) skip[1]));
        return batch.commit();
    }

    /** Marks the given completed tasks as pending again. Nothing is deleted except their completion records. */
    public Task<Void> resetTasks(List<CareTask> completedToday) {
        String uid = auth.uid();
        if (uid == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        ChunkedBatch batch = new ChunkedBatch(db);
        Date now = new Date();
        for (CareTask t : completedToday) {
            if (t.getId() == null) continue;
            batch.next().update(tasks(uid).document(t.getId()), statusUpdate(false));
            batch.next().delete(completion(uid, t.getId()));
            boolean old = t.isCompleted();
            t.setCompleted(false);
            reminders.addToBatch(batch.next(), uid, t, now);
            t.setCompleted(old);
        }
        return batch.commit();
    }

    /** Writes tasks produced by a routine. They carry deterministic ids, so repeating this is safe. */
    public Task<Void> saveGenerated(List<CareTask> generated) {
        String uid = auth.uid();
        if (uid == null || generated.isEmpty()) return Tasks.forResult(null);
        ChunkedBatch batch = new ChunkedBatch(db);
        Date now = new Date();
        for (CareTask t : generated) {
            t.setOwnerUid(uid);
            batch.next().set(tasks(uid).document(t.getId()), t);
            reminders.addToBatch(batch.next(), uid, t, now);
        }
        return batch.commit();
    }
}
