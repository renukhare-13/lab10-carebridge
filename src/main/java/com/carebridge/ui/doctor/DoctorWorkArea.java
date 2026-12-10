package com.carebridge.ui.doctor;

import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.ui.common.WorkAreaPanel;

public class DoctorWorkArea extends WorkAreaPanel {

    public DoctorWorkArea(UserAccount account, Enterprise enterprise) {
        addPage("Patient assignments", new DoctorAssignmentsPage(account, enterprise));
        addPage("My patients", new DoctorPatientsPage(account));
        addPage("Lab orders", new DoctorLabOrdersPage(account, enterprise));
        addPage("Lab results", new DoctorLabResultsPage(account, enterprise));
    }
}
