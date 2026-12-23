package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.entity.Customer;
import com.megasupply.pos_backend.entity.Orders;
import com.megasupply.pos_backend.entity.ReturnTransaction;
import com.megasupply.pos_backend.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoyaltyCalculatorTest {
    private final Customer customer = new Customer();
    private final Orders order = new Orders();
    private final List<ReturnTransaction> history = new ArrayList<>();

    private void sell(int opening, double gross, int redeemed, double extra) {
        customer.setLoyaltyPoints(opening);
        order.setDiscountAmount(redeemed + extra);
        order.setTotalAmount(gross - redeemed - extra);
        LoyaltyCalculator.recordSale(order, customer, redeemed);
    }

    private ReturnTransaction refund(double gross, double prior, double cumulative, double remaining) {
        var tx = new ReturnTransaction();
        var amounts = new RefundCalculator.Result(BigDecimal.valueOf(order.getTotalAmount() - remaining),
                BigDecimal.valueOf(remaining), BigDecimal.ZERO, BigDecimal.valueOf(gross),
                BigDecimal.valueOf(prior), BigDecimal.valueOf(cumulative));
        LoyaltyCalculator.adjustReturn(order, customer, history, amounts, tx);
        order.setTotalAmount(remaining);
        history.add(tx);
        return tx;
    }

    @Test
    void crossingOneHundredBoundaryReversesOnePoint() {
        sell(15, 200, 0, 0);
        assertEquals(17, customer.getLoyaltyPoints());
        refund(200, 0, 0.01, 199.99);
        assertEquals(16, customer.getLoyaltyPoints());
        refund(200, 0.01, 200, 0);
        assertEquals(15, customer.getLoyaltyPoints());
    }

    @Test
    void smallFloatingPointErrorDoesNotLoseAnAward() {
        sell(0, 99.99999999999999, 0, 0);
        assertEquals(1, order.getPointsEarned().intValue());
    }

    @Test
    void fullyPointsFundedReturnsRestoreTheRoundingRemainder() {
        sell(150, 100, 100, 0);
        assertEquals(33, refund(100, 0, 33.33, 0).getPointsRestored().intValue());
        assertEquals(33, refund(100, 33.33, 66.66, 0).getPointsRestored().intValue());
        assertEquals(34, refund(100, 66.66, 100, 0).getPointsRestored().intValue());
        assertEquals(150, customer.getLoyaltyPoints());
    }

    @Test
    void onlyTheRedeemedShareOfAMixedDiscountIsRestored() {
        sell(300, 1000, 101, 49);
        var first = refund(1000, 0, 200, 680);
        assertEquals(20, first.getPointsRestored().intValue());
        assertEquals(2, first.getPointsReversed().intValue());
        assertEquals(225, customer.getLoyaltyPoints());
        refund(1000, 200, 1000, 0);
        assertEquals(300, customer.getLoyaltyPoints());
    }

    @Test
    void spentAwardsAreRecoveredBeforeNewEarningsBecomeAvailable() {
        sell(0, 10000, 0, 0);
        customer.setLoyaltyPoints(0);
        refund(10000, 0, 10000, 0);
        assertEquals(0, customer.getLoyaltyPoints());
        assertEquals(100L, customer.getLoyaltyDebt().longValue());
        sell(0, 7000, 0, 0);
        assertEquals(30L, customer.getLoyaltyDebt().longValue());
        sell(0, 3500, 0, 0);
        assertEquals(0L, customer.getLoyaltyDebt().longValue());
        assertEquals(5, customer.getLoyaltyPoints());
    }

    @Test
    void missingHistoryDeltasRequireReview() {
        sell(0, 1000, 0, 0);
        history.add(new ReturnTransaction());
        assertThrows(BadRequestException.class, () -> refund(1000, 0, 1000, 0));
        assertEquals(10, customer.getLoyaltyPoints());
    }

    @Test
    void inconsistentRestorationIsDetectedBeforeChangingTheBalance() {
        sell(100, 1000, 100, 0);
        refund(1000, 0, 500, 450).setPointsRestored(49);
        assertThrows(BadRequestException.class, () -> refund(1000, 500, 1000, 0));
        assertEquals(54, customer.getLoyaltyPoints());
    }

    @Test
    void overflowCannotWrapTheSpendableBalance() {
        assertThrows(BadRequestException.class, () -> sell(Integer.MAX_VALUE, 100, 0, 0));
        assertEquals(Integer.MAX_VALUE, customer.getLoyaltyPoints());
    }

    @Test
    void incompleteSnapshotIsRejected() {
        order.setPointsEarned(0);
        assertThrows(BadRequestException.class, () -> refund(100, 0, 100, 0));
    }
}
