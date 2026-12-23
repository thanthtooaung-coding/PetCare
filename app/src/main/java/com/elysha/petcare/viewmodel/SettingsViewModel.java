package com.elysha.petcare.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.AppContainer;
import com.elysha.petcare.data.model.Reminder;
import com.elysha.petcare.data.model.UserProfile;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.utils.Validators;
import com.elysha.petcare.data.cloud.CloudinaryClient;
import com.google.android.gms.tasks.Tasks;

import java.util.List;

public class SettingsViewModel extends ViewModel {
    private final AppContainer c;
    private final MutableLiveData<Resource<Boolean>> action = new MutableLiveData<>();

    public SettingsViewModel(AppContainer container) {
        this.c = container;
    }

    public LiveData<Resource<UserProfile>> getProfile() { return c.userRepository.observeProfile(); }
    public LiveData<Resource<Boolean>> getAction() { return action; }

    public String email() {
        return c.authRepository.currentUser() == null ? "" : c.authRepository.currentUser().getEmail();
    }

    public String displayName() {
        return c.authRepository.currentUser() == null ? "" : c.authRepository.currentUser().getDisplayName();
    }

    public boolean remindersEnabled() { return c.prefs.remindersEnabled(); }
    public int leadMinutes() { return c.prefs.leadMinutes(); }
    public boolean shakeEnabled() { return c.prefs.shakeEnabled(); }

    public void setRemindersEnabled(boolean enabled) {
        c.prefs.setRemindersEnabled(enabled);
        refreshAlarms();
    }

    public void setLeadMinutes(int minutes) {
        c.prefs.setLeadMinutes(minutes);
        c.reminderRepository.recomputeAll().addOnFailureListener(Runnable::run, c::reportError);
    }

    public void setShakeEnabled(boolean enabled) { c.prefs.setShakeEnabled(enabled); }

    private void refreshAlarms() {
        Resource<List<Reminder>> r = c.reminderRepository.observeReminders().getValue();
        if (r != null && r.isSuccess()) c.reminderScheduler.sync(r.data);
        else if (!c.prefs.remindersEnabled()) c.reminderScheduler.cancelAll();
    }

    public boolean saveName(String name) {
        if (Validators.name(name) != Validators.OK) return false;
        action.setValue(Resource.loading());
        c.authRepository.updateName(name).addOnCompleteListener(Runnable::run, t -> {
            if (t.isSuccessful()) action.postValue(Resource.success(true));
            else action.postValue(Resource.error(t.getException() == null ? new Exception() : t.getException()));
        });
        return true;
    }

    public void sendPasswordReset() {
        String email = email();
        if (email == null || email.isEmpty()) return;
        action.setValue(Resource.loading());
        c.authRepository.sendPasswordReset(email).addOnCompleteListener(Runnable::run, t -> {
            if (t.isSuccessful()) action.postValue(Resource.success(true));
            else action.postValue(Resource.error(t.getException() == null ? new Exception() : t.getException()));
        });
    }

    public void logout() { c.signOut(); }

    /** Re-checks the password, removes all cloud data, then the account and local photos. */
    public void deleteAccount(String password) {
        if (Validators.loginPassword(password) != Validators.OK) return;
        action.setValue(Resource.loading());
        final String uid = c.authRepository.uid();
        c.authRepository.reauthenticate(password)
                // Photos first: once the account is gone the uid is lost and the images could never be found again.
                .continueWithTask(t -> t.isSuccessful() ? Tasks.call(c.io, () -> {
                    if (uid != null && c.cloudinary.isConfigured()) c.cloudinary.deleteByPrefix(CloudinaryClient.userPrefix(uid));
                    return (Void) null;
                }) : Tasks.<Void>forException(t.getException()))
                .continueWithTask(t -> t.isSuccessful() ? c.userRepository.deleteAllUserData()
                        : Tasks.<Void>forException(t.getException()))
                .continueWithTask(t -> t.isSuccessful() ? c.authRepository.deleteAuthUser()
                        : Tasks.<Void>forException(t.getException()))
                .addOnCompleteListener(Runnable::run, t -> {
                    if (t.isSuccessful()) {
                        c.imageLoader.clearMemory();
                        c.clearSession();
                        action.postValue(Resource.success(true));
                    } else {
                        action.postValue(Resource.error(t.getException() == null ? new Exception() : t.getException()));
                    }
                });
    }

    /**
     * Deletes every photo this user uploaded from Cloudinary, then clears the photo link on their pets
     * and routines. The pets and routines themselves are kept. {@code done} gets null on success or the failure.
     */
    public void deleteAllPhotos(java.util.function.Consumer<Throwable> done) {
        final String uid = c.authRepository.uid();
        c.io.execute(() -> {
            try {
                if (uid == null) throw new IllegalStateException("Not signed in");
                c.cloudinary.deleteByPrefix(CloudinaryClient.userPrefix(uid));
                Tasks.await(c.petRepository.clearAllPhotoUrls());
                Tasks.await(c.routineRepository.clearAllImageUrls());
                c.imageLoader.clearMemory();
                done.accept(null);
            } catch (Exception e) {
                Throwable cause = e instanceof java.util.concurrent.ExecutionException && e.getCause() != null ? e.getCause() : e;
                done.accept(cause);
            }
        });
    }
}
