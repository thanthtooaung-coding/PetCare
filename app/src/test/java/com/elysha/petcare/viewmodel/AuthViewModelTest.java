package com.elysha.petcare.viewmodel;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.elysha.petcare.data.repository.AuthRepository;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.utils.Validators;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class AuthViewModelTest {
    @Rule public InstantTaskExecutorRule rule = new InstantTaskExecutorRule();

    private AuthRepository repo;
    private AuthViewModel vm;

    @Before public void setUp() {
        repo = mock(AuthRepository.class);
        vm = new AuthViewModel(repo);
    }

    @Test public void loginValidationDoesNotCallFirebaseWhenInvalid() {
        assertFalse(vm.login("bad", ""));
        verifyNoInteractions(repo);
        FormErrors e = vm.validateLogin("bad", "");
        assertEquals(Validators.INVALID, e.email);
        assertEquals(Validators.EMPTY, e.password);
    }

    @Test public void successfulLoginPublishesSuccess() {
        when(repo.login("a@example.com", "pw")).thenReturn(Tasks.forResult(null));
        assertTrue(vm.login("a@example.com", "pw"));
        Resource<Boolean> r = vm.getState().getValue();
        assertNotNull(r);
        assertTrue(r.isSuccess());
    }

    @Test public void failedLoginPublishesTheError() {
        when(repo.login(anyString(), anyString())).thenReturn(Tasks.forException(new FirebaseNetworkException("offline")));
        vm.login("a@example.com", "pw");
        Resource<Boolean> r = vm.getState().getValue();
        assertTrue(r.isError());
        assertTrue(r.error instanceof FirebaseNetworkException);
    }

    @Test public void registrationNeedsMatchingStrongPassword() {
        assertFalse(vm.register("Elysha", "a@example.com", "short1", "short1"));
        assertFalse(vm.register("Elysha", "a@example.com", "longenough1", "different1"));
        assertFalse(vm.register("", "a@example.com", "longenough1", "longenough1"));
        verifyNoInteractions(repo);
        when(repo.register("Elysha", "a@example.com", "longenough1")).thenReturn(Tasks.forResult(null));
        assertTrue(vm.register("Elysha", "a@example.com", "longenough1", "longenough1"));
        assertTrue(vm.getState().getValue().isSuccess());
    }

    @Test public void passwordResetHidesWhetherTheAccountExists() {
        FirebaseAuthInvalidUserException unknown = new FirebaseAuthInvalidUserException("ERROR_USER_NOT_FOUND", "no user");
        when(repo.sendPasswordReset("ghost@example.com")).thenReturn(Tasks.forException(unknown));
        assertTrue(vm.resetPassword("ghost@example.com"));
        assertTrue("unknown account must look like success", vm.getState().getValue().isSuccess());
    }

    @Test public void passwordResetStillReportsRealFailures() {
        when(repo.sendPasswordReset("a@example.com")).thenReturn(Tasks.forException(new FirebaseNetworkException("offline")));
        vm.resetPassword("a@example.com");
        assertTrue(vm.getState().getValue().isError());
    }

    @Test public void passwordResetRejectsBadEmailLocally() {
        assertFalse(vm.resetPassword("nope"));
        verifyNoInteractions(repo);
    }
}
