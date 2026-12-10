package com.carebridge.dao;

import com.carebridge.db.DBConnection;
import com.carebridge.exception.DataAccessException;
import com.carebridge.model.RequestStatus;
import com.carebridge.model.RequestType;
import com.carebridge.model.RoleType;
import com.carebridge.model.workrequest.EquipmentRequest;
import com.carebridge.model.workrequest.LabTestRequest;
import com.carebridge.model.workrequest.PatientAssignmentRequest;
import com.carebridge.model.workrequest.TestResultReport;
import com.carebridge.model.workrequest.WorkRequest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stores every kind of work request in one table (single-table inheritance).
 * The request_type column decides which subclass is created when reading.
 */
public class WorkRequestDAO implements GenericDAO<WorkRequest> {

    private static final String SELECT_BASE =
            "SELECT wr.*, s.full_name AS sender_name, r.full_name AS receiver_name, p.full_name AS patient_name "
                    + "FROM work_request wr "
                    + "JOIN user_account s ON wr.sender_id = s.id "
                    + "LEFT JOIN user_account r ON wr.receiver_id = r.id "
                    + "LEFT JOIN patient p ON wr.patient_id = p.id";

    private static final String INSERT_SQL =
            "INSERT INTO work_request (request_type, status, sender_id, receiver_id, receiver_enterprise_id, "
                    + "receiver_role, patient_id, parent_request_id, test_type, priority, item_name, quantity, "
                    + "message, result_text) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_SQL =
            "UPDATE work_request SET status = ?, receiver_id = ?, message = ?, result_text = ?, resolved_at = ? "
                    + "WHERE id = ?";

    // ------------------------------------------------------------------ CRUD

    @Override
    public int create(WorkRequest request) throws DataAccessException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            insert(ps, request);
            return request.getId();
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "send the request");
        }
    }

    @Override
    public WorkRequest findById(int id) throws DataAccessException {
        List<WorkRequest> result = query(SELECT_BASE + " WHERE wr.id = ?", id);
        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public List<WorkRequest> findAll() throws DataAccessException {
        return query(SELECT_BASE + " ORDER BY wr.created_at DESC, wr.id DESC");
    }

    /** Saves the status, receiver, notes and result of a request. */
    @Override
    public void update(WorkRequest request) throws DataAccessException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(UPDATE_SQL)) {
            bindUpdate(ps, request);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "update the request");
        }
    }

    @Override
    public void delete(int id) throws DataAccessException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM work_request WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "cancel the request");
        }
    }

    // --------------------------------------------------------------- queries

    public List<WorkRequest> findBySender(int senderId, RequestType type) throws DataAccessException {
        return query(SELECT_BASE + " WHERE wr.sender_id = ? AND wr.request_type = ? ORDER BY wr.id DESC",
                senderId, type.name());
    }

    public List<WorkRequest> findByReceiver(int receiverId, RequestType type) throws DataAccessException {
        return query(SELECT_BASE + " WHERE wr.receiver_id = ? AND wr.request_type = ? ORDER BY wr.id DESC",
                receiverId, type.name());
    }

    public List<WorkRequest> findByReceiverEnterprise(int enterpriseId, RequestType type) throws DataAccessException {
        return query(SELECT_BASE + " WHERE wr.receiver_enterprise_id = ? AND wr.request_type = ? ORDER BY wr.id DESC",
                enterpriseId, type.name());
    }

    /** The shared queue of a role: unclaimed requests plus the ones this user has claimed. */
    public List<WorkRequest> findQueue(int enterpriseId, RoleType role, RequestType type, int userId)
            throws DataAccessException {
        return query(SELECT_BASE + " WHERE wr.receiver_enterprise_id = ? AND wr.receiver_role = ? "
                        + "AND wr.request_type = ? AND (wr.receiver_id IS NULL OR wr.receiver_id = ?) "
                        + "ORDER BY FIELD(wr.status, 'PENDING', 'IN_PROGRESS') DESC, wr.id DESC",
                enterpriseId, role.name(), type.name(), userId);
    }

    /** True if the patient already has an open (pending or in progress) request of this type. */
    public boolean hasOpenRequestForPatient(int patientId, RequestType type) throws DataAccessException {
        String sql = "SELECT COUNT(*) FROM work_request WHERE patient_id = ? AND request_type = ? "
                + "AND status IN ('PENDING', 'IN_PROGRESS')";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setString(2, type.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "check open requests");
        }
    }

    /**
     * Counts requests of a type grouped by status (for dashboards).
     * senderSide = true counts requests SENT by the enterprise, false counts requests RECEIVED by it.
     */
    public Map<String, Integer> countByStatus(RequestType type, int enterpriseId, boolean senderSide)
            throws DataAccessException {
        String column = senderSide ? "s.enterprise_id" : "wr.receiver_enterprise_id";
        String sql = "SELECT wr.status, COUNT(*) AS total FROM work_request wr "
                + "JOIN user_account s ON wr.sender_id = s.id "
                + "WHERE wr.request_type = ? AND " + column + " = ? GROUP BY wr.status";
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (RequestStatus status : RequestStatus.values()) {
            counts.put(status.toString(), 0);
        }
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, type.name());
            ps.setInt(2, enterpriseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RequestStatus status = RequestStatus.valueOf(rs.getString("status"));
                    counts.put(status.toString(), rs.getInt("total"));
                }
            }
            return counts;
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "load statistics");
        }
    }

    // ------------------------------------------------- business transactions

    /**
     * A technician claims a lab test from the shared queue. Only succeeds if nobody claimed it first.
     * Returns false when another technician was faster.
     */
    public boolean claim(int requestId, int userId) throws DataAccessException {
        String sql = "UPDATE work_request SET receiver_id = ?, status = 'IN_PROGRESS' "
                + "WHERE id = ? AND receiver_id IS NULL AND status = 'PENDING'";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, requestId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "accept the request");
        }
    }

    /** Doctor accepts a patient: updates the request AND links the patient to the doctor in one transaction. */
    public void acceptPatientAssignment(PatientAssignmentRequest request, int doctorId) throws DataAccessException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement patientPs = c.prepareStatement("UPDATE patient SET doctor_id = ? WHERE id = ?");
                 PreparedStatement requestPs = c.prepareStatement(UPDATE_SQL)) {
                patientPs.setInt(1, doctorId);
                patientPs.setInt(2, request.getPatientId());
                patientPs.executeUpdate();
                bindUpdate(requestPs, request);
                requestPs.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "accept the patient");
        }
    }

    /** Technician finishes a test: closes the lab test AND sends the result report to the doctor together. */
    public void completeLabTest(LabTestRequest test, TestResultReport report) throws DataAccessException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement insertPs = c.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement updatePs = c.prepareStatement(UPDATE_SQL)) {
                bindUpdate(updatePs, test);
                updatePs.executeUpdate();
                insert(insertPs, report);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "submit the test result");
        }
    }

    // --------------------------------------------------------------- helpers

    private void insert(PreparedStatement ps, WorkRequest request) throws SQLException {
        String testType = null;
        String priority = null;
        String itemName = null;
        Integer quantity = null;
        String resultText = null;
        Integer parentId = null;

        // Each subclass stores its own extra columns
        if (request instanceof LabTestRequest labTest) {
            testType = labTest.getTestType();
            priority = labTest.getPriority();
            resultText = labTest.getResultText();
        } else if (request instanceof TestResultReport report) {
            testType = report.getTestType();
            resultText = report.getResultText();
            parentId = report.getLabTestRequestId();
        } else if (request instanceof EquipmentRequest equipment) {
            itemName = equipment.getItemName();
            quantity = equipment.getQuantity();
        }

        ps.setString(1, request.getRequestType().name());
        ps.setString(2, request.getStatus().name());
        ps.setInt(3, request.getSenderId());
        DAOUtil.setNullableInt(ps, 4, request.getReceiverId());
        ps.setInt(5, request.getReceiverEnterpriseId());
        ps.setString(6, request.getReceiverRole().name());
        DAOUtil.setNullableInt(ps, 7, request.getPatientId());
        DAOUtil.setNullableInt(ps, 8, parentId);
        ps.setString(9, testType);
        ps.setString(10, priority);
        ps.setString(11, itemName);
        DAOUtil.setNullableInt(ps, 12, quantity);
        ps.setString(13, request.getMessage());
        ps.setString(14, resultText);
        ps.executeUpdate();
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (keys.next()) {
                request.setId(keys.getInt(1));
            }
        }
    }

    private void bindUpdate(PreparedStatement ps, WorkRequest request) throws SQLException {
        String resultText = null;
        if (request instanceof LabTestRequest labTest) {
            resultText = labTest.getResultText();
        } else if (request instanceof TestResultReport report) {
            resultText = report.getResultText();
        }
        if (request.getStatus().isResolved() && request.getResolvedAt() == null) {
            request.setResolvedAt(LocalDateTime.now());
        }
        ps.setString(1, request.getStatus().name());
        DAOUtil.setNullableInt(ps, 2, request.getReceiverId());
        ps.setString(3, request.getMessage());
        ps.setString(4, resultText);
        if (request.getResolvedAt() == null) {
            ps.setNull(5, Types.TIMESTAMP);
        } else {
            ps.setTimestamp(5, Timestamp.valueOf(request.getResolvedAt()));
        }
        ps.setInt(6, request.getId());
    }

    private List<WorkRequest> query(String sql, Object... parameters) throws DataAccessException {
        List<WorkRequest> requests = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                ps.setObject(i + 1, parameters[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    requests.add(map(rs));
                }
            }
            return requests;
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "load requests");
        }
    }

    private WorkRequest map(ResultSet rs) throws SQLException {
        WorkRequest request = WorkRequest.newInstance(RequestType.valueOf(rs.getString("request_type")));
        request.setId(rs.getInt("id"));
        request.setStatus(RequestStatus.valueOf(rs.getString("status")));
        request.setSenderId(rs.getInt("sender_id"));
        request.setSenderName(rs.getString("sender_name"));
        request.setReceiverId(DAOUtil.getNullableInt(rs, "receiver_id"));
        request.setReceiverName(rs.getString("receiver_name"));
        request.setReceiverEnterpriseId(rs.getInt("receiver_enterprise_id"));
        request.setReceiverRole(RoleType.valueOf(rs.getString("receiver_role")));
        request.setPatientId(DAOUtil.getNullableInt(rs, "patient_id"));
        request.setPatientName(rs.getString("patient_name"));
        request.setMessage(rs.getString("message"));
        request.setCreatedAt(DAOUtil.toLocalDateTime(rs.getTimestamp("created_at")));
        request.setResolvedAt(DAOUtil.toLocalDateTime(rs.getTimestamp("resolved_at")));

        if (request instanceof LabTestRequest labTest) {
            labTest.setTestType(rs.getString("test_type"));
            labTest.setPriority(rs.getString("priority"));
            labTest.setResultText(rs.getString("result_text"));
        } else if (request instanceof TestResultReport report) {
            report.setTestType(rs.getString("test_type"));
            report.setResultText(rs.getString("result_text"));
            report.setLabTestRequestId(DAOUtil.getNullableInt(rs, "parent_request_id"));
        } else if (request instanceof EquipmentRequest equipment) {
            equipment.setItemName(rs.getString("item_name"));
            Integer quantity = DAOUtil.getNullableInt(rs, "quantity");
            equipment.setQuantity(quantity == null ? 0 : quantity);
        }
        return request;
    }
}
