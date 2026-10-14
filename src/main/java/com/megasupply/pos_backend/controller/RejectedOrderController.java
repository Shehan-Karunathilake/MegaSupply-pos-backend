package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.RejectedOrderRequestDTO;
import com.megasupply.pos_backend.service.RejectedOrderService;
import com.megasupply.pos_backend.util.StandardResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints for offline orders that the server refused.
 * Reporting, listing and resolving are open to every logged-in user; dismissing is for administrators.
 */
@RestController
@RequestMapping("api/v1/rejected-orders")
@CrossOrigin
public class RejectedOrderController {

    private final RejectedOrderService rejectedOrderService;

    public RejectedOrderController(RejectedOrderService rejectedOrderService) {
        this.rejectedOrderService = rejectedOrderService;
    }

    /** POST /api/v1/rejected-orders : the browser reports an order the server refused. */
    @PostMapping
    public ResponseEntity<StandardResponse> record(@Valid @RequestBody RejectedOrderRequestDTO request) {
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", rejectedOrderService.record(request)),
                HttpStatus.OK
        );
    }

    /** GET /api/v1/rejected-orders : the refused orders that still need attention. */
    @GetMapping
    public ResponseEntity<StandardResponse> listPending() {
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", rejectedOrderService.listPending()),
                HttpStatus.OK
        );
    }

    /** POST /api/v1/rejected-orders/{id}/resolve : the order was saved after all. */
    @PostMapping("/{rejectedId}/resolve")
    public ResponseEntity<StandardResponse> resolve(@PathVariable Long rejectedId) {
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", rejectedOrderService.resolve(rejectedId)),
                HttpStatus.OK
        );
    }

    /** POST /api/v1/rejected-orders/{id}/dismiss : give up on the order (administrators only). */
    @PostMapping("/{rejectedId}/dismiss")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StandardResponse> dismiss(@PathVariable Long rejectedId) {
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", rejectedOrderService.dismiss(rejectedId)),
                HttpStatus.OK
        );
    }
}
