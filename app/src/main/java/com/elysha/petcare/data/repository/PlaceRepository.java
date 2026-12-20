package com.elysha.petcare.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.elysha.petcare.data.firebase.ChunkedBatch;
import com.elysha.petcare.data.firebase.FirestoreRefs;
import com.elysha.petcare.data.firebase.QueryLiveData;
import com.elysha.petcare.data.model.Place;
import com.elysha.petcare.utils.Resource;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.List;

/** Saved places under users/{uid}/places. All Firestore access for places lives here. */
public class PlaceRepository {
    private final FirebaseFirestore db;
    private final AuthRepository auth;
    private final QueryLiveData.ErrorHook errorHook;
    private QueryLiveData<Place> live;
    private String liveUid;

    public PlaceRepository(FirebaseFirestore db, AuthRepository auth, QueryLiveData.ErrorHook errorHook) {
        this.db = db;
        this.auth = auth;
        this.errorHook = errorHook;
    }

    public void resetSession() {
        live = null;
        liveUid = null;
    }

    public LiveData<Resource<List<Place>>> observePlaces() {
        String uid = auth.uid();
        if (uid == null) return new MutableLiveData<>(Resource.loading());
        if (live == null || !uid.equals(liveUid)) {
            live = new QueryLiveData<>(FirestoreRefs.sub(db, uid, FirestoreRefs.PLACES).orderBy("name"), Place.class, errorHook);
            liveUid = uid;
        }
        return live;
    }

    public String newId() {
        String uid = auth.uid();
        return uid == null ? null : FirestoreRefs.sub(db, uid, FirestoreRefs.PLACES).document().getId();
    }

    /** Creates (no id yet) or replaces a place. createdAt/updatedAt are stamped by the server. */
    public Task<Void> savePlace(Place place) {
        String uid = auth.uid();
        if (uid == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        CollectionReference col = FirestoreRefs.sub(db, uid, FirestoreRefs.PLACES);
        DocumentReference ref = place.getId() == null ? col.document() : col.document(place.getId());
        place.setOwnerUid(uid);
        place.setPlaceId(ref.getId());
        place.setUpdatedAt(null);
        return ref.set(place);
    }

    /** Deletes the place and removes it from any appointment (care task) that pointed at it. */
    public Task<Void> deletePlace(String placeId) {
        String uid = auth.uid();
        if (uid == null || placeId == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        return FirestoreRefs.sub(db, uid, FirestoreRefs.TASKS).whereEqualTo("placeId", placeId).get().continueWithTask(t -> {
            if (!t.isSuccessful()) return Tasks.forException(t.getException());
            ChunkedBatch batch = new ChunkedBatch(db);
            for (QueryDocumentSnapshot d : t.getResult()) batch.next().update(d.getReference(), "placeId", null);
            batch.next().delete(FirestoreRefs.sub(db, uid, FirestoreRefs.PLACES).document(placeId));
            return batch.commit();
        });
    }
}
