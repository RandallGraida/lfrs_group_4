package org.example.lfrs_group_4_oop.feature.claims.api.persistence;

import org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claim;
import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claimant;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryDao;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemDao;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ClaimDaoTest {

    private final ClaimDao claimDao = new ClaimDao();
    private final ItemDao itemDao = new ItemDao();
    private final ClaimantDao claimantDao = new ClaimantDao();
    private final CategoryDao categoryDao = new CategoryDao();

    private Integer testItemId;
    private Integer testClaimantId;

    @BeforeAll
    public static void initDb() {
        DatabaseManager.initializeDatabase();
    }

    @BeforeEach
    public void setUp() throws Exception {
        // Clear tables in correct order due to FK constraints
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM claims");
            stmt.execute("DELETE FROM items");
            stmt.execute("DELETE FROM claimants");
            stmt.execute("DELETE FROM categories");
        }

        // Create Category
        Category category = new Category(null, "Test Category");
        categoryDao.save(category);

        // Create Item
        Item item = new Item();
        item.setTitle("Test Title");
        item.setDescription("Test Item");
        item.setStatus("Found");
        item.setLocation("Test Location");
        item.setCategoryId(category.getId());
        item.setDateReported(LocalDateTime.now());
        itemDao.save(item);
        testItemId = item.getId();

        // Create Claimant
        Claimant claimant = new Claimant(null, "Test Claimant", "ID123");
        claimantDao.save(claimant);
        testClaimantId = claimant.getId();
    }

    @Test
    public void testSaveAndFindById() {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Claim claim = new Claim(null, testItemId, testClaimantId, now);
        claimDao.save(claim);
        assertNotNull(claim.getId());

        Claim found = claimDao.findById(claim.getId());
        assertNotNull(found);
        assertEquals(testItemId, found.getItemId());
        assertEquals(testClaimantId, found.getClaimantId());
        assertEquals(now, found.getClaimDate());
    }

    @Test
    public void testFindByItemId() {
        claimDao.save(new Claim(null, testItemId, testClaimantId, LocalDateTime.now()));
        
        // Create second claimant for same item
        Claimant claimant2 = new Claimant(null, "Test Claimant 2", "ID456");
        claimantDao.save(claimant2);
        
        claimDao.save(new Claim(null, testItemId, claimant2.getId(), LocalDateTime.now()));

        List<Claim> results = claimDao.findByItemId(testItemId);
        assertEquals(2, results.size());
    }
}
