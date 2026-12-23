package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.entity.Customer;
import com.megasupply.pos_backend.entity.Orders;
import com.megasupply.pos_backend.entity.ReturnTransaction;
import com.megasupply.pos_backend.exception.BadRequestException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** One point per full Rs. 100 paid. Call only with the customer locked. */
final class LoyaltyCalculator {
    private LoyaltyCalculator() {}

    static void recordSale(Orders order, Customer customer, int redeemed) {
        if (redeemed < 0 || redeemed > customer.getLoyaltyPoints()) throw inconsistent();
        int earned = award(money(order.getTotalAmount()));
        settle(customer, (long) earned - redeemed);
        order.setPointsEarned(earned);
        order.setPointsRedeemed(redeemed);
    }

    static void adjustReturn(Orders order, Customer customer, List<ReturnTransaction> history,
                             RefundCalculator.Result amounts, ReturnTransaction tx) {
        // Combined discounts on legacy orders do not identify points. Never guess.
        if (order.getPointsEarned() == null && order.getPointsRedeemed() == null) return;
        if (order.getPointsEarned() == null || order.getPointsRedeemed() == null) throw inconsistent();
        int earned = order.getPointsEarned();
        int redeemed = order.getPointsRedeemed();
        if (earned < 0 || redeemed < 0 || BigDecimal.valueOf(redeemed).compareTo(money(order.getDiscountAmount())) > 0) {
            throw inconsistent();
        }

        long reversed = 0, restored = 0;
        for (ReturnTransaction old : history) {
            if (old.getPointsReversed() == null || old.getPointsRestored() == null
                    || old.getPointsReversed() < 0 || old.getPointsRestored() < 0) throw inconsistent();
            reversed += old.getPointsReversed();
            restored += old.getPointsRestored();
        }
        // Check the recorded deltas before applying more. A partial migration or
        // a refund by an older server must never silently grant extra points.
        if (earned - reversed != award(money(order.getTotalAmount()))
                || restored != share(redeemed, amounts.priorGross(), amounts.gross())) throw inconsistent();

        int reverseNow = earned - (int) reversed - award(amounts.remainingAmount());
        int restoreNow = share(redeemed, amounts.returnedGross(), amounts.gross()) - (int) restored;
        if (reverseNow < 0 || restoreNow < 0) throw inconsistent();
        settle(customer, (long) restoreNow - reverseNow);
        tx.setPointsReversed(reverseNow);
        tx.setPointsRestored(restoreNow);
    }

    // Use sale-time gross weights even on fully points-funded (zero cash) purchases.
    // Round only the cumulative entitlement so the last return restores every point.
    private static int share(int redeemed, BigDecimal returned, BigDecimal gross) {
        if (redeemed == 0) return 0;
        if (gross.signum() <= 0 || returned.signum() < 0 || returned.compareTo(gross) > 0) throw inconsistent();
        return returned.multiply(BigDecimal.valueOf(redeemed)).divide(gross, 0, RoundingMode.DOWN).intValueExact();
    }

    private static int award(BigDecimal net) {
        if (net.signum() < 0) throw inconsistent();
        BigDecimal points = net.movePointLeft(2).setScale(0, RoundingMode.DOWN);
        if (points.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0) throw inconsistent();
        return points.intValueExact();
    }

    private static BigDecimal money(double amount) {
        if (!Double.isFinite(amount)) throw inconsistent();
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }

    // If points were already spent, carry the shortfall against future credits.
    // Never reduce a cash refund or expose a negative spendable balance.
    private static void settle(Customer customer, long delta) {
        int available = customer.getLoyaltyPoints();
        long debt = customer.getLoyaltyDebt() == null ? 0L : customer.getLoyaltyDebt();
        if (available < 0 || debt < 0 || (available > 0 && debt > 0)) throw inconsistent();
        try {
            long balance = Math.addExact(available - debt, delta);
            int spendable = Math.toIntExact(Math.max(0L, balance));
            long pending = balance < 0 ? Math.negateExact(balance) : 0L;
            customer.setLoyaltyPoints(spendable);
            customer.setLoyaltyDebt(pending);
        } catch (ArithmeticException ex) {
            throw inconsistent();
        }
    }

    private static BadRequestException inconsistent() {
        return new BadRequestException("Check loyalty balances and return history. No changes were saved.");
    }
}
