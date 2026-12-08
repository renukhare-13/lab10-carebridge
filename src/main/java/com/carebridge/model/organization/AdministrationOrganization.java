package com.carebridge.model.organization;

import com.carebridge.model.RoleType;

import java.util.List;

/** Administration department. Used by both the hospital and the lab with a different admin role. */
public class AdministrationOrganization extends Organization {

    private final RoleType adminRole;

    public AdministrationOrganization(String name, RoleType adminRole) {
        super(name);
        this.adminRole = adminRole;
    }

    @Override
    public List<RoleType> getSupportedRoles() {
        return List.of(adminRole);
    }
}
