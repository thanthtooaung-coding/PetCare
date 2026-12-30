package com.elysha.petcare.data.firebase;

import androidx.lifecycle.LiveData;

import com.elysha.petcare.bin.SoftDelete;
import com.elysha.petcare.utils.Resource;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Live view of a Firestore query. The snapshot listener runs only while something observes it,
 * and it keeps working offline from the local cache. Documents in the Recycle Bin are left out.
 */
public class QueryLiveData<T> extends LiveData<Resource<List<T>>> {
    public interface ErrorHook {
        void onError(Exception e);
    }

    private final Query query;
    private final Class<T> type;
    private final ErrorHook errorHook;
    private ListenerRegistration registration;

    public QueryLiveData(Query query, Class<T> type, ErrorHook errorHook) {
        this.query = query;
        this.type = type;
        this.errorHook = errorHook;
    }

    @Override
    protected void onActive() {
        if (getValue() == null) setValue(Resource.loading());
        registration = query.addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                if (errorHook != null) errorHook.onError(error);
                setValue(Resource.error(error));
                return;
            }
            if (snapshot == null) return;
            List<T> items = new ArrayList<>();
            for (QueryDocumentSnapshot doc : snapshot) {
                if (SoftDelete.isDeleted(doc)) continue; // in the Recycle Bin
                try {
                    T item = doc.toObject(type, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE);
                    items.add(item);
                } catch (RuntimeException ignored) {
                    // A malformed document must not break the whole list.
                }
            }
            setValue(Resource.success(items));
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
