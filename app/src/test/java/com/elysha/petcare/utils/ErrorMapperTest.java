package com.elysha.petcare.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.elysha.petcare.R;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.FirebaseFirestoreException.Code;

import org.junit.Test;

/** Network, permission and session failures must each reach the user as a specific message. */
public class ErrorMapperTest {
    @Test
    public void networkFailuresMapToTheOfflineMessage() {
        assertEquals(R.string.error_network, ErrorMapper.message(new FirebaseNetworkException("offline")));
        assertEquals(R.string.error_network, ErrorMapper.message(new FirebaseFirestoreException("x", Code.UNAVAILABLE)));
        assertEquals(R.string.error_network, ErrorMapper.message(new FirebaseFirestoreException("x", Code.DEADLINE_EXCEEDED)));
    }

    @Test
    public void permissionAndSessionErrorsAreDistinct() {
        assertEquals(R.string.error_permission, ErrorMapper.message(new FirebaseFirestoreException("x", Code.PERMISSION_DENIED)));
        assertEquals(R.string.error_session_expired, ErrorMapper.message(new FirebaseFirestoreException("x", Code.UNAUTHENTICATED)));
        assertTrue(ErrorMapper.isSessionExpired(new FirebaseFirestoreException("x", Code.UNAUTHENTICATED)));
        assertFalse(ErrorMapper.isSessionExpired(new FirebaseFirestoreException("x", Code.UNAVAILABLE)));
    }

    @Test
    public void authErrorsHaveReadableMessages() {
        assertEquals(R.string.error_auth_invalid_credentials,
                ErrorMapper.message(new FirebaseAuthInvalidCredentialsException("ERROR_WRONG_PASSWORD", "bad")));
        assertEquals(R.string.error_auth_email_in_use,
                ErrorMapper.message(new FirebaseAuthUserCollisionException("ERROR_EMAIL_ALREADY_IN_USE", "taken")));
    }

    @Test
    public void unknownErrorsFallBackToGeneric() {
        assertEquals(R.string.error_generic, ErrorMapper.message(new RuntimeException("boom")));
        assertEquals(R.string.error_generic, ErrorMapper.message(new FirebaseFirestoreException("x", Code.INTERNAL)));
    }
}
