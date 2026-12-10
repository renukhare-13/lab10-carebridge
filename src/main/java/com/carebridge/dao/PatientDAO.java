package com.carebridge.dao;

import com.carebridge.db.DBConnection;
import com.carebridge.exception.DataAccessException;
import com.carebridge.model.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO implements GenericDAO<Patient> {

    private static final String SELECT_BASE =
            "SELECT p.id, p.full_name, p.age, p.gender, p.phone, p.doctor_id, p.hospital_id, p.created_at, "
                    + "d.full_name AS doctor_name "
                    + "FROM patient p LEFT JOIN user_account d ON p.doctor_id = d.id";

    @Override
    public int create(Patient patient) throws DataAccessException {
        String sql = "INSERT INTO patient (full_name, age, gender, phone, doctor_id, hospital_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, patient.getFullName());
            ps.setInt(2, patient.getAge());
            ps.setString(3, patient.getGender());
            ps.setString(4, patient.getPhone());
            DAOUtil.setNullableInt(ps, 5, patient.getDoctorId());
            ps.setInt(6, patient.getHospitalId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    patient.setId(keys.getInt(1));
                }
            }
            return patient.getId();
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "register the patient");
        }
    }

    @Override
    public Patient findById(int id) throws DataAccessException {
        List<Patient> result = query(SELECT_BASE + " WHERE p.id = ?", id);
        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public List<Patient> findAll() throws DataAccessException {
        return query(SELECT_BASE + " ORDER BY p.id", null);
    }

    public List<Patient> findByHospital(int hospitalId) throws DataAccessException {
        return query(SELECT_BASE + " WHERE p.hospital_id = ? ORDER BY p.id", hospitalId);
    }

    public List<Patient> findByDoctor(int doctorId) throws DataAccessException {
        return query(SELECT_BASE + " WHERE p.doctor_id = ? ORDER BY p.full_name", doctorId);
    }

    public int countByHospital(int hospitalId) throws DataAccessException {
        return findByHospital(hospitalId).size();
    }

    @Override
    public void update(Patient patient) throws DataAccessException {
        String sql = "UPDATE patient SET full_name = ?, age = ?, gender = ?, phone = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, patient.getFullName());
            ps.setInt(2, patient.getAge());
            ps.setString(3, patient.getGender());
            ps.setString(4, patient.getPhone());
            ps.setInt(5, patient.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "update the patient");
        }
    }

    @Override
    public void delete(int id) throws DataAccessException {
        String sql = "DELETE FROM patient WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "delete the patient");
        }
    }

    private List<Patient> query(String sql, Integer parameter) throws DataAccessException {
        List<Patient> patients = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (parameter != null) {
                ps.setInt(1, parameter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Patient p = new Patient();
                    p.setId(rs.getInt("id"));
                    p.setFullName(rs.getString("full_name"));
                    p.setAge(rs.getInt("age"));
                    p.setGender(rs.getString("gender"));
                    p.setPhone(rs.getString("phone"));
                    p.setDoctorId(DAOUtil.getNullableInt(rs, "doctor_id"));
                    p.setDoctorName(rs.getString("doctor_name"));
                    p.setHospitalId(rs.getInt("hospital_id"));
                    p.setCreatedAt(DAOUtil.toLocalDateTime(rs.getTimestamp("created_at")));
                    patients.add(p);
                }
            }
            return patients;
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "load patients");
        }
    }
}
