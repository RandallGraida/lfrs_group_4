package org.example.lfrs_group_4_oop.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Manages database connections and initialization for the LFRS application using SQLite.
 */
public class DatabaseManager {

    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());
    private static final String DATABASE_URL = "jdbc:sqlite:src/main/java/org/example/lfrs_group_4_oop/database/lfrs.db";

    private DatabaseManager() {
        // Utility class
    }

    /**
     * Establishes a connection to the SQLite database.
     * Enforces foreign key constraints for data integrity.
     * @return A Connection object.
     * @throws SQLException if a database access error occurs.
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DATABASE_URL);
        // Enable Foreign Key enforcement for this connection
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    /**
     * Initializes the database by creating necessary tables if they do not exist.
     */
    public static void initializeDatabase() {
        String[] tableCreationQueries = {
            "CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "email TEXT UNIQUE NOT NULL," +
                "password TEXT NOT NULL," +
                "role TEXT DEFAULT 'Standard User'," +
                "student_no TEXT," +
                "program TEXT," +
                "section TEXT," +
                "avatar_path TEXT" +
            ");",

            "CREATE TABLE IF NOT EXISTS categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "category_name TEXT UNIQUE NOT NULL" +
            ");",

            "CREATE TABLE IF NOT EXISTS items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT NOT NULL," +
                "description TEXT NOT NULL," +
                "image_path TEXT," +
                "date_reported DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "status TEXT NOT NULL," +
                "location TEXT," +
                "category_id INTEGER," +
                "reporter_id INTEGER," +
                "FOREIGN KEY (category_id) REFERENCES categories (id)," +
                "FOREIGN KEY (reporter_id) REFERENCES users (id)" +
            ");",

            "CREATE TABLE IF NOT EXISTS claimants (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "id_number TEXT NOT NULL" +
            ");",

            "CREATE TABLE IF NOT EXISTS claims (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "item_id INTEGER," +
                "claimant_id INTEGER," +
                "claim_date DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (item_id) REFERENCES items (id)," +
                "FOREIGN KEY (claimant_id) REFERENCES claimants (id)" +
            ");"
        };

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            for (String query : tableCreationQueries) {
                stmt.addBatch(query);
            }
            
            // Seed specific Admin user
            String seedAdmin = "INSERT OR REPLACE INTO users (id, name, email, password, role, student_no, program, section) " +
                               "VALUES (1, 'Randall Graida', 'randall.graida@gmail.com', 'randall123', 'Administrator', 'ADMIN-001', 'ADMIN', '001');";
            stmt.addBatch(seedAdmin);

            // Seed additional standard users
            String seedUser1 = "INSERT OR REPLACE INTO users (id, name, email, password, role, student_no, program, section) VALUES (2, 'John Doe', 'john.doe@example.com', 'john123', 'Standard User', '2023-00001', 'BSIT', '3A');";
            String seedUser2 = "INSERT OR REPLACE INTO users (id, name, email, password, role, student_no, program, section) VALUES (3, 'Jane Smith', 'jane.smith@example.com', 'jane123', 'Standard User', '2023-00002', 'BSCS', '2B');";
            stmt.addBatch(seedUser1);
            stmt.addBatch(seedUser2);

            // Seed initial categories
            String[] seedCategories = {
                "INSERT OR IGNORE INTO categories (id, category_name) VALUES (1, 'Electronics');",
                "INSERT OR IGNORE INTO categories (id, category_name) VALUES (2, 'Documents');",
                "INSERT OR IGNORE INTO categories (id, category_name) VALUES (3, 'Personal Items');",
                "INSERT OR IGNORE INTO categories (id, category_name) VALUES (4, 'Other');"
            };
            for (String categoryQuery : seedCategories) {
                stmt.addBatch(categoryQuery);
            }

            // Seed items
            String[] seedItems = {
                "INSERT OR IGNORE INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (1, 'Lost iPhone 13', 'i remember this was lost on my seat at the airport at 3pm', 'Lost', 'Airport', 1, 2);",
                "INSERT OR IGNORE INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (2, 'Found MacBook Pro', 'Silver MacBook Pro found near the cafeteria entrance. Seems to have a custom sticker on the back.', 'Found', 'Cafeteria', 1, 3);",
                "INSERT OR IGNORE INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (3, 'Lost Blue Wallet', 'Blue leather wallet containing some cash and student ID. I lost it after my workout session.', 'Lost', 'Gym', 3, 3);",
                "INSERT OR IGNORE INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (4, 'Found Keys', 'A set of keys with a red Lego keychain. Found them on the ground in the parking lot.', 'Found', 'Parking Lot', 4, 1);",
                "INSERT OR IGNORE INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (5, 'Claimed Passport', 'International Passport. I left it at the student center while filling out forms.', 'Claimed', 'Student Center', 2, 1);",
                "INSERT OR IGNORE INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (6, 'Lost Water Bottle', 'Black insulated water bottle. Left it on the desk in Room 302.', 'Lost', 'Room 302', 4, 2);",
                "INSERT OR IGNORE INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (7, 'Found Calculator', 'Scientific Calculator found on a desk in the science lab.', 'Found', 'Science Lab', 1, 1);",
                "INSERT OR IGNORE INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (8, 'Claimed ID Card', 'Student ID Card. Dropped it near the Admin Office.', 'Claimed', 'Admin Office', 2, 3);",
                "INSERT OR IGNORE INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (9, 'Lost Umbrella', 'Black folding umbrella. Forgotten near the main gate when it stopped raining.', 'Lost', 'Main Gate', 4, 2);",
                "INSERT OR IGNORE INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (10, 'Found Earbuds', 'White wireless earbuds found on a table in the library reading room.', 'Found', 'Library', 1, 3);"
            };
            for (String itemQuery : seedItems) {
                stmt.addBatch(itemQuery);
            }

            // Seed claimant
            String seedClaimant = "INSERT OR IGNORE INTO claimants (name, id_number) " +
                                  "SELECT 'Alice Brown', 'ID123456' " +
                                  "WHERE NOT EXISTS (SELECT 1 FROM claimants WHERE id_number = 'ID123456');";
            stmt.addBatch(seedClaimant);

            // Seed claim
            String seedClaim = "INSERT OR IGNORE INTO claims (item_id, claimant_id) " +
                               "SELECT i.id, c.id FROM items i, claimants c " +
                               "WHERE i.description = 'International Passport' AND c.id_number = 'ID123456' " +
                               "AND NOT EXISTS (SELECT 1 FROM claims cl WHERE cl.item_id = i.id AND cl.claimant_id = c.id);";
            stmt.addBatch(seedClaim);

            stmt.executeBatch();
            
            // Schema Migration: Add 'title' column to 'items' if it doesn't exist
            ensureItemsTitleColumnExists(conn);
            
            // Schema Migration: Add 'avatar_path' column to 'users' if it doesn't exist
            ensureUsersAvatarColumnExists(conn);

            LOGGER.info("Database initialized and seeded successfully.");
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error initializing database", e);
        }
    }

    private static void ensureUsersAvatarColumnExists(Connection conn) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(users)")) {
            
            boolean hasAvatar = false;
            while (rs.next()) {
                if ("avatar_path".equalsIgnoreCase(rs.getString("name"))) {
                    hasAvatar = true;
                    break;
                }
            }

            if (!hasAvatar) {
                LOGGER.info("Migrating database: Adding 'avatar_path' column to 'users' table.");
                stmt.execute("ALTER TABLE users ADD COLUMN avatar_path TEXT");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error migrating database schema (users)", e);
        }
    }

    private static void ensureItemsTitleColumnExists(Connection conn) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(items)")) {
            
            boolean hasTitle = false;
            while (rs.next()) {
                if ("title".equalsIgnoreCase(rs.getString("name"))) {
                    hasTitle = true;
                    break;
                }
            }

            if (!hasTitle) {
                LOGGER.info("Migrating database: Adding 'title' column to 'items' table.");
                stmt.execute("ALTER TABLE items ADD COLUMN title TEXT NOT NULL DEFAULT 'No Title'");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error migrating database schema", e);
        }
    }
}
