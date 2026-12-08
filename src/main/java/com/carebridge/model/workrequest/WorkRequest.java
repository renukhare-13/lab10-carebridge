package com.carebridge.model.workrequest;

import com.carebridge.model.RequestStatus;
import com.carebridge.model.RequestType;
import com.carebridge.model.RoleType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Base class for every work request. A request is sent by one user and received either by a
 * specific user (receiverId) or by a role queue inside an enterprise (receiverId == null).
 */
public abstract class WorkRequest {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private int id;
    private RequestStatus status = RequestStatus.PENDING;
    private int senderId;
    private String senderName;
    private Integer receiverId;
    private String receiverName;
    private int receiverEnterpriseId;
    private RoleType receiverRole;
    private Integer patientId;
    private String patientName;
    private String message;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;

    public abstract RequestType getRequestType();

    /** Short one-line description shown in tables. Each subclass describes itself. */
    public abstract String getSummary();

    /** Subclasses add their own fields to the details view. */
    protected void appendSpecificDetails(StringBuilder details) {
    }

    /** Factory method: creates the correct subclass for a request type. */
    public static WorkRequest newInstance(RequestType type) {
        return switch (type) {
            case PATIENT_ASSIGNMENT -> new PatientAssignmentRequest();
            case LAB_TEST -> new LabTestRequest();
            case TEST_RESULT -> new TestResultReport();
            case EQUIPMENT -> new EquipmentRequest();
        };
    }

    public String getReceiverDisplay() {
        return receiverName != null ? receiverName : receiverRole + " queue";
    }

    /** Full text shown in the "View Details" dialog. */
    public String describe() {
        StringBuilder details = new StringBuilder();
        details.append("Request #").append(id).append("  (").append(getRequestType()).append(")\n");
        details.append("Status: ").append(status).append("\n");
        details.append("From: ").append(senderName).append("\n");
        details.append("To: ").append(getReceiverDisplay()).append("\n");
        if (patientName != null) {
            details.append("Patient: ").append(patientName).append("\n");
        }
        details.append("Created: ").append(format(createdAt)).append("\n");
        if (resolvedAt != null) {
            details.append("Resolved: ").append(format(resolvedAt)).append("\n");
        }
        appendSpecificDetails(details);
        if (message != null && !message.isBlank()) {
            details.append("\nNotes:\n").append(message).append("\n");
        }
        return details.toString();
    }

    protected static String format(LocalDateTime time) {
        return time == null ? "-" : time.format(FORMAT);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public int getSenderId() { return senderId; }
    public void setSenderId(int senderId) { this.senderId = senderId; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public Integer getReceiverId() { return receiverId; }
    public void setReceiverId(Integer receiverId) { this.receiverId = receiverId; }
    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public int getReceiverEnterpriseId() { return receiverEnterpriseId; }
    public void setReceiverEnterpriseId(int receiverEnterpriseId) { this.receiverEnterpriseId = receiverEnterpriseId; }
    public RoleType getReceiverRole() { return receiverRole; }
    public void setReceiverRole(RoleType receiverRole) { this.receiverRole = receiverRole; }
    public Integer getPatientId() { return patientId; }
    public void setPatientId(Integer patientId) { this.patientId = patientId; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }

    /** Adds a line to the notes instead of overwriting earlier notes (max 500 characters, like the column). */
    public void appendMessage(String line) {
        String combined = (message == null || message.isBlank()) ? line : message + "\n" + line;
        message = combined.length() > 500 ? combined.substring(0, 500) : combined;
    }
}
