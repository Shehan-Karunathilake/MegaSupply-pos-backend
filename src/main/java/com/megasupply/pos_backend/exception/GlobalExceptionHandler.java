package com.megasupply.pos_backend.exception;

import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException; // 💡 IMPORT THIS for RBAC error handling
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Global exception handler that intercepts all exceptions thrown across the application.
 * Centralizes error handling to ensure a unified and predictable StandardResponse structure
 * for all API clients, improving frontend debugging and user experience.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 💡 NEW: Handles cases where an authenticated user attempts to access a resource or endpoint
     * without the required role-based permissions (e.g., a Cashier trying to delete an item).
     * Maps to HTTP 403 Forbidden.
     *
     * @param ex The intercepted AccessDeniedException thrown by @PreAuthorize.
     * @return ResponseEntity containing a unified access denied message.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<StandardResponse> handleAccessDeniedException(AccessDeniedException ex) {
        return new ResponseEntity<>(
                new StandardResponse(403, "Forbidden", "Access Denied: You do not have the required administrative privileges to perform this action!"),
                HttpStatus.FORBIDDEN
        );
    }

    /**
     * Handles business-rule violations caused by the client's input (e.g. an invalid return quantity).
     * Maps to HTTP 400 Bad Request. The human-readable reason is returned in the 'message' field.
     *
     * @param ex The intercepted BadRequestException.
     * @return ResponseEntity with a unified error format.
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<StandardResponse> handleBadRequestException(BadRequestException ex) {
        return new ResponseEntity<>(
                new StandardResponse(400, ex.getMessage(), null),
                HttpStatus.BAD_REQUEST
        );
    }

    /**
     * Handles database uniqueness conflicts (for example a duplicate order id, phone number,
     * IMEI or barcode). Maps to HTTP 409 Conflict.
     *
     * @param ex The intercepted DataIntegrityViolationException.
     * @return ResponseEntity with a unified error format.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<StandardResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        return new ResponseEntity<>(
                new StandardResponse(409, "This record conflicts with existing data (for example a duplicate order, phone number, IMEI or barcode).", null),
                HttpStatus.CONFLICT
        );
    }

    /**
     * Handles specific cases where a requested entity or resource is not found in the database.
     * Maps to HTTP 404 Not Found.
     *
     * @param ex The intercepted NotFoundException.
     * @return ResponseEntity with a unified error format.
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<StandardResponse> handleNotFoundException(NotFoundException ex) {
        return new ResponseEntity<>(
                new StandardResponse(404, "Not Found", ex.getMessage()),
                HttpStatus.NOT_FOUND
        );
    }

    /**
     * Acts as a global safety net for any unexpected runtime exceptions in the application.
     * Prevents raw stack traces from leaking to the frontend while logging them for internal debugging.
     * Maps to HTTP 500 Internal Server Error.
     *
     * @param ex The intercepted generic Exception.
     * @return ResponseEntity with a unified generic error format.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<StandardResponse> handleGeneralException(Exception ex) {

        // Logs the exact error trace to the server console (e.g., IntelliJ) for developer debugging
        ex.printStackTrace();

        return new ResponseEntity<>(
                new StandardResponse(500, "Internal Server Error", "An unexpected system error occurred: " + ex.getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}