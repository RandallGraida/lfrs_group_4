package org.example.lfrs_group_4_oop.feature.identity.api.persistence;

import org.example.lfrs_group_4_oop.shared.persistence.support.BaseDao;
import org.example.lfrs_group_4_oop.feature.identity.api.dto.AuthSessionResponse;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.shared.api.exception.DatabaseException;
import org.example.lfrs_group_4_oop.feature.identity.api.persistence.UserRepository;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

/**
 * SQLite and REST-fallback implementation of the UserRepository.
 */
@Repository
public class UserDao extends BaseDao implements UserRepository {

    @Override
    public void save(User user) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            AuthSessionResponse saved = org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.post("/api/auth/signup", user, AuthSessionResponse.class);
            if (saved != null && saved.user() != null) {
                user.setId(saved.user().getId());
                org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.setAccessToken(saved.accessToken());
            }
            return;
        }
        String sql = "INSERT INTO users (name, email, password, role, student_no, program, section, avatar_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPassword());
            pstmt.setString(4, user.getRole());
            pstmt.setString(5, user.getStudentNo());
            pstmt.setString(6, user.getProgram());
            pstmt.setString(7, user.getSection());
            pstmt.setString(8, user.getAvatarPath());
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error saving user: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(User user) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.put("/api/users/profile", user, User.class);
            return;
        }
        String sql = "UPDATE users SET name = ?, email = ?, password = ?, role = ?, student_no = ?, program = ?, section = ?, avatar_path = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPassword());
            pstmt.setString(4, user.getRole());
            pstmt.setString(5, user.getStudentNo());
            pstmt.setString(6, user.getProgram());
            pstmt.setString(7, user.getSection());
            pstmt.setString(8, user.getAvatarPath());
            pstmt.setInt(9, user.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating user: " + e.getMessage(), e);
        }
    }

    // This code is for testing purposes only as it will not be implemented in production.
    @Override
    public void delete(Integer id) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            return;
        }
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting user: " + e.getMessage(), e);
        }
    }

    @Override
    public User findById(Integer id) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            return org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.get("/api/auth/login", User.class); // Mock/Fallback for client session
        }
        String sql = "SELECT id, name, email, password, role, student_no, program, section, avatar_path FROM users WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding user by id: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<User> findAll() {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            return List.of();
        }
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, name, email, password, role, student_no, program, section, avatar_path FROM users";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error listing all users: " + e.getMessage(), e);
        }
        return users;
    }

    @Override
    public User findByEmail(String email) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            try {
                String encodedEmail = java.net.URLEncoder.encode(email, java.nio.charset.StandardCharsets.UTF_8);
                return org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.get("/api/users/by-email?email=" + encodedEmail, User.class);
            } catch (Exception e) {
                if (e.getMessage() != null && e.getMessage().contains("status: 404")) {
                    return null;
                }
                throw e;
            }
        }
        String sql = "SELECT id, name, email, password, role, student_no, program, section, avatar_path FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding user by email: " + e.getMessage(), e);
        }
        return null;
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        user.setStudentNo(rs.getString("student_no"));
        user.setProgram(rs.getString("program"));
        user.setSection(rs.getString("section"));
        user.setAvatarPath(rs.getString("avatar_path"));
        return user;
    }
}
