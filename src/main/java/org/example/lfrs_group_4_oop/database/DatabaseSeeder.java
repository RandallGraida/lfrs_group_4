package org.example.lfrs_group_4_oop.database;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Production-ready PostgreSQL database seeder.
 * Runs automatically on startup to seed Admin credentials and default categories.
 */
@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger LOGGER = Logger.getLogger(DatabaseSeeder.class.getName());

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Environment environment;

    @Override
    public void run(String... args) {
        // Only run when active profile contains "prod" (PostgreSQL context)
        if (isProdProfileActive()) {
            LOGGER.info("Production environment detected. Verifying database seed data...");
            try (Connection conn = dataSource.getConnection()) {

                // 1. Ensure tables exist
                createPostgresTables(conn);

                // 2. Seed defaults idempotently
                seedCategories(conn);

                // 3. Ensure Admin user exists with administrator credentials
                seedAdminUser(conn);

                LOGGER.info("Production database seed validation check finished successfully.");
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Error verifying/seeding production database", e);
            }
        }
    }

    private boolean isProdProfileActive() {
        return Arrays.asList(environment.getActiveProfiles()).contains("prod");
    }

    private void createPostgresTables(Connection conn) throws SQLException {
        LOGGER.info("Verifying PostgreSQL database tables exist...");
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

        try (Statement stmt = conn.createStatement()) {
            for (String q : tableQueries) {
                stmt.executeUpdate(q);
            }
        }
    }

    private void seedCategories(Connection conn) throws SQLException {
        LOGGER.info("Verifying default categories...");
        String sql = "INSERT INTO categories (category_name) VALUES (?) " +
                "ON CONFLICT (category_name) DO NOTHING";
        String[] categories = {"Electronics", "Documents", "Personal Items", "Other"};

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (String category : categories) {
                stmt.setString(1, category);
                stmt.addBatch();
            }
            stmt.executeBatch();
        }

        resetSequence(conn, "categories", "id");
    }

    private void seedAdminUser(Connection conn) throws SQLException {
        LOGGER.info("Verifying Administrator account...");
        String adminName = environment.getProperty("LFRS_ADMIN_NAME", "Randall Graida");
        String adminEmail = environment.getProperty("LFRS_ADMIN_EMAIL", "randall.graida@gmail.com");
        String adminPassword = environment.getProperty("LFRS_ADMIN_PASSWORD", "randall123");
        String sql = "INSERT INTO users (name, email, password, role, student_no, program, section) " +
                "VALUES (?, ?, ?, 'Administrator', 'ADMIN-001', 'ADMIN', '001') " +
                "ON CONFLICT (email) DO UPDATE SET " +
                "name = EXCLUDED.name, " +
                "password = EXCLUDED.password, " +
                "role = 'Administrator', " +
                "student_no = COALESCE(users.student_no, EXCLUDED.student_no), " +
                "program = COALESCE(users.program, EXCLUDED.program), " +
                "section = COALESCE(users.section, EXCLUDED.section)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, adminName);
            stmt.setString(2, adminEmail);
            stmt.setString(3, adminPassword);
            stmt.executeUpdate();
        }

        resetSequence(conn, "users", "id");
    }

    private void resetSequence(Connection conn, String table, String column) throws SQLException {
        String sql = "SELECT setval(pg_get_serial_sequence('" + table + "', '" + column + "'), coalesce(max(" + column + "), 1)) FROM " + table;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }
}
