package org.example.lfrs_group_4_oop.entity;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class ItemTest {

    @Test
    public void testParameterizedConstructorAndGetters() {
        LocalDateTime now = LocalDateTime.now();
        Item item = new Item("Lost iPhone", "iPhone 13", "/path/to/img", now, "Lost", "Library", 1, 2);
        item.setId(1);
        
        assertEquals(1, item.getId());
        assertEquals("iPhone 13", item.getDescription());
        assertEquals("/path/to/img", item.getImagePath());
        assertEquals(now, item.getDateReported());
        assertEquals("Lost", item.getStatus());
        assertEquals("Library", item.getLocation());
        assertEquals(1, item.getCategoryId());
        assertEquals(2, item.getReporterId());
    }

    @Test
    public void testDefaultConstructorAndSetters() {
        Item item = new Item();
        LocalDateTime now = LocalDateTime.now();
        
        item.setId(10);
        item.setDescription("Keys");
        item.setImagePath(null);
        item.setDateReported(now);
        item.setStatus("Found");
        item.setLocation("Canteen");
        item.setCategoryId(3);
        item.setReporterId(4);

        assertEquals(10, item.getId());
        assertEquals("Keys", item.getDescription());
        assertNull(item.getImagePath());
        assertEquals(now, item.getDateReported());
        assertEquals("Found", item.getStatus());
        assertEquals("Canteen", item.getLocation());
        assertEquals(3, item.getCategoryId());
        assertEquals(4, item.getReporterId());
    }
}
