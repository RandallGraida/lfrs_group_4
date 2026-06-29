package org.example.lfrs_group_4_oop.feature.reporting.api.service;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;

import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemDao;
import org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.TrendMetrics;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.example.lfrs_group_4_oop.feature.shared.api.util.ConnectionModeService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

public class ReportServiceTest {

    private static ItemRepository itemRepository;
    private static ReportService reportService;

    @BeforeAll
    public static void setup() {
        ConnectionModeService.setOnlineMode(false);
        DatabaseManager.initializeDatabase();
        itemRepository = new ItemDao();
        reportService = new ReportService(itemRepository);
    }

    @BeforeEach
    public void cleanUp() throws Exception {
        ConnectionModeService.setOnlineMode(false);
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

    private void saveItemWithDate(String status, LocalDateTime date) {
        Item item = new Item();
        item.setTitle("Test Title");
        item.setDescription("Trend test item");
        item.setStatus(status);
        item.setDateReported(date);
        itemRepository.save(item);
    }

    @Test
    public void testCalculateTrends_withBothMonths() {
        YearMonth current = YearMonth.now();
        YearMonth previous = current.minusMonths(1);

        // Current month: 4 Lost, 2 Found
        saveItemWithDate(ItemModel.STATUS_LOST, current.atDay(1).atStartOfDay());
        saveItemWithDate(ItemModel.STATUS_LOST, current.atDay(5).atStartOfDay());
        saveItemWithDate(ItemModel.STATUS_LOST, current.atDay(10).atStartOfDay());
        saveItemWithDate(ItemModel.STATUS_LOST, current.atDay(15).atStartOfDay());
        saveItemWithDate(ItemModel.STATUS_FOUND, current.atDay(3).atStartOfDay());
        saveItemWithDate(ItemModel.STATUS_FOUND, current.atDay(8).atStartOfDay());

        // Previous month: 2 Lost, 4 Found
        saveItemWithDate(ItemModel.STATUS_LOST, previous.atDay(1).atStartOfDay());
        saveItemWithDate(ItemModel.STATUS_LOST, previous.atDay(10).atStartOfDay());
        saveItemWithDate(ItemModel.STATUS_FOUND, previous.atDay(5).atStartOfDay());
        saveItemWithDate(ItemModel.STATUS_FOUND, previous.atDay(8).atStartOfDay());
        saveItemWithDate(ItemModel.STATUS_FOUND, previous.atDay(12).atStartOfDay());
        saveItemWithDate(ItemModel.STATUS_FOUND, previous.atDay(20).atStartOfDay());

        TrendMetrics trends = reportService.calculateTrends(null);

        // Lost: 4 vs 2 = +100%
        assertEquals(100.0, trends.lostTrend().percentageChange(), 0.01);
        // Found: 2 vs 4 = -50%
        assertEquals(-50.0, trends.foundTrend().percentageChange(), 0.01);
        // Claimed: 0 vs 0 = 0 (no data)
        assertEquals(0.0, trends.claimedTrend().percentageChange(), 0.01);
        // Total: 6 vs 6 = 0%
        assertEquals(0.0, trends.totalTrend().percentageChange(), 0.01);
    }

    @Test
    public void testCalculateTrends_noPreviousMonth() {
        YearMonth current = YearMonth.now();
        saveItemWithDate(ItemModel.STATUS_LOST, current.atDay(5).atStartOfDay());

        TrendMetrics trends = reportService.calculateTrends(null);

        // Previous is 0, current is 1 -> NaN ("New")
        assertTrue(Double.isNaN(trends.lostTrend().percentageChange()));
        assertTrue(Double.isNaN(trends.totalTrend().percentageChange()));
    }

    @Test
    public void testCalculateTrends_noData() {
        TrendMetrics trends = reportService.calculateTrends(null);

        assertEquals(0.0, trends.totalTrend().percentageChange(), 0.01);
        assertEquals(0.0, trends.lostTrend().percentageChange(), 0.01);
        assertEquals(0, trends.totalTrend().currentCount());
        assertEquals(0, trends.totalTrend().previousCount());
    }
}
