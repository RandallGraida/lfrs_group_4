package org.example.lfrs_group_4_oop.testing;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

public abstract class AbstractPostgresTest {

    protected static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("lfrs_test")
            .withUsername("lfrs_user")
            .withPassword("lfrs_password");

    static {
        postgres.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
        registry.add("spring.sql.init.mode", () -> "never");

        // Seed demo data variables for PostgreSQL Testcontainers
        registry.add("LFRS_SEED_DEMO_DATA", () -> "true");
        registry.add("LFRS_SEED_PASSWORD", () -> "randall123");
        registry.add("LFRS_ADMIN_EMAIL", () -> "randall.graida@gmail.com");
        registry.add("LFRS_ADMIN_NAME", () -> "LFRS Test Administrator");
    }
}
