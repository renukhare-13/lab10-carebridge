package com.carebridge.ui.hospitaladmin;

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

/** Hospital Admin: tracks every patient assignment request and can cancel pending ones. */
public class AssignmentRequestsPage extends RequestListPage {

    public AssignmentRequestsPage(UserAccount account, Enterprise enterprise) {
        super("Assignment requests", "Track which doctors accepted or rejected the patients you assigned.",
                account, enterprise);
        addAction("Cancel request", UIStyle.DANGER, this::cancel);
    }

    @Override
    protected List<WorkRequest> loadRequests() throws DataAccessException {
        return requestDAO.findByReceiverEnterprise(enterprise.getId(), RequestType.PATIENT_ASSIGNMENT);
    }

    private void cancel() throws ValidationException, DataAccessException {
        WorkRequest request = requireSelection();
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ValidationException("Only pending requests can be cancelled.");
        }
        if (UIUtil.confirm(this, "Cancel request #" + request.getId() + "?")) {
            requestDAO.delete(request.getId());
            refresh();
        }
    }
}
