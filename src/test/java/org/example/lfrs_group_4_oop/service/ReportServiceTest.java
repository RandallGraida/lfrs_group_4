package org.example.lfrs_group_4_oop.service;

import org.example.lfrs_group_4_oop.dao.ItemDao;
import org.example.lfrs_group_4_oop.database.DatabaseManager;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.model.ItemModel;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ReportServiceTest {

    private static ItemRepository itemRepository;
    private static ReportService reportService;

    @BeforeAll
    public static void setup() {
        DatabaseManager.initializeDatabase();
        itemRepository = new ItemDao();
        reportService = new ReportService(itemRepository);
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
    public void testMetricsCalculation() {
        // Seed 2 Lost, 3 Found, 1 Claimed
        saveItem("Lost 1", ItemModel.STATUS_LOST);
        saveItem("Lost 2", ItemModel.STATUS_LOST);
        saveItem("Found 1", ItemModel.STATUS_FOUND);
        saveItem("Found 2", ItemModel.STATUS_FOUND);
        saveItem("Found 3", ItemModel.STATUS_FOUND);
        saveItem("Claimed 1", ItemModel.STATUS_CLAIMED);

        assertEquals(6, reportService.getTotalReports());
        assertEquals(2, reportService.getLostItemsCount());
        assertEquals(3, reportService.getFoundItemsCount());
        assertEquals(1, reportService.getClaimedItemsCount());
        assertEquals(3, reportService.getUnclaimedItemsCount());
    }

    private void saveItem(String desc, String status) {
        Item item = new Item();
        item.setTitle("Test Title");
        item.setDescription(desc);
        item.setStatus(status);
        item.setDateReported(LocalDateTime.now());
        itemRepository.save(item);
    }
}
