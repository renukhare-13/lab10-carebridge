package com.carebridge.ui.labadmin;

import com.carebridge.exception.DataAccessException;
import com.carebridge.model.RequestType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.model.workrequest.WorkRequest;
import com.carebridge.ui.common.RequestListPage;

import java.util.List;

/** Lab Admin: read-only view of every test the lab received and who is working on it. */
public class LabTestsOverviewPage extends RequestListPage {

    public LabTestsOverviewPage(UserAccount account, Enterprise enterprise) {
        super("All lab tests", "Every test ordered from " + enterprise.getName() + " and who is handling it.",
                account, enterprise);
    }

    @Override
    protected List<WorkRequest> loadRequests() throws DataAccessException {
        return requestDAO.findByReceiverEnterprise(enterprise.getId(), RequestType.LAB_TEST);
    }
}
