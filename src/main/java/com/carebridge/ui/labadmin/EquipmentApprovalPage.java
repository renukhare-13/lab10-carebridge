package com.carebridge.ui.labadmin;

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

/** Lab Admin: approves or rejects supply requests from technicians. */
public class EquipmentApprovalPage extends RequestListPage {

    public EquipmentApprovalPage(UserAccount account, Enterprise enterprise) {
        super("Equipment approvals", "Supply requests from your technicians.", account, enterprise);
        addAction("Approve", UIStyle.SUCCESS, this::approve);
        addAction("Reject", UIStyle.DANGER, this::reject);
    }

    @Override
    protected List<WorkRequest> loadRequests() throws DataAccessException {
        return requestDAO.findByReceiverEnterprise(enterprise.getId(), RequestType.EQUIPMENT);
    }

    private void approve() throws ValidationException, DataAccessException {
        WorkRequest request = requirePending();
        request.setReceiverId(account.getId());
        request.setStatus(RequestStatus.COMPLETED);
        request.appendMessage("Approved by " + account.getFullName());
        requestDAO.update(request);
        refresh();
    }

    private void reject() throws ValidationException, DataAccessException {
        WorkRequest request = requirePending();
        String reason = UIUtil.askText(this, "Why is this request rejected?", "Reject request");
        if (reason == null) {
            return;
        }
        if (reason.isBlank()) {
            throw new ValidationException("Please enter a reason for the technician.");
        }
        if (reason.length() > 300) {
            throw new ValidationException("The reason must be at most 300 characters.");
        }
        request.setReceiverId(account.getId());
        request.setStatus(RequestStatus.REJECTED);
        request.appendMessage("Rejected by " + account.getFullName() + ": " + reason);
        requestDAO.update(request);
        refresh();
    }

    private WorkRequest requirePending() throws ValidationException {
        WorkRequest request = requireSelection();
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ValidationException("This request was already handled.");
        }
        return request;
    }
}
