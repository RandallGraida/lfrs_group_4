package org.example.lfrs_group_4_oop.feature.claims.api.persistence;

import org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager;
import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claimant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.*;

public class ClaimantDaoTest {

    private final ClaimantDao claimantDao = new ClaimantDao();

    @BeforeAll
    public static void initDb() {
        DatabaseManager.initializeDatabase();
    }

    @BeforeEach
    public void cleanUp() throws Exception {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = OFF;");
            stmt.execute("DELETE FROM claimants");
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
    }

    @Test
    public void testFindById_NonExistent_ReturnsNull() {
        assertNull(claimantDao.findById(9999));
    }

    @Test
    public void testFindByIdNumber_NonExistent_ReturnsNull() {
        assertNull(claimantDao.findByIdNumber("NON_EXISTENT_ID"));
    }

    @Test
    public void testSaveAndFindById() {
        Claimant claimant = new Claimant(null, "Alice", "ID123");
        claimantDao.save(claimant);
        assertNotNull(claimant.getId());

        Claimant found = claimantDao.findById(claimant.getId());
        assertNotNull(found);
        assertEquals("Alice", found.getName());
    }

    @Test
    public void testFindByIdNumber() {
        claimantDao.save(new Claimant(null, "Bob", "ID999"));
        Claimant found = claimantDao.findByIdNumber("ID999");
        assertNotNull(found);
        assertEquals("Bob", found.getName());
    }
}
