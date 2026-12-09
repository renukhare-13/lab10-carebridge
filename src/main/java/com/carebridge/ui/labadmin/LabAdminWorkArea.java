package com.carebridge.ui.labadmin;

import com.carebridge.model.RoleType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.ui.common.StaffManagementPanel;
import com.carebridge.ui.common.WorkAreaPanel;

public class LabAdminWorkArea extends WorkAreaPanel {

    public LabAdminWorkArea(UserAccount account, Enterprise enterprise) {
        addPage("Dashboard", new LabDashboardPage(enterprise));
        addPage("Equipment approvals", new EquipmentApprovalPage(account, enterprise));
        addPage("All lab tests", new LabTestsOverviewPage(account, enterprise));
        addPage("Technicians", new StaffManagementPanel(enterprise, RoleType.LAB_TECHNICIAN));
    }
}
