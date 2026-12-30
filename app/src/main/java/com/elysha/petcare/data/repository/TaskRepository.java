package com.elysha.petcare.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.elysha.petcare.data.firebase.ChunkedBatch;
import com.elysha.petcare.data.firebase.FirestoreRefs;
import com.elysha.petcare.data.firebase.QueryLiveData;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.TaskCompletion;
import com.elysha.petcare.utils.Resource;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;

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

    /** Read more than are shown: records of a pet in the Recycle Bin are left out afterwards. */
    private static final int RECENT_READ = 50;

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
                .orderBy("completedAt", Query.Direction.DESCENDING).limit(RECENT_READ), TaskCompletion.class, errorHook);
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

    /** Tasks due from {@code from} up to, but not including, {@code to}, also when they are older than the window. */
    public LiveData<Resource<List<CareTask>>> observeRange(Date from, Date to) {
        String uid = auth.uid();
        if (uid == null) return new MutableLiveData<>(Resource.loading());
        return new QueryLiveData<>(tasks(uid).whereGreaterThanOrEqualTo("dueAt", from).whereLessThan("dueAt", to).orderBy("dueAt"),
                CareTask.class, errorHook);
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
