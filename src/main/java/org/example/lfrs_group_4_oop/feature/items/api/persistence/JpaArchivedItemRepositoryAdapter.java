package org.example.lfrs_group_4_oop.feature.items.api.persistence;

import org.example.lfrs_group_4_oop.feature.items.api.domain.ArchivedItem;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Adapter that maps ArchivedItemRepository calls to JpaArchivedItemRepository and EntityManager.
 * Annotated with @Primary to resolve ambiguity in the Spring context.
 */
@Component
@Primary
@Transactional
public class JpaArchivedItemRepositoryAdapter implements ArchivedItemRepository {

    private final JpaArchivedItemRepository jpaRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public JpaArchivedItemRepositoryAdapter(JpaArchivedItemRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void archiveAndRemove(Item item, LocalDateTime archivedAt) {
        String insert = """
                INSERT INTO archived_items
                (original_item_id, title, description, image_path, date_reported, status, location,
                 category_name, reporter_name, is_high_value, archived_at)
                SELECT i.id, i.title, i.description, i.image_path, i.date_reported, i.status, i.location,
                       c.category_name, u.name, i.is_high_value, :archivedAt
                FROM items i LEFT JOIN categories c ON c.id=i.category_id
                LEFT JOIN users u ON u.id=i.reporter_id WHERE i.id=:itemId
                ON CONFLICT(original_item_id) DO NOTHING
                """;

        Query q = entityManager.createNativeQuery(insert);
        q.setParameter("archivedAt", archivedAt);
        q.setParameter("itemId", item.getId());
        q.executeUpdate();

        executeRemovalTransaction(item);
    }

    @Override
    public void permanentlyDelete(Item item) {
        executeRemovalTransaction(item);
    }

    private void executeRemovalTransaction(Item item) {
        entityManager.createNativeQuery("DELETE FROM claims WHERE item_id = :itemId")
                .setParameter("itemId", item.getId())
                .executeUpdate();

        entityManager.createNativeQuery("DELETE FROM items WHERE id = :itemId")
                .setParameter("itemId", item.getId())
                .executeUpdate();

        entityManager.createNativeQuery("DELETE FROM claimants WHERE id NOT IN (SELECT claimant_id FROM claims WHERE claimant_id IS NOT NULL)")
                .executeUpdate();
    }

    @Override
    public List<ArchivedItem> findAll(int page, int size) {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, Math.min(size, 100));
        int offset = (safePage - 1) * safeSize;

        TypedQuery<ArchivedItem> q = entityManager.createQuery("SELECT a FROM ArchivedItem a ORDER BY a.archivedAt DESC, a.id DESC", ArchivedItem.class);
        q.setFirstResult(offset);
        q.setMaxResults(safeSize);
        return q.getResultList();
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }
}
