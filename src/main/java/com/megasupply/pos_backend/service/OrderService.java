package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.OrdersDTO;
import java.util.List;

public interface OrderService {
    // බිලක් දාන්න (Place Order) කියන එක තමයි මෙයාගේ එකම රාජකාරිය
    String placeOrder(OrdersDTO ordersDTO);

    // 💡 අලුත් වැඩක්: මුළු බිල්පත් ලිස්ට් එකම DTO පෙට්ටි විදිහට එළියට ගන්නවා
    List<OrdersDTO> getAllOrders();
}