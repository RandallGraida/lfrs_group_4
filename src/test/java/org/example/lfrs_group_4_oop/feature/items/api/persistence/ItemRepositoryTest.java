package org.example.lfrs_group_4_oop.feature.items.api.persistence;

import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemDao;
import org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ItemRepositoryTest {

    private final ItemRepository itemRepository = new ItemDao();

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
    public void testFindById_NonExistent_ReturnsNull() {
        assertNull(itemRepository.findById(999999));
    }

    @Test
    public void testRepositoryContract() {
        Item item = new Item();
        item.setTitle("Test Title");
        item.setDescription("Wallet");
        item.setStatus("Found");
        item.setDateReported(LocalDateTime.now());
        
        itemRepository.save(item);
        assertNotNull(item.getId());

        Item found = itemRepository.findById(item.getId());
        assertEquals("Wallet", found.getDescription());

        List<Item> searchResults = itemRepository.searchByDescription("Wall");
        assertFalse(searchResults.isEmpty());
        assertEquals(item.getId(), searchResults.get(0).getId());

        itemRepository.updateStatus(item.getId(), "Claimed");
        assertEquals("Claimed", itemRepository.findById(item.getId()).getStatus());

        List<Item> byStatus = itemRepository.findByStatus("Claimed");
        assertEquals(1, byStatus.size());

        itemRepository.delete(item.getId());
        assertNull(itemRepository.findById(item.getId()));
    }
}
