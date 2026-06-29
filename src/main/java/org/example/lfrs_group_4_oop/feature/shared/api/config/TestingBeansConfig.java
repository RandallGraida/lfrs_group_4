package org.example.lfrs_group_4_oop.feature.shared.api.config;

import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ArchivedItemRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.example.lfrs_group_4_oop.feature.items.api.service.ItemDataAggregator;
import org.example.lfrs_group_4_oop.feature.items.api.service.ItemMatcherService;
import org.example.lfrs_group_4_oop.feature.reporting.api.service.ReportService;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;

@Configuration(proxyBeanMethods = false)
@Profile("test")
public class TestingBeansConfig {

    @Bean
    public UserModel userModel() {
        return Mockito.mock(UserModel.class);
    }

    @Bean
    public ReportService reportService() {
        return Mockito.mock(ReportService.class);
    }

    @Bean
    public ItemRepository itemRepository() {
        return Mockito.mock(ItemRepository.class);
    }

    @Bean
    public CategoryRepository categoryRepository() {
        return Mockito.mock(CategoryRepository.class);
    }

    @Bean
    public ItemModel itemModel() {
        return Mockito.mock(ItemModel.class);
    }

    @Bean
    public ItemMatcherService matcherService() {
        return Mockito.mock(ItemMatcherService.class);
    }

    @Bean
    public ItemDataAggregator itemDataAggregator() {
        return Mockito.mock(ItemDataAggregator.class);
    }

    @Bean
    public ArchivedItemRepository archivedItemRepository() {
        return Mockito.mock(ArchivedItemRepository.class);
    }

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("itemTrends");
    }
}
