package com.megasupply.pos_backend.exception;

/**
 * Thrown when a client sends data that breaks a business rule
 * (for example returning more items than were bought).
 * The GlobalExceptionHandler maps this to HTTP 400 Bad Request.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}