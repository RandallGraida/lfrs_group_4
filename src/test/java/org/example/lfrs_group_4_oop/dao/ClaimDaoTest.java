package org.example.lfrs_group_4_oop.dao;

import org.example.lfrs_group_4_oop.database.DatabaseManager;
import org.example.lfrs_group_4_oop.entity.Claim;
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

    @BeforeAll
    public static void initDb() {
        DatabaseManager.initializeDatabase();
    }

    @BeforeEach
    public void cleanUp() throws Exception {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM claims");
        }
    }

    @Test
    public void testSaveAndFindById() {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Claim claim = new Claim(null, 10, 20, now);
        claimDao.save(claim);
        assertNotNull(claim.getId());

        Claim found = claimDao.findById(claim.getId());
        assertNotNull(found);
        assertEquals(10, found.getItemId());
        assertEquals(20, found.getClaimantId());
        assertEquals(now, found.getClaimDate());
    }

    @Test
    public void testFindByItemId() {
        claimDao.save(new Claim(null, 1, 100, LocalDateTime.now()));
        claimDao.save(new Claim(null, 1, 101, LocalDateTime.now()));

        List<Claim> results = claimDao.findByItemId(1);
        assertEquals(2, results.size());
    }
}
