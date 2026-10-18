package com.megasupply.pos_backend.exception;

import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException; // 💡 IMPORT THIS for RBAC error handling
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.stream.Collectors;
import org.springframework.web.bind.MissingServletRequestParameterException;
import lombok.extern.slf4j.Slf4j;

/**
 * Global exception handler that intercepts all exceptions thrown across the application.
 * Centralizes error handling to ensure a unified and predictable StandardResponse structure
 * for all API clients, improving frontend debugging and user experience.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestControllerAdvice
@Slf4j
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
     * Handles data that fails the @Valid rules on a DTO (for example an empty name or a bad phone number).
     * All the problems are joined into one readable message. Maps to HTTP 400.
     *
     * @param ex The intercepted MethodArgumentNotValidException.
     * @return ResponseEntity with HTTP 400 and the validation messages.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<StandardResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        String problems = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining(" "));

        return new ResponseEntity<>(
                new StandardResponse(400, problems.isBlank() ? "The submitted data is not valid." : problems, null),
                HttpStatus.BAD_REQUEST
        );
    }

    /**
     * Handles a required URL parameter that was left out (for example /order/search without a date).
     * Maps to HTTP 400.
     *
     * @param ex The intercepted MissingServletRequestParameterException.
     * @return ResponseEntity with HTTP 400.
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<StandardResponse> handleMissingParameter(MissingServletRequestParameterException ex) {
        return new ResponseEntity<>(
                new StandardResponse(400, "Missing required parameter '" + ex.getParameterName() + "'.", null),
                HttpStatus.BAD_REQUEST
        );
    }

    /**
     * Handles requests to a URL that does not exist (for example a mistyped endpoint).
     * Without this, the global safety net below would wrongly report it as a 500 error.
     *
     * @param ex The intercepted NoResourceFoundException.
     * @return ResponseEntity with HTTP 404.
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<StandardResponse> handleNoResourceFound(NoResourceFoundException ex) {
        return new ResponseEntity<>(
                new StandardResponse(404, "Not Found", "The requested resource does not exist."),
                HttpStatus.NOT_FOUND
        );
    }

    /**
     * Handles a request body that is missing or is not valid JSON. Maps to HTTP 400.
     *
     * @param ex The intercepted HttpMessageNotReadableException.
     * @return ResponseEntity with HTTP 400.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<StandardResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        // Write the REAL reason to the log; the client only gets a short, safe message
        log.warn("Unreadable request body: {}", ex.getMostSpecificCause().getMessage());

        return new ResponseEntity<>(
                new StandardResponse(400, "The request body is missing or is not valid JSON.", null),
                HttpStatus.BAD_REQUEST
        );
    }

    /**
     * Handles a value of the wrong type in the URL (for example text where a number is expected).
     * Maps to HTTP 400.
     *
     * @param ex The intercepted MethodArgumentTypeMismatchException.
     * @return ResponseEntity with HTTP 400.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<StandardResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return new ResponseEntity<>(
                new StandardResponse(400, "Invalid value for '" + ex.getName() + "'.", null),
                HttpStatus.BAD_REQUEST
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
                new StandardResponse(500, "Internal Server Error", "An unexpected system error occurred. Please try again, or contact support if it keeps happening."),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}