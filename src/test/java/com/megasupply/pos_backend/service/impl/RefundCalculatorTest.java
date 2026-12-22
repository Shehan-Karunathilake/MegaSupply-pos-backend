package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.entity.Accessory;
import com.megasupply.pos_backend.entity.MobilePhone;
import com.megasupply.pos_backend.entity.OrderDetails;
import com.megasupply.pos_backend.entity.Orders;
import com.megasupply.pos_backend.entity.ReturnTransaction;
import com.megasupply.pos_backend.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RefundCalculatorTest {
    private final List<ReturnTransaction> history = new ArrayList<>();

    private OrderDetails line(long detailId, boolean phone, int qty, double price, double cost) {
        OrderDetails line = new OrderDetails();
        line.setOrderDetailId(detailId);
        line.setOrderQty(qty);
        line.setUnitPrice(price);
        line.setLineProfit((price - cost) * qty);
        if (phone) {
            MobilePhone p = new MobilePhone();
            p.setPhoneId(7L);
            p.setBuyingPrice(99000);
            line.setMobilePhone(p);
        } else {
            Accessory a = new Accessory();
            a.setAccessoryId(7L);
            a.setBuyingPrice(2200);
            line.setAccessory(a);
        }
        return line;
    }

    private Orders order(double discount, OrderDetails... lines) {
        Orders order = new Orders();
        order.setOrderId(1L);
        order.setOrderDetails(List.of(lines));
        order.setDiscountAmount(discount);
        double net = -discount, profit = -discount;
        for (OrderDetails line : lines) {
            net += line.getUnitPrice() * line.getOrderQty();
            profit += line.getLineProfit();
        }
        order.setTotalAmount(net);
        order.setTotalProfit(profit);
        return order;
    }

    private void check(Orders order, String type, int qty, double refund, double balance, double profit) {
        var result = RefundCalculator.calculate(order, history, type, 7L, qty);
        assertEquals(refund, result.refund().doubleValue(), 0.00001);
        assertEquals(balance, result.remainingAmount().doubleValue(), 0.00001);
        assertEquals(profit, result.remainingProfit().doubleValue(), 0.00001);
        order.setTotalAmount(balance);
        order.setTotalProfit(profit);
        ReturnTransaction tx = new ReturnTransaction();
        tx.setOrderId(1L);
        tx.setItemId(7L);
        tx.setItemType(type);
        tx.setReturnedQuantity(qty);
        tx.setRefundAmount(refund);
        history.add(tx);
    }

    @Test
    void changedCostDoesNotLeaveSixHundredProfit() {
        Orders order = order(0, line(1, false, 3, 2500, 2000));
        check(order, "ACCESSORY", 3, 7500, 0, 0);
    }

    @Test
    void partialReturnsOfPhoneIgnoreCurrentCost() {
        Orders order = order(0, line(1, true, 3, 1000, 800));
        check(order, "MOBILE_PHONE", 1, 1000, 2000, 400);
        check(order, "MOBILE_PHONE", 2, 2000, 0, 0);
    }

    @Test
    void allocatesRoundingAcrossRepeatedPartialRefunds() {
        Orders order = order(1, line(1, false, 3, 100, 70));
        check(order, "ACCESSORY", 1, 99.67, 199.33, 59.33);
        check(order, "ACCESSORY", 1, 99.66, 99.67, 29.67);
        check(order, "ACCESSORY", 1, 99.67, 0, 0);
    }

    @Test
    void distinguishesPhoneAndAccessorySharingTheSameId() {
        Orders order = order(12, line(1, true, 1, 100, 85), line(2, false, 1, 20, 12));
        check(order, "ACCESSORY", 1, 18, 90, 5);
        check(order, "MOBILE_PHONE", 1, 90, 0, 0);
    }

    @Test
    void usesDetailIdForRepeatedProductLines() {
        Orders order = order(0, line(21, false, 2, 30, 20), line(20, false, 1, 10, 8));
        check(order, "ACCESSORY", 2, 40, 30, 10);
        check(order, "ACCESSORY", 1, 30, 0, 0);
    }

    @Test
    void preservesLossOnUnreturnedItems() {
        Orders order = order(0, line(1, false, 2, 10, 15));
        check(order, "ACCESSORY", 1, 10, 10, -5);
        check(order, "ACCESSORY", 1, 10, 0, 0);
    }

    @Test
    void zeroNetOrderRestoresCostWithoutPayingCash() {
        Orders order = order(20, line(1, false, 2, 10, 5));
        check(order, "ACCESSORY", 1, 0, 0, -5);
        check(order, "ACCESSORY", 1, 0, 0, 0);
    }

    @Test
    void retainsRecordedZeroCostEvenIfInventoryWasCorrected() {
        Orders order = order(0, line(1, false, 1, 800, 0), line(2, true, 1, 350000, 320000));
        check(order, "ACCESSORY", 1, 800, 350000, 30000);
    }

    @Test
    void rejectsInvalidOrExcessQuantitiesAndUnrelatedProducts() {
        Orders order = order(0, line(1, false, 2, 10, 8));
        assertThrows(BadRequestException.class, () ->
                RefundCalculator.calculate(order, history, "ACCESSORY", 7L, 0));
        assertThrows(BadRequestException.class, () ->
                RefundCalculator.calculate(order, history, "MOBILE_PHONE", 7L, 1));
        check(order, "ACCESSORY", 1, 10, 10, 2);
        assertThrows(BadRequestException.class, () ->
                RefundCalculator.calculate(order, history, "ACCESSORY", 7L, 2));
        check(order, "ACCESSORY", 1, 10, 0, 0);
        assertThrows(BadRequestException.class, () ->
                RefundCalculator.calculate(order, history, "ACCESSORY", 7L, 1));
    }

    @Test
    void refusesConflictingHistoricalTotals() {
        Orders order = order(0, line(1, false, 3, 2500, 2000));
        check(order, "ACCESSORY", 1, 2500, 5000, 1000);
        order.setTotalProfit(1200);
        assertThrows(BadRequestException.class, () ->
                RefundCalculator.calculate(order, history, "ACCESSORY", 7L, 2));
        order.setTotalProfit(1000);
        history.get(0).setRefundAmount(3000);
        assertThrows(BadRequestException.class, () ->
                RefundCalculator.calculate(order, history, "ACCESSORY", 7L, 2));
    }
}
