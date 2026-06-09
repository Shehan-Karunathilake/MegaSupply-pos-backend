package com.megasupply.pos_backend.exception;

/**
 * Custom exception to be thrown when a requested resource (e.g., User, Item, Order)
 * is not found in the database.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}