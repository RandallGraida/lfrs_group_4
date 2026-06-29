package org.example.lfrs_group_4_oop.feature.items.api.persistence;

import org.example.lfrs_group_4_oop.feature.items.api.domain.ArchivedItem;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;

import java.time.LocalDateTime;
import java.util.List;

public interface ArchivedItemRepository {
    void archiveAndRemove(Item item, LocalDateTime archivedAt);
    void permanentlyDelete(Item item);
    List<ArchivedItem> findAll(int page, int size);
    long count();
}
