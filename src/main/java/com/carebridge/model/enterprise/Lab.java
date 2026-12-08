package com.carebridge.model.enterprise;

import com.carebridge.model.EnterpriseType;
import com.carebridge.model.RoleType;
import com.carebridge.model.organization.AdministrationOrganization;
import com.carebridge.model.organization.LabTestingOrganization;

public class Lab extends Enterprise {

    public Lab(int id, String name, String address) {
        super(id, name, address);
        addOrganization(new AdministrationOrganization("Lab Administration", RoleType.LAB_ADMIN));
        addOrganization(new LabTestingOrganization());
    }

    @Override
    public EnterpriseType getType() {
        return EnterpriseType.LAB;
    }
}
