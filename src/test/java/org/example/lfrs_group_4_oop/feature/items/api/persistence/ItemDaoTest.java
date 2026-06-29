package org.example.lfrs_group_4_oop.feature.items.api.persistence;

import org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemSearchCriteria;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.MonthlyStatusCount;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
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

    private Item createItem(String title, String desc, String img, LocalDateTime date, String status, String loc, Integer catId, Integer repId) {
        Item item = new Item();
        item.setTitle(title);
        item.setDescription(desc);
        item.setImagePath(img);
        item.setDateReported(date);
        item.setStatus(status);
        item.setLocation(loc);
        item.setCategoryId(catId);
        item.setReporterId(repId);
        return item;
    }

    @Test
    public void testSaveAndFindById() {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Item item = createItem("Title", "Lost Wallet", "path/to/img", now, "Found", "Library", null, null);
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
        itemDao.save(createItem("Title", "Blue iPhone", null, LocalDateTime.now(), "Lost", "Cafe", null, null));
        itemDao.save(createItem("Title", "Red Umbrella", null, LocalDateTime.now(), "Found", "Park", null, null));

        List<Item> results = itemDao.searchByDescription("iPhone");
        assertEquals(1, results.size());
        assertEquals("Blue iPhone", results.get(0).getDescription());

        List<Item> lowerCaseResults = itemDao.searchByDescription("iphone");
        assertEquals(1, lowerCaseResults.size());
        assertEquals("Blue iPhone", lowerCaseResults.get(0).getDescription());
    }

    @Test
    public void testSearchWithFiltersKeywordMatchesTitleDescriptionAndLocation() {
        itemDao.save(createItem("Blue iPhone", "Silver laptop", null, LocalDateTime.now(), "Found", "Cafeteria", null, null));
        itemDao.save(createItem("Plain Title", "Blue iPhone in red case", null, LocalDateTime.now(), "Found", "Parking Lot", null, null));
        itemDao.save(createItem("Plain Title", "Generic item", null, LocalDateTime.now(), "Found", "iPhone Counter", null, null));
        itemDao.save(createItem("Plain Title", "Generic item", null, LocalDateTime.now(), "Found", "Main Library", null, null));

        assertEquals(3, itemDao.searchWithFilters(new ItemSearchCriteria("iphone", null, null, null, null, null, null), 1, 10).size());
        assertEquals(3, itemDao.searchWithFilters(new ItemSearchCriteria("iPhone", null, null, null, null, null, null), 1, 10).size());
        assertEquals(3, itemDao.searchWithFilters(new ItemSearchCriteria("IPHONE", null, null, null, null, null, null), 1, 10).size());
        assertEquals(1, itemDao.searchWithFilters(new ItemSearchCriteria("Library", null, null, null, null, null, null), 1, 10).size());
    }

    @Test
    public void testSearchWithFiltersLocationMatchesCampusZone() {
        itemDao.save(createItem("Wallet", "Lost wallet", null, LocalDateTime.now(), "Lost", "Court", null, null));
        itemDao.save(createItem("Phone", "Found phone", null, LocalDateTime.now(), "Found", "Kubos and Leon Arcillas", null, null));
        itemDao.save(createItem("Bag", "Lost bag", null, LocalDateTime.now(), "Lost", "Court", null, null));

        ItemSearchCriteria criteria = new ItemSearchCriteria(null, "Lost", null, null, null, null, "court");
        List<Item> results = itemDao.searchWithFilters(criteria, 1, 10);

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(item -> "Lost".equals(item.getStatus())));
        assertTrue(results.stream().allMatch(item -> item.getLocation().startsWith("Court")));
    }

    @Test
    public void testSearchWithFiltersLocationSupportsBuildingFloorPrefix() {
        itemDao.save(createItem("ID", "Lost ID", null, LocalDateTime.now(), "Lost", "Building (Main Complex) - 1st Floor", null, null));
        itemDao.save(createItem("Notebook", "Lost notebook", null, LocalDateTime.now(), "Lost", "Building (Main Complex) - 3rd Floor", null, null));
        itemDao.save(createItem("Ball", "Found ball", null, LocalDateTime.now(), "Found", "Court", null, null));

        ItemSearchCriteria criteria = new ItemSearchCriteria(null, null, null, null, null, null, "Building (Main Complex)");
        List<Item> results = itemDao.searchWithFilters(criteria, 1, 10);

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(item -> item.getLocation().startsWith("Building (Main Complex)")));
    }

    @Test
    public void testFindByStatus() {
        itemDao.save(createItem("Title1", "Item 1", null, LocalDateTime.now(), "Lost", "Loc 1", null, null));
        itemDao.save(createItem("Title2", "Item 2", null, LocalDateTime.now(), "Found", "Loc 2", null, null));

        List<Item> lostItems = itemDao.findByStatus("Lost");
        assertEquals(1, lostItems.size());
    }

    @Test
    public void testUpdateStatus() {
        Item item = createItem("Title", "Generic Item", null, LocalDateTime.now(), "Found", "Loc", null, null);
        itemDao.save(item);

        itemDao.updateStatus(item.getId(), "Claimed");
        Item updated = itemDao.findById(item.getId());
        assertEquals("Claimed", updated.getStatus());
    }

    @Test
    public void testGetMonthlyStatusCounts() {
        YearMonth current = YearMonth.now();
        YearMonth previous = current.minusMonths(1);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM");
        String currentKey = current.format(fmt);
        String previousKey = previous.format(fmt);

        // Seed items: current month = 2 Lost, 1 Found; previous month = 1 Lost, 1 Found, 1 Claimed
        saveItemWithDate("Lost", current.atDay(5).atStartOfDay());
        saveItemWithDate("Lost", current.atDay(10).atStartOfDay());
        saveItemWithDate("Found", current.atDay(15).atStartOfDay());
        saveItemWithDate("Lost", previous.atDay(5).atStartOfDay());
        saveItemWithDate("Found", previous.atDay(10).atStartOfDay());
        saveItemWithDate("Claimed", previous.atDay(20).atStartOfDay());

        List<MonthlyStatusCount> results = itemDao.getMonthlyStatusCounts(currentKey, previousKey, null);
        assertFalse(results.isEmpty());

        // Convert to a lookup for easy assertions
        Map<String, Map<String, Long>> lookup = results.stream()
                .collect(Collectors.groupingBy(
                        MonthlyStatusCount::monthKey,
                        Collectors.toMap(MonthlyStatusCount::status, MonthlyStatusCount::count)));

        // Current month: 2 Lost, 1 Found, 0 Claimed
        assertEquals(2L, lookup.get(currentKey).get("Lost"));
        assertEquals(1L, lookup.get(currentKey).get("Found"));
        assertNull(lookup.get(currentKey).get("Claimed"));

        // Previous month: 1 Lost, 1 Found, 1 Claimed
        assertEquals(1L, lookup.get(previousKey).get("Lost"));
        assertEquals(1L, lookup.get(previousKey).get("Found"));
        assertEquals(1L, lookup.get(previousKey).get("Claimed"));
    }

    @Test
    public void testPaginatedSearchWithTotalCount() {
        saveItemWithDate("Lost", LocalDateTime.of(2026, 5, 1, 10, 0));
        saveItemWithDate("Lost", LocalDateTime.of(2026, 5, 2, 10, 0));
        saveItemWithDate("Lost", LocalDateTime.of(2026, 5, 3, 10, 0));
        saveItemWithDate("Found", LocalDateTime.of(2026, 5, 4, 10, 0));

        ItemSearchCriteria criteria = new ItemSearchCriteria(null, "Lost", null, 2026, 5, null, null);

        List<Item> firstPage = itemDao.searchWithFilters(criteria, 1, 2);
        List<Item> secondPage = itemDao.searchWithFilters(criteria, 2, 2);
        long total = itemDao.countWithFilters(criteria);

        assertEquals(2, firstPage.size());
        assertEquals(1, secondPage.size());
        assertEquals(3L, total);
        assertTrue(firstPage.get(0).getDateReported().isAfter(firstPage.get(1).getDateReported()));
    }

    @Test
    public void testCountWithFiltersKeywordIsCaseInsensitive() {
        itemDao.save(createItem("Blue iPhone", "Lost phone", null, LocalDateTime.now(), "Lost", "Library", null, null));
        itemDao.save(createItem("Wallet", "Leather wallet", null, LocalDateTime.now(), "Found", "Court", null, null));

        long total = itemDao.countWithFilters(new ItemSearchCriteria("iphone", null, null, null, null, null, null));

        assertEquals(1L, total);
    }

    @Test
    public void testCountMetricsWithFilters_NoStatus_ReturnsGroupedCounts() {
        saveItemWithDate("Lost", LocalDateTime.of(2026, 5, 1, 10, 0));
        saveItemWithDate("Lost", LocalDateTime.of(2026, 5, 2, 10, 0));
        saveItemWithDate("Found", LocalDateTime.of(2026, 5, 3, 10, 0));
        saveItemWithDate("Claimed", LocalDateTime.of(2026, 5, 4, 10, 0));

        DashboardMetrics metrics = itemDao.countMetricsWithFilters(
                new ItemSearchCriteria(null, null, null, null, null, null, null));

        assertEquals(4L, metrics.total());
        assertEquals(2L, metrics.lost());
        assertEquals(1L, metrics.found());
        assertEquals(1L, metrics.claimed());
        assertEquals(1L, metrics.unclaimed());
    }

    @Test
    public void testCountMetricsWithFilters_StatusLost_OnlyCountsLostRows() {
        saveItemWithDate("Lost", LocalDateTime.of(2026, 5, 1, 10, 0));
        saveItemWithDate("Lost", LocalDateTime.of(2026, 5, 2, 10, 0));
        saveItemWithDate("Found", LocalDateTime.of(2026, 5, 3, 10, 0));
        saveItemWithDate("Claimed", LocalDateTime.of(2026, 5, 4, 10, 0));

        DashboardMetrics metrics = itemDao.countMetricsWithFilters(
                new ItemSearchCriteria(null, "Lost", null, null, null, null, null));

        assertEquals(2L, metrics.total());
        assertEquals(2L, metrics.lost());
        assertEquals(0L, metrics.found());
        assertEquals(0L, metrics.claimed());
        assertEquals(0L, metrics.unclaimed());
    }

    @Test
    public void testCountMetricsWithFilters_RespectsLocation() {
        itemDao.save(createItem("Wallet", "Lost wallet", null, LocalDateTime.of(2026, 5, 1, 10, 0), "Lost", "Court", null, null));
        itemDao.save(createItem("Phone", "Found phone", null, LocalDateTime.of(2026, 5, 2, 10, 0), "Found", "Court", null, null));
        itemDao.save(createItem("Bag", "Lost bag", null, LocalDateTime.of(2026, 5, 3, 10, 0), "Lost", "Kubos and Leon Arcillas", null, null));

        DashboardMetrics metrics = itemDao.countMetricsWithFilters(
                new ItemSearchCriteria(null, null, null, null, null, null, "Court"));

        assertEquals(2L, metrics.total());
        assertEquals(1L, metrics.lost());
        assertEquals(1L, metrics.found());
        assertEquals(0L, metrics.claimed());
        assertEquals(1L, metrics.unclaimed());
    }

    @Test
    public void testCountMetricsWithFiltersKeywordIsCaseInsensitive() {
        itemDao.save(createItem("Blue iPhone", "Lost phone", null, LocalDateTime.of(2026, 5, 1, 10, 0), "Lost", "Library", null, null));
        itemDao.save(createItem("Wallet", "Leather wallet", null, LocalDateTime.of(2026, 5, 2, 10, 0), "Found", "Court", null, null));

        DashboardMetrics metrics = itemDao.countMetricsWithFilters(
                new ItemSearchCriteria("iphone", null, null, null, null, null, null));

        assertEquals(1L, metrics.total());
        assertEquals(1L, metrics.lost());
        assertEquals(0L, metrics.found());
        assertEquals(0L, metrics.claimed());
        assertEquals(0L, metrics.unclaimed());
    }

    @Test
    public void testCountMetricsWithFilters_RespectsCategoryDateAndReporter() {
        seedMetricFilterReferences();
        itemDao.save(createItem(
                "Phone",
                "Blue phone",
                null,
                LocalDateTime.of(2026, 5, 1, 10, 0),
                "Lost",
                "Library",
                101,
                201));
        itemDao.save(createItem(
                "Wallet",
                "Blue wallet",
                null,
                LocalDateTime.of(2026, 5, 2, 10, 0),
                "Found",
                "Canteen",
                101,
                201));
        itemDao.save(createItem(
                "Keys",
                "Blue keys",
                null,
                LocalDateTime.of(2026, 6, 1, 10, 0),
                "Lost",
                "Gym",
                101,
                201));
        itemDao.save(createItem(
                "Umbrella",
                "Blue umbrella",
                null,
                LocalDateTime.of(2026, 5, 1, 10, 0),
                "Lost",
                "Hall",
                102,
                201));
        itemDao.save(createItem(
                "Bag",
                "Blue bag",
                null,
                LocalDateTime.of(2026, 5, 1, 10, 0),
                "Lost",
                "Lab",
                101,
                202));

        DashboardMetrics metrics = itemDao.countMetricsWithFilters(
                new ItemSearchCriteria("Blue", null, 101, 2026, 5, 201, null));

        assertEquals(2L, metrics.total());
        assertEquals(1L, metrics.lost());
        assertEquals(1L, metrics.found());
        assertEquals(0L, metrics.claimed());
        assertEquals(1L, metrics.unclaimed());
    }

    private void saveItemWithDate(String status, LocalDateTime date) {
        Item item = createItem("Title", "Test item", null, date, status, "TestLoc", null, null);
        itemDao.save(item);
    }

    private void seedMetricFilterReferences() {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO categories (id, category_name) VALUES (101, 'Metrics Category A') ON CONFLICT (id) DO NOTHING;");
            stmt.execute("INSERT INTO categories (id, category_name) VALUES (102, 'Metrics Category B') ON CONFLICT (id) DO NOTHING;");
            stmt.execute("INSERT INTO users (id, name, email, password, role) VALUES (201, 'Metrics User A', 'metrics-a@example.com', 'pw', 'Standard User') ON CONFLICT (id) DO NOTHING;");
            stmt.execute("INSERT INTO users (id, name, email, password, role) VALUES (202, 'Metrics User B', 'metrics-b@example.com', 'pw', 'Standard User') ON CONFLICT (id) DO NOTHING;");
        } catch (Exception e) {
            throw new AssertionError("Failed to seed metric filter references", e);
        }
    }
}
