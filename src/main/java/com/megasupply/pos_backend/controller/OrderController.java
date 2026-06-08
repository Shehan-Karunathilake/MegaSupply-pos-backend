package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.OrdersDTO;
import com.megasupply.pos_backend.service.OrderService;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/order") // 💡 අලුත් පාර: බිල්පත් වලට
@CrossOrigin
public class OrderController {

    private final OrderService orderService;


    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/place-order")
    public ResponseEntity<StandardResponse> placeOrder(@RequestBody OrdersDTO ordersDTO) {

        // අර අපි හදපු ලොකු මොළයට (Service එකට) බිල හදන්න කියලා භාර දෙනවා
        String message = orderService.placeOrder(ordersDTO);

        return new ResponseEntity<>(
                new StandardResponse(201, "Success", message),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/get-all")
    public ResponseEntity<StandardResponse> getAllOrders() {


        List<OrdersDTO> allOrders = orderService.getAllOrders();

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", allOrders),
                HttpStatus.OK
        );
    }
}