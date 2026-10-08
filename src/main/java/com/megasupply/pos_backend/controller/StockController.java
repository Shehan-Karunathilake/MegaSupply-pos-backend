package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.StockReceiveDTO;
import com.megasupply.pos_backend.service.StockService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoints for recording that new stock has arrived.
 * Open to every logged-in user, because it can only ADD units (see StockService).
 */
@RestController
@RequestMapping("api/v1/stock")
@CrossOrigin
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    /** POST /api/v1/stock/mobile-phone/{phoneId}/receive   body: { "quantity": 5 } */
    @PostMapping("/mobile-phone/{phoneId}/receive")
    public ResponseEntity<StandardResponse> receivePhoneStock(@PathVariable Long phoneId,
                                                              @RequestBody StockReceiveDTO request) {
        String message = stockService.receivePhoneStock(phoneId, request.getQuantity());
        return new ResponseEntity<>(new StandardResponse(200, "Stock updated", message), HttpStatus.OK);
    }

    /** POST /api/v1/stock/accessory/{accessoryId}/receive   body: { "quantity": 5 } */
    @PostMapping("/accessory/{accessoryId}/receive")
    public ResponseEntity<StandardResponse> receiveAccessoryStock(@PathVariable Long accessoryId,
                                                                  @RequestBody StockReceiveDTO request) {
        String message = stockService.receiveAccessoryStock(accessoryId, request.getQuantity());
        return new ResponseEntity<>(new StandardResponse(200, "Stock updated", message), HttpStatus.OK);
    }
}
