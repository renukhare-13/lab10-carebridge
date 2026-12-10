package com.carebridge.model.workrequest;

import com.carebridge.model.RequestType;

/** Hospital Admin -> Doctor (inside the hospital): asks a doctor to take care of a patient. */
public class PatientAssignmentRequest extends WorkRequest {

    @Override
    public RequestType getRequestType() {
        return RequestType.PATIENT_ASSIGNMENT;
    }

    @Override
    public String getSummary() {
        return "Take care of " + (getPatientName() == null ? "patient" : getPatientName());
    }
}
