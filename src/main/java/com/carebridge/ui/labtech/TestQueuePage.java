package com.carebridge.ui.labtech;

import com.carebridge.dao.UserAccountDAO;
import com.carebridge.exception.DataAccessException;
import com.carebridge.exception.ValidationException;
import com.carebridge.model.RequestStatus;
import com.carebridge.model.RequestType;
import com.carebridge.model.RoleType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.enterprise.Enterprise;
import com.carebridge.model.workrequest.LabTestRequest;
import com.carebridge.model.workrequest.TestResultReport;
import com.carebridge.model.workrequest.WorkRequest;
import com.carebridge.ui.common.RequestListPage;
import com.carebridge.ui.common.UIStyle;
import com.carebridge.ui.common.UIUtil;

import java.util.List;

/** Lab Technician: picks tests from the shared queue, runs them and sends results to the doctor. */
public class TestQueuePage extends RequestListPage {

    private final UserAccountDAO userDAO = new UserAccountDAO();

    public TestQueuePage(UserAccount account, Enterprise enterprise) {
        super("Test queue", "Tests ordered by hospital doctors. Accept one to start working on it.",
                account, enterprise);
        addAction("Accept and start", UIStyle.INFO, this::accept);
        addAction("Enter result", UIStyle.SUCCESS, this::enterResult);
        addAction("Reject", UIStyle.DANGER, this::reject);
    }

    @Override
    protected List<WorkRequest> loadRequests() throws DataAccessException {
        return requestDAO.findQueue(enterprise.getId(), RoleType.LAB_TECHNICIAN, RequestType.LAB_TEST, account.getId());
    }

    private void accept() throws ValidationException, DataAccessException {
        WorkRequest request = requireSelection();
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ValidationException("Only pending tests can be accepted.");
        }
        boolean claimed = requestDAO.claim(request.getId(), account.getId());
        refresh();
        if (!claimed) {
            throw new ValidationException("Another technician already accepted this test.");
        }
    }

    /** Work request #3 (cross-enterprise): Lab Technician (Lab) -> Doctor (Hospital). */
    private void enterResult() throws ValidationException, DataAccessException {
        LabTestRequest test = requireMyActiveTest();
        String result = UIUtil.askText(this, "Result for " + test.getTestType() + " (" + test.getPatientName() + "):",
                "Enter test result");
        if (result == null) {
            return;
        }
        if (result.isBlank()) {
            throw new ValidationException("The result cannot be empty.");
        }
        if (result.length() > 1000) {
            throw new ValidationException("The result must be at most 1000 characters.");
        }
        UserAccount orderingDoctor = userDAO.findById(test.getSenderId());
        if (orderingDoctor == null) {
            throw new ValidationException("The doctor who ordered this test no longer exists.");
        }

        test.setResultText(result);
        test.setStatus(RequestStatus.COMPLETED);

        TestResultReport report = new TestResultReport();
        report.setSenderId(account.getId());
        report.setReceiverId(orderingDoctor.getId());
        report.setReceiverEnterpriseId(orderingDoctor.getEnterpriseId());
        report.setReceiverRole(RoleType.DOCTOR);
        report.setPatientId(test.getPatientId());
        report.setTestType(test.getTestType());
        report.setResultText(result);
        report.setLabTestRequestId(test.getId());

        requestDAO.completeLabTest(test, report);
        refresh();
        UIUtil.info(this, "Result sent to " + orderingDoctor.getFullName() + ".");
    }

    private void reject() throws ValidationException, DataAccessException {
        WorkRequest request = requireSelection();
        boolean pending = request.getStatus() == RequestStatus.PENDING;
        boolean mine = request.getStatus() == RequestStatus.IN_PROGRESS
                && request.getReceiverId() != null && request.getReceiverId() == account.getId();
        if (!pending && !mine) {
            throw new ValidationException("Only pending tests or tests you are working on can be rejected.");
        }
        String reason = UIUtil.askText(this, "Why can't the lab run this test?", "Reject test");
        if (reason == null) {
            return;
        }
        if (reason.isBlank()) {
            throw new ValidationException("Please enter a reason so the doctor knows what to do next.");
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

    private LabTestRequest requireMyActiveTest() throws ValidationException {
        WorkRequest request = requireSelection();
        if (request.getStatus() != RequestStatus.IN_PROGRESS
                || request.getReceiverId() == null || request.getReceiverId() != account.getId()) {
            throw new ValidationException("Accept the test first. You can only enter results for tests you are working on.");
        }
        if (!(request instanceof LabTestRequest test)) {
            throw new ValidationException("The selected row is not a lab test.");
        }
        return test;
    }
}
