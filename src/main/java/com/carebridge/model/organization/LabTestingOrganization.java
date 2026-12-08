package com.carebridge.model.organization;

import com.carebridge.model.RoleType;

import java.util.List;

public class LabTestingOrganization extends Organization {

    public LabTestingOrganization() {
        super("Testing Department");
    }

    @Override
    public List<RoleType> getSupportedRoles() {
        return List.of(RoleType.LAB_TECHNICIAN);
    }
}
