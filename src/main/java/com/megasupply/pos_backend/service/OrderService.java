package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.OrdersDTO;
import java.util.List;
import java.time.LocalDate;

public interface OrderService {
    // බිලක් දාන්න (Place Order) කියන එක තමයි මෙයාගේ එකම රාජකාරිය
    String placeOrder(OrdersDTO ordersDTO);

    // 💡 අලුත් වැඩක්: මුළු බිල්පත් ලිස්ට් එකම DTO පෙට්ටි විදිහට එළියට ගන්නවා
    List<OrdersDTO> getAllOrders();

    /**
     * Returns only the orders placed between two dates (both days included), newest first.
     * Much lighter than getAllOrders() once the shop has thousands of orders.
     *
     * @param from The first day.
     * @param to   The last day.
     * @return The orders in that range (at most 5,000).
     */
    List<OrdersDTO> getOrdersBetween(LocalDate from, LocalDate to);
}
