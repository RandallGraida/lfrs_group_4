package org.example.lfrs_group_4_oop.database;

import java.sql.Connection;
import java.sql.DriverManager;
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
                "role TEXT DEFAULT 'Standard User'" +
            ");",

            "CREATE TABLE IF NOT EXISTS categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "category_name TEXT UNIQUE NOT NULL" +
            ");",

            "CREATE TABLE IF NOT EXISTS items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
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
            String seedAdmin = "INSERT OR IGNORE INTO users (name, email, password, role) " +
                               "VALUES ('Randall Graida', 'randall.graida@gmail.com', 'randall123', 'Administrator');";
            stmt.addBatch(seedAdmin);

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

            stmt.executeBatch();
            LOGGER.info("Database initialized and seeded successfully.");
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error initializing database", e);
        }
    }
}
