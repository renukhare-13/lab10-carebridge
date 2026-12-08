package com.carebridge.model.organization;

import com.carebridge.model.RoleType;

import java.util.List;

/** A department inside an enterprise. Each organization supports certain roles. */
public abstract class Organization {

    private final String name;

    protected Organization(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract List<RoleType> getSupportedRoles();

    public boolean supports(RoleType roleType) {
        return getSupportedRoles().contains(roleType);
    }

    @Override
    public String toString() {
        return name;
    }
}
