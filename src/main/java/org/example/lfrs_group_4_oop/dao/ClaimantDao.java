package org.example.lfrs_group_4_oop.dao;

import org.example.lfrs_group_4_oop.entity.Claimant;
import org.example.lfrs_group_4_oop.exception.DatabaseException;
import org.example.lfrs_group_4_oop.repository.ClaimantRepository;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite implementation of the ClaimantRepository.
 */
public class ClaimantDao extends BaseDao implements ClaimantRepository {

    @Override
    public void save(Claimant claimant) {
        String sql = "INSERT INTO claimants (name, id_number) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, claimant.getName());
            pstmt.setString(2, claimant.getIdNumber());
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    claimant.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error saving claimant: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Claimant claimant) {
        String sql = "UPDATE claimants SET name = ?, id_number = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, claimant.getName());
            pstmt.setString(2, claimant.getIdNumber());
            pstmt.setInt(3, claimant.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating claimant: " + e.getMessage(), e);
        }
    }

    // This code is for testing purposes only as it will not be implemented in the production.
    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM claimants WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting claimant: " + e.getMessage(), e);
        }
    }

    @Override
    public Claimant findById(Integer id) {
        String sql = "SELECT id, name, id_number FROM claimants WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToClaimant(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding claimant by id: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Claimant> findAll() {
        List<Claimant> claimants = new ArrayList<>();
        String sql = "SELECT id, name, id_number FROM claimants";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                claimants.add(mapResultSetToClaimant(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error listing all claimants: " + e.getMessage(), e);
        }
        return claimants;
    }

    @Override
    public Claimant findByIdNumber(String idNumber) {
        String sql = "SELECT id, name, id_number FROM claimants WHERE id_number = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, idNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToClaimant(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding claimant by id number: " + e.getMessage(), e);
        }
        return null;
    }

    private Claimant mapResultSetToClaimant(ResultSet rs) throws SQLException {
        Claimant claimant = new Claimant();
        claimant.setId(rs.getInt("id"));
        claimant.setName(rs.getString("name"));
        claimant.setIdNumber(rs.getString("id_number"));
        return claimant;
    }
}
