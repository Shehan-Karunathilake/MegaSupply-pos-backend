package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.OrderDetailsDTO;
import com.megasupply.pos_backend.dto.OrdersDTO;
import com.megasupply.pos_backend.entity.Customer;
import com.megasupply.pos_backend.entity.MobilePhone;
import com.megasupply.pos_backend.entity.OrderDetails;
import com.megasupply.pos_backend.entity.Orders;
import com.megasupply.pos_backend.repo.CustomerRepo;
import com.megasupply.pos_backend.repo.MobilePhoneRepo;
import com.megasupply.pos_backend.repo.OrderDetailsRepo;
import com.megasupply.pos_backend.repo.OrdersRepo;
import com.megasupply.pos_backend.service.OrderService;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Implementation of the OrderService.
 * Handles complex business logic for placing orders, calculating totals, and managing inventory levels.
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
public class OrderServiceImpl implements OrderService {

    private final OrdersRepo ordersRepo;
    private final OrderDetailsRepo orderDetailsRepo;
    private final MobilePhoneRepo mobilePhoneRepo;
    private final CustomerRepo customerRepo;
    private final ModelMapper modelMapper;

    public OrderServiceImpl(OrdersRepo ordersRepo, OrderDetailsRepo orderDetailsRepo, MobilePhoneRepo mobilePhoneRepo, CustomerRepo customerRepo, ModelMapper modelMapper) {
        this.ordersRepo = ordersRepo;
        this.orderDetailsRepo = orderDetailsRepo;
        this.mobilePhoneRepo = mobilePhoneRepo;
        this.customerRepo = customerRepo;
        this.modelMapper = modelMapper;
    }

    @Override
    @Transactional
    public String placeOrder(OrdersDTO ordersDTO) {

        // 1. DTO එකේ තියෙන ID එකෙන් කස්ටමර්ව හොයාගන්නවා
        Customer customer = customerRepo.findById(ordersDTO.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + ordersDTO.getCustomerId()));

        // 2. අලුත් බිලක් හදනවා
        Orders order = new Orders();
        order.setOrderDate(new Date());
        order.setCustomer(customer);

        double totalAmount = 0.0;

        // 3. බිලට ID එකක් (Order ID) ගන්න මුලින්ම සේව් කරනවා
        Orders savedOrder = ordersRepo.save(order);

        // 4. කරත්තයේ (Cart එකේ) තියෙන බඩු ටික එකින් එක අරන් බලනවා
        for (OrderDetailsDTO itemDTO : ordersDTO.getOrderDetails()) {

            // a. DTO එකේ තියෙන Phone ID එකෙන් ෆෝන් එක හොයාගන්නවා
            MobilePhone phone = mobilePhoneRepo.findById(itemDTO.getPhoneId())
                    .orElseThrow(() -> new RuntimeException("Mobile phone not found with ID: " + itemDTO.getPhoneId()));

            // b. ඉල්ලන ගාණට ගබඩාවේ බඩු තියෙනවද බලනවා
            if (phone.getStockQuantity() < itemDTO.getOrderQty()) {
                throw new RuntimeException("Insufficient stock for model: " + phone.getModel() + ". Available qty: " + phone.getStockQuantity());
            }

            // c. ගබඩාවෙන් (Inventory) විකුණුන ගාණ අඩු කරලා සේව් කරනවා
            phone.setStockQuantity(phone.getStockQuantity() - itemDTO.getOrderQty());
            mobilePhoneRepo.save(phone);

            // d. බිලේ එක පේළියක් (Order Details) හදනවා
            OrderDetails orderDetails = new OrderDetails();
            orderDetails.setOrders(savedOrder);
            orderDetails.setMobilePhone(phone);
            orderDetails.setOrderQty(itemDTO.getOrderQty());
            // 💡 DTO එකේ unitPrice එකක් එව්වත් අපි ආරක්‍ෂාවට Database එකේ තියෙන ගාණම (sellingPrice) පාවිච්චි කරනවා
            orderDetails.setUnitPrice(phone.getSellingPrice());

            orderDetailsRepo.save(orderDetails);

            // f. මුළු ගාණ (Total) එකතු කරගෙන යනවා
            totalAmount = totalAmount + (itemDTO.getOrderQty() * phone.getSellingPrice());
        }

        // 5. අවසාන Total එක බිලට දාලා Update කරනවා
        savedOrder.setTotalAmount(totalAmount);
        ordersRepo.save(savedOrder);

        return "Order placed successfully. Total Amount: Rs. " + totalAmount;
    }

    @Override
    public List<OrdersDTO> getAllOrders() {
        List<Orders> ordersList = ordersRepo.findAll();
        List<OrdersDTO> ordersDTOList = new ArrayList<>();

        // Map each Order entity to an OrdersDTO (ModelMapper handles the deep mapping)
        for (Orders order : ordersList) {
            ordersDTOList.add(modelMapper.map(order, OrdersDTO.class));
        }
        return ordersDTOList;
    }
}