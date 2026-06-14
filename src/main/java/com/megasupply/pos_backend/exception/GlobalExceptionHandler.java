package com.megasupply.pos_backend.exception;

import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Global exception handler that intercepts all exceptions thrown across the application
 * and formats them into a unified StandardResponse structure.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles specific cases where a resource is not found.
     * Maps to HTTP 404 Not Found.
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<StandardResponse> handleNotFoundException(NotFoundException ex) {
        return new ResponseEntity<>(
                new StandardResponse(404, "Not Found", ex.getMessage()),
                HttpStatus.NOT_FOUND
        );
    }

    /**
     * Acts as a safety net for any other unhandled exceptions in the application.
     * Logs the stack trace to the console and maps to HTTP 500 Internal Server Error.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<StandardResponse> handleGeneralException(Exception ex) {

        // 💡 Prints the hidden error to the IntelliJ console for debugging
        ex.printStackTrace();

        return new ResponseEntity<>(
                new StandardResponse(500, "Internal Server Error", "Something went wrong: " + ex.getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}