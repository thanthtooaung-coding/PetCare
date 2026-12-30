package com.elysha.petcare.utils;

import com.elysha.petcare.R;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.firestore.FirebaseFirestoreException;

/** Central place that turns exceptions into user-facing message resources. */
public final class ErrorMapper {
    private ErrorMapper() {
    }

    public static int message(Throwable e) {
        if (e instanceof com.elysha.petcare.bin.PetInBinException) return R.string.bin_restore_pet_first;
        if (e instanceof FirebaseAuthUserCollisionException) return R.string.error_auth_email_in_use;
        if (e instanceof FirebaseAuthWeakPasswordException) return R.string.error_auth_weak_password;
        if (e instanceof FirebaseAuthRecentLoginRequiredException) return R.string.error_auth_recent_login;
        if (e instanceof FirebaseAuthInvalidUserException) {
            String code = ((FirebaseAuthInvalidUserException) e).getErrorCode();
            if ("ERROR_USER_DISABLED".equals(code)) return R.string.error_auth_disabled;
            if ("ERROR_USER_TOKEN_EXPIRED".equals(code)) return R.string.error_session_expired;
            return R.string.error_auth_invalid_credentials;
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) return R.string.error_auth_invalid_credentials;
        if (e instanceof FirebaseTooManyRequestsException) return R.string.error_auth_too_many;
        if (e instanceof FirebaseNetworkException) return R.string.error_network;
        if (e instanceof FirebaseAuthException) {
            String code = ((FirebaseAuthException) e).getErrorCode();
            if ("ERROR_INVALID_CREDENTIAL".equals(code) || "ERROR_WRONG_PASSWORD".equals(code)) {
                return R.string.error_auth_invalid_credentials;
            }
        }
        if (e instanceof FirebaseFirestoreException) {
            switch (((FirebaseFirestoreException) e).getCode()) {
                case UNAVAILABLE:
                case DEADLINE_EXCEEDED:
                    return R.string.error_network;
                case PERMISSION_DENIED:
                    return R.string.error_permission;
                case UNAUTHENTICATED:
                    return R.string.error_session_expired;
                default:
                    return R.string.error_generic;
            }
        }
        if (e instanceof com.elysha.petcare.data.cloud.CloudinaryException || e instanceof java.io.IOException) {
            return R.string.error_photo_service;
        }
        return R.string.error_generic;
    }

    /** True when the signed-in session can no longer be used and the user must log in again. */
    public static boolean isSessionExpired(Throwable e) {
        if (e instanceof FirebaseFirestoreException) {
            return ((FirebaseFirestoreException) e).getCode() == FirebaseFirestoreException.Code.UNAUTHENTICATED;
        }
        if (e instanceof FirebaseAuthInvalidUserException) {
            String code = ((FirebaseAuthInvalidUserException) e).getErrorCode();
            return "ERROR_USER_DISABLED".equals(code) || "ERROR_USER_NOT_FOUND".equals(code)
                    || "ERROR_USER_TOKEN_EXPIRED".equals(code);
        }
        return false;
    }
}
