package org.example.lfrs_group_4_oop.shared;

import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claim;
import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claimant;
import org.example.lfrs_group_4_oop.feature.claims.api.persistence.JpaClaimRepository;
import org.example.lfrs_group_4_oop.feature.claims.api.persistence.JpaClaimantRepository;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.identity.api.persistence.JpaUserRepository;
import org.example.lfrs_group_4_oop.feature.items.api.domain.ArchivedItem;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.JpaArchivedItemRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.JpaCategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.JpaItemRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

/**
 * Spring Boot Application class for managing backend services and repositories.
 */
@SpringBootApplication(scanBasePackages = "org.example.lfrs_group_4_oop")
@org.springframework.data.jpa.repository.config.EnableJpaRepositories(basePackageClasses = {
        JpaUserRepository.class,
        JpaItemRepository.class,
        JpaCategoryRepository.class,
        JpaArchivedItemRepository.class,
        JpaClaimRepository.class,
        JpaClaimantRepository.class
})
@EntityScan(basePackageClasses = {
        User.class,
        Item.class,
        Category.class,
        ArchivedItem.class,
        Claim.class,
        Claimant.class
})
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
