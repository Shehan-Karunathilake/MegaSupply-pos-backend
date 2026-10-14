package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.ReturnRequestDTO;
import com.megasupply.pos_backend.service.impl.ReturnServiceImpl;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller handling HTTP requests related to product returns and refunds.
 * Exposes secure endpoints for the frontend POS interface to process digital credit notes.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestController
@RequestMapping("/api/v1/returns")
@CrossOrigin // Enables Cross-Origin Resource Sharing for the frontend application
public class ReturnController {

    private final ReturnServiceImpl returnService;

    /**
     * Constructor-based dependency injection for the Return Service.
     */
    public ReturnController(ReturnServiceImpl returnService) {
        this.returnService = returnService;
    }

    /**
     * Endpoint to process a new product return and initiate the refund/inventory adjustment workflow.
     *
     * @param requestDTO The JSON payload containing the return specifics from the client.
     * @return A standardized HTTP response wrapping the success message.
     */
    @PostMapping("/process")
    public ResponseEntity<StandardResponse> processReturn(@RequestBody ReturnRequestDTO requestDTO) {

        String resultMessage = returnService.processReturn(requestDTO);

        // Wrapping the result in our StandardResponse for consistent API communication
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", resultMessage),
                HttpStatus.OK
        );
    }


    /**
     * Lists the most recent returns (newest first). Administrators only, because /api/v1/returns/**
     * is locked to the ADMIN role in SecurityConfig.
     * Mapped to GET /api/v1/returns/history
     */
    @GetMapping("/history")
    public ResponseEntity<StandardResponse> getReturnHistory() {
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", returnService.getReturnHistory()),
                HttpStatus.OK
        );
    }
}
