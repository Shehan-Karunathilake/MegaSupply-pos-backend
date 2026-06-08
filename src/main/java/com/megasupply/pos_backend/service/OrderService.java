package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.OrdersDTO;

public interface OrderService {
    // බිලක් දාන්න (Place Order) කියන එක තමයි මෙයාගේ එකම රාජකාරිය
    String placeOrder(OrdersDTO ordersDTO);
}