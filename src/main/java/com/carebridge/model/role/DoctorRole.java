package com.carebridge.model.role;

import com.carebridge.model.RoleType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.ui.doctor.DoctorWorkArea;

import javax.swing.JPanel;

public class DoctorRole extends Role {

    @Override
    public RoleType getType() {
        return RoleType.DOCTOR;
    }

    @Override
    public JPanel createWorkArea(UserAccount account, Enterprise enterprise) {
        return new DoctorWorkArea(account, enterprise);
    }
}
