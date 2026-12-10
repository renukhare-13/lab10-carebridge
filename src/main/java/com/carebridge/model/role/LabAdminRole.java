package com.carebridge.model.role;

import com.carebridge.model.RoleType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.ui.labadmin.LabAdminWorkArea;

import javax.swing.JPanel;

public class LabAdminRole extends Role {

    @Override
    public RoleType getType() {
        return RoleType.LAB_ADMIN;
    }

    @Override
    public JPanel createWorkArea(UserAccount account, Enterprise enterprise) {
        return new LabAdminWorkArea(account, enterprise);
    }
}
