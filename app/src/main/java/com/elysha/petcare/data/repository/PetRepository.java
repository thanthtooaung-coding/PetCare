package com.elysha.petcare.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.elysha.petcare.data.firebase.ChunkedBatch;
import com.elysha.petcare.data.firebase.FirestoreRefs;
import com.elysha.petcare.data.firebase.QueryLiveData;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.utils.Resource;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class PetRepository {
    private final FirebaseFirestore db;
    private final AuthRepository auth;
    private final QueryLiveData.ErrorHook errorHook;
    private QueryLiveData<Pet> live;
    private String liveUid;

    public PetRepository(FirebaseFirestore db, AuthRepository auth, QueryLiveData.ErrorHook errorHook) {
        this.db = db;
        this.auth = auth;
        this.errorHook = errorHook;
    }

    public void resetSession() {
        live = null;
        liveUid = null;
    }

    public LiveData<Resource<List<Pet>>> observePets() {
        String uid = auth.uid();
        if (uid == null) return new MutableLiveData<>(Resource.loading());
        if (live == null || !uid.equals(liveUid)) {
            live = new QueryLiveData<>(FirestoreRefs.sub(db, uid, FirestoreRefs.PETS).orderBy("name"), Pet.class, errorHook);
            liveUid = uid;
        }
        return live;
    }

    /** Creates or updates. Returns the pet id so the caller can navigate. */
    public Task<Void> savePet(Pet pet) {
        String uid = auth.uid();
        if (uid == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        CollectionReference col = FirestoreRefs.sub(db, uid, FirestoreRefs.PETS);
        DocumentReference ref = pet.getId() == null ? col.document() : col.document(pet.getId());
        pet.setOwnerUid(uid);
        pet.setUpdatedAt(null); // replaced by the server timestamp
        boolean existing = pet.getId() != null;
        Task<Void> write = ref.set(pet);
        if (!existing) return write;
        // Pets are shown by name on tasks and routines, so keep those copies in step after a rename.
        return write.continueWithTask(t -> renameOnRecords(uid, pet.getId(), pet.getName()));
    }

    private Task<Void> renameOnRecords(String uid, String petId, String name) {
        List<Task<com.google.firebase.firestore.QuerySnapshot>> reads = new ArrayList<>();
        reads.add(FirestoreRefs.sub(db, uid, FirestoreRefs.TASKS).whereEqualTo("petId", petId).get());
        reads.add(FirestoreRefs.sub(db, uid, FirestoreRefs.ROUTINES).whereEqualTo("petId", petId).get());
        return Tasks.whenAllComplete(reads).continueWithTask(t -> {
            ChunkedBatch batch = new ChunkedBatch(db);
            for (Task<com.google.firebase.firestore.QuerySnapshot> r : reads) {
                if (!r.isSuccessful()) continue;
                for (QueryDocumentSnapshot d : r.getResult()) {
                    if (!name.equals(d.getString("petName"))) batch.next().update(d.getReference(), "petName", name);
                }
            }
            return batch.commit();
        });
    }

    public String newId() {
        String uid = auth.uid();
        return uid == null ? null : FirestoreRefs.sub(db, uid, FirestoreRefs.PETS).document().getId();
    }

    /**
     * Deletes the pet and everything that belongs to it (tasks, routines, completions, reminders),
     * The images on Cloudinary are deleted by the caller: the result lists the deleted routines that had one.
     */
    public Task<List<String>> deletePet(Pet pet) {
        String uid = auth.uid();
        if (uid == null || pet.getId() == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        String petId = pet.getId();
        List<Task<com.google.firebase.firestore.QuerySnapshot>> reads = new ArrayList<>();
        reads.add(FirestoreRefs.sub(db, uid, FirestoreRefs.TASKS).whereEqualTo("petId", petId).get());
        reads.add(FirestoreRefs.sub(db, uid, FirestoreRefs.ROUTINES).whereEqualTo("petId", petId).get());
        reads.add(FirestoreRefs.sub(db, uid, FirestoreRefs.COMPLETIONS).whereEqualTo("petId", petId).get());
        return Tasks.whenAllComplete(reads).continueWithTask(t -> {
            ChunkedBatch batch = new ChunkedBatch(db);
            for (Task<com.google.firebase.firestore.QuerySnapshot> r : reads) {
                if (!r.isSuccessful()) return Tasks.forException(r.getException());
            }
            for (QueryDocumentSnapshot d : reads.get(0).getResult()) {
                batch.next().delete(d.getReference());
                batch.next().delete(FirestoreRefs.sub(db, uid, FirestoreRefs.REMINDERS).document(d.getId()));
            }
            List<String> withImage = new ArrayList<>();
            for (QueryDocumentSnapshot d : reads.get(1).getResult()) {
                batch.next().delete(d.getReference());
                if (d.get("imageUrl") != null) withImage.add(d.getId());
            }
            for (QueryDocumentSnapshot d : reads.get(2).getResult()) batch.next().delete(d.getReference());
            batch.next().delete(FirestoreRefs.sub(db, uid, FirestoreRefs.PETS).document(petId));
            return batch.commit().onSuccessTask(v -> Tasks.forResult(withImage));
        });
    }

    /** Pet photo URL -> null for every pet of this user (after their images were deleted from Cloudinary). */
    public Task<Void> clearAllPhotoUrls() {
        String uid = auth.uid();
        if (uid == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        return FirestoreRefs.sub(db, uid, FirestoreRefs.PETS).get().continueWithTask(t -> {
            if (!t.isSuccessful()) return Tasks.forException(t.getException());
            ChunkedBatch batch = new ChunkedBatch(db);
            for (QueryDocumentSnapshot d : t.getResult()) {
                if (d.get("photoUrl") != null) batch.next().update(d.getReference(), "photoUrl", null);
            }
            return batch.commit();
        });
    }
}
