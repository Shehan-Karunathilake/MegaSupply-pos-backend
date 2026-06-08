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
import org.modelmapper.ModelMapper; // Ensure this is imported
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrdersRepo ordersRepo;
    private final OrderDetailsRepo orderDetailsRepo;
    private final MobilePhoneRepo mobilePhoneRepo;
    private final CustomerRepo customerRepo;
    private final ModelMapper modelMapper;

    // Constructor injection for dependencies
    public OrderServiceImpl(OrdersRepo ordersRepo, OrderDetailsRepo orderDetailsRepo, MobilePhoneRepo mobilePhoneRepo, CustomerRepo customerRepo, ModelMapper modelMapper) {
        this.ordersRepo = ordersRepo;
        this.orderDetailsRepo = orderDetailsRepo;
        this.mobilePhoneRepo = mobilePhoneRepo;
        this.customerRepo = customerRepo;
        this.modelMapper = modelMapper;
    }

    /**
     * Processes a new customer order.
     * Utilizes @Transactional to ensure database integrity; if any step fails (e.g., insufficient stock),
     * the entire transaction is rolled back.
     *
     * @param ordersDTO Data Transfer Object containing order details.
     * @return A success message with the total calculated amount.
     */
    @Override
    @Transactional
    public String placeOrder(OrdersDTO ordersDTO) {

        // 1. Validate and retrieve the customer from the database
        Customer customer = customerRepo.findById(ordersDTO.getCustomer().getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + ordersDTO.getCustomer().getCustomerId()));

        // 2. Initialize the main Order entity
        Orders order = new Orders();
        order.setOrderDate(new Date());
        order.setCustomer(customer);

        double totalAmount = 0.0;

        // 3. Persist the initial order to generate an order ID
        Orders savedOrder = ordersRepo.save(order);

        // 4. Process each item in the order details
        for (OrderDetailsDTO itemDTO : ordersDTO.getOrderDetails()) {

            // a. Retrieve the specific mobile phone from the inventory
            MobilePhone phone = mobilePhoneRepo.findById(itemDTO.getMobilePhone().getPhoneId())
                    .orElseThrow(() -> new RuntimeException("Mobile phone not found with ID: " + itemDTO.getMobilePhone().getPhoneId()));

            // b. Validate available stock quantity
            if (phone.getStockQuantity() < itemDTO.getOrderQty()) {
                throw new RuntimeException("Insufficient stock for model: " + phone.getModel() + ". Available qty: " + phone.getStockQuantity());
            }

            // c. Deduct the ordered quantity from the inventory and update
            phone.setStockQuantity(phone.getStockQuantity() - itemDTO.getOrderQty());
            mobilePhoneRepo.save(phone);

            // d. Create and map the OrderDetails entity
            OrderDetails orderDetails = new OrderDetails();
            orderDetails.setOrders(savedOrder);
            orderDetails.setMobilePhone(phone);
            orderDetails.setOrderQty(itemDTO.getOrderQty());
            orderDetails.setUnitPrice(phone.getSellingPrice());

            // e. Persist the order detail record
            orderDetailsRepo.save(orderDetails);

            // f. Calculate the running total amount
            totalAmount = totalAmount + (itemDTO.getOrderQty() * phone.getSellingPrice());
        }

        // 5. Update the main order with the final calculated total amount
        savedOrder.setTotalAmount(totalAmount);
        ordersRepo.save(savedOrder);

        return "Order placed successfully. Total Amount: LKR " + totalAmount;
    }

    /**
     * Retrieves all placed orders from the database.
     *
     * @return A list of OrdersDTO containing full billing data.
     */
    @Override
    public List<OrdersDTO> getAllOrders() {

        // Retrieve all order entities from the database
        List<Orders> ordersList = ordersRepo.findAll();
        List<OrdersDTO> ordersDTOList = new ArrayList<>();

        // Map each Order entity to an OrdersDTO
        for (Orders order : ordersList) {
            ordersDTOList.add(modelMapper.map(order, OrdersDTO.class));
        }

        return ordersDTOList;
    }
}