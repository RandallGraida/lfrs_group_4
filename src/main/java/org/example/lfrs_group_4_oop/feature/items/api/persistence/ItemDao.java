package org.example.lfrs_group_4_oop.feature.items.api.persistence;

import org.example.lfrs_group_4_oop.shared.persistence.support.BaseDao;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemSearchCriteria;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.MonthlyStatusCount;
import org.example.lfrs_group_4_oop.feature.items.api.dto.PaginatedResponse;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.shared.api.exception.DatabaseException;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

/**
 * Data Access Object (DAO) implementation for the {@link ItemRepository}.
 * This class provides SQLite-specific database operations for {@link Item} entities.
 * It handles the creation, retrieval, updating, and deletion of lost and found items,
 * along with robust mapping between JDBC {@link ResultSet} and Java objects.
 *
 * Thread Safety: The methods use local {@link Connection} objects retrieved via the 
 * {@link BaseDao#getConnection()} method, making individual method invocations thread-safe.
 */
@Repository
public class ItemDao extends BaseDao implements ItemRepository {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private static final String BASE_SELECT = "SELECT items.id, items.title, items.description, items.image_path, " +
            "items.date_reported, items.status, items.location, items.category_id, items.reporter_id, " +
            "items.is_high_value, users.name AS reporter_name FROM items LEFT JOIN users ON items.reporter_id = users.id";

    /**
     * Persists a new {@link Item} to the database.
     * If the insertion is successful, the auto-generated database ID is retrieved 
     * and populated back into the provided {@link Item} object.
     *
     * @param item the {@link Item} entity to save; must not be null.
     * @throws DatabaseException if a database access error occurs or the SQL execution fails.
     */
    @Override
    @CacheEvict(cacheNames = {"items", "itemCounts", "itemMetrics", "itemTrends"}, allEntries = true)
    public void save(Item item) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            Item saved = org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.post("/api/items", item, Item.class);
            if (saved != null) {
                item.setId(saved.getId());
            }
            return;
        }
        String sql = "INSERT INTO items (title, description, image_path, date_reported, status, location, category_id, reporter_id, is_high_value) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, item.getTitle());
            pstmt.setString(2, item.getDescription());
            pstmt.setString(3, item.getImagePath());
            if (isPostgres(conn)) {
                pstmt.setTimestamp(4, java.sql.Timestamp.valueOf(item.getDateReported()));
            } else {
                pstmt.setString(4, item.getDateReported().format(formatter));
            }
            pstmt.setString(5, item.getStatus());
            pstmt.setString(6, item.getLocation());
            pstmt.setObject(7, item.getCategoryId());
            pstmt.setObject(8, item.getReporterId());
            pstmt.setObject(9, item.getHighValue());
            pstmt.executeUpdate();

            // Retrieve and assign the auto-generated primary key
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    item.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error saving item: " + e.getMessage(), e);
        }
    }

    /**
     * Updates an existing {@link Item} record in the database.
     * The item is identified by its primary key {@code id}. All fields (except the ID) 
     * will be overwritten with the values present in the provided object.
     *
     * @param item the {@link Item} entity containing updated values; must have a valid ID.
     * @throws DatabaseException if a database access error occurs during the update.
     */
    @Override
    @CacheEvict(cacheNames = {"items", "itemCounts", "itemMetrics", "itemTrends"}, allEntries = true)
    public void update(Item item) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.put("/api/items", item, Item.class);
            return;
        }
        String sql = "UPDATE items SET title = ?, description = ?, image_path = ?, date_reported = ?, status = ?, location = ?, category_id = ?, reporter_id = ?, is_high_value = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, item.getTitle());
            pstmt.setString(2, item.getDescription());
            pstmt.setString(3, item.getImagePath());
            if (isPostgres(conn)) {
                pstmt.setTimestamp(4, java.sql.Timestamp.valueOf(item.getDateReported()));
            } else {
                pstmt.setString(4, item.getDateReported().format(formatter));
            }
            pstmt.setString(5, item.getStatus());
            pstmt.setString(6, item.getLocation());
            pstmt.setObject(7, item.getCategoryId());
            pstmt.setObject(8, item.getReporterId());
            pstmt.setObject(9, item.getHighValue());
            pstmt.setInt(10, item.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating item: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes an {@link Item} from the database by its ID.
     * This code is primarily for testing purposes as hard deletion
     * is generally avoided in production environments in favor of soft deletion.
     *
     * @param id the unique identifier of the item to delete.
     * @throws DatabaseException if an error occurs while executing the delete query.
     */
    @Override
    @CacheEvict(cacheNames = {"items", "itemCounts", "itemMetrics", "itemTrends"}, allEntries = true)
    public void delete(Integer id) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            return;
        }
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting item: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves an {@link Item} by its unique identifier.
     *
     * @param id the primary key of the item to find.
     * @return the {@link Item} if found, or {@code null} if no record matches the given ID.
     * @throws DatabaseException if a data access error occurs during the lookup.
     */
    @Override
    @Cacheable(cacheNames = "items", key = "'id:' + #id", unless = "#result == null")
    public Item findById(Integer id) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            return org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.get("/api/items/" + id, Item.class);
        }
        String sql = BASE_SELECT + " WHERE items.id = ?";
        List<Item> results = executeQuery(sql, id);
        return results.isEmpty() ? null : results.getFirst();
    }

    /**
     * Retrieves all recorded items from the database.
     *
     * @return a list of all {@link Item} objects. Returns an empty list if the table is empty.
     * @throws DatabaseException if an error occurs while reading the records.
     */
    @Override
    public List<Item> findAll() {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            return org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.getList("/api/items", Item.class);
        }
        return executeQuery(BASE_SELECT + " ORDER BY items.date_reported DESC, items.id DESC");
    }

    /**
     * Searches for items whose description partially matches the provided keyword.
     * The search is case-insensitive (dependent on SQLite's LIKE behavior) and 
     * surrounds the keyword with SQL wildcards ({@code %keyword%}).
     *
     * @param keyword the substring to search for within the item descriptions.
     * @return a list of matching {@link Item} records.
     * @throws DatabaseException if a database access error occurs during the search.
     */
    @Override
    public List<Item> searchByDescription(String keyword) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            String encoded = java.net.URLEncoder.encode(keyword, java.nio.charset.StandardCharsets.UTF_8);
            return org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.getList("/api/items?keyword=" + encoded, Item.class);
        }
        String sql = BASE_SELECT + " WHERE LOWER(items.description) LIKE ?";
        return executeQuery(sql, toContainsPattern(keyword));
    }

    /**
     * Retrieves items filtered strictly by their current status (e.g., "Lost", "Found", "Claimed").
     *
     * @param status the exact status string to match.
     * @return a list of {@link Item} objects that match the specified status.
     * @throws DatabaseException if an error occurs executing the query.
     */
    @Override
    public List<Item> findByStatus(String status) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            return org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.getList("/api/items?status=" + status, Item.class);
        }
        String sql = BASE_SELECT + " WHERE items.status = ?";
        return executeQuery(sql, status);
    }

    /**
     * Executes a dynamic multi-parameter search against the items table.
     * This method dynamically constructs an SQL query based on the presence of the provided parameters.
     * Parameters that are {@code null} or empty (in the case of Strings) are ignored, effectively applying
     * an unconstrained filter for that specific dimension.
     *
     * @param keyword    a substring search parameter for the description field.
     * @param status     an exact match parameter for the status field. "All" or blank values are ignored.
     * @param categoryId an exact match parameter for the associated category ID.
     * @param year       a year filter to match against the item's reported date.
     * @param month      a month filter (1-12) to match against the item's reported date.
     * @param reporterId an exact match parameter to limit results to a specific user's reports.
     * @return a filtered list of {@link Item} objects meeting all provided criteria.
     * @throws DatabaseException if a database access error occurs during dynamic query construction or execution.
     */
    @Override
    public List<Item> searchWithFilters(String keyword, String status, Integer categoryId, Integer year, Integer month, Integer reporterId) {
        return searchWithFilters(new ItemSearchCriteria(keyword, status, categoryId, year, month, reporterId, null));
    }

    @Override
    public List<Item> searchWithFilters(ItemSearchCriteria criteria) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            return org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.getList(
                    buildItemQueryPath(criteria, null, null),
                    Item.class);
        }
        QueryParts queryParts = buildFilterClause(criteria);
        String sql = BASE_SELECT + queryParts.whereClause() + " ORDER BY items.date_reported DESC, items.id DESC";
        return executeQuery(sql, queryParts.params().toArray());
    }

    @Override
    public List<Item> searchWithFilters(ItemSearchCriteria criteria, int page, int size) {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, Math.min(size, 100));
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            PaginatedResponse<Item> response = HttpClientUtils.getPaginated(
                    buildItemQueryPath(criteria, safePage, safeSize),
                    Item.class);
            return response.items();
        }
        int offset = (safePage - 1) * safeSize;
        QueryParts queryParts = buildFilterClause(criteria);
        List<Object> params = new ArrayList<>(queryParts.params());
        params.add(safeSize);
        params.add(offset);
        String sql = BASE_SELECT + queryParts.whereClause()
                + " ORDER BY items.date_reported DESC, items.id DESC LIMIT ? OFFSET ?";
        return executeQuery(sql, params.toArray());
    }

    @Override
    @Cacheable(cacheNames = "itemCounts", key = "#criteria == null ? 'all' : #criteria.toString()")
    public long countWithFilters(ItemSearchCriteria criteria) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            PaginatedResponse<Item> response = HttpClientUtils.getPaginated(
                    buildItemQueryPath(criteria, 1, 1),
                    Item.class);
            return response.totalItems();
        }
        QueryParts queryParts = buildFilterClause(criteria);
        String sql = "SELECT COUNT(*) FROM items" + queryParts.whereClause();
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            List<Object> params = queryParts.params();
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error counting filtered items: " + e.getMessage(), e);
        }
    }

    @Override
    @Cacheable(cacheNames = "itemMetrics", key = "#criteria == null ? 'all' : #criteria.toString()")
    public DashboardMetrics countMetricsWithFilters(ItemSearchCriteria criteria) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            return HttpClientUtils.get(buildDashboardMetricsQueryPath(criteria), DashboardMetrics.class);
        }

        QueryParts queryParts = buildFilterClause(criteria);
        String sql = "SELECT items.status, COUNT(*) AS count FROM items"
                + queryParts.whereClause()
                + " GROUP BY items.status";
        long total = 0L;
        long lost = 0L;
        long found = 0L;
        long claimed = 0L;

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            List<Object> params = queryParts.params();
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getString("status");
                    long count = rs.getLong("count");
                    total += count;
                    if ("Lost".equalsIgnoreCase(status)) {
                        lost += count;
                    } else if ("Found".equalsIgnoreCase(status)) {
                        found += count;
                    } else if ("Claimed".equalsIgnoreCase(status)) {
                        claimed += count;
                    }
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error counting dashboard metrics: " + e.getMessage(), e);
        }

        return new DashboardMetrics(total, lost, found, claimed, found);
    }

    /**
     * Executes a query and maps the results to a list of Items.
     */
    private List<Item> executeQuery(String sql, Object... params) {
        List<Item> items = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error executing query: " + e.getMessage(), e);
        }
        return items;
    }

    /**
     * Updates only the status field of a specific item.
     * This is a lightweight, targeted update operation used primarily by administrators 
     * during the claim workflow or when a lost item is found.
     *
     * @param id     the primary key of the item to update.
     * @param status the new status to apply (e.g., "Claimed").
     * @throws DatabaseException if an error occurs executing the update query.
     */
    @Override
    @CacheEvict(cacheNames = {"items", "itemCounts", "itemMetrics", "itemTrends"}, allEntries = true)
    public void updateStatus(Integer id, String status) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.put(
                    "/api/items/" + id + "/status",
                    java.util.Map.of("status", status),
                    Item.class);
            return;
        }
        String sql = "UPDATE items SET status = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating item status: " + e.getMessage(), e);
        }
    }

    /**
     * Helper method to map the current row of a {@link ResultSet} to an {@link Item} entity.
     * This method encapsulates the column-to-field mapping logic and properly handles
     * nullable foreign key primitives (like category_id and reporter_id) to avoid 
     * unintentional assignment of '0' when the database field is actually NULL.
     *
     * @param rs the {@link ResultSet} pointing to the current row.
     * @return a fully populated {@link Item} instance.
     * @throws SQLException if a column label is not valid or a database access error occurs.
     */
    private Item mapResultSetToItem(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setId(rs.getInt("id"));
        item.setTitle(rs.getString("title"));
        item.setDescription(rs.getString("description"));
        item.setImagePath(rs.getString("image_path"));
        
        java.sql.Timestamp ts = rs.getTimestamp("date_reported");
        if (ts != null) {
            item.setDateReported(ts.toLocalDateTime());
        }
        
        item.setStatus(rs.getString("status"));
        item.setLocation(rs.getString("location"));
        item.setHighValue(rs.getObject("is_high_value", Boolean.class));

        // Handle primitive wrappers for potentially null foreign keys
        int categoryId = rs.getInt("category_id");
        if (!rs.wasNull()) {
            item.setCategoryId(categoryId);
        }

        int reporterId = rs.getInt("reporter_id");
        if (!rs.wasNull()) {
            item.setReporterId(reporterId);
        }

        try {
            item.setReporterName(rs.getString("reporter_name"));
        } catch (SQLException e) {
            // Ignore if column doesn't exist (e.g. in some raw queries during tests)
        }

        return item;
    }

    @Override
    @CacheEvict(cacheNames = {"items", "itemCounts", "itemMetrics", "itemTrends"}, allEntries = true)
    public void updateHighValue(Integer id, boolean highValue) {
        if (HttpClientUtils.isHttpMode()) {
            HttpClientUtils.put("/api/items/" + id + "/classification",
                    java.util.Map.of("highValue", highValue), Item.class);
            return;
        }
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(
                     "UPDATE items SET is_high_value = ? WHERE id = ? AND status = 'Lost'")) {
            statement.setBoolean(1, highValue);
            statement.setInt(2, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error updating item classification: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Item> findRetentionCandidates(LocalDateTime cutoff, int limit) {
        if (HttpClientUtils.isHttpMode()) {
            return List.of();
        }
        String sql = BASE_SELECT
                + " WHERE items.status = 'Lost' AND items.is_high_value IS NOT NULL"
                + " AND items.date_reported <= ? ORDER BY items.date_reported, items.id LIMIT ?";
        try (Connection conn = getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {
            if (isPostgres(conn)) {
                statement.setTimestamp(1, Timestamp.valueOf(cutoff));
            } else {
                statement.setString(1, cutoff.format(formatter));
            }
            statement.setInt(2, Math.max(1, limit));
            List<Item> items = new ArrayList<>();
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            throw new DatabaseException("Error finding retention candidates: " + e.getMessage(), e);
        }
    }

    @Override
    @Cacheable(cacheNames = "itemTrends", key = "#currentMonthKey + ':' + #previousMonthKey + ':' + (#reporterId == null ? 'all' : #reporterId)")
    public List<MonthlyStatusCount> getMonthlyStatusCounts(
            String currentMonthKey, String previousMonthKey, Integer reporterId) {
        if (org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.isHttpMode()) {
            List<Item> items = searchWithFilters(null, null, null, null, null, reporterId);
            List<MonthlyStatusCount> counts = new ArrayList<>();

            counts.add(new MonthlyStatusCount(currentMonthKey, "Lost", countForMonthAndStatus(items, currentMonthKey, "Lost")));
            counts.add(new MonthlyStatusCount(currentMonthKey, "Found", countForMonthAndStatus(items, currentMonthKey, "Found")));
            counts.add(new MonthlyStatusCount(currentMonthKey, "Claimed", countForMonthAndStatus(items, currentMonthKey, "Claimed")));

            counts.add(new MonthlyStatusCount(previousMonthKey, "Lost", countForMonthAndStatus(items, previousMonthKey, "Lost")));
            counts.add(new MonthlyStatusCount(previousMonthKey, "Found", countForMonthAndStatus(items, previousMonthKey, "Found")));
            counts.add(new MonthlyStatusCount(previousMonthKey, "Claimed", countForMonthAndStatus(items, previousMonthKey, "Claimed")));

            return counts;
        }
        boolean isPg = isPostgres();
        String dateFunc = isPg ? "to_char(date_reported, 'YYYY-MM')" : "strftime('%Y-%m', date_reported)";
        StringBuilder sql = new StringBuilder(
                "SELECT " + dateFunc + " AS month_key, status, COUNT(*) AS count " +
                "FROM items WHERE " + dateFunc + " IN (?, ?)");
        List<Object> params = new ArrayList<>();
        params.add(currentMonthKey);
        params.add(previousMonthKey);

        if (reporterId != null) {
            sql.append(" AND reporter_id = ?");
            params.add(reporterId);
        }
        sql.append(" GROUP BY month_key, status");

        List<MonthlyStatusCount> results = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new MonthlyStatusCount(
                             rs.getString("month_key"),
                             rs.getString("status"),
                             rs.getLong("count")));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException(
                    "Error fetching monthly status counts: " + e.getMessage(), e);
        }
        return results;
    }

    private long countForMonthAndStatus(List<Item> items, String monthKey, String status) {
        return items.stream()
                .filter(i -> status.equalsIgnoreCase(i.getStatus()))
                .filter(i -> i.getDateReported() != null && matchMonthKey(i.getDateReported(), monthKey))
                .count();
    }

    private boolean matchMonthKey(LocalDateTime date, String monthKey) {
        String formatted = date.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        return formatted.equals(monthKey);
    }

    private QueryParts buildFilterClause(ItemSearchCriteria criteria) {
        StringBuilder sql = new StringBuilder(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (criteria == null) {
            return new QueryParts(sql.toString(), params);
        }

        if (criteria.keyword() != null && !criteria.keyword().isBlank()) {
            sql.append(" AND (LOWER(items.title) LIKE ? OR LOWER(items.description) LIKE ? OR LOWER(items.location) LIKE ?)");
            String keywordPattern = toContainsPattern(criteria.keyword());
            params.add(keywordPattern);
            params.add(keywordPattern);
            params.add(keywordPattern);
        }
        if (criteria.status() != null && !criteria.status().equals("All") && !criteria.status().isBlank()) {
            sql.append(" AND items.status = ?");
            params.add(criteria.status());
        }
        if (criteria.categoryId() != null) {
            sql.append(" AND items.category_id = ?");
            params.add(criteria.categoryId());
        }
        if (criteria.reporterId() != null) {
            sql.append(" AND items.reporter_id = ?");
            params.add(criteria.reporterId());
        }
        if (criteria.location() != null
                && !criteria.location().isBlank()
                && !"All Locations".equalsIgnoreCase(criteria.location())) {
            sql.append(" AND LOWER(items.location) LIKE ?");
            params.add(criteria.location().trim().toLowerCase(Locale.ROOT) + "%");
        }

        if (criteria.year() != null) {
            DateRange dateRange = buildDateRange(criteria.year(), criteria.month());
            if (dateRange != null) {
                sql.append(" AND items.date_reported >= ? AND items.date_reported < ?");
                if (isPostgres()) {
                    params.add(java.sql.Timestamp.valueOf(dateRange.start()));
                    params.add(java.sql.Timestamp.valueOf(dateRange.end()));
                } else {
                    params.add(dateRange.start().format(formatter));
                    params.add(dateRange.end().format(formatter));
                }
            }
        } else if (criteria.month() != null) {
            if (criteria.month() < 1 || criteria.month() > 12) {
                throw new DatabaseException("Month filter must be between 1 and 12.");
            }
            if (isPostgres()) {
                sql.append(" AND EXTRACT(MONTH FROM items.date_reported) = ?");
            } else {
                sql.append(" AND CAST(strftime('%m', items.date_reported) AS INTEGER) = ?");
            }
            params.add(criteria.month());
        }

        return new QueryParts(sql.toString(), params);
    }

    private String buildItemQueryPath(ItemSearchCriteria criteria, Integer page, Integer size) {
        StringBuilder query = new StringBuilder("/api/items");
        List<String> params = new ArrayList<>();
        if (criteria != null) {
            addParam(params, "keyword", criteria.keyword());
            addParam(params, "status", normalizeStatus(criteria.status()));
            addParam(params, "categoryId", criteria.categoryId());
            addParam(params, "year", criteria.year());
            addParam(params, "month", criteria.month());
            addParam(params, "reporterId", criteria.reporterId());
            addParam(params, "location", normalizeLocation(criteria.location()));
        }
        addParam(params, "page", page);
        addParam(params, "size", size);
        if (!params.isEmpty()) {
            query.append("?").append(String.join("&", params));
        }
        return query.toString();
    }

    private String buildDashboardMetricsQueryPath(ItemSearchCriteria criteria) {
        StringBuilder query = new StringBuilder("/api/items/dashboard-metrics");
        List<String> params = new ArrayList<>();
        if (criteria != null) {
            addParam(params, "keyword", criteria.keyword());
            addParam(params, "status", normalizeStatus(criteria.status()));
            addParam(params, "categoryId", criteria.categoryId());
            addParam(params, "year", criteria.year());
            addParam(params, "month", criteria.month());
            addParam(params, "reporterId", criteria.reporterId());
            addParam(params, "location", normalizeLocation(criteria.location()));
        }
        if (!params.isEmpty()) {
            query.append("?").append(String.join("&", params));
        }
        return query.toString();
    }

    private void addParam(List<String> params, String key, Object value) {
        if (value == null) {
            return;
        }
        String text = value.toString();
        if (text.isBlank()) {
            return;
        }
        params.add(key + "=" + URLEncoder.encode(text, StandardCharsets.UTF_8));
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank() || "All".equalsIgnoreCase(status)) {
            return null;
        }
        return status;
    }

    private String normalizeLocation(String location) {
        if (location == null || location.isBlank() || "All Locations".equalsIgnoreCase(location)) {
            return null;
        }
        return location;
    }

    private String toContainsPattern(String value) {
        return "%" + (value == null ? "" : value.trim().toLowerCase(Locale.ROOT)) + "%";
    }

    private DateRange buildDateRange(Integer year, Integer month) {
        if (year == null) {
            return null;
        }
        if (month != null && (month < 1 || month > 12)) {
            throw new DatabaseException("Month filter must be between 1 and 12.");
        }

        LocalDateTime start = month == null
                ? LocalDateTime.of(year, 1, 1, 0, 0)
                : YearMonth.of(year, month).atDay(1).atStartOfDay();
        LocalDateTime end = month == null ? start.plusYears(1) : start.plusMonths(1);
        return new DateRange(start, end);
    }

    private record QueryParts(String whereClause, List<Object> params) {}

    private record DateRange(LocalDateTime start, LocalDateTime end) {}

    private boolean isPostgres(Connection conn) {
        try {
            return conn.getMetaData().getDatabaseProductName().equalsIgnoreCase("PostgreSQL");
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean isPostgres() {
        try (Connection conn = getConnection()) {
            return conn.getMetaData().getDatabaseProductName().equalsIgnoreCase("PostgreSQL");
        } catch (SQLException e) {
            return false;
        }
    }
}
