package com.elysha.petcare.bin;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * The three fields that put a document in the Recycle Bin. A document without {@code deletedAt} is a normal record,
 * so records written before the bin existed need no migration. The model classes don't have these fields: lists skip
 * such documents ({@code QueryLiveData}) and only the bin reads them.
 */
public final class SoftDelete {
    public static final String DELETED_AT = "deletedAt";
    /** deletedAt + 30 days. Also the field for a Firestore TTL policy. */
    public static final String EXPIRE_AT = "expireAt";
    /** Id of the pet whose deletion took this record along; absent when the user deleted the record itself. */
    public static final String DELETED_WITH = "deletedWith";

    private SoftDelete() {
    }

    public static boolean isDeleted(DocumentSnapshot d) {
        return d.get(DELETED_AT) != null;
    }

    static Map<String, Object> mark(Date now, String petId) {
        Map<String, Object> m = new HashMap<>();
        m.put(DELETED_AT, now);
        m.put(EXPIRE_AT, RetentionPolicy.expireAt(now));
        if (petId != null) m.put(DELETED_WITH, petId);
        return m;
    }

    static Map<String, Object> clear() {
        Map<String, Object> m = new HashMap<>();
        m.put(DELETED_AT, FieldValue.delete());
        m.put(EXPIRE_AT, FieldValue.delete());
        m.put(DELETED_WITH, FieldValue.delete());
        return m;
    }
}
