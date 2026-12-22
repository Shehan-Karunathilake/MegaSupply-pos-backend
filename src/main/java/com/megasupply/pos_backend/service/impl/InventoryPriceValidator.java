package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.exception.BadRequestException;

/** Validate on inventory writes only. Cashier read models intentionally mask the cost. */
final class InventoryPriceValidator {
    private InventoryPriceValidator() {}

    static void validate(double buyingPrice, double sellingPrice) {
        requirePrice("Buying price", buyingPrice);
        requirePrice("Selling price", sellingPrice);
    }

    private static void requirePrice(String field, double amount) {
        if (!Double.isFinite(amount) || amount < 0.01) {
            throw new BadRequestException(field + " must be at least Rs. 0.01.");
        }
    }
}
