package com.carebridge.dao;

import com.carebridge.db.DBConnection;
import com.carebridge.exception.DataAccessException;
import com.carebridge.model.EnterpriseType;
import com.carebridge.model.enterprise.Enterprise;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EnterpriseDAO {

    public List<Enterprise> findAll() throws DataAccessException {
        String sql = "SELECT id, name, type, address FROM enterprise ORDER BY id";
        List<Enterprise> enterprises = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                enterprises.add(Enterprise.create(
                        rs.getInt("id"),
                        rs.getString("name"),
                        EnterpriseType.valueOf(rs.getString("type")),
                        rs.getString("address")));
            }
            return enterprises;
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "load enterprises");
        }
    }
}
