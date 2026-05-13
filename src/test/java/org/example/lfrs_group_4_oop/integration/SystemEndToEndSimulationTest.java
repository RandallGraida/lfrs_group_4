package org.example.lfrs_group_4_oop.integration;

import org.example.lfrs_group_4_oop.dao.*;
import org.example.lfrs_group_4_oop.entity.*;
import org.example.lfrs_group_4_oop.model.*;
import org.example.lfrs_group_4_oop.repository.*;
import org.example.lfrs_group_4_oop.service.ItemMatcherService;
import org.example.lfrs_group_4_oop.database.DatabaseManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Simulated End-to-End Test for the Lost and Found Reporting System.
 * Exercises all backend layers from Persistence to Service logic.
 */
public class SystemEndToEndSimulationTest {

    private static UserRepository userRepository;
    private static ItemRepository itemRepository;
    private static CategoryRepository categoryRepository;
    private static ClaimantRepository claimantRepository;
    private static ClaimRepository claimRepository;

    private static UserModel userModel;
    private static ItemModel itemModel;
    private static ClaimModel claimModel;
    private static ItemMatcherService matcherService;

    @BeforeAll
    public static void setup() {
        System.out.println("\n=== Starting End-to-End System Simulation ===\n");
        DatabaseManager.initializeDatabase();

        // Initialize DAOs
        userRepository = new UserDao();
        itemRepository = new ItemDao();
        categoryRepository = new CategoryDao();
        claimantRepository = new ClaimantDao();
        claimRepository = new ClaimDao();

        // Initialize Models & Services
        userModel = new UserModel(userRepository);
        itemModel = new ItemModel(itemRepository, categoryRepository);
        claimModel = new ClaimModel(claimRepository, claimantRepository, itemRepository);
        matcherService = new ItemMatcherService(itemRepository);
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
