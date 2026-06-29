package org.example.lfrs_group_4_oop.feature.items.api.persistence;

import org.example.lfrs_group_4_oop.shared.persistence.support.BaseDao;
import org.example.lfrs_group_4_oop.feature.items.api.domain.ArchivedItem;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.shared.api.exception.DatabaseException;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ArchivedItemRepository;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ArchivedItemDao extends BaseDao implements ArchivedItemRepository {
    @Override
    public void archiveAndRemove(Item item, LocalDateTime archivedAt) {
        String insert = """
                INSERT INTO archived_items
                (original_item_id, title, description, image_path, date_reported, status, location,
                 category_name, reporter_name, is_high_value, archived_at)
                SELECT i.id, i.title, i.description, i.image_path, i.date_reported, i.status, i.location,
                       c.category_name, u.name, i.is_high_value, ?
                FROM items i LEFT JOIN categories c ON c.id=i.category_id
                LEFT JOIN users u ON u.id=i.reporter_id WHERE i.id=?
                ON CONFLICT(original_item_id) DO NOTHING
                """;
        executeRemovalTransaction(item, insert, archivedAt);
    }

    @Override
    public void permanentlyDelete(Item item) {
        executeRemovalTransaction(item, null, null);
    }

    private void executeRemovalTransaction(Item item, String archiveSql, LocalDateTime archivedAt) {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (archiveSql != null) {
                    try (PreparedStatement statement = conn.prepareStatement(archiveSql)) {
                        statement.setTimestamp(1, Timestamp.valueOf(archivedAt));
                        statement.setInt(2, item.getId());
                        statement.executeUpdate();
                    }
                }
                try (PreparedStatement statement = conn.prepareStatement("DELETE FROM claims WHERE item_id=?")) {
                    statement.setInt(1, item.getId());
                    statement.executeUpdate();
                }
                try (PreparedStatement statement = conn.prepareStatement("DELETE FROM items WHERE id=?")) {
                    statement.setInt(1, item.getId());
                    statement.executeUpdate();
                }
                try (Statement statement = conn.createStatement()) {
                    statement.executeUpdate("DELETE FROM claimants WHERE id NOT IN (SELECT claimant_id FROM claims WHERE claimant_id IS NOT NULL)");
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error applying retention action: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ArchivedItem> findAll(int page, int size) {
        String sql = "SELECT id, original_item_id, title, description, image_path, date_reported, status, location,"
                + " category_name, reporter_name, is_high_value, archived_at"
                + " FROM archived_items ORDER BY archived_at DESC, id DESC LIMIT ? OFFSET ?";
        List<ArchivedItem> items = new ArrayList<>();
        try (Connection conn = getConnection(); PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, size);
            statement.setInt(2, (Math.max(1, page) - 1) * size);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    ArchivedItem item = new ArchivedItem();
                    item.setId(rs.getInt("id"));
                    item.setOriginalItemId(rs.getInt("original_item_id"));
                    item.setTitle(rs.getString("title"));
                    item.setDescription(rs.getString("description"));
                    item.setImagePath(rs.getString("image_path"));
                    Timestamp reported = rs.getTimestamp("date_reported");
                    item.setDateReported(reported == null ? null : reported.toLocalDateTime());
                    item.setStatus(rs.getString("status"));
                    item.setLocation(rs.getString("location"));
                    item.setCategoryName(rs.getString("category_name"));
                    item.setReporterName(rs.getString("reporter_name"));
                    item.setHighValue(rs.getObject("is_high_value", Boolean.class));
                    Timestamp archived = rs.getTimestamp("archived_at");
                    item.setArchivedAt(archived == null ? null : archived.toLocalDateTime());
                    items.add(item);
                }
            }
            return items;
        } catch (SQLException e) {
            throw new DatabaseException("Error loading archived items: " + e.getMessage(), e);
        }
    }

    @Override
    public long count() {
        try (Connection conn = getConnection(); Statement statement = conn.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM archived_items")) {
            return rs.next() ? rs.getLong(1) : 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error counting archived items: " + e.getMessage(), e);
        }
    }
}
