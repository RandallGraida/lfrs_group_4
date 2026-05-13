package org.example.lfrs_group_4_oop.dao;

import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.exception.DatabaseException;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite implementation of the ItemRepository.
 */
public class ItemDao extends BaseDao implements ItemRepository {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void save(Item item) {
        String sql = "INSERT INTO items (title, description, image_path, date_reported, status, location, category_id, reporter_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, item.getTitle());
            pstmt.setString(2, item.getDescription());
            pstmt.setString(3, item.getImagePath());
            pstmt.setString(4, item.getDateReported().format(formatter));
            pstmt.setString(5, item.getStatus());
            pstmt.setString(6, item.getLocation());
            pstmt.setObject(7, item.getCategoryId());
            pstmt.setObject(8, item.getReporterId());
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    item.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error saving item: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Item item) {
        String sql = "UPDATE items SET title = ?, description = ?, image_path = ?, date_reported = ?, status = ?, location = ?, category_id = ?, reporter_id = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, item.getTitle());
            pstmt.setString(2, item.getDescription());
            pstmt.setString(3, item.getImagePath());
            pstmt.setString(4, item.getDateReported().format(formatter));
            pstmt.setString(5, item.getStatus());
            pstmt.setString(6, item.getLocation());
            pstmt.setObject(7, item.getCategoryId());
            pstmt.setObject(8, item.getReporterId());
            pstmt.setInt(9, item.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating item: " + e.getMessage(), e);
        }
    }

    // This code is for testing purposes only as it will not be implemented in the production.
    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting item: " + e.getMessage(), e);
        }
    }

    @Override
    public Item findById(Integer id) {
        String sql = "SELECT id, title, description, image_path, date_reported, status, location, category_id, reporter_id FROM items WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToItem(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding item by id: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Item> findAll() {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT id, title, description, image_path, date_reported, status, location, category_id, reporter_id FROM items";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error listing all items: " + e.getMessage(), e);
        }
        return items;
    }

    @Override
    public List<Item> searchByDescription(String keyword) {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT id, title, description, image_path, date_reported, status, location, category_id, reporter_id FROM items WHERE description LIKE ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + keyword + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error searching items by description: " + e.getMessage(), e);
        }
        return items;
    }

    @Override
    public List<Item> findByStatus(String status) {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT id, title, description, image_path, date_reported, status, location, category_id, reporter_id FROM items WHERE status = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error finding items by status: " + e.getMessage(), e);
        }
        return items;
    }

    @Override
    public void updateStatus(Integer id, String status) {
        String sql = "UPDATE items SET status = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating item status: " + e.getMessage(), e);
        }
    }

    private Item mapResultSetToItem(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setId(rs.getInt("id"));
        item.setTitle(rs.getString("title"));
        item.setDescription(rs.getString("description"));
        item.setImagePath(rs.getString("image_path"));
        String dateStr = rs.getString("date_reported");
        if (dateStr != null) {
            item.setDateReported(LocalDateTime.parse(dateStr, formatter));
        }
        item.setStatus(rs.getString("status"));
        item.setLocation(rs.getString("location"));

        int categoryId = rs.getInt("category_id");
        if (!rs.wasNull()) {
            item.setCategoryId(categoryId);
        }

        int reporterId = rs.getInt("reporter_id");
        if (!rs.wasNull()) {
            item.setReporterId(reporterId);
        }
        
        return item;
    }
}
