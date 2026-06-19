package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.OrderDetailsDTO;
import com.megasupply.pos_backend.dto.OrdersDTO;
import com.megasupply.pos_backend.entity.Accessory;
import com.megasupply.pos_backend.entity.Customer;
import com.megasupply.pos_backend.entity.MobilePhone;
import com.megasupply.pos_backend.entity.OrderDetails;
import com.megasupply.pos_backend.entity.Orders;
import com.megasupply.pos_backend.repo.AccessoryRepo;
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
 * Handles complex business logic for placing orders, dynamically routing between Mobile Phones
 * and Accessories, calculating totals, and consistently managing inventory levels.
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
public class OrderServiceImpl implements OrderService {

    private final OrdersRepo ordersRepo;
    private final OrderDetailsRepo orderDetailsRepo;
    private final MobilePhoneRepo mobilePhoneRepo;
    private final AccessoryRepo accessoryRepo; // 💡 Added Accessory repository mapping
    private final CustomerRepo customerRepo;
    private final ModelMapper modelMapper;

    /**
     * Constructor injection for required Spring Data JPA repositories and ModelMapper.
     */
    public OrderServiceImpl(OrdersRepo ordersRepo, OrderDetailsRepo orderDetailsRepo,
                            MobilePhoneRepo mobilePhoneRepo, AccessoryRepo accessoryRepo,
                            CustomerRepo customerRepo, ModelMapper modelMapper) {
        this.ordersRepo = ordersRepo;
        this.orderDetailsRepo = orderDetailsRepo;
        this.mobilePhoneRepo = mobilePhoneRepo;
        this.accessoryRepo = accessoryRepo;
        this.customerRepo = customerRepo;
        this.modelMapper = modelMapper;
    }

    @Override
    @Transactional
    public String placeOrder(OrdersDTO ordersDTO) {

        // 1. Retrieve the customer entity based on the provided Customer ID
        Customer customer = customerRepo.findById(ordersDTO.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + ordersDTO.getCustomerId()));

        // 2. Initialize a new Orders transaction
        Orders order = new Orders();
        order.setOrderDate(new Date());
        order.setCustomer(customer);

        double totalAmount = 0.0;

        // 3. Persist the parent order first to generate a primary key (Order ID)
        Orders savedOrder = ordersRepo.save(order);

        // 4. Iterate through the cart items to process details and deduct inventory
        for (OrderDetailsDTO itemDTO : ordersDTO.getOrderDetails()) {

            OrderDetails orderDetails = new OrderDetails();
            orderDetails.setOrders(savedOrder);
            orderDetails.setOrderQty(itemDTO.getOrderQty());

            // 💡 DYNAMIC ROUTING: Check if the incoming item is a Mobile Phone
            if (itemDTO.getPhoneId() != null) {

                MobilePhone phone = mobilePhoneRepo.findById(itemDTO.getPhoneId())
                        .orElseThrow(() -> new RuntimeException("Mobile phone not found with ID: " + itemDTO.getPhoneId()));

                // Validate available inventory capacity
                if (phone.getStockQuantity() < itemDTO.getOrderQty()) {
                    throw new RuntimeException("Insufficient stock for model: " + phone.getModel() + ". Available qty: " + phone.getStockQuantity());
                }

                // Deduct stock and update the inventory database
                phone.setStockQuantity(phone.getStockQuantity() - itemDTO.getOrderQty());
                mobilePhoneRepo.save(phone);

                // Map properties to the order details entity
                orderDetails.setMobilePhone(phone);
                orderDetails.setUnitPrice(phone.getSellingPrice()); // Fallback to DB price for security

                // Aggregate grand total
                totalAmount += (itemDTO.getOrderQty() * phone.getSellingPrice());

            }
            // 💡 DYNAMIC ROUTING: Check if the incoming item is an Accessory
            else if (itemDTO.getAccessoryId() != null) {

                Accessory accessory = accessoryRepo.findById(itemDTO.getAccessoryId())
                        .orElseThrow(() -> new RuntimeException("Accessory not found with ID: " + itemDTO.getAccessoryId()));

                // Validate available inventory capacity
                if (accessory.getStockQuantity() < itemDTO.getOrderQty()) {
                    throw new RuntimeException("Insufficient stock for accessory: " + accessory.getItemName() + ". Available qty: " + accessory.getStockQuantity());
                }

                // Deduct stock and update the inventory database
                accessory.setStockQuantity(accessory.getStockQuantity() - itemDTO.getOrderQty());
                accessoryRepo.save(accessory);

                // Map properties to the order details entity
                orderDetails.setAccessory(accessory);
                orderDetails.setUnitPrice(accessory.getSellingPrice()); // Fallback to DB price for security

                // Aggregate grand total
                totalAmount += (itemDTO.getOrderQty() * accessory.getSellingPrice());

            }
            // Handle invalid payloads
            else {
                throw new IllegalArgumentException("Invalid transaction: Item must possess either a valid Phone ID or an Accessory ID.");
            }

            // Persist the individual line item
            orderDetailsRepo.save(orderDetails);
        }

        // 5. Update the parent order with the finalized aggregated total amount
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