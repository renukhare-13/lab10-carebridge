package com.carebridge.model.role;

import com.carebridge.model.RoleType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.ui.hospitaladmin.HospitalAdminWorkArea;

import javax.swing.JPanel;

public class HospitalAdminRole extends Role {

    @Override
    public RoleType getType() {
        return RoleType.HOSPITAL_ADMIN;
    }

    @Override
    public JPanel createWorkArea(UserAccount account, Enterprise enterprise) {
        return new HospitalAdminWorkArea(account, enterprise);
    }
}
