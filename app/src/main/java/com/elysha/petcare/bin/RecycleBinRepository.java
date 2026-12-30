package com.elysha.petcare.bin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.elysha.petcare.data.cloud.CloudinaryClient;
import com.elysha.petcare.data.firebase.ChunkedBatch;
import com.elysha.petcare.data.firebase.FirestoreRefs;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.repository.AuthRepository;
import com.elysha.petcare.data.repository.ReminderRepository;
import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.ErrorSink;
import com.elysha.petcare.utils.Event;
import com.elysha.petcare.utils.Resource;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.Source;

import java.io.IOException;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

/**
 * Deleting, restoring and finally removing records. Deleting only marks a document (see {@link SoftDelete}); it is
 * removed when the user says so in the bin, or 30 days later.
 *
 * <p>The tasks returned by {@link #delete} and {@link #restore} finish when the change is written on this device, which
 * also works offline. A change the server refuses later is reported through the error sink.
 */
public class RecycleBinRepository {
    private static final String[] PURGED = {FirestoreRefs.PETS, FirestoreRefs.TASKS, FirestoreRefs.ROUTINES,
            FirestoreRefs.COMPLETIONS, FirestoreRefs.EXPENSES, FirestoreRefs.PLACES};
    private static final int PURGE_CHUNK = 100;

    private final FirebaseFirestore db;
    private final AuthRepository auth;
    private final ReminderRepository reminders;
    private final CloudinaryClient cloud;
    private final ExecutorService io;
    private final ErrorSink errors;
    private final MutableLiveData<Event<DeletedItem>> deletions = new MutableLiveData<>();

    public RecycleBinRepository(FirebaseFirestore db, AuthRepository auth, ReminderRepository reminders,
                                CloudinaryClient cloud, ExecutorService io, ErrorSink errors) {
        this.db = db;
        this.auth = auth;
        this.reminders = reminders;
        this.cloud = cloud;
        this.io = io;
        this.errors = errors;
    }

    /** The last deletion, for the "Undo" message on whichever screen is open. */
    public LiveData<Event<DeletedItem>> deletions() { return deletions; }

    public void resetSession() { deletions.postValue(null); }

    public LiveData<Resource<List<DeletedItem>>> observeBin() {
        String uid = auth.uid();
        if (uid == null) return new MutableLiveData<>(Resource.loading());
        return new BinLiveData(db, uid, errors::report);
    }

    private CollectionReference col(String uid, String name) { return FirestoreRefs.sub(db, uid, name); }

    private static <T> Task<T> notSignedIn() { return Tasks.forException(new IllegalStateException("Not signed in")); }

    private Task<Void> commit(ChunkedBatch batch) {
        batch.commit().addOnFailureListener(Runnable::run, errors::report);
        return Tasks.forResult(null);
    }

    /** Moves a record to the bin and announces it through {@link #deletions}. */
    public Task<Void> delete(DeletedItem item) {
        String uid = auth.uid();
        if (uid == null || item.id == null) return notSignedIn();
        Date now = new Date();
        Task<Void> done;
        switch (item.type) {
            case PET: done = deletePet(uid, item.id, now); break;
            case TASK: done = deleteTask(uid, item.id, now); break;
            case ROUTINE: done = deleteRoutine(uid, item.id, now); break;
            default: done = mark(uid, item, now);
        }
        return done.addOnSuccessListener(Runnable::run, v -> deletions.postValue(new Event<>(item)));
    }

    private Task<Void> mark(String uid, DeletedItem item, Date now) {
        ChunkedBatch batch = new ChunkedBatch(db);
        batch.next().update(col(uid, item.type.collection).document(item.id), SoftDelete.mark(now, null));
        return commit(batch);
    }

    /**
     * The completion record stays, so history is kept. For a routine task the day is added to the routine's skipped
     * dates, so the routine doesn't make the task again.
     */
    private Task<Void> deleteTask(String uid, String taskId, Date now) {
        DocumentReference ref = col(uid, FirestoreRefs.TASKS).document(taskId);
        return ref.get().onSuccessTask(d -> routineOf(uid, d).onSuccessTask(routine -> {
            ChunkedBatch batch = new ChunkedBatch(db);
            batch.next().update(ref, SoftDelete.mark(now, null));
            reminders.addDeleteToBatch(batch.next(), uid, taskId);
            if (routine != null) batch.next().update(routine, "skippedDates", FieldValue.arrayUnion(dayOf(d)));
            return commit(batch);
        }));
    }

    /** The routine that made this task, or null when there is none (any more). */
    private Task<DocumentReference> routineOf(String uid, DocumentSnapshot task) {
        String routineId = task.getString("routineId");
        if (routineId == null || task.getDate("dueAt") == null) return Tasks.forResult(null);
        DocumentReference ref = col(uid, FirestoreRefs.ROUTINES).document(routineId);
        return ref.get().continueWith(t -> t.isSuccessful() && t.getResult().exists() ? ref : null);
    }

    private static String dayOf(DocumentSnapshot task) {
        return DateUtils.dayKey(DateUtils.toLocalDate(task.getDate("dueAt"), ZoneId.systemDefault()));
    }

    /** Upcoming unfinished tasks are removed; the routine makes them again when it is restored. */
    private Task<Void> deleteRoutine(String uid, String routineId, Date now) {
        return col(uid, FirestoreRefs.TASKS).whereEqualTo("routineId", routineId).get().onSuccessTask(tasks -> {
            ChunkedBatch batch = new ChunkedBatch(db);
            batch.next().update(col(uid, FirestoreRefs.ROUTINES).document(routineId), SoftDelete.mark(now, null));
            for (QueryDocumentSnapshot d : tasks) {
                Date due = d.getDate("dueAt");
                if (SoftDelete.isDeleted(d) || Boolean.TRUE.equals(d.getBoolean("completed")) || due == null || !due.after(now)) continue;
                batch.next().delete(d.getReference());
                reminders.addDeleteToBatch(batch.next(), uid, d.getId());
            }
            return commit(batch);
        });
    }

    /** The pet takes its tasks, routines and completion records along; expenses stay, they are the owner's spending. */
    private Task<Void> deletePet(String uid, String petId, Date now) {
        return children(uid, petId).onSuccessTask(children -> {
            ChunkedBatch batch = new ChunkedBatch(db);
            batch.next().update(col(uid, FirestoreRefs.PETS).document(petId), SoftDelete.mark(now, null));
            for (DocumentSnapshot d : children) {
                if (SoftDelete.isDeleted(d)) continue; // deleted by the user before: keeps its own date
                batch.next().update(d.getReference(), SoftDelete.mark(now, petId));
                if (isTask(d)) reminders.addDeleteToBatch(batch.next(), uid, d.getId());
            }
            return commit(batch);
        });
    }

    private static boolean isTask(DocumentSnapshot d) {
        return FirestoreRefs.TASKS.equals(d.getReference().getParent().getId());
    }

    /** Every task, routine and completion record of a pet, in the bin or not. */
    private Task<List<DocumentSnapshot>> children(String uid, String petId) {
        List<Task<QuerySnapshot>> reads = new ArrayList<>();
        for (String name : new String[]{FirestoreRefs.TASKS, FirestoreRefs.ROUTINES, FirestoreRefs.COMPLETIONS}) {
            reads.add(col(uid, name).whereEqualTo("petId", petId).get());
        }
        return Tasks.whenAll(reads).continueWithTask(t -> {
            if (!t.isSuccessful()) return Tasks.forException(t.getException());
            List<DocumentSnapshot> out = new ArrayList<>();
            for (Task<QuerySnapshot> r : reads) out.addAll(r.getResult().getDocuments());
            return Tasks.forResult(out);
        });
    }

    /** Fails with {@link PetInBinException} for a task or routine whose pet is in the bin. */
    public Task<Void> restore(DeletedItem item) {
        String uid = auth.uid();
        if (uid == null || item.id == null) return notSignedIn();
        DocumentReference ref = col(uid, item.type.collection).document(item.id);
        if (item.type == DeletedItem.Type.PET) return restorePet(uid, item.id);
        if (item.type == DeletedItem.Type.PLACE || item.type == DeletedItem.Type.EXPENSE) {
            ChunkedBatch batch = new ChunkedBatch(db);
            batch.next().update(ref, SoftDelete.clear());
            return commit(batch);
        }
        return ref.get().onSuccessTask(d -> petInBin(uid, d.getString("petId")).onSuccessTask(inBin -> {
            if (inBin) return Tasks.forException(new PetInBinException());
            return routineOf(uid, d).onSuccessTask(routine -> {
                ChunkedBatch batch = new ChunkedBatch(db);
                batch.next().update(ref, SoftDelete.clear());
                if (item.type == DeletedItem.Type.TASK) {
                    reminders.addToBatch(batch.next(), uid, d.toObject(CareTask.class), new Date());
                    if (routine != null) batch.next().update(routine, "skippedDates", FieldValue.arrayRemove(dayOf(d)));
                }
                return commit(batch);
            });
        }));
    }

    private Task<Boolean> petInBin(String uid, String petId) {
        if (petId == null) return Tasks.forResult(false);
        return col(uid, FirestoreRefs.PETS).document(petId).get()
                .continueWith(t -> t.isSuccessful() && SoftDelete.isDeleted(t.getResult()));
    }

    private Task<Void> restorePet(String uid, String petId) {
        return children(uid, petId).onSuccessTask(children -> {
            ChunkedBatch batch = new ChunkedBatch(db);
            batch.next().update(col(uid, FirestoreRefs.PETS).document(petId), SoftDelete.clear());
            Date now = new Date();
            for (DocumentSnapshot d : children) {
                if (!petId.equals(d.get(SoftDelete.DELETED_WITH))) continue;
                batch.next().update(d.getReference(), SoftDelete.clear());
                if (isTask(d)) reminders.addToBatch(batch.next(), uid, d.toObject(CareTask.class), now);
            }
            return commit(batch);
        });
    }

    /** Removes a record from the bin for good, with everything that only made sense together with it. */
    public Task<Void> deleteForever(DeletedItem item) {
        String uid = auth.uid();
        if (uid == null || item.id == null) return notSignedIn();
        DocumentReference ref = col(uid, item.type.collection).document(item.id);
        Task<List<DocumentSnapshot>> related = item.type == DeletedItem.Type.PET ? children(uid, item.id)
                : Tasks.forResult(new ArrayList<>());
        return related.onSuccessTask(children -> ref.get().onSuccessTask(self -> {
            ChunkedBatch batch = new ChunkedBatch(db);
            List<String> images = new ArrayList<>();
            addImage(images, uid, self);
            for (DocumentSnapshot d : children) {
                batch.next().delete(d.getReference());
                if (isTask(d)) reminders.addDeleteToBatch(batch.next(), uid, d.getId());
                addImage(images, uid, d);
            }
            batch.next().delete(ref);
            deleteImages(images);
            return commit(batch);
        }));
    }

    /**
     * Removes what has been in the bin for 30 days. Asks the server which records are expired and checks each one again
     * in a transaction, so a record restored on another device a moment ago is left alone. Does nothing offline.
     */
    public Task<Integer> purgeExpired(Date now) {
        String uid = auth.uid();
        if (uid == null) return Tasks.forResult(0);
        List<Task<QuerySnapshot>> reads = new ArrayList<>();
        for (String name : PURGED) reads.add(col(uid, name).whereLessThanOrEqualTo(SoftDelete.EXPIRE_AT, now).get(Source.SERVER));
        return Tasks.whenAll(reads).onSuccessTask(v -> {
            List<DocumentReference> refs = new ArrayList<>();
            for (Task<QuerySnapshot> r : reads) for (DocumentSnapshot d : r.getResult()) refs.add(d.getReference());
            List<Task<Integer>> chunks = new ArrayList<>();
            for (int i = 0; i < refs.size(); i += PURGE_CHUNK) {
                chunks.add(purge(uid, refs.subList(i, Math.min(refs.size(), i + PURGE_CHUNK)), now));
            }
            return Tasks.whenAll(chunks).continueWith(t -> {
                if (!t.isSuccessful()) throw t.getException();
                int total = 0;
                for (Task<Integer> c : chunks) total += c.getResult();
                return total;
            });
        });
    }

    private Task<Integer> purge(String uid, List<DocumentReference> refs, Date now) {
        return db.runTransaction(tx -> {
            List<DocumentSnapshot> expired = new ArrayList<>();
            for (DocumentReference r : refs) {
                DocumentSnapshot d = tx.get(r);
                if (d.exists() && SoftDelete.isDeleted(d) && RetentionPolicy.isExpired(d.getDate(SoftDelete.EXPIRE_AT), now)) expired.add(d);
            }
            for (DocumentSnapshot d : expired) tx.delete(d.getReference());
            return expired;
        }).onSuccessTask(expired -> {
            List<String> images = new ArrayList<>();
            for (DocumentSnapshot d : expired) addImage(images, uid, d);
            deleteImages(images);
            return Tasks.forResult(expired.size());
        });
    }

    private static void addImage(List<String> out, String uid, DocumentSnapshot d) {
        if (d.get("photoUrl") != null) out.add(CloudinaryClient.publicId(uid, d.getId()));
        if (d.get("imageUrl") != null) out.add(CloudinaryClient.routinePublicId(uid, d.getId()));
        if (d.get("favouriteToys") instanceof List) {
            for (Object toy : (List<?>) d.get("favouriteToys")) {
                Object photo = toy instanceof Map ? ((Map<?, ?>) toy).get("photoId") : null;
                if (photo != null) out.add(CloudinaryClient.toyPublicId(uid, photo.toString()));
            }
        }
    }

    private void deleteImages(List<String> publicIds) {
        if (publicIds.isEmpty() || !cloud.isConfigured()) return;
        io.execute(() -> {
            try {
                for (String id : publicIds) cloud.deleteImage(id);
            } catch (IOException e) {
                errors.report(e);
            }
        });
    }
}
