package com.carebridge.model.workrequest;

import com.carebridge.model.RequestType;

/** Doctor (Hospital) -> Lab Technician queue (Lab): cross-enterprise request for a lab test. */
public class LabTestRequest extends WorkRequest {

    public static final String[] TEST_TYPES = {
            "Complete Blood Count (CBC)", "Lipid Panel", "Blood Glucose (Fasting)", "Thyroid Panel (TSH)",
            "Liver Function Test", "Kidney Function Test", "Urinalysis", "COVID-19 PCR", "Chest X-Ray"
    };
    public static final String[] PRIORITIES = {"Routine", "Urgent", "STAT"};

    private String testType;
    private String priority;
    private String resultText;

    @Override
    public RequestType getRequestType() {
        return RequestType.LAB_TEST;
    }

    @Override
    public String getSummary() {
        return testType + " (" + priority + ")";
    }

    @Override
    protected void appendSpecificDetails(StringBuilder details) {
        details.append("\nTest: ").append(testType).append("\n");
        details.append("Priority: ").append(priority).append("\n");
        if (resultText != null) {
            details.append("Result: ").append(resultText).append("\n");
        }
    }

    public String getTestType() { return testType; }
    public void setTestType(String testType) { this.testType = testType; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getResultText() { return resultText; }
    public void setResultText(String resultText) { this.resultText = resultText; }
}
