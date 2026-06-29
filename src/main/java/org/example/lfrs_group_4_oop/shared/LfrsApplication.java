package org.example.lfrs_group_4_oop.shared;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

/**
 * Spring Boot Application class for managing backend services and repositories.
 */
@SpringBootApplication(scanBasePackages = "org.example.lfrs_group_4_oop")
@org.springframework.data.jpa.repository.config.EnableJpaRepositories(basePackages = "org.example.lfrs_group_4_oop")
@org.springframework.boot.autoconfigure.domain.EntityScan(basePackages = "org.example.lfrs_group_4_oop")
@org.springframework.scheduling.annotation.EnableScheduling
public class LfrsApplication {

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(LfrsApplication.class, args);

        String activeProfile = context.getEnvironment().getProperty("spring.profiles.active", "");
        if (!activeProfile.contains("prod")) {
            org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager.initializeDatabase();
        }
    }
}
