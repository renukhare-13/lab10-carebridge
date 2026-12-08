package com.carebridge.dao;

import com.carebridge.db.DBConnection;
import com.carebridge.exception.DataAccessException;
import com.carebridge.model.RoleType;
import com.carebridge.model.UserAccount;
import com.carebridge.model.role.Role;
import com.carebridge.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UserAccountDAO implements GenericDAO<UserAccount> {

    private static final String SELECT_BASE =
            "SELECT id, username, password_hash, full_name, email, role, enterprise_id, created_at FROM user_account";

    /** Returns the matching account, or null when the username or password is wrong. */
    public UserAccount authenticate(String username, String plainPassword) throws DataAccessException {
        String sql = SELECT_BASE + " WHERE username = ? AND password_hash = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(plainPassword));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "sign in");
        }
    }

    @Override
    public int create(UserAccount user) throws DataAccessException {
        String sql = "INSERT INTO user_account (username, password_hash, full_name, email, role, enterprise_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getRoleType().name());
            ps.setInt(6, user.getEnterpriseId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getInt(1));
                }
            }
            return user.getId();
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "create the account");
        }
    }

    @Override
    public UserAccount findById(int id) throws DataAccessException {
        String sql = SELECT_BASE + " WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "load the account");
        }
    }

    @Override
    public List<UserAccount> findAll() throws DataAccessException {
        return query(SELECT_BASE + " ORDER BY id", null, null);
    }

    public List<UserAccount> findByEnterpriseAndRole(int enterpriseId, RoleType roleType) throws DataAccessException {
        return query(SELECT_BASE + " WHERE enterprise_id = ? AND role = ? ORDER BY full_name", enterpriseId, roleType);
    }

    public int countByEnterpriseAndRole(int enterpriseId, RoleType roleType) throws DataAccessException {
        return findByEnterpriseAndRole(enterpriseId, roleType).size();
    }

    /** True when another account (not excludeId) already uses this username. */
    public boolean usernameExists(String username, int excludeId) throws DataAccessException {
        String sql = "SELECT COUNT(*) FROM user_account WHERE username = ? AND id <> ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "check the username");
        }
    }

    /** Updates name, username and email. The password is changed separately. */
    @Override
    public void update(UserAccount user) throws DataAccessException {
        String sql = "UPDATE user_account SET username = ?, full_name = ?, email = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getFullName());
            ps.setString(3, user.getEmail());
            ps.setInt(4, user.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "update the account");
        }
    }

    public void updatePassword(int userId, String passwordHash) throws DataAccessException {
        String sql = "UPDATE user_account SET password_hash = ? WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "update the password");
        }
    }

    @Override
    public void delete(int id) throws DataAccessException {
        String sql = "DELETE FROM user_account WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "delete the account");
        }
    }

    private List<UserAccount> query(String sql, Integer enterpriseId, RoleType roleType) throws DataAccessException {
        List<UserAccount> users = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (enterpriseId != null) {
                ps.setInt(1, enterpriseId);
                ps.setString(2, roleType.name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(map(rs));
                }
            }
            return users;
        } catch (SQLException e) {
            throw DAOUtil.translate(e, "load accounts");
        }
    }

    private UserAccount map(ResultSet rs) throws SQLException {
        UserAccount user = new UserAccount();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setRole(Role.of(RoleType.valueOf(rs.getString("role"))));
        user.setEnterpriseId(rs.getInt("enterprise_id"));
        user.setCreatedAt(DAOUtil.toLocalDateTime(rs.getTimestamp("created_at")));
        return user;
    }
}
