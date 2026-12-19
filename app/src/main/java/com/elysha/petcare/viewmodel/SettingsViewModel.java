package com.elysha.petcare.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.AppContainer;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.Reminder;
import com.elysha.petcare.data.model.UserProfile;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.utils.Validators;
import com.google.android.gms.tasks.Tasks;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SettingsViewModel extends ViewModel {
    private final AppContainer c;
    private final MutableLiveData<Resource<Boolean>> action = new MutableLiveData<>();

    public SettingsViewModel(AppContainer container) {
        this.c = container;
    }

    public LiveData<Resource<UserProfile>> getProfile() { return c.userRepository.observeProfile(); }
    public LiveData<Resource<Boolean>> getAction() { return action; }
    public LiveData<Resource<List<Pet>>> getPets() { return c.petRepository.observePets(); }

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
        c.authRepository.reauthenticate(password)
                .continueWithTask(t -> t.isSuccessful() ? c.userRepository.deleteAllUserData()
                        : Tasks.<Void>forException(t.getException()))
                .continueWithTask(t -> t.isSuccessful() ? c.authRepository.deleteAuthUser()
                        : Tasks.<Void>forException(t.getException()))
                .addOnCompleteListener(Runnable::run, t -> {
                    if (t.isSuccessful()) {
                        c.io.execute(() -> c.photoStorage.clearCache(new HashSet<>()));
                        c.clearSession();
                        action.postValue(Resource.success(true));
                    } else {
                        action.postValue(Resource.error(t.getException() == null ? new Exception() : t.getException()));
                    }
                });
    }

    /** Removes cached thumbnails and photos that no pet refers to. */
    public void clearPhotoCache(List<Pet> pets, Runnable done) {
        Set<String> referenced = new HashSet<>();
        if (pets != null) for (Pet p : pets) if (p.getPhotoPath() != null) referenced.add(p.getPhotoPath());
        c.io.execute(() -> {
            c.photoStorage.clearCache(referenced);
            c.imageLoader.clearMemory();
            if (done != null) done.run();
        });
    }
}
