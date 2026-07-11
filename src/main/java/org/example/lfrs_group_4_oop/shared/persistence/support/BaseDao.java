package org.example.lfrs_group_4_oop.shared.persistence.support;

import org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager;
import org.springframework.core.env.Environment;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;

/**
 * Abstract base class for all SQLite DAO implementations.
 * Provides connection handling logic.
 */
public abstract class BaseDao {

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private javax.sql.DataSource dataSource;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private Environment environment;

    /**
     * Helper to get a database connection.
     * Routes connection dynamically to Spring's DataSource (PostgreSQL) in production,
     * or SQLite DatabaseManager locally.
     * @return Connection object.
     * @throws SQLException on database error.
     */
    protected Connection getConnection() throws SQLException {
        if (dataSource != null && (isProdProfileActive() || isPostgreSql(dataSource))) {
            return dataSource.getConnection();
        }
        return DatabaseManager.getConnection();
    }

    private boolean isPostgreSql(javax.sql.DataSource ds) {
        try (Connection conn = ds.getConnection()) {
            String url = conn.getMetaData().getURL();
            return url != null && url.startsWith("jdbc:postgresql:");
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean isProdProfileActive() {
        if (environment != null) {
            return Arrays.asList(environment.getActiveProfiles()).contains("prod");
        }

        String activeProfiles = System.getProperty("spring.profiles.active",
                System.getenv().getOrDefault("SPRING_PROFILES_ACTIVE", ""));
        return Arrays.stream(activeProfiles.split(","))
                .map(String::trim)
                .anyMatch("prod"::equals);
    }
}
