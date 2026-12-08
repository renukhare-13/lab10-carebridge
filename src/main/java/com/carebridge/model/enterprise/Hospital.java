package com.carebridge.model.enterprise;

import com.carebridge.model.EnterpriseType;
import com.carebridge.model.RoleType;
import com.carebridge.model.organization.AdministrationOrganization;
import com.carebridge.model.organization.DoctorOrganization;

public class Hospital extends Enterprise {

    public Hospital(int id, String name, String address) {
        super(id, name, address);
        addOrganization(new AdministrationOrganization("Hospital Administration", RoleType.HOSPITAL_ADMIN));
        addOrganization(new DoctorOrganization());
    }

    @Override
    public EnterpriseType getType() {
        return EnterpriseType.HOSPITAL;
    }
}
