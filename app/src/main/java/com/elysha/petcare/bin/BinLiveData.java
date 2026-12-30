package com.elysha.petcare.bin;

import androidx.lifecycle.LiveData;

import com.elysha.petcare.data.firebase.FirestoreRefs;
import com.elysha.petcare.data.firebase.QueryLiveData;
import com.elysha.petcare.utils.Resource;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Live list of everything in the bin, newest deletion first. One listener per collection, only while observed. */
class BinLiveData extends LiveData<Resource<List<DeletedItem>>> {
    private final FirebaseFirestore db;
    private final String uid;
    private final QueryLiveData.ErrorHook errorHook;
    private final List<ListenerRegistration> registrations = new ArrayList<>();
    private final Map<DeletedItem.Type, List<DeletedItem>> parts = new EnumMap<>(DeletedItem.Type.class);

    BinLiveData(FirebaseFirestore db, String uid, QueryLiveData.ErrorHook errorHook) {
        this.db = db;
        this.uid = uid;
        this.errorHook = errorHook;
    }

    @Override
    protected void onActive() {
        if (getValue() == null) setValue(Resource.loading());
        for (DeletedItem.Type type : DeletedItem.Type.values()) {
            registrations.add(FirestoreRefs.sub(db, uid, type.collection)
                    .whereGreaterThan(SoftDelete.DELETED_AT, new Date(0))
                    .addSnapshotListener((snapshot, error) -> {
                        if (error != null) {
                            errorHook.onError(error);
                            setValue(Resource.error(error));
                            return;
                        }
                        if (snapshot == null) return;
                        parts.put(type, read(type, snapshot));
                        if (parts.size() == DeletedItem.Type.values().length) publish();
                    }));
        }
    }

    private static List<DeletedItem> read(DeletedItem.Type type, QuerySnapshot snapshot) {
        List<DeletedItem> out = new ArrayList<>();
        Date now = new Date();
        for (DocumentSnapshot d : snapshot) {
            // Records that went with their pet are restored with the pet, so only the pet is listed.
            if (d.get(SoftDelete.DELETED_WITH) != null) continue;
            Date expireAt = d.getDate(SoftDelete.EXPIRE_AT);
            if (RetentionPolicy.isExpired(expireAt, now)) continue;
            boolean ofPet = type == DeletedItem.Type.TASK || type == DeletedItem.Type.ROUTINE;
            out.add(new DeletedItem(type, d.getId(), d.getString(type.nameField), ofPet ? d.getString("petName") : null,
                    d.getDate(SoftDelete.DELETED_AT), expireAt));
        }
        return out;
    }

    private void publish() {
        List<DeletedItem> all = new ArrayList<>();
        for (List<DeletedItem> part : parts.values()) all.addAll(part);
        Collections.sort(all, (a, b) -> b.deletedAt.compareTo(a.deletedAt));
        setValue(Resource.success(all));
    }

    @Override
    protected void onInactive() {
        for (ListenerRegistration r : registrations) r.remove();
        registrations.clear();
    }
}
