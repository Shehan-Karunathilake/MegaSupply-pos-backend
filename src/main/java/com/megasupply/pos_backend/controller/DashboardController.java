package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.service.DashboardService;
import com.megasupply.pos_backend.util.SecurityUtils;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The dashboard's sales figures. Open to every logged-in user; profit is included for administrators only.
 */
@RestController
@RequestMapping("api/v1/dashboard")
@CrossOrigin
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /** GET /api/v1/dashboard/summary */
    @GetMapping("/summary")
    public ResponseEntity<StandardResponse> getSummary() {
        return new ResponseEntity<>(
                new StandardResponse(200, "Success", dashboardService.getSummary(SecurityUtils.isAdmin())),
                HttpStatus.OK
        );
    }
}
