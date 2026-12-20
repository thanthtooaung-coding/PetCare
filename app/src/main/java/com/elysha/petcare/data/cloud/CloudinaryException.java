package com.elysha.petcare.data.cloud;

import java.io.IOException;

/** The photo service refused or could not complete a request. The message never contains credentials. */
public class CloudinaryException extends IOException {
    public final int httpStatus;

    public CloudinaryException(String message, int httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public CloudinaryException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = -1;
    }
}
