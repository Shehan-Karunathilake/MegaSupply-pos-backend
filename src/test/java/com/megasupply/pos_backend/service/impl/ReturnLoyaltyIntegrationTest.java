package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.OrderDetailsDTO;
import com.megasupply.pos_backend.dto.OrdersDTO;
import com.megasupply.pos_backend.dto.ReturnRequestDTO;
import com.megasupply.pos_backend.entity.*;
import com.megasupply.pos_backend.exception.BadRequestException;
import com.megasupply.pos_backend.repo.OrdersRepo;
import com.megasupply.pos_backend.repo.ReturnTransactionRepo;
import com.megasupply.pos_backend.service.OrderService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:refund_loyalty_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class ReturnLoyaltyIntegrationTest {
    @Autowired private EntityManager em;
    @Autowired private OrderService checkout;
    @Autowired private ReturnServiceImpl refunds;
    @Autowired private OrdersRepo orders;
    @Autowired private ReturnTransactionRepo returns;
    private Long customerId;
    private Long itemId;
    private Long orderId;

    private void sell(int qty, int opening, int redeemed, int discount) {
        Category category = new Category();
        category.setCategoryName("Loyalty fixture");
        em.persist(category);
        Customer customer = new Customer();
        customer.setCustomerName("Test customer");
        customer.setPhoneNumber("0770000001");
        customer.setLoyaltyPoints(opening);
        em.persist(customer);
        customerId = customer.getCustomerId();
        Accessory product = new Accessory();
        product.setCategory(category);
        product.setBrand("Test");
        product.setItemName("Adapter");
        product.setBuyingPrice(600);
        product.setSellingPrice(1000);
        product.setStockQuantity(50);
        em.persist(product);
        itemId = product.getAccessoryId();
        OrderDetailsDTO line = new OrderDetailsDTO();
        line.setAccessoryId(itemId);
        line.setOrderQty(qty);
        OrdersDTO sale = new OrdersDTO();
        sale.setCustomerId(customerId);
        sale.setOrderDetails(List.of(line));
        sale.setClientOrderId("loyalty-sale");
        sale.setLoyaltyPointsRedeemed(redeemed);
        sale.setDiscountAmount(discount);
        checkout.placeOrder(sale);
        reload();
        checkout.placeOrder(sale); // An offline retry must not earn or redeem again.
        reload();
        orderId = orders.findByClientOrderId("loyalty-sale").orElseThrow().getOrderId();
        reload();
    }

    private String refund(String key, int qty) {
        ReturnRequestDTO request = new ReturnRequestDTO();
        request.setOrderId(orderId);
        request.setItemType("ACCESSORY");
        request.setItemId(itemId);
        request.setReturnedQuantity(qty);
        request.setClientReturnId(key);
        request.setReturnReason("Test return");
        String message = refunds.processReturn(request);
        reload();
        return message;
    }

    private void reload() {
        em.flush();
        em.clear();
    }

    private void check(int balance, int stock, int count, double revenue) {
        assertEquals(balance, em.find(Customer.class, customerId).getLoyaltyPoints());
        assertEquals(stock, em.find(Accessory.class, itemId).getStockQuantity());
        assertEquals(count, returns.findByOrderId(orderId).size());
        assertEquals(revenue, orders.findById(orderId).orElseThrow().getTotalAmount(), 0.00001);
        reload();
    }

    @Test
    void splitRefundsAndRetriesAdjustStockMoneyAndLoyaltyOnce() {
        sell(3, 500, 101, 150);
        check(427, 47, 0, 2850);
        refund("first", 1);
        check(451, 48, 1, 1900);
        assertTrue(refund("first", 1).contains("Already recorded"));
        check(451, 48, 1, 1900);
        refund("second", 2);
        check(500, 50, 2, 0);
        var rows = returns.findByOrderId(orderId);
        assertEquals(28, rows.stream().mapToInt(ReturnTransaction::getPointsReversed).sum());
        assertEquals(101, rows.stream().mapToInt(ReturnTransaction::getPointsRestored).sum());
        refund("first", 1);
        check(500, 50, 2, 0);
    }

    @Test
    void referenceCannotBeReusedWithChangedQuantity() {
        sell(3, 0, 0, 0);
        refund("fixed", 1);
        check(20, 48, 1, 2000);
        assertThrows(BadRequestException.class, () -> refund("fixed", 2));
    }

    @Test
    void legacySaleRefundsCashButFlagsUnknownLoyalty() {
        sell(1, 500, 100, 100);
        Orders legacy = orders.findById(orderId).orElseThrow();
        legacy.setPointsEarned(null);
        legacy.setPointsRedeemed(null);
        reload();
        assertTrue(refund("legacy", 1).contains("Review loyalty"));
        check(409, 50, 1, 0);
        assertNull(returns.findByOrderId(orderId).get(0).getPointsRestored());
    }

    @Test
    void zeroCashRefundRestoresPointsWithoutPayingCash() {
        sell(1, 1000, 1000, 1000);
        check(0, 49, 0, 0);
        refund("points-only", 1);
        check(1000, 50, 1, 0);
        assertEquals(0, returns.findByOrderId(orderId).get(0).getRefundAmount(), 0.00001);
    }
}
