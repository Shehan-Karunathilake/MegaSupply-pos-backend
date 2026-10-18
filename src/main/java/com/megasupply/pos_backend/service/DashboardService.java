package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.DailySalesDTO;
import com.megasupply.pos_backend.dto.DashboardSummaryDTO;
import com.megasupply.pos_backend.entity.Orders;
import com.megasupply.pos_backend.repo.OrdersRepo;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Calculates the dashboard figures on the server, so the browser no longer has to download every order ever made.
 */
@Service
public class DashboardService {

    /** How many days the sales chart covers (today included). */
    private static final int DAYS = 30;

    private static final int MAX_ROWS = 5000;

    private final OrdersRepo ordersRepo;

    public DashboardService(OrdersRepo ordersRepo) {
        this.ordersRepo = ordersRepo;
    }

    /**
     * Builds today's figures and the sales of the last 30 days.
     *
     * @param includeProfit true for administrators; cashiers get no profit figures.
     * @return The dashboard summary.
     */
    public DashboardSummaryDTO getSummary(boolean includeProfit) {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);
        LocalDate first = today.minusDays(DAYS - 1L);

        Date start = Date.from(first.atStartOfDay(zone).toInstant());
        Date end = Date.from(today.plusDays(1).atStartOfDay(zone).toInstant()); // the end is NOT included
        List<Orders> recent = ordersRepo.findInDateRange(start, end, PageRequest.of(0, MAX_ROWS));

        // Start every day at 0, so the chart has a bar (or an empty slot) for each of the last 30 days
        Map<LocalDate, Double> salesByDay = new TreeMap<>();
        for (int i = 0; i < DAYS; i++) {
            salesByDay.put(first.plusDays(i), 0.0);
        }

        double todayProfit = 0.0;
        for (Orders order : recent) {
            if (order.getOrderDate() == null) {
                continue;
            }
            LocalDate day = Instant.ofEpochMilli(order.getOrderDate().getTime()).atZone(zone).toLocalDate();
            salesByDay.merge(day, order.getTotalAmount(), Double::sum);
            if (day.equals(today)) {
                todayProfit += order.getTotalProfit();
            }
        }

        List<DailySalesDTO> daily = salesByDay.entrySet().stream()
                .map(entry -> new DailySalesDTO(entry.getKey().toString(), round2(entry.getValue())))
                .toList();

        double todaySales = round2(salesByDay.get(today));

        Double allTimeProfit = ordersRepo.sumAllProfit();
        double totalProfit = allTimeProfit == null ? 0.0 : allTimeProfit;

        return new DashboardSummaryDTO(
                todaySales,
                includeProfit ? round2(todayProfit) : null,
                includeProfit ? round2(totalProfit) : null,
                daily
        );
    }

    /** Rounds a money value to 2 decimal places. */
    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
