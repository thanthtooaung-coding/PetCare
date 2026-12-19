package com.elysha.petcare.data.repository;

import com.elysha.petcare.data.firebase.FirestoreRefs;
import com.elysha.petcare.data.model.UserProfile;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

/** Everything about the signed-in account: sign up, sign in, reset, profile, delete. */
public class AuthRepository {
    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    public AuthRepository(FirebaseAuth auth, FirebaseFirestore db) {
        this.auth = auth;
        this.db = db;
    }

    public FirebaseUser currentUser() { return auth.getCurrentUser(); }

    public String uid() {
        FirebaseUser u = auth.getCurrentUser();
        return u == null ? null : u.getUid();
    }

    public boolean isSignedIn() { return auth.getCurrentUser() != null; }

    public void addAuthStateListener(FirebaseAuth.AuthStateListener l) { auth.addAuthStateListener(l); }
    public void removeAuthStateListener(FirebaseAuth.AuthStateListener l) { auth.removeAuthStateListener(l); }

    public Task<Void> login(String email, String password) {
        return auth.signInWithEmailAndPassword(email.trim(), password)
                .continueWithTask(t -> {
                    if (!t.isSuccessful()) return Tasks.forException(t.getException());
                    return ensureProfile();
                });
    }

    /** Creates the account, sets the display name and writes users/{uid}. */
    public Task<Void> register(String name, String email, String password) {
        return auth.createUserWithEmailAndPassword(email.trim(), password)
                .continueWithTask(t -> {
                    if (!t.isSuccessful()) return Tasks.forException(t.getException());
                    FirebaseUser user = t.getResult().getUser();
                    if (user == null) return Tasks.forException(new IllegalStateException("No user"));
                    UserProfileChangeRequest req = new UserProfileChangeRequest.Builder()
                            .setDisplayName(name.trim()).build();
                    return user.updateProfile(req).continueWithTask(t2 -> writeProfile(user.getUid(), name.trim(), email.trim(), true));
                });
    }

    /** Makes sure the profile document exists (covers a failed write at sign-up). */
    private Task<Void> ensureProfile() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return Tasks.forResult(null);
        return FirestoreRefs.user(db, user.getUid()).get().continueWithTask(t -> {
            if (t.isSuccessful() && t.getResult() != null && t.getResult().exists()) return Tasks.forResult(null);
            String name = user.getDisplayName() == null ? "" : user.getDisplayName();
            String email = user.getEmail() == null ? "" : user.getEmail();
            return writeProfile(user.getUid(), name, email, true);
        });
    }

    private Task<Void> writeProfile(String uid, String name, String email, boolean isNew) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("email", email);
        data.put("updatedAt", FieldValue.serverTimestamp());
        if (isNew) data.put("createdAt", FieldValue.serverTimestamp());
        return FirestoreRefs.user(db, uid).set(data, SetOptions.merge());
    }

    public Task<Void> sendPasswordReset(String email) {
        return auth.sendPasswordResetEmail(email.trim());
    }

    public Task<Void> updateName(String name) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        UserProfileChangeRequest req = new UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build();
        Task<Void> auth1 = user.updateProfile(req);
        Map<String, Object> data = new HashMap<>();
        data.put("name", name.trim());
        data.put("updatedAt", FieldValue.serverTimestamp());
        Task<Void> doc = FirestoreRefs.user(db, user.getUid()).set(data, SetOptions.merge());
        return Tasks.whenAll(auth1, doc);
    }

    /** Re-checks the account on the server; fails if the user was deleted or disabled. */
    public Task<Void> reloadUser() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        return user.reload();
    }

    public Task<Void> reauthenticate(String password) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null || user.getEmail() == null) {
            return Tasks.forException(new IllegalStateException("Not signed in"));
        }
        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), password);
        return user.reauthenticate(credential);
    }

    public Task<Void> deleteAuthUser() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return Tasks.forException(new IllegalStateException("Not signed in"));
        return user.delete();
    }

    public void logout() {
        auth.signOut();
    }

    public com.google.firebase.firestore.DocumentReference profileRef() {
        String uid = uid();
        return uid == null ? null : FirestoreRefs.user(db, uid);
    }

    public Class<UserProfile> profileType() { return UserProfile.class; }
}
