package org.example.lfrs_group_4_oop.feature.reporting.api.controller;
import org.example.lfrs_group_4_oop.feature.reporting.api.service.ReportService;

import org.example.lfrs_group_4_oop.feature.reporting.api.dto.TrendMetrics;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/reports")
public class ReportApiController {

    private final ReportService reportService;
    private final Executor backendReadExecutor;

    public ReportApiController(ReportService reportService,
                               @Qualifier("backendReadExecutor") Executor backendReadExecutor) {
        this.reportService = reportService;
        this.backendReadExecutor = backendReadExecutor;
    }

    @GetMapping("/trends")
    public CompletableFuture<ResponseEntity<TrendMetrics>> getTrends(@RequestParam(required = false) Integer reporterId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return ResponseEntity.ok(reportService.calculateTrends(reporterId));
            } catch (Exception _) {
                return ResponseEntity.badRequest().build();
            }
        }, getReadExecutor());
    }

    private Executor getReadExecutor() {
        return backendReadExecutor != null
                ? backendReadExecutor
                : CompletableFuture.delayedExecutor(0, TimeUnit.MILLISECONDS);
    }
}
