package org.example.lfrs_group_4_oop.database;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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

        String[] expectedTables = {"users", "categories", "items", "claimants", "claims"};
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
}
