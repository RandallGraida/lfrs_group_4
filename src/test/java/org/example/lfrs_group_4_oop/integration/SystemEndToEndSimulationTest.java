package org.example.lfrs_group_4_oop.integration;
import org.example.lfrs_group_4_oop.feature.claims.api.model.ClaimModel;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;
import org.example.lfrs_group_4_oop.feature.items.api.service.ItemMatcherService;

import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claim;
import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claimant;
import org.example.lfrs_group_4_oop.feature.claims.api.persistence.ClaimRepository;
import org.example.lfrs_group_4_oop.feature.claims.api.persistence.ClaimantRepository;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.identity.api.persistence.UserRepository;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Simulated End-to-End Test for the Lost and Found Reporting System.
 * Exercises all backend layers from Persistence to Service logic.
 */
@org.springframework.boot.test.context.SpringBootTest(classes = org.example.lfrs_group_4_oop.shared.LfrsApplication.class, properties = {
    "spring.datasource.url=jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db",
    "spring.datasource.driver-class-name=org.sqlite.JDBC"
})
@Tag("regression")
public class SystemEndToEndSimulationTest {

    @org.springframework.beans.factory.annotation.Autowired
    private UserRepository userRepository;
    @org.springframework.beans.factory.annotation.Autowired
    private ItemRepository itemRepository;
    @org.springframework.beans.factory.annotation.Autowired
    private CategoryRepository categoryRepository;
    @org.springframework.beans.factory.annotation.Autowired
    private ClaimantRepository claimantRepository;
    @org.springframework.beans.factory.annotation.Autowired
    private ClaimRepository claimRepository;

    @org.springframework.beans.factory.annotation.Autowired
    private UserModel userModel;
    @org.springframework.beans.factory.annotation.Autowired
    private ItemModel itemModel;
    @org.springframework.beans.factory.annotation.Autowired
    private ClaimModel claimModel;
    @org.springframework.beans.factory.annotation.Autowired
    private ItemMatcherService matcherService;

    @org.junit.jupiter.api.BeforeEach
    public void setup() {
        System.out.println("\n=== Starting End-to-End System Simulation ===\n");
        DatabaseManager.initializeDatabase();
    }

    @Test
    public void runFullSystemSimulation() {
        System.out.println("[Step 1] User Signup & Authentication");
        String testEmail = "e2e_user_" + System.currentTimeMillis() + "@test.com";
        User newUser = new User(null, "E2E Test User", testEmail, "testPass123", UserModel.ROLE_USER);
        userModel.registerUser(newUser);
        
        User authenticatedUser = userModel.authenticate(testEmail);
        assertNotNull(authenticatedUser);
        System.out.println("  - User registered and authenticated: " + authenticatedUser.getName());

        System.out.println("[Step 1.5] User Profile Update");
        authenticatedUser.setStudentNo("STUDENT-E2E-001");
        authenticatedUser.setProgram("BSCS");
        authenticatedUser.setSection("CS4A");
        userModel.updateProfile(authenticatedUser);

        User profileUpdatedUser = userRepository.findById(authenticatedUser.getId());
        assertEquals("STUDENT-E2E-001", profileUpdatedUser.getStudentNo());
        assertEquals("BSCS", profileUpdatedUser.getProgram());
        System.out.println("  - User profile updated and verified in database.");

        System.out.println("[Step 2] Category Configuration");
        String categoryName = "Electronics-E2E-" + System.currentTimeMillis();
        Category electronics = new Category(null, categoryName);
        categoryRepository.save(electronics);
        assertNotNull(electronics.getId());
        System.out.println("  - '" + categoryName + "' category created with ID: " + electronics.getId());

        System.out.println("[Step 3] Reporting a Found Item");
        Item foundItem = new Item();
        foundItem.setTitle("Found iPhone");
        foundItem.setDescription("Blue iPhone 13 Pro");
        foundItem.setLocation("Main Library");
        foundItem.setStatus(ItemModel.STATUS_FOUND);
        foundItem.setCategoryId(electronics.getId());
        foundItem.setReporterId(authenticatedUser.getId());
        foundItem.setDateReported(LocalDateTime.now());
        
        itemModel.registerItem(foundItem);
        assertNotNull(foundItem.getId());
        System.out.println("  - Found item reported: " + foundItem.getDescription() + " (ID: " + foundItem.getId() + ")");

        System.out.println("[Step 4] Reporting a Lost Item & Automated Matching");
        Item lostItem = new Item();
        lostItem.setTitle("Lost iPhone");
        lostItem.setDescription("Lost Blue iPhone");
        lostItem.setStatus(ItemModel.STATUS_LOST);
        lostItem.setCategoryId(electronics.getId());
        lostItem.setDateReported(LocalDateTime.now());
        itemRepository.save(lostItem);

        List<Item> matches = matcherService.findMatches(lostItem);
        assertFalse(matches.isEmpty(), "System should have found a match.");
        System.out.println("  - Match Found! Suggested Item ID: " + matches.get(0).getId());

        System.out.println("[Step 5] Processing a Claim");
        Claimant claimant = new Claimant(null, "John Doe", "ID-999-E2E");
        Claim claim = new Claim();
        
        claimModel.processClaim(foundItem, claimant, claim);
        
        System.out.println("  - Claim processed successfully.");
        System.out.println("  - Claimant saved with ID: " + claimant.getId());
        System.out.println("  - Claim record created with ID: " + claim.getId());

        System.out.println("[Step 6] Final System State Verification");
        Item updatedItem = itemRepository.findById(foundItem.getId());
        assertEquals(ItemModel.STATUS_CLAIMED, updatedItem.getStatus());
        System.out.println("  - Final Item Status: " + updatedItem.getStatus() + " (Verified)");

        System.out.println("[Step 7] Searching and Filtering Verification");
        List<Item> searchResults = itemRepository.searchByDescription("iPhone");
        assertTrue(searchResults.size() >= 1, "Should find at least one iPhone");
        
        // Simulate ItemController's client-side filtering
        List<Item> filtered = searchResults.stream()
                .filter(item -> item.getCategoryId().equals(electronics.getId()))
                .filter(item -> item.getStatus().equalsIgnoreCase(ItemModel.STATUS_CLAIMED))
                .collect(java.util.stream.Collectors.toList());
        
        assertFalse(filtered.isEmpty(), "Filtered results should not be empty");
        System.out.println("  - Search and advanced filtering verified.");

        System.out.println("\n=== Simulation Completed Successfully ===\n");
    }
}
