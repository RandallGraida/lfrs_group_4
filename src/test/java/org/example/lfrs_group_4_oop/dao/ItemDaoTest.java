package org.example.lfrs_group_4_oop.dao;

import org.example.lfrs_group_4_oop.database.DatabaseManager;
import org.example.lfrs_group_4_oop.entity.Item;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ItemDaoTest {

    private final ItemDao itemDao = new ItemDao();

    @BeforeAll
    public static void initDb() {
        DatabaseManager.initializeDatabase();
    }

    @BeforeEach
    public void cleanUp() throws Exception {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = OFF;");
            stmt.execute("DELETE FROM items");
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
    }

    @Test
    public void testSaveAndFindById() {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Item item = new Item("Title", "Lost Wallet", "path/to/img", now, "Found", "Library", null, null);
        itemDao.save(item);
        assertNotNull(item.getId());

        Item found = itemDao.findById(item.getId());
        assertNotNull(found);
        assertEquals("Lost Wallet", found.getDescription());
        assertEquals("Found", found.getStatus());
        assertEquals(now, found.getDateReported());
    }

    @Test
    public void testSearchByDescription() {
        itemDao.save(new Item("Title", "Blue iPhone", null, LocalDateTime.now(), "Lost", "Cafe", null, null));
        itemDao.save(new Item("Title", "Red Umbrella", null, LocalDateTime.now(), "Found", "Park", null, null));

        List<Item> results = itemDao.searchByDescription("iPhone");
        assertEquals(1, results.size());
        assertEquals("Blue iPhone", results.get(0).getDescription());
    }

    @Test
    public void testFindByStatus() {
        itemDao.save(new Item("Title1", "Item 1", null, LocalDateTime.now(), "Lost", "Loc 1", null, null));
        itemDao.save(new Item("Title2", "Item 2", null, LocalDateTime.now(), "Found", "Loc 2", null, null));

        List<Item> lostItems = itemDao.findByStatus("Lost");
        assertEquals(1, lostItems.size());
    }

    @Test
    public void testUpdateStatus() {
        Item item = new Item("Title", "Generic Item", null, LocalDateTime.now(), "Found", "Loc", null, null);
        itemDao.save(item);

        itemDao.updateStatus(item.getId(), "Claimed");
        Item updated = itemDao.findById(item.getId());
        assertEquals("Claimed", updated.getStatus());
    }
}
