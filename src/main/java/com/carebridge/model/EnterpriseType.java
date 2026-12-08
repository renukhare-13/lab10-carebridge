package com.carebridge.model;

public enum EnterpriseType {
    HOSPITAL("Hospital"),
    LAB("Diagnostic Lab");

    private final String displayName;

    EnterpriseType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
