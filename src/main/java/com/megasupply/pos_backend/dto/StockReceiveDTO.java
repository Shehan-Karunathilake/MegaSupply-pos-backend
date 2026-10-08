package com.megasupply.pos_backend.dto;

import lombok.Data;

/**
 * Request body for "new stock arrived": how many units to ADD to the current stock.
 */
@Data
public class StockReceiveDTO {
    private int quantity;
}
