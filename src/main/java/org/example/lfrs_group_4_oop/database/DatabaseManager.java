package org.example.lfrs_group_4_oop.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages database connections and initialization for the LFRS application using SQLite.
 */
public class DatabaseManager {

    private static final String DATABASE_URL = "jdbc:sqlite:src/main/java/org/example/lfrs_group_4_oop/database/lfrs.db";

    /**
     * Establishes a connection to the SQLite database.
     * @return A Connection object.
     * @throws SQLException if a database access error occurs.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DATABASE_URL);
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
                "role TEXT DEFAULT 'Standard User'" +
            ");",

            "CREATE TABLE IF NOT EXISTS categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "category_name TEXT NOT NULL" +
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
                stmt.execute(query);
            }
            System.out.println("Database initialized successfully.");
            
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }
}
