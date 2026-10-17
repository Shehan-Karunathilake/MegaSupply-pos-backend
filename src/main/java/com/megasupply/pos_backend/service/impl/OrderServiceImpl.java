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
import com.megasupply.pos_backend.exception.BadRequestException;
import com.megasupply.pos_backend.exception.NotFoundException;
import com.megasupply.pos_backend.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;

import java.util.Optional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import org.springframework.data.domain.PageRequest;

/**
 * Implementation of the OrderService.
 * Handles complex business logic for placing orders, dynamically routing between Mobile Phones
 * and Accessories, validating discounts, calculating net totals, processing payment methods,
 * managing inventory, tracking precise financial profit margins, and awarding Customer Loyalty Points.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
@Slf4j
public class OrderServiceImpl implements OrderService {


    /** Minimum balance (and minimum redemption) required to use loyalty points. */
    private static final int MIN_REDEEM_POINTS = 100;

    /** The longest date range that can be requested at once. */
    private static final int MAX_RANGE_DAYS = 366;

    /** The most orders returned for one date range. */
    private static final int MAX_ROWS = 5000;

    /** Discount value of one loyalty point, in Rs. */
    private static final double POINT_VALUE_RS = 1.0;


    /** Largest manual discount (as a % of the bill) a CASHIER may give. Admins are not limited. */
    @Value("${pos.discount.cashier-max-percent:10}")
    private double cashierMaxDiscountPercent;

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
    @CacheEvict(value = {"mobilePhonesCache", "accessoriesCache"}, allEntries = true) // stock changes -> clear cached lists
    @Transactional
    public String placeOrder(OrdersDTO ordersDTO) {

        // 0. Basic validation of the request
        if (ordersDTO.getCustomerId() == null) {
            throw new BadRequestException("Please select a customer for this order.");
        }
        if (ordersDTO.getOrderDetails() == null || ordersDTO.getOrderDetails().isEmpty()) {
            throw new BadRequestException("The cart is empty.");
        }

        // 1. Retrieve the customer entity
        Customer customer = customerRepo.findByIdForUpdate(ordersDTO.getCustomerId()) // row-locked: protects loyalty points
                .orElseThrow(() -> new NotFoundException("Customer not found with ID: " + ordersDTO.getCustomerId()));

        // 1b. 💡 IDEMPOTENCY: if this exact order was already saved, do not save it a second time.
        // (Checked AFTER the customer row is locked, so two identical requests cannot both get through.)
        String clientOrderId = ordersDTO.getClientOrderId();
        if (clientOrderId != null && clientOrderId.isBlank()) {
            clientOrderId = null;
        }
        if (clientOrderId != null) {
            if (clientOrderId.length() > 64) {
                throw new BadRequestException("clientOrderId must be 64 characters or fewer.");
            }
            Optional<Orders> alreadySaved = ordersRepo.findByClientOrderId(clientOrderId);
            if (alreadySaved.isPresent()) {
                return "Order already received. Net Amount: Rs. " + alreadySaved.get().getTotalAmount();
            }
        }

        // 2. Initialize a new Orders transaction
        Orders order = new Orders();
        order.setOrderDate(new Date());
        order.setCustomer(customer);
        order.setClientOrderId(clientOrderId);

        double grossTotalAmount = 0.0;
        // Variable to accumulate the total base profit from all cart items
        double totalProfit = 0.0;

        // 3. Persist the parent order first to generate a primary key (Order ID)
        Orders savedOrder = ordersRepo.save(order);

        // 4. Iterate through the cart items to process details and deduct inventory
        for (OrderDetailsDTO itemDTO : ordersDTO.getOrderDetails()) {

            // A zero or negative quantity would ADD stock and produce a negative total
            if (itemDTO.getOrderQty() <= 0) {
                throw new BadRequestException("Order quantity must be at least 1.");
            }

            OrderDetails orderDetails = new OrderDetails();
            orderDetails.setOrders(savedOrder);
            orderDetails.setOrderQty(itemDTO.getOrderQty());

            // Variable to hold the isolated profit for this specific line item
            double lineProfit = 0.0;

            // Check if the incoming item is a Mobile Phone
            if (itemDTO.getPhoneId() != null) {
                // Row-locked read: two cashiers cannot sell the same last unit at the same moment
                MobilePhone phone = mobilePhoneRepo.findByIdForUpdate(itemDTO.getPhoneId())
                        .orElseThrow(() -> new NotFoundException("Mobile phone not found with ID: " + itemDTO.getPhoneId()));

                if (phone.getStockQuantity() < itemDTO.getOrderQty()) {
                    throw new BadRequestException("Insufficient stock for model: " + phone.getModel());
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
                // Row-locked read: two cashiers cannot sell the same last unit at the same moment
                Accessory accessory = accessoryRepo.findByIdForUpdate(itemDTO.getAccessoryId())
                        .orElseThrow(() -> new NotFoundException("Accessory not found with ID: " + itemDTO.getAccessoryId()));

                if (accessory.getStockQuantity() < itemDTO.getOrderQty()) {
                    throw new BadRequestException("Insufficient stock for accessory: " + accessory.getItemName());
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

        // 5b. 💡 LOYALTY POINT REDEMPTION (verified on the server)
        // The browser says how many points it wants to use; the server checks the real balance,
        // makes sure the discount actually covers them, and deducts them from the customer.
        int pointsToRedeem = ordersDTO.getLoyaltyPointsRedeemed();
        if (pointsToRedeem < 0) {
            throw new BadRequestException("Redeemed loyalty points cannot be negative.");
        }
        if (pointsToRedeem > 0) {
            if (pointsToRedeem < MIN_REDEEM_POINTS) {
                throw new BadRequestException("A minimum of " + MIN_REDEEM_POINTS + " loyalty points is required to redeem.");
            }
            if (pointsToRedeem > customer.getLoyaltyPoints()) {
                throw new BadRequestException("The customer only has " + customer.getLoyaltyPoints() + " loyalty points.");
            }
            double pointsValue = pointsToRedeem * POINT_VALUE_RS;
            if (discount + 0.0001 < pointsValue) {
                throw new BadRequestException("The discount (Rs. " + discount + ") must cover the redeemed points value (Rs. " + pointsValue + ").");
            }
            customer.setLoyaltyPoints(customer.getLoyaltyPoints() - pointsToRedeem);
        }


        // 5c. 💡 DISCOUNT LIMIT FOR CASHIERS
        // Loyalty points are something the customer has earned, so only the EXTRA (manual) discount is limited.
        double manualDiscount = discount - (pointsToRedeem * POINT_VALUE_RS);
        double maxManualDiscount = grossTotalAmount * cashierMaxDiscountPercent / 100.0;
        if (!SecurityUtils.isAdmin() && manualDiscount > maxManualDiscount + 0.0001) {
            throw new BadRequestException("Discounts above " + cashierMaxDiscountPercent + "% of the bill need an administrator.");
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

        // Audit trail: who sold what to whom
        log.info("Order #{} placed by '{}' for customer #{}: net Rs. {} (discount Rs. {}, {} loyalty points redeemed)",
                savedOrder.getOrderId(), SecurityUtils.currentUsername(), customer.getCustomerId(),
                finalNetTotal, discount, pointsToRedeem);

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

    /**
     * Returns only the orders placed between two dates, newest first.
     * The dates are read in the server's time zone (the same clock the orders were stamped with).
     *
     * @param from The first day (included).
     * @param to   The last day (included).
     * @return At most 5,000 orders in that range.
     */
    @Override
    public List<OrdersDTO> getOrdersBetween(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new BadRequestException("Both the 'from' and the 'to' date are required.");
        }
        if (to.isBefore(from)) {
            throw new BadRequestException("The 'from' date cannot be after the 'to' date.");
        }
        if (ChronoUnit.DAYS.between(from, to) > MAX_RANGE_DAYS) {
            throw new BadRequestException("The date range cannot be longer than " + MAX_RANGE_DAYS + " days.");
        }

        ZoneId zone = ZoneId.systemDefault();
        Date start = Date.from(from.atStartOfDay(zone).toInstant());
        Date end = Date.from(to.plusDays(1).atStartOfDay(zone).toInstant()); // the end is NOT included

        return ordersRepo.findInDateRange(start, end, PageRequest.of(0, MAX_ROWS)).stream()
                .map(order -> modelMapper.map(order, OrdersDTO.class))
                .toList();
    }
}
