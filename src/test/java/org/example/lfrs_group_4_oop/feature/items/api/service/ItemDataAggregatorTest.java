package org.example.lfrs_group_4_oop.feature.items.api.service;

import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ItemDataAggregator} and {@link ItemDisplayDto}.
 */
public class ItemDataAggregatorTest {

    private CategoryRepository categoryRepository;
    private ItemDataAggregator aggregator;

    @BeforeEach
    public void setUp() {
        categoryRepository = mock(CategoryRepository.class);
        aggregator = new ItemDataAggregator(categoryRepository);
    }

    @Test
    public void testDtoDateFormatting() {
        LocalDateTime date = LocalDateTime.of(2026, 5, 15, 10, 0);
        ItemDisplayDto dto = new ItemDisplayDto.Builder()
                .id(1)
                .title("Title")
                .description("Desc")
                .imagePath(null)
                .categoryName("Cat")
                .status("FOUND")
                .location("Loc")
                .rawDate(date)
                .build();
        
        // Assert: Verify "May 15, 2026" formatting
        assertEquals("May 15, 2026", dto.getDisplayDate());
    }

    @Test
    public void testAggregateSingleItem() {
        Item item = new Item();
        item.setId(101);
        item.setDescription("Wallet");
        item.setCategoryId(1);
        item.setStatus("FOUND");
        item.setLocation("Library");
        item.setDateReported(LocalDateTime.of(2026, 5, 15, 0, 0));

        Category category = new Category(1, "Personal Items");
        when(categoryRepository.findById(1)).thenReturn(category);

        ItemDisplayDto dto = aggregator.aggregate(item);

        assertNotNull(dto);
        assertEquals(101, dto.getId());
        assertEquals("Wallet", dto.getDescription());
        assertEquals("Personal Items", dto.getCategoryName());
        assertEquals("May 15, 2026", dto.getDisplayDate());
    }

    @Test
    public void testAggregateList() {
        Item item1 = new Item();
        item1.setId(1);
        item1.setCategoryId(1);
        
        Item item2 = new Item();
        item2.setId(2);
        item2.setCategoryId(2);

        Category cat1 = new Category(1, "Electronics");
        Category cat2 = new Category(2, "Books");

        when(categoryRepository.findAll()).thenReturn(Arrays.asList(cat1, cat2));

        List<ItemDisplayDto> dtos = aggregator.aggregateList(Arrays.asList(item1, item2));

        assertEquals(2, dtos.size());
        assertEquals("Electronics", dtos.get(0).getCategoryName());
        assertEquals("Books", dtos.get(1).getCategoryName());
        
        // Verify repository optimization (findAll called once instead of findById N times)
        verify(categoryRepository, times(1)).findAll();
        verify(categoryRepository, never()).findById(anyInt());
    }
}
