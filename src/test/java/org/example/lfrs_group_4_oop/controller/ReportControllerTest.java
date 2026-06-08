package org.example.lfrs_group_4_oop.controller;

import org.example.lfrs_group_4_oop.dto.TrendMetrics;
import org.example.lfrs_group_4_oop.service.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Spring API testing for ReportController HTTP endpoints.
 */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:sqlite:src/main/java/org/example/lfrs_group_4_oop/database/lfrs.db",
    "spring.datasource.driver-class-name=org.sqlite.JDBC"
})
@AutoConfigureMockMvc
public class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportService reportService;

    @Test
    void testApiGetTrends_Success() throws Exception {
        org.example.lfrs_group_4_oop.dto.StatusTrend t1 = new org.example.lfrs_group_4_oop.dto.StatusTrend(10, 8, 25.0);
        org.example.lfrs_group_4_oop.dto.StatusTrend t2 = new org.example.lfrs_group_4_oop.dto.StatusTrend(5, 4, 25.0);
        org.example.lfrs_group_4_oop.dto.StatusTrend t3 = new org.example.lfrs_group_4_oop.dto.StatusTrend(3, 2, 50.0);
        org.example.lfrs_group_4_oop.dto.StatusTrend t4 = new org.example.lfrs_group_4_oop.dto.StatusTrend(2, 2, 0.0);
        org.example.lfrs_group_4_oop.dto.StatusTrend t5 = new org.example.lfrs_group_4_oop.dto.StatusTrend(1, 0, Double.NaN);
        TrendMetrics metrics = new TrendMetrics(t1, t2, t3, t4, t5);
        when(reportService.calculateTrends(1)).thenReturn(metrics);

        MvcResult result = mockMvc.perform(get("/api/reports/trends")
                .param("reporterId", "1"))
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lostTrend.currentCount").value(5))
                .andExpect(jsonPath("$.foundTrend.currentCount").value(3))
                .andExpect(jsonPath("$.lostTrend.percentageChange").value(25.0))
                .andExpect(jsonPath("$.foundTrend.percentageChange").value(50.0));

        verify(reportService, times(1)).calculateTrends(1);
    }

    @Test
    void testApiGetTrends_BadRequest() throws Exception {
        when(reportService.calculateTrends(any())).thenThrow(new RuntimeException("Calculation failed"));

        MvcResult result = mockMvc.perform(get("/api/reports/trends"))
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isBadRequest());
    }
}
