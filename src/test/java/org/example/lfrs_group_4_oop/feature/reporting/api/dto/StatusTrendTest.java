package org.example.lfrs_group_4_oop.feature.reporting.api.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for {@link StatusTrend#toDisplayString()} and {@link StatusTrend#getStyleClass()}.
 */
public class StatusTrendTest {

    @Test
    public void testPositiveChange() {
        StatusTrend trend = new StatusTrend(15, 10, 50.0);
        assertEquals("\u2191 50% (+5) vs last month", trend.toDisplayString());
        assertEquals("trend-up", trend.getStyleClass());
    }

    @Test
    public void testNegativeChange() {
        StatusTrend trend = new StatusTrend(5, 10, -50.0);
        assertEquals("\u2193 50% (-5) vs last month", trend.toDisplayString());
        assertEquals("trend-down", trend.getStyleClass());
    }

    @Test
    public void testNoChange() {
        StatusTrend trend = new StatusTrend(10, 10, 0.0);
        assertEquals("\u2014 No change (10)", trend.toDisplayString());
        assertEquals("trend-neutral", trend.getStyleClass());
    }

    @Test
    public void testNewItems() {
        StatusTrend trend = new StatusTrend(5, 0, Double.NaN);
        assertEquals("\u2191 New (5 this month)", trend.toDisplayString());
        assertEquals("trend-up", trend.getStyleClass());
    }

    @Test
    public void testNoData() {
        StatusTrend trend = new StatusTrend(0, 0, 0.0);
        assertEquals("\u2014 No data", trend.toDisplayString());
        assertEquals("trend-neutral", trend.getStyleClass());
    }

    @Test
    public void testRoundingUp() {
        // 33.33% should round to 33%, diff = +1
        StatusTrend trend = new StatusTrend(4, 3, 33.33);
        assertEquals("\u2191 33% (+1) vs last month", trend.toDisplayString());
    }

    @Test
    public void testRoundingDown() {
        // -66.67% should display as 67%, diff = -2
        StatusTrend trend = new StatusTrend(1, 3, -66.67);
        assertEquals("\u2193 67% (-2) vs last month", trend.toDisplayString());
    }
}
