package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.DashboardSummaryDTO;
import com.megasupply.pos_backend.entity.Orders;
import com.megasupply.pos_backend.repo.OrdersRepo;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for DashboardService. A fake repository (Mockito) is used, so no database is needed.
 */
class DashboardServiceTest {

    private final OrdersRepo ordersRepo = mock(OrdersRepo.class);
    private final DashboardService service = new DashboardService(ordersRepo);

    private Orders order(LocalDate day, double amount, double profit) {
        Orders order = new Orders();
        order.setOrderDate(Date.from(day.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant()));
        order.setTotalAmount(amount);
        order.setTotalProfit(profit);
        return order;
    }

    private void givenOrders(List<Orders> orders) {
        when(ordersRepo.findInDateRange(any(Date.class), any(Date.class), any(Pageable.class))).thenReturn(orders);
        when(ordersRepo.sumAllProfit()).thenReturn(5000.0);
    }

    @Test
    void coversTheLast30DaysAndSumsEachDay() {
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        givenOrders(List.of(order(today, 1000, 200), order(today, 500, 100), order(today.minusDays(1), 300, 30)));

        DashboardSummaryDTO summary = service.getSummary(true);

        assertEquals(30, summary.getDaily().size());
        assertEquals(today.toString(), summary.getDaily().get(29).getDate());
        assertEquals(1500.0, summary.getDaily().get(29).getSales());
        assertEquals(300.0, summary.getDaily().get(28).getSales());
        assertEquals(1500.0, summary.getTodaySales());
    }

    @Test
    void administratorsGetTodaysProfitAndTheAllTimeProfit() {
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        givenOrders(List.of(order(today, 1000, 200), order(today, 500, 100), order(today.minusDays(1), 300, 30)));

        DashboardSummaryDTO summary = service.getSummary(true);

        assertEquals(300.0, summary.getTodayProfit().doubleValue()); // only today's orders
        assertEquals(5000.0, summary.getTotalProfit().doubleValue());
    }

    @Test
    void cashiersGetNoProfitFigures() {
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        givenOrders(List.of(order(today, 1000, 200)));

        DashboardSummaryDTO summary = service.getSummary(false);

        assertNull(summary.getTodayProfit());
        assertNull(summary.getTotalProfit());
        assertEquals(1000.0, summary.getTodaySales());
    }

    @Test
    void daysWithoutOrdersAreZero() {
        givenOrders(List.of());

        DashboardSummaryDTO summary = service.getSummary(true);

        assertEquals(30, summary.getDaily().size());
        assertEquals(0.0, summary.getTodaySales());
        assertEquals(0.0, summary.getDaily().get(0).getSales());
    }
}
