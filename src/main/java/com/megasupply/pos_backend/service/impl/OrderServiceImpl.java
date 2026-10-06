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
import org.springframework.cache.annotation.CacheEvict;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Implementation of the OrderService.
 * Handles complex business logic for placing orders, dynamically routing between Mobile Phones
 * and Accessories, validating discounts, calculating net totals, processing payment methods,
 * managing inventory, tracking precise financial profit margins, and awarding Customer Loyalty Points.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
public class OrderServiceImpl implements OrderService {

    private final OrdersRepo ordersRepo;
    private final OrderDetailsRepo orderDetailsRepo;
    private final MobilePhoneRepo mobilePhoneRepo;
    private final AccessoryRepo accessoryRepo;
    private final CustomerRepo customerRepo;
    private final ModelMapper modelMapper;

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
    @CacheEvict(value = {"mobilePhonesCache", "accessoriesCache"}, allEntries = true)
    @Transactional
    public String placeOrder(OrdersDTO ordersDTO) {

        // 1. Retrieve the customer entity
        Customer customer = customerRepo.findById(ordersDTO.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + ordersDTO.getCustomerId()));

        // 2. Initialize a new Orders transaction
        Orders order = new Orders();
        order.setOrderDate(new Date());
        order.setCustomer(customer);

        double grossTotalAmount = 0.0;
        // Variable to accumulate the total base profit from all cart items
        double totalProfit = 0.0;

        // 3. Persist the parent order first to generate a primary key (Order ID)
        Orders savedOrder = ordersRepo.save(order);

        // 4. Iterate through the cart items to process details and deduct inventory
        for (OrderDetailsDTO itemDTO : ordersDTO.getOrderDetails()) {

            OrderDetails orderDetails = new OrderDetails();
            orderDetails.setOrders(savedOrder);
            orderDetails.setOrderQty(itemDTO.getOrderQty());

            // Variable to hold the isolated profit for this specific line item
            double lineProfit = 0.0;

            // Check if the incoming item is a Mobile Phone
            if (itemDTO.getPhoneId() != null) {
                MobilePhone phone = mobilePhoneRepo.findById(itemDTO.getPhoneId())
                        .orElseThrow(() -> new RuntimeException("Mobile phone not found with ID: " + itemDTO.getPhoneId()));

                if (phone.getStockQuantity() < itemDTO.getOrderQty()) {
                    throw new RuntimeException("Insufficient stock for model: " + phone.getModel());
                }

                phone.setStockQuantity(phone.getStockQuantity() - itemDTO.getOrderQty());
                mobilePhoneRepo.save(phone);

                orderDetails.setMobilePhone(phone);
                orderDetails.setUnitPrice(phone.getSellingPrice());

                // Aggregate gross total
                grossTotalAmount += (itemDTO.getOrderQty() * phone.getSellingPrice());

                // Calculate the line profit dynamically for this Mobile Phone
                // Formula: (Selling Price - Supplier Cost) * Quantity Purchased
                lineProfit = (phone.getSellingPrice() - phone.getBuyingPrice()) * itemDTO.getOrderQty();

            }
            // Check if the incoming item is an Accessory
            else if (itemDTO.getAccessoryId() != null) {
                Accessory accessory = accessoryRepo.findById(itemDTO.getAccessoryId())
                        .orElseThrow(() -> new RuntimeException("Accessory not found with ID: " + itemDTO.getAccessoryId()));

                if (accessory.getStockQuantity() < itemDTO.getOrderQty()) {
                    throw new RuntimeException("Insufficient stock for accessory: " + accessory.getItemName());
                }

                accessory.setStockQuantity(accessory.getStockQuantity() - itemDTO.getOrderQty());
                accessoryRepo.save(accessory);

                orderDetails.setAccessory(accessory);
                orderDetails.setUnitPrice(accessory.getSellingPrice());

                // Aggregate gross total
                grossTotalAmount += (itemDTO.getOrderQty() * accessory.getSellingPrice());

                // Calculate the line profit dynamically for this accessory
                lineProfit = (accessory.getSellingPrice() - accessory.getBuyingPrice()) * itemDTO.getOrderQty();

            } else {
                throw new IllegalArgumentException("Invalid transaction: Item must possess either a valid Phone ID or an Accessory ID.");
            }

            // Assign the calculated profit to the line item and accumulate it for the master order
            orderDetails.setLineProfit(lineProfit);
            totalProfit += lineProfit;

            // Persist the individual line item
            orderDetailsRepo.save(orderDetails);
        }

        // 5. DISCOUNT CALCULATION & VALIDATION
        double discount = ordersDTO.getDiscountAmount();

        // Security check: Prevent negative discounts or discounts larger than the gross total
        if (discount < 0 || discount > grossTotalAmount) {
            discount = 0.0;
        }

        double finalNetTotal = grossTotalAmount - discount;

        // Deduct the given discount from the accumulated profit.
        double finalNetProfit = totalProfit - discount;

        // 6. PAYMENT METHOD HANDLING
        // Safely extract and assign the payment method. Defaults to "CASH" if omitted.
        String payMethod = ordersDTO.getPaymentMethod();
        savedOrder.setPaymentMethod(payMethod != null && !payMethod.trim().isEmpty() ? payMethod : "CASH");

        // 7. Update the parent order with the finalized financial amounts
        savedOrder.setDiscountAmount(discount);
        savedOrder.setTotalAmount(finalNetTotal);
        savedOrder.setTotalProfit(finalNetProfit);

        ordersRepo.save(savedOrder);

        // 8. 💡 CUSTOMER LOYALTY PROGRAM LOGIC
        // Dynamically calculate reward points based on the final transaction value.
        // Award ratio: 1 point for every 100 Rs spent.
        int earnedPoints = (int) (finalNetTotal / 100);

        // Update the customer's total loyalty point balance and persist to the database.
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + earnedPoints);
        customerRepo.save(customer);

        return "Order placed successfully. Net Amount: Rs. " + finalNetTotal;
    }

    @Override
    public List<OrdersDTO> getAllOrders() {
        List<Orders> ordersList = ordersRepo.findAll();
        List<OrdersDTO> ordersDTOList = new ArrayList<>();

        for (Orders order : ordersList) {
            ordersDTOList.add(modelMapper.map(order, OrdersDTO.class));
        }
        return ordersDTOList;
    }
}