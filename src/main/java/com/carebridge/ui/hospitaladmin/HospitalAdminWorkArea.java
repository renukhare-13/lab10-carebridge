package com.carebridge.ui.hospitaladmin;

import com.carebridge.model.RoleType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.ui.common.StaffManagementPanel;
import com.carebridge.ui.common.WorkAreaPanel;

public class HospitalAdminWorkArea extends WorkAreaPanel {

    public HospitalAdminWorkArea(UserAccount account, Enterprise enterprise) {
        addPage("Dashboard", new HospitalDashboardPage(enterprise));
        addPage("Patients", new PatientManagementPage(account, enterprise));
        addPage("Doctors", new StaffManagementPanel(enterprise, RoleType.DOCTOR));
        addPage("Assignment requests", new AssignmentRequestsPage(account, enterprise));
    }
}
