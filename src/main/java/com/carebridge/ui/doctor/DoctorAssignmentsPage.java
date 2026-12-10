package com.carebridge.ui.doctor;

import com.carebridge.exception.DataAccessException;
import com.carebridge.exception.ValidationException;
import com.carebridge.model.RequestStatus;
import com.carebridge.model.RequestType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.model.workrequest.PatientAssignmentRequest;
import com.carebridge.model.workrequest.WorkRequest;
import com.carebridge.ui.common.RequestListPage;
import com.carebridge.ui.common.UIStyle;
import com.carebridge.ui.common.UIUtil;

import java.util.List;

/** Doctor: accepts or rejects patients assigned by the Hospital Admin. */
public class DoctorAssignmentsPage extends RequestListPage {

    public DoctorAssignmentsPage(UserAccount account, Enterprise enterprise) {
        super("Patient assignments", "Patients the hospital admin asked you to take care of.", account, enterprise);
        addAction("Accept patient", UIStyle.SUCCESS, this::accept);
        addAction("Reject", UIStyle.DANGER, this::reject);
    }

    @Override
    protected List<WorkRequest> loadRequests() throws DataAccessException {
        return requestDAO.findByReceiver(account.getId(), RequestType.PATIENT_ASSIGNMENT);
    }

    private void accept() throws ValidationException, DataAccessException {
        WorkRequest request = requirePending();
        if (!(request instanceof PatientAssignmentRequest assignment) || assignment.getPatientId() == null) {
            throw new ValidationException("This request has no patient attached.");
        }
        assignment.setStatus(RequestStatus.ACCEPTED);
        requestDAO.acceptPatientAssignment(assignment, account.getId());
        refresh();
        UIUtil.info(this, assignment.getPatientName() + " is now in My patients.");
    }

    private void reject() throws ValidationException, DataAccessException {
        WorkRequest request = requirePending();
        String reason = UIUtil.askText(this, "Why are you rejecting this patient?", "Reject assignment");
        if (reason == null) {
            return;
        }
        if (reason.isBlank()) {
            throw new ValidationException("Please enter a reason so the admin can reassign the patient.");
        }
        if (reason.length() > 300) {
            throw new ValidationException("The reason must be at most 300 characters.");
        }
        request.appendMessage("Rejected by " + account.getFullName() + ": " + reason);
        request.setStatus(RequestStatus.REJECTED);
        requestDAO.update(request);
        refresh();
    }

    private WorkRequest requirePending() throws ValidationException {
        WorkRequest request = requireSelection();
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ValidationException("This request was already " + request.getStatus().toString().toLowerCase() + ".");
        }
        return request;
    }
}
