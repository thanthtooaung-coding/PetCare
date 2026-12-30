package com.elysha.petcare.data.repository;

import androidx.lifecycle.LiveData;

import com.elysha.petcare.data.firebase.ChunkedBatch;
import com.elysha.petcare.data.firebase.FirestoreRefs;
import com.elysha.petcare.data.firebase.QueryLiveData;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Reminder;
import com.elysha.petcare.utils.AppPreferences;
import com.elysha.petcare.utils.ReminderCalculator;
import com.elysha.petcare.utils.Resource;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.Date;
import java.util.List;

/** Reminder documents mirror open tasks; one document per task, with the task id as its id. */
public class ReminderRepository {
    private final FirebaseFirestore db;
    private final AuthRepository auth;
    private final AppPreferences prefs;
    private QueryLiveData<Reminder> live;
    private String liveUid;

    public ReminderRepository(FirebaseFirestore db, AuthRepository auth, AppPreferences prefs) {
        this.db = db;
        this.auth = auth;
        this.prefs = prefs;
    }

    public void resetSession() {
        live = null;
        liveUid = null;
    }

    public LiveData<Resource<List<Reminder>>> observeReminders() {
        String uid = auth.uid();
        if (uid == null) return new androidx.lifecycle.MutableLiveData<>(Resource.loading());
        if (live == null || !uid.equals(liveUid)) {
            live = new QueryLiveData<>(FirestoreRefs.sub(db, uid, FirestoreRefs.REMINDERS), Reminder.class, null);
            liveUid = uid;
        }
        return live;
    }

    private DocumentReference ref(String uid, String taskId) {
        return FirestoreRefs.sub(db, uid, FirestoreRefs.REMINDERS).document(taskId);
    }

    /** Adds the right reminder write (set or delete) for this task to the batch. */
    public void addToBatch(WriteBatch batch, String uid, CareTask task, Date now) {
        if (task.getId() == null) return;
        DocumentReference r = ref(uid, task.getId());
        if (ReminderCalculator.shouldRemind(task.isReminderEnabled(), task.isCompleted(), task.getDueAt(), now)) {
            Reminder rem = new Reminder();
            rem.setOwnerUid(uid);
            rem.setTaskId(task.getId());
            rem.setPetName(task.getPetName());
            rem.setTitle(task.getTitle());
            rem.setDueAt(task.getDueAt());
            int lead = prefs.leadMinutes();
            rem.setLeadMinutes(lead);
            rem.setTriggerAt(ReminderCalculator.triggerAt(task.getDueAt(), lead));
            batch.set(r, rem);
        } else {
            batch.delete(r);
        }
    }

    public void addDeleteToBatch(WriteBatch batch, String uid, String taskId) {
        batch.delete(ref(uid, taskId));
    }

    /** Rewrites every open reminder after the lead time changed. */
    public Task<Void> recomputeAll() {
        String uid = auth.uid();
        if (uid == null) return Tasks.forResult(null);
        Date now = new Date();
        return FirestoreRefs.sub(db, uid, FirestoreRefs.TASKS).whereGreaterThan("dueAt", now).get()
                .continueWithTask(t -> {
                    if (!t.isSuccessful()) return Tasks.forException(t.getException());
                    ChunkedBatch batch = new ChunkedBatch(db);
                    for (QueryDocumentSnapshot d : t.getResult()) {
                        if (com.elysha.petcare.bin.SoftDelete.isDeleted(d)) continue;
                        CareTask task = d.toObject(CareTask.class);
                        addToBatch(batch.next(), uid, task, now);
                    }
                    return batch.commit();
                });
    }
}
