package org.example.lfrs_group_4_oop.feature.items.api.persistence;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemSearchCriteria;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.MonthlyStatusCount;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Adapter that maps ItemRepository calls to JpaItemRepository and EntityManager.
 * Annotated with @Primary to resolve ambiguity in the Spring context.
 */
@Component
@Primary
@Transactional
public class JpaItemRepositoryAdapter implements ItemRepository {

    private final JpaItemRepository jpaRepository;
    private final DataSource dataSource;

    @PersistenceContext
    private EntityManager entityManager;

    public JpaItemRepositoryAdapter(JpaItemRepository jpaRepository, DataSource dataSource) {
        this.jpaRepository = jpaRepository;
        this.dataSource = dataSource;
    }

    @Override
    @CacheEvict(cacheNames = {"items", "itemCounts", "itemMetrics", "itemTrends"}, allEntries = true)
    public void save(Item item) {
        Item saved = jpaRepository.save(item);
        item.setId(saved.getId());
    }

    @Override
    @CacheEvict(cacheNames = {"items", "itemCounts", "itemMetrics", "itemTrends"}, allEntries = true)
    public void update(Item item) {
        jpaRepository.save(item);
    }

    @Override
    @CacheEvict(cacheNames = {"items", "itemCounts", "itemMetrics", "itemTrends"}, allEntries = true)
    public void delete(Integer id) {
        jpaRepository.deleteById(id);
    }

    @Override
    @Cacheable(cacheNames = "items", key = "'id:' + #id", unless = "#result == null")
    public Item findById(Integer id) {
        Item item = jpaRepository.findById(id).orElse(null);
        if (item != null && item.getReporterId() != null) {
            // Lazy load reporter name using join or single query
            Query q = entityManager.createNativeQuery("SELECT name FROM users WHERE id = :id");
            q.setParameter("id", item.getReporterId());
            List<?> names = q.getResultList();
            if (!names.isEmpty()) {
                item.setReporterName(names.get(0).toString());
            }
        }
        return item;
    }

    @Override
    public List<Item> findAll() {
        List<Item> items = jpaRepository.findAll();
        populateReporterNames(items);
        return items;
    }

    @Override
    public List<Item> searchByDescription(String keyword) {
        ItemSearchCriteria criteria = new ItemSearchCriteria(keyword, null, null, null, null, null, null);
        return searchWithFilters(criteria);
    }

    @Override
    public List<Item> findByStatus(String status) {
        List<Item> items = jpaRepository.findByStatus(status);
        populateReporterNames(items);
        return items;
    }

    @Override
    public List<Item> searchWithFilters(String keyword, String status, Integer categoryId, Integer year, Integer month, Integer reporterId) {
        ItemSearchCriteria criteria = new ItemSearchCriteria(keyword, status, categoryId, year, month, reporterId, null);
        return searchWithFilters(criteria);
    }

    @Override
    public List<Item> searchWithFilters(ItemSearchCriteria criteria) {
        StringBuilder jpql = new StringBuilder("SELECT i FROM Item i WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        buildFilterJpql(criteria, jpql, params);
        jpql.append(" ORDER BY i.dateReported DESC, i.id DESC");

        TypedQuery<Item> query = entityManager.createQuery(jpql.toString(), Item.class);
        params.forEach(query::setParameter);
        List<Item> items = query.getResultList();
        populateReporterNames(items);
        return items;
    }

    @Override
    public List<Item> searchWithFilters(ItemSearchCriteria criteria, int page, int size) {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, Math.min(size, 100));
        int offset = (safePage - 1) * safeSize;

        StringBuilder jpql = new StringBuilder("SELECT i FROM Item i WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        buildFilterJpql(criteria, jpql, params);
        jpql.append(" ORDER BY i.dateReported DESC, i.id DESC");

        TypedQuery<Item> query = entityManager.createQuery(jpql.toString(), Item.class);
        params.forEach(query::setParameter);
        query.setFirstResult(offset);
        query.setMaxResults(safeSize);

        List<Item> items = query.getResultList();
        populateReporterNames(items);
        return items;
    }

    @Override
    @Cacheable(cacheNames = "itemCounts", key = "#criteria == null ? 'all' : #criteria.toString()")
    public long countWithFilters(ItemSearchCriteria criteria) {
        StringBuilder jpql = new StringBuilder("SELECT COUNT(i) FROM Item i WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        buildFilterJpql(criteria, jpql, params);

        TypedQuery<Long> query = entityManager.createQuery(jpql.toString(), Long.class);
        params.forEach(query::setParameter);
        return query.getSingleResult();
    }

    @Override
    @Cacheable(cacheNames = "itemMetrics", key = "#criteria == null ? 'all' : #criteria.toString()")
    public DashboardMetrics countMetricsWithFilters(ItemSearchCriteria criteria) {
        StringBuilder jpql = new StringBuilder("SELECT i.status, COUNT(i) FROM Item i WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        buildFilterJpql(criteria, jpql, params);
        jpql.append(" GROUP BY i.status");

        Query query = entityManager.createQuery(jpql.toString());
        params.forEach(query::setParameter);

        long total = 0L;
        long lost = 0L;
        long found = 0L;
        long claimed = 0L;

        List<?> results = query.getResultList();
        for (Object res : results) {
            Object[] row = (Object[]) res;
            String status = (String) row[0];
            long count = (Long) row[1];
            total += count;
            if ("Lost".equalsIgnoreCase(status)) {
                lost += count;
            } else if ("Found".equalsIgnoreCase(status)) {
                found += count;
            } else if ("Claimed".equalsIgnoreCase(status)) {
                claimed += count;
            }
        }

        return new DashboardMetrics(total, lost, found, claimed, found);
    }

    @Override
    @CacheEvict(cacheNames = {"items", "itemCounts", "itemMetrics", "itemTrends"}, allEntries = true)
    public void updateStatus(Integer id, String status) {
        jpaRepository.updateStatus(id, status);
    }

    @Override
    @CacheEvict(cacheNames = {"items", "itemCounts", "itemMetrics", "itemTrends"}, allEntries = true)
    public void updateHighValue(Integer id, boolean highValue) {
        jpaRepository.updateHighValue(id, highValue);
    }

    @Override
    public List<Item> findRetentionCandidates(LocalDateTime cutoff, int limit) {
        List<Item> items = jpaRepository.findRetentionCandidates(cutoff, limit);
        populateReporterNames(items);
        return items;
    }

    @Override
    @Cacheable(cacheNames = "itemTrends", key = "#currentMonthKey + ':' + #previousMonthKey + ':' + (#reporterId == null ? 'all' : #reporterId)")
    public List<MonthlyStatusCount> getMonthlyStatusCounts(String currentMonthKey, String previousMonthKey, Integer reporterId) {
        boolean isPg = isPostgres();
        String dateFunc = isPg ? "to_char(date_reported, 'YYYY-MM')" : "strftime('%Y-%m', date_reported)";
        
        StringBuilder sql = new StringBuilder(
                "SELECT " + dateFunc + " AS month_key, status, COUNT(*) AS count " +
                "FROM items WHERE " + dateFunc + " IN (:current, :previous)");
        
        if (reporterId != null) {
            sql.append(" AND reporter_id = :reporterId");
        }
        sql.append(" GROUP BY month_key, status");

        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter("current", currentMonthKey);
        query.setParameter("previous", previousMonthKey);
        if (reporterId != null) {
            query.setParameter("reporterId", reporterId);
        }

        List<?> rows = query.getResultList();
        List<MonthlyStatusCount> results = new ArrayList<>();
        for (Object rowObj : rows) {
            Object[] row = (Object[]) rowObj;
            results.add(new MonthlyStatusCount(
                    row[0].toString(),
                    row[1].toString(),
                    ((Number) row[2]).longValue()
            ));
        }
        return results;
    }

    private boolean isPostgres() {
        try (java.sql.Connection conn = dataSource.getConnection()) {
            return conn.getMetaData().getDatabaseProductName().toLowerCase().contains("postgresql");
        } catch (java.sql.SQLException e) {
            return false;
        }
    }

    private void buildFilterJpql(ItemSearchCriteria criteria, StringBuilder jpql, Map<String, Object> params) {
        if (criteria == null) {
            return;
        }

        if (criteria.keyword() != null && !criteria.keyword().isBlank()) {
            jpql.append(" AND (LOWER(i.title) LIKE :keyword OR LOWER(i.description) LIKE :keyword OR LOWER(i.location) LIKE :keyword)");
            params.put("keyword", "%" + criteria.keyword().toLowerCase().trim() + "%");
        }
        if (criteria.status() != null && !criteria.status().equals("All") && !criteria.status().isBlank()) {
            jpql.append(" AND i.status = :status");
            params.put("status", criteria.status());
        }
        if (criteria.categoryId() != null) {
            jpql.append(" AND i.categoryId = :categoryId");
            params.put("categoryId", criteria.categoryId());
        }
        if (criteria.reporterId() != null) {
            jpql.append(" AND i.reporterId = :reporterId");
            params.put("reporterId", criteria.reporterId());
        }
        if (criteria.location() != null
                && !criteria.location().isBlank()
                && !"All Locations".equalsIgnoreCase(criteria.location())) {
            jpql.append(" AND LOWER(i.location) LIKE :location");
            params.put("location", criteria.location().trim().toLowerCase() + "%");
        }

        if (criteria.year() != null) {
            LocalDateTime start;
            LocalDateTime end;
            if (criteria.month() != null) {
                start = LocalDateTime.of(criteria.year(), criteria.month(), 1, 0, 0);
                end = start.plusMonths(1);
            } else {
                start = LocalDateTime.of(criteria.year(), 1, 1, 0, 0);
                end = start.plusYears(1);
            }
            jpql.append(" AND i.dateReported >= :startDate AND i.dateReported < :endDate");
            params.put("startDate", start);
            params.put("endDate", end);
        } else if (criteria.month() != null) {
            jpql.append(" AND MONTH(i.dateReported) = :month");
            params.put("month", criteria.month());
        }
    }

    private void populateReporterNames(List<Item> items) {
        if (items.isEmpty()) return;
        Map<Integer, String> nameMap = new HashMap<>();
        for (Item item : items) {
            if (item.getReporterId() != null && !nameMap.containsKey(item.getReporterId())) {
                Query q = entityManager.createNativeQuery("SELECT name FROM users WHERE id = :id");
                q.setParameter("id", item.getReporterId());
                List<?> names = q.getResultList();
                if (!names.isEmpty()) {
                    nameMap.put(item.getReporterId(), names.get(0).toString());
                }
            }
            if (item.getReporterId() != null) {
                item.setReporterName(nameMap.get(item.getReporterId()));
            }
        }
    }
}
