package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Everything the dashboard needs about sales, calculated on the server.
 * The profit figures are null for cashiers (only administrators may see profit).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryDTO {

    /** Today's total sales (Rs.). */
    private double todaySales;

    /** Today's profit (Rs.). Null for cashiers. */
    private Double todayProfit;

    /** The profit of every order ever made (Rs.). Null for cashiers. */
    private Double totalProfit;

    /** One entry per day for the last 30 days (days without sales are 0), oldest first. */
    private List<DailySalesDTO> daily;
}
