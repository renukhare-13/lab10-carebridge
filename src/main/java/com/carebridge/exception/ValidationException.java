package com.carebridge.exception;

/** Thrown when the user enters invalid data in a form. Shown as a friendly warning. */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
