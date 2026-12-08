package com.carebridge.model;

public enum RequestStatus {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    REJECTED("Rejected");

    private final String displayName;

    RequestStatus(String displayName) {
        this.displayName = displayName;
    }

    /** A request is resolved once nobody needs to act on it anymore. */
    public boolean isResolved() {
        return this == ACCEPTED || this == COMPLETED || this == REJECTED;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
