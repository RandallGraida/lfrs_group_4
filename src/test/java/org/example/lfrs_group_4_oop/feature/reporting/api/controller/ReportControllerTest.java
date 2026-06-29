package org.example.lfrs_group_4_oop.feature.reporting.api.controller;

import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.TrendMetrics;
import org.example.lfrs_group_4_oop.feature.reporting.api.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ReportControllerTest {

    @Test
    void testApiGetTrends_Success() throws Exception {
        TrendMetrics metrics = new TrendMetrics(
                new org.example.lfrs_group_4_oop.feature.reporting.api.dto.StatusTrend(10, 8, 25.0),
                new org.example.lfrs_group_4_oop.feature.reporting.api.dto.StatusTrend(5, 4, 25.0),
                new org.example.lfrs_group_4_oop.feature.reporting.api.dto.StatusTrend(3, 2, 50.0),
                new org.example.lfrs_group_4_oop.feature.reporting.api.dto.StatusTrend(2, 2, 0.0),
                new org.example.lfrs_group_4_oop.feature.reporting.api.dto.StatusTrend(1, 0, Double.NaN));

        TestReportService reportService = new TestReportService(metrics, null);
        ReportApiController controller = new ReportApiController(reportService, Runnable::run);

        CompletableFuture<ResponseEntity<TrendMetrics>> future = controller.getTrends(1);
        ResponseEntity<TrendMetrics> response = future.get();

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(5, response.getBody().lostTrend().currentCount());
        assertEquals(3, response.getBody().foundTrend().currentCount());
        assertEquals(25.0, response.getBody().lostTrend().percentageChange());
        assertEquals(50.0, response.getBody().foundTrend().percentageChange());
    }

    @Test
    void testApiGetTrends_BadRequest() throws Exception {
        TestReportService reportService = new TestReportService(null, new RuntimeException("Calculation failed"));
        ReportApiController controller = new ReportApiController(reportService, Runnable::run);

        CompletableFuture<ResponseEntity<TrendMetrics>> future = controller.getTrends(null);
        ResponseEntity<TrendMetrics> response = future.get();

        assertEquals(400, response.getStatusCode().value());
    }

    private static final class TestReportService extends ReportService {
        private final TrendMetrics trendMetrics;
        private final RuntimeException toThrow;

        private TestReportService(TrendMetrics trendMetrics, RuntimeException toThrow) {
            super((ItemRepository) null);
            this.trendMetrics = trendMetrics;
            this.toThrow = toThrow;
        }

        @Override
        public TrendMetrics calculateTrends(Integer reporterId) {
            if (toThrow != null) {
                throw toThrow;
            }
            return trendMetrics;
        }
    }
}
