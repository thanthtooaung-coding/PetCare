package com.elysha.petcare.data.firebase;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

/** Splits many writes into several Firestore batches (the limit is 500 operations each). */
public class ChunkedBatch {
    private static final int MAX_OPS = 400;

    private final FirebaseFirestore db;
    private final List<WriteBatch> batches = new ArrayList<>();
    private WriteBatch current;
    private int ops;
    private int total;

    public ChunkedBatch(FirebaseFirestore db) {
        this.db = db;
    }

    /** Returns the batch to use for exactly one more operation. */
    public WriteBatch next() {
        if (current == null || ops >= MAX_OPS) {
            current = db.batch();
            batches.add(current);
            ops = 0;
        }
        ops++;
        total++;
        return current;
    }

    public int size() { return total; }

    public Task<Void> commit() {
        if (total == 0) return Tasks.forResult(null);
        List<Task<Void>> tasks = new ArrayList<>();
        for (WriteBatch b : batches) tasks.add(b.commit());
        return Tasks.whenAll(tasks);
    }
}
