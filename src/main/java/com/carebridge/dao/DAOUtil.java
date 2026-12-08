package com.carebridge.dao;

import com.carebridge.exception.DataAccessException;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;

/** Small JDBC helpers shared by all DAOs. */
final class DAOUtil {

    private DAOUtil() {
    }

    static Integer getNullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    static void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    /** Turns a technical SQL error into a message a user can understand. */
    static DataAccessException translate(SQLException e, String action) {
        System.err.println("SQL error while trying to " + action + ": " + e.getMessage());
        if (e instanceof SQLIntegrityConstraintViolationException) {
            String message = e.getMessage() == null ? "" : e.getMessage();
            if (message.contains("Duplicate")) {
                return new DataAccessException("A record with the same value already exists.", e);
            }
            return new DataAccessException("This record is linked to other records (for example work requests), "
                    + "so it cannot be deleted.", e);
        }
        return new DataAccessException("Could not " + action + ". Please check that the database is running.\n\n"
                + "Details: " + e.getMessage(), e);
    }
}
