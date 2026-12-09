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

import java.util.List;

/** Doctor: reads test results sent back by the lab (cross-enterprise). */
public class DoctorLabResultsPage extends RequestListPage {

    public DoctorLabResultsPage(UserAccount account, Enterprise enterprise) {
        super("Lab results", "Results sent by the labs. Double-click a row to read the full result.",
                account, enterprise);
        addAction("Mark as reviewed", UIStyle.SUCCESS, this::markReviewed);
    }

    @Override
    protected List<WorkRequest> loadRequests() throws DataAccessException {
        return requestDAO.findByReceiver(account.getId(), RequestType.TEST_RESULT);
    }

    private void markReviewed() throws ValidationException, DataAccessException {
        WorkRequest request = requireSelection();
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ValidationException("You already reviewed this result.");
        }
        request.setStatus(RequestStatus.COMPLETED);
        request.appendMessage("Reviewed by " + account.getFullName());
        requestDAO.update(request);
        refresh();
    }
}
