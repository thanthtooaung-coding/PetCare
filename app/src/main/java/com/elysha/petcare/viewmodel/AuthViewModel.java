package com.elysha.petcare.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.data.repository.AuthRepository;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.utils.Validators;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class AuthViewModel extends ViewModel {
    private final AuthRepository auth;
    private final MutableLiveData<Resource<Boolean>> state = new MutableLiveData<>();

    public AuthViewModel(AuthRepository auth) {
        this.auth = auth;
    }

    /** Loading / success / error of the last action. */
    public LiveData<Resource<Boolean>> getState() { return state; }

    public FormErrors validateLogin(String email, String password) {
        FormErrors e = new FormErrors();
        e.email = Validators.email(email);
        e.password = Validators.loginPassword(password);
        return e;
    }

    public FormErrors validateRegister(String name, String email, String password, String confirm) {
        FormErrors e = new FormErrors();
        e.name = Validators.name(name);
        e.email = Validators.email(email);
        e.password = Validators.newPassword(password);
        e.confirm = Validators.confirmPassword(password, confirm);
        return e;
    }

    public FormErrors validateEmailOnly(String email) {
        FormErrors e = new FormErrors();
        e.email = Validators.email(email);
        return e;
    }

    public boolean login(String email, String password) {
        if (validateLogin(email, password).hasErrors()) return false;
        state.setValue(Resource.loading());
        auth.login(email, password).addOnCompleteListener(Runnable::run, t -> {
            if (t.isSuccessful()) state.postValue(Resource.success(true));
            else state.postValue(Resource.error(t.getException() == null ? new Exception() : t.getException()));
        });
        return true;
    }

    public boolean register(String name, String email, String password, String confirm) {
        if (validateRegister(name, email, password, confirm).hasErrors()) return false;
        state.setValue(Resource.loading());
        auth.register(name, email, password).addOnCompleteListener(Runnable::run, t -> {
            if (t.isSuccessful()) state.postValue(Resource.success(true));
            else state.postValue(Resource.error(t.getException() == null ? new Exception() : t.getException()));
        });
        return true;
    }

    public boolean resetPassword(String email) {
        if (validateEmailOnly(email).hasErrors()) return false;
        state.setValue(Resource.loading());
        auth.sendPasswordReset(email).addOnCompleteListener(Runnable::run, t -> {
            if (t.isSuccessful()) {
                state.postValue(Resource.success(true));
            } else {
                Exception ex = t.getException();
                // An unknown email must look like a known one, so nobody can probe for accounts.
                if (ex instanceof FirebaseAuthInvalidUserException) {
                    state.postValue(Resource.success(true));
                } else {
                    state.postValue(Resource.error(ex == null ? new Exception() : ex));
                }
            }
        });
        return true;
    }
}
