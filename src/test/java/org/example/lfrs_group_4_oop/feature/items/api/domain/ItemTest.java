package org.example.lfrs_group_4_oop.feature.items.api.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class ItemTest {

    @Test
    public void testDefaultConstructorAndSetters() {
        Item item = new Item();
        LocalDateTime now = LocalDateTime.now();
        
        item.setId(10);
        item.setTitle("Lost Keys");
        item.setDescription("Keys");
        item.setImagePath(null);
        item.setDateReported(now);
        item.setStatus("Found");
        item.setLocation("Canteen");
        item.setCategoryId(3);
        item.setReporterId(4);

        assertEquals(10, item.getId());
        assertEquals("Lost Keys", item.getTitle());
        assertEquals("Keys", item.getDescription());
        assertNull(item.getImagePath());
        assertEquals(now, item.getDateReported());
        assertEquals("Found", item.getStatus());
        assertEquals("Canteen", item.getLocation());
        assertEquals(3, item.getCategoryId());
        assertEquals(4, item.getReporterId());
    }
}
