package com.carebridge.ui.doctor;

import com.carebridge.exception.DataAccessException;
import com.carebridge.exception.ValidationException;
import com.carebridge.model.RequestStatus;
import com.carebridge.model.RequestType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.model.workrequest.WorkRequest;
import com.carebridge.ui.common.RequestListPage;
import com.carebridge.ui.common.UIStyle;
import com.carebridge.ui.common.UIUtil;

import java.util.List;

/** Doctor: tracks the lab tests they ordered. */
public class DoctorLabOrdersPage extends RequestListPage {

    public DoctorLabOrdersPage(UserAccount account, Enterprise enterprise) {
        super("Lab orders", "Lab tests you ordered and where they are now.", account, enterprise);
        addAction("Cancel order", UIStyle.DANGER, this::cancel);
    }

    @Override
    protected List<WorkRequest> loadRequests() throws DataAccessException {
        return requestDAO.findBySender(account.getId(), RequestType.LAB_TEST);
    }

    private void cancel() throws ValidationException, DataAccessException {
        WorkRequest request = requireSelection();
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ValidationException("The lab already started this test, so it can no longer be cancelled.");
        }
        if (UIUtil.confirm(this, "Cancel lab order #" + request.getId() + "?")) {
            requestDAO.delete(request.getId());
            refresh();
        }
    }
}
