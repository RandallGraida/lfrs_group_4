package org.example.lfrs_group_4_oop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

/**
 * Spring Boot Application class for managing backend services and repositories.
 */
@SpringBootApplication
public class LfrsApplication {

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(LfrsApplication.class, args);

        String activeProfile = context.getEnvironment().getProperty("spring.profiles.active", "");
        if (!activeProfile.contains("prod")) {
            org.example.lfrs_group_4_oop.database.DatabaseManager.initializeDatabase();
        }
    }
}