package com.carebridge.model.organization;

import com.carebridge.model.RoleType;

import java.util.List;

public class DoctorOrganization extends Organization {

    public DoctorOrganization() {
        super("Medical Department");
    }

    @Override
    public List<RoleType> getSupportedRoles() {
        return List.of(RoleType.DOCTOR);
    }
}
