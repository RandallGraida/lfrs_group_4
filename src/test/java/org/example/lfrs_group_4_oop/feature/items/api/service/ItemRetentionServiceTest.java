package org.example.lfrs_group_4_oop.feature.items.api.service;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ArchivedItemRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ItemRetentionServiceTest {
    @Test
    void archivesHighValueAndDeletesNonHighValueCandidates() {
        ItemRepository items = mock(ItemRepository.class);
        ArchivedItemRepository archive = mock(ArchivedItemRepository.class);
        Item high = item(1, true);
        Item low = item(2, false);
        when(items.findRetentionCandidates(any(), eq(100))).thenReturn(List.of(high, low));
        Clock clock = Clock.fixed(Instant.parse("2026-06-25T00:00:00Z"), ZoneOffset.UTC);
        ItemRetentionService service = new ItemRetentionService(items, archive, clock, true, 100);

        ItemRetentionService.RetentionResult result = service.processEligibleItems();

        assertEquals(1, result.archived());
        assertEquals(1, result.deleted());
        assertEquals(0, result.failed());
        verify(archive).archiveAndRemove(eq(high), any());
        verify(archive).permanentlyDelete(low);
        verify(items).findRetentionCandidates(
                eq(java.time.LocalDateTime.of(2021, 6, 25, 0, 0)), eq(100));
    }

    @Test
    void disabledScheduledRunDoesNothing() {
        ItemRepository items = mock(ItemRepository.class);
        ItemRetentionService service = new ItemRetentionService(
                items, mock(ArchivedItemRepository.class), Clock.systemUTC(), false, 100);

        assertEquals(new ItemRetentionService.RetentionResult(0, 0, 0), service.runScheduledCleanup());
        verifyNoInteractions(items);
    }

    private Item item(int id, boolean highValue) {
        Item item = new Item();
        item.setId(id);
        item.setHighValue(highValue);
        return item;
    }
}
