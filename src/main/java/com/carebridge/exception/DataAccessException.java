package com.carebridge.exception;

/** Wraps SQL errors so the UI can show a clear message instead of crashing. */
public class DataAccessException extends Exception {
    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
