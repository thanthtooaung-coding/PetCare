package com.elysha.petcare.utils;

/** Where background failures are reported so the UI can show one consistent message. */
public interface ErrorSink {
    void report(Exception e);
}
