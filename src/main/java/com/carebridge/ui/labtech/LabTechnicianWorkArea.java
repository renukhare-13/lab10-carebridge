package com.carebridge.ui.labtech;

import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.ui.common.WorkAreaPanel;

public class LabTechnicianWorkArea extends WorkAreaPanel {

    public LabTechnicianWorkArea(UserAccount account, Enterprise enterprise) {
        addPage("Test queue", new TestQueuePage(account, enterprise));
        addPage("Equipment requests", new EquipmentRequestPage(account, enterprise));
    }
}
