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
        "spring.datasource.url=jdbc:h2:mem:refund_profit_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class ReturnProfitIntegrationTest {
    @Autowired private EntityManager em;
    @Autowired private OrderService checkout;
    @Autowired private ReturnServiceImpl refunds;
    @Autowired private OrdersRepo orders;
    @Autowired private ReturnTransactionRepo returns;

    @Test
    void saleThenCostChangeThenTwoReturnsReconcilesStockRevenueAndProfit() {
        Category category = new Category();
        category.setCategoryName("Refund fixture");
        em.persist(category);
        Customer customer = new Customer();
        customer.setCustomerName("Test customer");
        customer.setPhoneNumber("0000000000");
        em.persist(customer);
        Accessory product = new Accessory();
        product.setCategory(category);
        product.setBrand("Test");
        product.setItemName("Cable");
        product.setBuyingPrice(2000);
        product.setSellingPrice(2500);
        product.setStockQuantity(48);
        em.persist(product);
        Long id = product.getAccessoryId();

        OrderDetailsDTO line = new OrderDetailsDTO();
        line.setAccessoryId(id);
        line.setOrderQty(3);
        OrdersDTO sale = new OrdersDTO();
        sale.setCustomerId(customer.getCustomerId());
        sale.setClientOrderId("refund-test-1");
        sale.setOrderDetails(List.of(line));
        checkout.placeOrder(sale);
        reload();
        Orders order = orders.findByClientOrderId("refund-test-1").orElseThrow();
        Long orderId = order.getOrderId();
        assertEquals(1500, order.getTotalProfit(), 0.00001);
        Accessory saved = em.find(Accessory.class, id);
        assertEquals(45, saved.getStockQuantity());
        saved.setBuyingPrice(2200);
        saved.setSellingPrice(2900);
        reload();

        ReturnRequestDTO request = new ReturnRequestDTO();
        request.setOrderId(orderId);
        request.setItemId(id);
        request.setItemType("ACCESSORY");
        request.setReturnReason("Fixture");
        request.setReturnedQuantity(1);
        refunds.processReturn(request);
        reload();
        assertBalance(orderId, id, 46, 5000, 1000);
        assertEquals(2500, returns.findByOrderId(orderId).get(0).getRefundAmount(), 0.00001);

        request.setReturnedQuantity(2);
        refunds.processReturn(request);
        reload();
        assertBalance(orderId, id, 48, 0, 0);
        List<ReturnTransaction> history = returns.findByOrderId(orderId);
        assertEquals(2, history.size());
        assertEquals(7500, history.stream().mapToDouble(ReturnTransaction::getRefundAmount).sum(), 0.00001);
        request.setReturnedQuantity(1);
        assertThrows(BadRequestException.class, () -> refunds.processReturn(request));
    }

    private void reload() {
        em.flush();
        em.clear();
    }

    private void assertBalance(Long orderId, Long productId, int stock, double amount, double profit) {
        Orders order = orders.findById(orderId).orElseThrow();
        assertEquals(amount, order.getTotalAmount(), 0.00001);
        assertEquals(profit, order.getTotalProfit(), 0.00001);
        assertEquals(stock, em.find(Accessory.class, productId).getStockQuantity());
    }
}
