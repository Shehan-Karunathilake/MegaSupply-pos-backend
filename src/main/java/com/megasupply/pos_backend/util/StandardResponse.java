package com.megasupply.pos_backend.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A standard response format for all API endpoints.
 * Think of this as the "Official Serving Tray" of our factory.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StandardResponse {

    private int code;        // HTTP Status Code (e.g., 200, 201, 404)
    private String message;  // A message for the frontend (e.g., "Saved Successfully")
    private Object data;     // The actual data (DTO, List of DTOs, etc.)
}