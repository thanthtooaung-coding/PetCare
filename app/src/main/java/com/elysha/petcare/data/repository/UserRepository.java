package com.elysha.petcare.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.elysha.petcare.data.firebase.ChunkedBatch;
import com.elysha.petcare.data.firebase.DocumentLiveData;
import com.elysha.petcare.data.firebase.FirestoreRefs;
import com.elysha.petcare.data.model.UserProfile;
import com.elysha.petcare.utils.Resource;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/** Profile document and account-level data removal. */
public class UserRepository {
    private final FirebaseFirestore db;
    private final AuthRepository auth;
    private DocumentLiveData<UserProfile> live;
    private String liveUid;

    public UserRepository(FirebaseFirestore db, AuthRepository auth) {
        this.db = db;
        this.auth = auth;
    }

    public void resetSession() {
        live = null;
        liveUid = null;
    }

    public LiveData<Resource<UserProfile>> observeProfile() {
        String uid = auth.uid();
        if (uid == null) return new MutableLiveData<>(Resource.loading());
        if (live == null || !uid.equals(liveUid)) {
            live = new DocumentLiveData<>(FirestoreRefs.user(db, uid), UserProfile.class);
            liveUid = uid;
        }
        return live;
    }

    /** Deletes every record under users/{uid}, then the profile document. */
    public Task<Void> deleteAllUserData() {
        String uid = auth.uid();
        if (uid == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        List<Task<com.google.firebase.firestore.QuerySnapshot>> reads = new ArrayList<>();
        for (String name : FirestoreRefs.USER_SUBCOLLECTIONS) reads.add(FirestoreRefs.sub(db, uid, name).get());
        return Tasks.whenAllComplete(reads).continueWithTask(t -> {
            ChunkedBatch batch = new ChunkedBatch(db);
            for (Task<com.google.firebase.firestore.QuerySnapshot> r : reads) {
                if (!r.isSuccessful()) return Tasks.forException(r.getException());
                for (QueryDocumentSnapshot d : r.getResult()) batch.next().delete(d.getReference());
            }
            batch.next().delete(FirestoreRefs.user(db, uid));
            return batch.commit();
        });
    }
}
