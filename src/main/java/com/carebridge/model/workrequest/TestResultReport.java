package com.carebridge.model.workrequest;

import com.carebridge.model.RequestType;

/** Lab Technician (Lab) -> Doctor (Hospital): cross-enterprise report with the test result. */
public class TestResultReport extends WorkRequest {

    private String testType;
    private String resultText;
    private Integer labTestRequestId;

    @Override
    public RequestType getRequestType() {
        return RequestType.TEST_RESULT;
    }

    @Override
    public String getSummary() {
        return "Result: " + testType;
    }

    @Override
    protected void appendSpecificDetails(StringBuilder details) {
        details.append("\nTest: ").append(testType).append("\n");
        if (labTestRequestId != null) {
            details.append("Lab order: #").append(labTestRequestId).append("\n");
        }
        details.append("\nRESULT:\n").append(resultText).append("\n");
    }

    public String getTestType() { return testType; }
    public void setTestType(String testType) { this.testType = testType; }
    public String getResultText() { return resultText; }
    public void setResultText(String resultText) { this.resultText = resultText; }
    public Integer getLabTestRequestId() { return labTestRequestId; }
    public void setLabTestRequestId(Integer labTestRequestId) { this.labTestRequestId = labTestRequestId; }
}
