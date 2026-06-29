package org.example.lfrs_group_4_oop.feature.shared.api.persistence.database;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ArchivedItemDao;
import org.junit.jupiter.api.Tag;

import static org.junit.jupiter.api.Assertions.*;

@Tag("regression")
public class DatabaseManagerTest {

    @Test
    public void testGetConnection() {
        try (Connection conn = DatabaseManager.getConnection()) {
            assertNotNull(conn, "Connection should not be null");
            assertFalse(conn.isClosed(), "Connection should be open");
        } catch (SQLException e) {
            fail("Failed to establish database connection: " + e.getMessage());
        }
    }

    @Test
    public void testInitializeDatabase() {
        // Ensure database is initialized
        DatabaseManager.initializeDatabase();

        String[] expectedTables = {"users", "categories", "items", "claimants", "claims", "archived_items"};
        List<String> actualTables = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            try (ResultSet rs = metaData.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    actualTables.add(rs.getString("TABLE_NAME").toLowerCase());
                }
            }
        } catch (SQLException e) {
            fail("Failed to verify tables: " + e.getMessage());
        }

        for (String tableName : expectedTables) {
            assertTrue(actualTables.contains(tableName), "Database should contain table: " + tableName);
        }
    }

    @Test
    public void testInitializeDatabaseRepairsSeededAdminCredentials() {
        DatabaseManager.initializeDatabase();

        try (Connection conn = DatabaseManager.getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("""
                    UPDATE users
                    SET password = 'wrong-password', role = 'Standard User'
                    WHERE id = 1
                    """);
        } catch (SQLException e) {
            fail("Failed to corrupt seeded admin for test: " + e.getMessage());
        }

        DatabaseManager.initializeDatabase();

        try (Connection conn = DatabaseManager.getConnection();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                     "SELECT email, password, role FROM users WHERE id = 1")) {
            try (ResultSet rs = stmt.executeQuery()) {
                assertTrue(rs.next(), "Seeded admin user should exist");
                assertEquals("randall.graida@gmail.com", rs.getString("email"));
                assertEquals("randall123", rs.getString("password"));
                assertEquals("Administrator", rs.getString("role"));
            }
        } catch (SQLException e) {
            fail("Failed to verify repaired seeded admin: " + e.getMessage());
        }
    }

    @Test
    public void testSeedDataMatchesSQLiteSeededRows() {
        DatabaseManager.initializeDatabase();

        SeedData.GeneratedSeed generated = SeedData.generatedHistoricalItems();
        List<SeedData.SeedItem> expectedItems = new ArrayList<>();
        expectedItems.addAll(SeedData.originalItems());
        expectedItems.addAll(generated.items());

        Map<Integer, SeedData.SeedItem> expectedById = expectedItems.stream()
                .collect(Collectors.toMap(SeedData.SeedItem::id, Function.identity()));
        Map<String, Long> expectedStatusTotals = expectedItems.stream()
                .collect(Collectors.groupingBy(SeedData.SeedItem::status, Collectors.counting()));
        Map<String, Long> expectedMonthlyTotals = generated.items().stream()
                .collect(Collectors.groupingBy(
                        item -> item.dateReported().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                        Collectors.counting()));

        try (Connection conn = DatabaseManager.getConnection()) {
            assertEquals(SeedData.TOTAL_USERS, countRows(conn, "users", "id BETWEEN 1 AND 9"));
            assertEquals(SeedData.TOTAL_CATEGORIES, countRows(conn, "categories", "id BETWEEN 1 AND 8"));
            assertEquals(expectedItems.size(), countRows(conn, "items", "id BETWEEN 1 AND " + expectedItems.size()));

            for (int id = 1; id <= 10; id++) {
                assertSeedItem(conn, expectedById.get(id));
            }
            for (int id : List.of(11, 42, 150, 320, expectedItems.size())) {
                assertSeedItem(conn, expectedById.get(id));
            }

            assertEquals(expectedStatusTotals, loadStatusTotals(conn, expectedItems.size()));
            Map<String, Long> actualMonthlyTotals = loadMonthlyTotals(conn, expectedItems.size());
            assertEquals(expectedMonthlyTotals.get("2026-05"), actualMonthlyTotals.get("2026-05"));
            assertEquals(expectedMonthlyTotals.get("2021-05"), actualMonthlyTotals.get("2021-05"));
        } catch (SQLException e) {
            fail("Failed to verify seeded SQLite parity: " + e.getMessage());
        }
    }

    @Test
    public void testArchivedSeedsAreIdempotentAndPreserveExistingRows() {
        DatabaseManager.initializeDatabase();
        SeedData.SeedArchivedItem preserved = SeedData.archivedItems().getFirst();

        try (Connection conn = DatabaseManager.getConnection();
             java.sql.PreparedStatement stmt = conn.prepareStatement(
                     "UPDATE archived_items SET title = ? WHERE original_item_id = ?")) {
            stmt.setString(1, "User-preserved archive title");
            stmt.setInt(2, preserved.originalItemId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            fail("Failed to prepare archive idempotency check: " + e.getMessage());
        }

        DatabaseManager.initializeDatabase();

        try (Connection conn = DatabaseManager.getConnection()) {
            assertEquals(SeedData.TOTAL_ARCHIVED_ITEMS, countRows(conn, "archived_items",
                    "original_item_id BETWEEN 900001 AND 900010"));
            assertEquals(SeedData.TOTAL_ARCHIVED_ITEMS, countRows(conn, "archived_items",
                    "original_item_id BETWEEN 900001 AND 900010 AND is_high_value = 1"));
            assertEquals(SeedData.TOTAL_ARCHIVED_ITEMS, countRows(conn, "archived_items",
                    "original_item_id BETWEEN 900001 AND 900010 AND date_reported < datetime('now', '-5 years')"));

            try (java.sql.PreparedStatement stmt = conn.prepareStatement(
                    "SELECT title FROM archived_items WHERE original_item_id = ?")) {
                stmt.setInt(1, preserved.originalItemId());
                try (ResultSet rs = stmt.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals("User-preserved archive title", rs.getString("title"));
                }
            }
            try (java.sql.PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE archived_items SET title = ? WHERE original_item_id = ?")) {
                stmt.setString(1, preserved.title());
                stmt.setInt(2, preserved.originalItemId());
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            fail("Failed to verify archived seeds: " + e.getMessage());
        }

        var archivedItems = new ArchivedItemDao().findAll(1, SeedData.TOTAL_ARCHIVED_ITEMS);
        assertEquals(SeedData.TOTAL_ARCHIVED_ITEMS, archivedItems.size());
        assertTrue(archivedItems.stream().allMatch(item -> Boolean.TRUE.equals(item.getHighValue())));
    }

    private long countRows(Connection conn, String table, String predicate) throws SQLException {
        try (java.sql.Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table + " WHERE " + predicate)) {
            return rs.next() ? rs.getLong(1) : 0L;
        }
    }

    private void assertSeedItem(Connection conn, SeedData.SeedItem expected) throws SQLException {
        assertNotNull(expected, "Expected seed item must exist");
        try (java.sql.PreparedStatement stmt = conn.prepareStatement("""
                SELECT id, title, description, date_reported, status, location, category_id, reporter_id
                FROM items
                WHERE id = ?
                """)) {
            stmt.setInt(1, expected.id());
            try (ResultSet rs = stmt.executeQuery()) {
                assertTrue(rs.next(), "Seed item " + expected.id() + " should exist");
                assertEquals(expected.title(), rs.getString("title"));
                assertEquals(expected.description(), rs.getString("description"));
                assertEquals(expected.status(), rs.getString("status"));
                assertEquals(expected.location(), rs.getString("location"));
                assertEquals(expected.categoryId(), rs.getInt("category_id"));
                assertEquals(expected.reporterId(), rs.getInt("reporter_id"));
                if (expected.dateReported() != null) {
                    assertEquals(SeedData.formatDate(expected.dateReported()), rs.getString("date_reported"));
                }
            }
        }
    }

    private Map<String, Long> loadStatusTotals(Connection conn, int maxSeedItemId) throws SQLException {
        try (java.sql.PreparedStatement stmt = conn.prepareStatement("""
                     SELECT status, COUNT(*) AS total
                     FROM items
                     WHERE id BETWEEN 1 AND ?
                     GROUP BY status
                     """)) {
            stmt.setInt(1, maxSeedItemId);
            try (ResultSet rs = stmt.executeQuery()) {
                java.util.HashMap<String, Long> totals = new java.util.HashMap<>();
                while (rs.next()) {
                    totals.put(rs.getString("status"), rs.getLong("total"));
                }
                return totals;
            }
        }
    }

    private Map<String, Long> loadMonthlyTotals(Connection conn, int maxSeedItemId) throws SQLException {
        try (java.sql.PreparedStatement stmt = conn.prepareStatement("""
                     SELECT strftime('%Y-%m', date_reported) AS month_key, COUNT(*) AS total
                     FROM items
                     WHERE id BETWEEN 11 AND ?
                     GROUP BY month_key
                     """)) {
            stmt.setInt(1, maxSeedItemId);
            try (ResultSet rs = stmt.executeQuery()) {
                java.util.HashMap<String, Long> totals = new java.util.HashMap<>();
                while (rs.next()) {
                    totals.put(rs.getString("month_key"), rs.getLong("total"));
                }
                return totals;
            }
        }
    }
}
