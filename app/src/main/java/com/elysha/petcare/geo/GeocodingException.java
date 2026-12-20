package com.elysha.petcare.geo;

import java.io.IOException;

public class GeocodingException extends IOException {
    public final boolean rateLimited;

    public GeocodingException(String message, boolean rateLimited) {
        super(message);
        this.rateLimited = rateLimited;
    }

    public GeocodingException(String message, Throwable cause) {
        super(message, cause);
        this.rateLimited = false;
    }
}
