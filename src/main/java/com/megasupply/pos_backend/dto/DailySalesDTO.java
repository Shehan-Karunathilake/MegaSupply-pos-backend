package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Sales for one day, as shown by one bar of the dashboard chart.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailySalesDTO {

    /** The day, as "YYYY-MM-DD". */
    private String date;

    /** The total sales of that day (Rs.). */
    private double sales;
}
