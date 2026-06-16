package org.example.lfrs_group_4_oop.database;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Automatically runs on Spring Boot application startup in production to initialize
 * the PostgreSQL database schema and seed the initial datasets (Admin, categories, items).
 */
@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger LOGGER = Logger.getLogger(DatabaseSeeder.class.getName());

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) {
        // Run database initialization and seeding for production profiles
        String activeProfiles = System.getProperty("spring.profiles.active", 
                System.getenv().getOrDefault("SPRING_PROFILES_ACTIVE", ""));
        
        if (activeProfiles.contains("prod")) {
            LOGGER.info("Starting production database schema check & seed process...");
            try (Connection conn = dataSource.getConnection();
                 Statement stmt = conn.createStatement()) {

                createPostgresTables(stmt);
                seedPostgresUsers(stmt);
                seedPostgresCategories(stmt);
                seedPostgresItems(stmt);
                
                LOGGER.info("Production database checks and seeding completed successfully.");
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Error seeding production PostgreSQL database", e);
            }
        }
    }

    private void createPostgresTables(Statement stmt) throws SQLException {
        // Create PostgreSQL-compatible tables if they don't exist
        String[] tableQueries = {
            "CREATE TABLE IF NOT EXISTS users (" +
                "id SERIAL PRIMARY KEY," +
                "name VARCHAR(255) NOT NULL," +
                "email VARCHAR(255) UNIQUE NOT NULL," +
                "password VARCHAR(255) NOT NULL," +
                "role VARCHAR(50) DEFAULT 'Standard User'," +
                "student_no VARCHAR(50)," +
                "program VARCHAR(50)," +
                "section VARCHAR(50)," +
                "avatar_path TEXT" +
            ")",

            "CREATE TABLE IF NOT EXISTS categories (" +
                "id SERIAL PRIMARY KEY," +
                "category_name VARCHAR(100) UNIQUE NOT NULL" +
            ")",

            "CREATE TABLE IF NOT EXISTS items (" +
                "id SERIAL PRIMARY KEY," +
                "title VARCHAR(255) NOT NULL," +
                "description TEXT NOT NULL," +
                "image_path TEXT," +
                "date_reported TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "status VARCHAR(50) NOT NULL," +
                "location VARCHAR(255)," +
                "category_id INT REFERENCES categories (id)," +
                "reporter_id INT REFERENCES users (id)" +
            ")",

            "CREATE TABLE IF NOT EXISTS claimants (" +
                "id SERIAL PRIMARY KEY," +
                "name VARCHAR(255) NOT NULL," +
                "id_number VARCHAR(100) UNIQUE NOT NULL" +
            ")",

            "CREATE TABLE IF NOT EXISTS claims (" +
                "id SERIAL PRIMARY KEY," +
                "item_id INT REFERENCES items (id)," +
                "claimant_id INT REFERENCES claimants (id)," +
                "claim_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")"
        };

        for (String q : tableQueries) {
            stmt.executeUpdate(q);
        }
    }

    private void seedPostgresUsers(Statement stmt) throws SQLException {
        String[] userInserts = {
            "INSERT INTO users (id, name, email, password, role, student_no, program, section) " +
                "VALUES (1, 'Randall Graida', 'randall.graida@gmail.com', 'randall123', 'Administrator', 'ADMIN-001', 'ADMIN', '001') " +
                "ON CONFLICT (email) DO NOTHING",
            "INSERT INTO users (id, name, email, password, role, student_no, program, section) " +
                "VALUES (2, 'John Doe', 'john.doe@example.com', 'john123', 'Standard User', '2023-00001', 'BSIT', '3A') " +
                "ON CONFLICT (email) DO NOTHING",
            "INSERT INTO users (id, name, email, password, role, student_no, program, section) " +
                "VALUES (3, 'Jane Smith', 'jane.smith@example.com', 'jane123', 'Standard User', '2023-00002', 'BSCS', '2B') " +
                "ON CONFLICT (email) DO NOTHING"
        };
        for (String sql : userInserts) {
            stmt.executeUpdate(sql);
        }
        // Reset serial sequence for users ID after manual inserts
        stmt.executeUpdate("SELECT setval(pg_get_serial_sequence('users', 'id'), coalesce(max(id), 1)) FROM users");
    }

    private void seedPostgresCategories(Statement stmt) throws SQLException {
        String[] categoryInserts = {
            "INSERT INTO categories (id, category_name) VALUES (1, 'Electronics') ON CONFLICT (category_name) DO NOTHING",
            "INSERT INTO categories (id, category_name) VALUES (2, 'Documents') ON CONFLICT (category_name) DO NOTHING",
            "INSERT INTO categories (id, category_name) VALUES (3, 'Personal Items') ON CONFLICT (category_name) DO NOTHING",
            "INSERT INTO categories (id, category_name) VALUES (4, 'Other') ON CONFLICT (category_name) DO NOTHING"
        };
        for (String sql : categoryInserts) {
            stmt.executeUpdate(sql);
        }
        stmt.executeUpdate("SELECT setval(pg_get_serial_sequence('categories', 'id'), coalesce(max(id), 1)) FROM categories");
    }

    private void seedPostgresItems(Statement stmt) throws SQLException {
        // Check if items table is already populated
        try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM items")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return; // Already seeded
            }
        }

        String[] seedItems = {
            "INSERT INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (1, 'Lost iPhone 13', 'i remember this was lost on my seat at the airport at 3pm', 'Lost', 'Airport', 1, 2)",
            "INSERT INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (2, 'Found MacBook Pro', 'Silver MacBook Pro found near the cafeteria entrance. Seems to have a custom sticker on the back.', 'Found', 'Cafeteria', 1, 3)",
            "INSERT INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (3, 'Lost Blue Wallet', 'Blue leather wallet containing some cash and student ID. I lost it after my workout session.', 'Lost', 'Gym', 3, 3)",
            "INSERT INTO items (id, title, description, status, location, category_id, reporter_id) VALUES (4, 'Found Keys', 'A set of keys with a red Lego keychain. Found them on the ground in the parking lot.', 'Found', 'Parking Lot', 4, 1)"
        };
        for (String sql : seedItems) {
            stmt.executeUpdate(sql);
        }
        stmt.executeUpdate("SELECT setval(pg_get_serial_sequence('items', 'id'), coalesce(max(id), 1)) FROM items");
    }
}
