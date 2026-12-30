package com.elysha.petcare.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.elysha.petcare.data.firebase.FirestoreRefs;
import com.elysha.petcare.data.firebase.QueryLiveData;
import com.elysha.petcare.data.model.Expense;
import com.elysha.petcare.utils.Resource;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.List;

/** Expenses under users/{uid}/expenses. Deleting goes through the Recycle Bin. */
public class ExpenseRepository {
    private final FirebaseFirestore db;
    private final AuthRepository auth;
    private final QueryLiveData.ErrorHook errorHook;
    private QueryLiveData<Expense> live;
    private String liveUid;

    public ExpenseRepository(FirebaseFirestore db, AuthRepository auth, QueryLiveData.ErrorHook errorHook) {
        this.db = db;
        this.auth = auth;
        this.errorHook = errorHook;
    }

    public void resetSession() {
        live = null;
        liveUid = null;
    }

    public LiveData<Resource<List<Expense>>> observeExpenses() {
        String uid = auth.uid();
        if (uid == null) return new MutableLiveData<>(Resource.loading());
        if (live == null || !uid.equals(liveUid)) {
            live = new QueryLiveData<>(FirestoreRefs.sub(db, uid, FirestoreRefs.EXPENSES).orderBy("date", Query.Direction.DESCENDING),
                    Expense.class, errorHook);
            liveUid = uid;
        }
        return live;
    }

    /** Creates (no id yet) or replaces an expense. */
    public Task<Void> saveExpense(Expense e) {
        String uid = auth.uid();
        if (uid == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        CollectionReference col = FirestoreRefs.sub(db, uid, FirestoreRefs.EXPENSES);
        DocumentReference ref = e.getId() == null ? col.document() : col.document(e.getId());
        e.setOwnerUid(uid);
        e.setUpdatedAt(null);
        return ref.set(e);
    }
}
