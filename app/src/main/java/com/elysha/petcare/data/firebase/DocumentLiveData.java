package com.elysha.petcare.data.firebase;

import androidx.lifecycle.LiveData;

import com.elysha.petcare.utils.Resource;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;

/** Live view of one document. Success with null data means the document does not exist yet. */
public class DocumentLiveData<T> extends LiveData<Resource<T>> {
    private final DocumentReference ref;
    private final Class<T> type;
    private ListenerRegistration registration;

    public DocumentLiveData(DocumentReference ref, Class<T> type) {
        this.ref = ref;
        this.type = type;
    }

    @Override
    protected void onActive() {
        if (getValue() == null) setValue(Resource.loading());
        registration = ref.addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                setValue(Resource.error(error));
                return;
            }
            if (snapshot == null) return;
            T item = null;
            if (snapshot.exists()) {
                try {
                    item = snapshot.toObject(type, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE);
                } catch (RuntimeException ignored) {
                    item = null;
                }
            }
            setValue(Resource.success(item));
        });
    }

    @Override
    protected void onInactive() {
        if (registration != null) {
            registration.remove();
            registration = null;
        }
    }
}
