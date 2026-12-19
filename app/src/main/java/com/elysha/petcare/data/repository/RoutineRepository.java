package com.elysha.petcare.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.elysha.petcare.data.firebase.ChunkedBatch;
import com.elysha.petcare.data.firebase.FirestoreRefs;
import com.elysha.petcare.data.firebase.QueryLiveData;
import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.utils.Resource;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.Date;
import java.util.List;

public class RoutineRepository {
    private final FirebaseFirestore db;
    private final AuthRepository auth;
    private final ReminderRepository reminders;
    private final QueryLiveData.ErrorHook errorHook;
    private QueryLiveData<CareRoutine> live;
    private String liveUid;

    public RoutineRepository(FirebaseFirestore db, AuthRepository auth, ReminderRepository reminders, QueryLiveData.ErrorHook errorHook) {
        this.db = db;
        this.auth = auth;
        this.reminders = reminders;
        this.errorHook = errorHook;
    }

    public void resetSession() {
        live = null;
        liveUid = null;
    }

    public LiveData<Resource<List<CareRoutine>>> observeRoutines() {
        String uid = auth.uid();
        if (uid == null) return new MutableLiveData<>(Resource.loading());
        if (live == null || !uid.equals(liveUid)) {
            live = new QueryLiveData<>(FirestoreRefs.sub(db, uid, FirestoreRefs.ROUTINES).orderBy("title"), CareRoutine.class, errorHook);
            liveUid = uid;
        }
        return live;
    }

    private CollectionReference col(String uid) { return FirestoreRefs.sub(db, uid, FirestoreRefs.ROUTINES); }

    /**
     * Saves the routine and removes its upcoming, unfinished generated tasks so they are rebuilt
     * from the new schedule. Completed tasks and history are kept.
     */
    public Task<Void> saveRoutine(CareRoutine routine) {
        String uid = auth.uid();
        if (uid == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        boolean isNew = routine.getId() == null;
        DocumentReference ref = isNew ? col(uid).document() : col(uid).document(routine.getId());
        routine.setOwnerUid(uid);
        routine.setUpdatedAt(null);
        Task<Void> write = ref.set(routine);
        if (isNew) return write;
        return write.continueWithTask(t -> removeUpcomingTasks(uid, ref.getId()));
    }

    private Task<Void> removeUpcomingTasks(String uid, String routineId) {
        Date now = new Date();
        return FirestoreRefs.sub(db, uid, FirestoreRefs.TASKS).whereEqualTo("routineId", routineId).get().continueWithTask(t -> {
            if (!t.isSuccessful()) return Tasks.forException(t.getException());
            ChunkedBatch batch = new ChunkedBatch(db);
            for (QueryDocumentSnapshot d : t.getResult()) {
                Boolean completed = d.getBoolean("completed");
                Date due = d.getDate("dueAt");
                if (Boolean.TRUE.equals(completed) || due == null || !due.after(now)) continue;
                batch.next().delete(d.getReference());
                reminders.addDeleteToBatch(batch.next(), uid, d.getId());
            }
            return batch.commit();
        });
    }

    public Task<Void> setActive(CareRoutine routine, boolean active) {
        String uid = auth.uid();
        if (uid == null || routine.getId() == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        routine.setActive(active);
        Task<Void> write = col(uid).document(routine.getId()).update("active", active,
                "updatedAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
        if (active) return write;
        return write.continueWithTask(t -> removeUpcomingTasks(uid, routine.getId()));
    }

    public Task<Void> deleteRoutine(CareRoutine routine) {
        String uid = auth.uid();
        if (uid == null || routine.getId() == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        return removeUpcomingTasks(uid, routine.getId())
                .continueWithTask(t -> col(uid).document(routine.getId()).delete());
    }
}
