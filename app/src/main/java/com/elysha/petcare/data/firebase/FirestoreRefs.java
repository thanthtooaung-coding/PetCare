package com.elysha.petcare.data.firebase;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

/** Path helpers. Every record lives under users/{uid}, which is what the security rules protect. */
public final class FirestoreRefs {
    public static final String USERS = "users";
    public static final String PETS = "pets";
    public static final String TASKS = "careTasks";
    public static final String ROUTINES = "careRoutines";
    public static final String COMPLETIONS = "taskCompletions";
    public static final String REMINDERS = "reminders";
    public static final String PLACES = "places";

    public static final String EXPENSES = "expenses";

    public static final String[] USER_SUBCOLLECTIONS = {PETS, TASKS, ROUTINES, COMPLETIONS, REMINDERS, PLACES, EXPENSES};

    private FirestoreRefs() {
    }

    public static DocumentReference user(FirebaseFirestore db, String uid) {
        return db.collection(USERS).document(uid);
    }

    public static CollectionReference sub(FirebaseFirestore db, String uid, String name) {
        return user(db, uid).collection(name);
    }
}
