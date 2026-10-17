package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.OrdersDTO;
import com.megasupply.pos_backend.service.OrderService;
import com.megasupply.pos_backend.service.PdfReportService; // 💡 IMPORT THIS
import com.megasupply.pos_backend.util.StandardResponse;
import jakarta.servlet.http.HttpServletResponse; // 💡 IMPORT THIS
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // 💡 IMPORT THIS
import org.springframework.web.bind.annotation.*;
import com.megasupply.pos_backend.util.SecurityUtils;
import java.util.stream.Collectors;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * REST Controller for managing Billing and Order operations.
 * Exposes endpoints for placing orders, retrieving transaction history,
 * and generating secure financial PDF reports.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestController
@RequestMapping("api/v1/order")
@CrossOrigin
public class OrderController {

    private final OrderService orderService;
    private final PdfReportService pdfReportService; // 💡 NEW: Injected for PDF generation

    /**
     * Constructor-based dependency injection for required services.
     *
     * @param orderService Business logic handler for order processing.
     * @param pdfReportService Service for generating professional PDF documents.
     */
    public OrderController(OrderService orderService, PdfReportService pdfReportService) {
        this.orderService = orderService;
        this.pdfReportService = pdfReportService;
    }

    /**
     * Endpoint to process and persist a new customer order.
     * Handles cart items, inventory deduction, and financial calculations.
     *
     * @param ordersDTO The data transfer object containing the complete order payload.
     * @return ResponseEntity with a standard success message.
     */
    @PostMapping("/place-order")
    public ResponseEntity<StandardResponse> placeOrder(@RequestBody OrdersDTO ordersDTO) {

        // Delegate the complex order creation logic to the Service layer
        String message = orderService.placeOrder(ordersDTO);

        return new ResponseEntity<>(
                new StandardResponse(201, "Created", message),
                HttpStatus.CREATED
        );
    }

    /**
     * Endpoint to retrieve the complete history of all transactions.
     *
     * @return ResponseEntity containing a list of OrdersDTOs.
     */
    @GetMapping("/get-all")
    public ResponseEntity<StandardResponse> getAllOrders() {

        List<OrdersDTO> allOrders = orderService.getAllOrders();

        if (!SecurityUtils.isAdmin()) {
            allOrders = allOrders.stream().map(OrdersDTO::withoutProfit).collect(Collectors.toList()); // cashiers must not see costs/profit
        }

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", allOrders),
                HttpStatus.OK
        );
    }

    /**
     * 💡 NEW: Endpoint to generate and download the Sales & Profit Report as a PDF.
     * RESTRICTED: Only explicitly authorized ADMIN users can extract financial compliance data.
     *
     * @param response The HttpServletResponse to stream the PDF file directly to the client.
     * @throws IOException If file streaming fails.
     */
    @PreAuthorize("hasRole('ADMIN')") // 💡 CRITICAL: Method-level security barrier activated
    @GetMapping("/export/pdf")
    public void exportSalesToPDF(HttpServletResponse response) throws IOException {

        // 1. Configure the HTTP Response for a PDF file download
        response.setContentType("application/pdf");
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm");
        String currentDateTime = dateFormatter.format(new Date());

        // 2. Set Headers to instruct the browser to download the file with a dynamic timestamped name
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=MegaSupply_Sales_Report_" + currentDateTime + ".pdf";
        response.setHeader(headerKey, headerValue);

        // 3. Fetch the historical transaction data
        List<OrdersDTO> orders = orderService.getAllOrders();

        // 4. Delegate the document construction and streaming to the PdfReportService
        pdfReportService.exportSalesAndProfitReport(response, orders);
    }


    /**
     * Orders placed between two dates (both included), newest first. Cashiers get the orders without profit.
     * Mapped to GET /api/v1/order/search?from=2026-10-01&to=2026-10-31
     */
    @GetMapping("/search")
    public ResponseEntity<StandardResponse> searchOrders(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        List<OrdersDTO> orders = orderService.getOrdersBetween(from, to);

        if (!SecurityUtils.isAdmin()) {
            orders = orders.stream().map(OrdersDTO::withoutProfit).collect(Collectors.toList()); // cashiers must not see costs/profit
        }

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", orders),
                HttpStatus.OK
        );
    }
}
