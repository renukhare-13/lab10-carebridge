package com.carebridge.model.role;

import com.carebridge.model.RoleType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.ui.labtech.LabTechnicianWorkArea;

import javax.swing.JPanel;

public class LabTechnicianRole extends Role {

    @Override
    public RoleType getType() {
        return RoleType.LAB_TECHNICIAN;
    }

    @Override
    public JPanel createWorkArea(UserAccount account, Enterprise enterprise) {
        return new LabTechnicianWorkArea(account, enterprise);
    }
}
