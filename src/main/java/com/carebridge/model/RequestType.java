package com.carebridge.model;

/** The four kinds of work requests that move between users and enterprises. */
public enum RequestType {
    PATIENT_ASSIGNMENT("Patient Assignment"),
    LAB_TEST("Lab Test Request"),
    TEST_RESULT("Test Result Report"),
    EQUIPMENT("Equipment Request");

    private final String displayName;

    RequestType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
