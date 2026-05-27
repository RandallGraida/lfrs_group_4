package org.example.lfrs_group_4_oop;

import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot Application class for managing backend services and repositories.
 */
@SpringBootApplication
public class LfrsApplication {

    public static void main(String[] args) {
        org.springframework.context.ConfigurableApplicationContext context = 
                org.springframework.boot.SpringApplication.run(LfrsApplication.class, args);
        org.example.lfrs_group_4_oop.database.DatabaseManager.initializeDatabase(context);
    }
}
