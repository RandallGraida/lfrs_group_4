package org.example.lfrs_group_4_oop.dao;

import org.example.lfrs_group_4_oop.entity.Claim;
import org.example.lfrs_group_4_oop.exception.DatabaseException;
import org.example.lfrs_group_4_oop.repository.ClaimRepository;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite implementation of the ClaimRepository.
 */
public class ClaimDao extends BaseDao implements ClaimRepository {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void save(Claim claim) {
        String sql = "INSERT INTO claims (item_id, claimant_id, claim_date) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setObject(1, claim.getItemId());
            pstmt.setObject(2, claim.getClaimantId());
            pstmt.setString(3, claim.getClaimDate().format(formatter));
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    claim.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error saving claim: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Claim claim) {
        String sql = "UPDATE claims SET item_id = ?, claimant_id = ?, claim_date = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setObject(1, claim.getItemId());
            pstmt.setObject(2, claim.getClaimantId());
            pstmt.setString(3, claim.getClaimDate().format(formatter));
            pstmt.setInt(4, claim.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating claim: " + e.getMessage(), e);
        }
    }

    // This code is for testing purposes only as it will not be implemented in the production.
    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM claims WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting claim: " + e.getMessage(), e);
        }
    }

    @Override
    public Claim findById(Integer id) {
        String sql = "SELECT id, item_id, claimant_id, claim_date FROM claims WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToClaim(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding claim by id: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Claim> findAll() {
        List<Claim> claims = new ArrayList<>();
        String sql = "SELECT id, item_id, claimant_id, claim_date FROM claims";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                claims.add(mapResultSetToClaim(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error listing all claims: " + e.getMessage(), e);
        }
        return claims;
    }

    @Override
    public List<Claim> findByItemId(Integer itemId) {
        List<Claim> claims = new ArrayList<>();
        String sql = "SELECT id, item_id, claimant_id, claim_date FROM claims WHERE item_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, itemId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    claims.add(mapResultSetToClaim(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding claims by item id: " + e.getMessage(), e);
        }
        return claims;
    }

    @Override
    public List<Claim> findByClaimantId(Integer claimantId) {
        List<Claim> claims = new ArrayList<>();
        String sql = "SELECT id, item_id, claimant_id, claim_date FROM claims WHERE claimant_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, claimantId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    claims.add(mapResultSetToClaim(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding claims by claimant id: " + e.getMessage(), e);
        }
        return claims;
    }

    private Claim mapResultSetToClaim(ResultSet rs) throws SQLException {
        Claim claim = new Claim();
        claim.setId(rs.getInt("id"));
        claim.setItemId(rs.getObject("item_id", Integer.class));
        claim.setClaimantId(rs.getObject("claimant_id", Integer.class));
        String dateStr = rs.getString("claim_date");
        if (dateStr != null) {
            claim.setClaimDate(LocalDateTime.parse(dateStr, formatter));
        }
        return claim;
    }
}
