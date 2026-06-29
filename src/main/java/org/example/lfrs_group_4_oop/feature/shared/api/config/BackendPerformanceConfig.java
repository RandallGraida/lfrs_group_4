package org.example.lfrs_group_4_oop.feature.shared.api.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Backend performance features shared by REST controllers and services.
 */
@Configuration
@EnableCaching
@EnableAsync
public class BackendPerformanceConfig {

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("items", "itemCounts", "itemMetrics", "itemTrends", "categories");
    }

    @Bean(name = "backendReadExecutor")
    public Executor backendReadExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("backend-read-");
        executor.initialize();
        return executor;
    }
}
