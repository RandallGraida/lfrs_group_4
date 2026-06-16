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
 * Production-ready PostgreSQL database seeder.
 * Runs automatically on startup to seed Admin credentials and default categories.
 */
@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger LOGGER = Logger.getLogger(DatabaseSeeder.class.getName());

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) {
        String activeProfiles = System.getProperty("spring.profiles.active", 
                System.getenv().getOrDefault("SPRING_PROFILES_ACTIVE", ""));

        // Only run when active profile contains "prod" (PostgreSQL context)
        if (activeProfiles.contains("prod")) {
            LOGGER.info("Production environment detected. Verifying database seed data...");
            try (Connection conn = dataSource.getConnection();
                 Statement stmt = conn.createStatement()) {

                // 1. Seed Categories if empty
                boolean categoriesEmpty = true;
                try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM categories")) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        categoriesEmpty = false;
                    }
                }
                
                if (categoriesEmpty) {
                    LOGGER.info("Seeding default categories...");
                    stmt.executeUpdate("INSERT INTO categories (id, category_name) VALUES (1, 'Electronics') ON CONFLICT DO NOTHING");
                    stmt.executeUpdate("INSERT INTO categories (id, category_name) VALUES (2, 'Documents') ON CONFLICT (category_name) DO NOTHING");
                    stmt.executeUpdate("INSERT INTO categories (id, category_name) VALUES (3, 'Personal Items') ON CONFLICT (category_name) DO NOTHING");
                    stmt.executeUpdate("INSERT INTO categories (id, category_name) VALUES (4, 'Other') ON CONFLICT (category_name) DO NOTHING");
                    stmt.executeQuery("SELECT setval(pg_get_serial_sequence('categories', 'id'), coalesce(max(id), 1)) FROM categories");
                }

                // 2. Seed Admin user if empty
                boolean adminExists = false;
                try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users WHERE email = 'randall.graida@gmail.com'")) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        adminExists = true;
                    }
                }

                if (!adminExists) {
                    LOGGER.info("Seeding Administrator account...");
                    stmt.executeUpdate("INSERT INTO users (id, name, email, password, role, student_no, program, section) " +
                            "VALUES (1, 'Randall Graida', 'randall.graida@gmail.com', 'randall123', 'Administrator', 'ADMIN-001', 'ADMIN', '001') " +
                            "ON CONFLICT (email) DO NOTHING");
                    stmt.executeQuery("SELECT setval(pg_get_serial_sequence('users', 'id'), coalesce(max(id), 1)) FROM users");
                }

                LOGGER.info("Production database seed validation check finished successfully.");
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Error verifying/seeding production database", e);
            }
        }
    }
}
