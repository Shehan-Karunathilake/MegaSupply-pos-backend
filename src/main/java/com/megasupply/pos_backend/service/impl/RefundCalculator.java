package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.entity.OrderDetails;
import com.megasupply.pos_backend.entity.Orders;
import com.megasupply.pos_backend.entity.ReturnTransaction;
import com.megasupply.pos_backend.exception.BadRequestException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Prices returns from the original sale. No current inventory prices are inputs. */
final class RefundCalculator {
    private RefundCalculator() {}

    record Result(BigDecimal refund, BigDecimal remainingAmount, BigDecimal remainingProfit,
                  BigDecimal gross, BigDecimal priorGross, BigDecimal returnedGross) {}
    private record Product(String type, Long id) {}

    static Result calculate(Orders order, List<ReturnTransaction> history,
                            String type, Long id, int quantity) {
        if (quantity <= 0) throw new BadRequestException("Returned quantity must be at least 1.");
        Product requested = new Product(type, id);
        Map<Product, Long> returned = new HashMap<>();
        BigDecimal paidBack = BigDecimal.ZERO;
        for (ReturnTransaction tx : history) {
            if (tx.getReturnedQuantity() <= 0 || tx.getRefundAmount() < 0
                    || !order.getOrderId().equals(tx.getOrderId())) throw inconsistent();
            returned.merge(new Product(tx.getItemType(), tx.getItemId()),
                    (long) tx.getReturnedQuantity(), Long::sum);
            paidBack = paidBack.add(decimal(tx.getRefundAmount()));
        }

        // The API identifies a product, not a line. Consume repeated lines in stable ID order.
        if (order.getOrderDetails() == null || order.getOrderDetails().stream()
                .anyMatch(line -> line == null || line.getOrderDetailId() == null)) throw inconsistent();
        List<OrderDetails> lines = order.getOrderDetails().stream()
                .sorted(Comparator.comparing(OrderDetails::getOrderDetailId)).toList();
        BigDecimal gross = BigDecimal.ZERO;
        BigDecimal returnedGross = BigDecimal.ZERO;
        BigDecimal requestedGross = BigDecimal.ZERO;
        BigDecimal costBefore = BigDecimal.ZERO;
        BigDecimal costAfter = BigDecimal.ZERO;
        long available = 0;
        int needed = quantity;
        boolean found = false;
        for (OrderDetails line : lines) {
            Product product = productOf(line);
            int sold = line.getOrderQty();
            if (sold <= 0 || line.getUnitPrice() < 0) throw inconsistent();
            BigDecimal price = decimal(line.getUnitPrice());
            BigDecimal lineGross = price.multiply(BigDecimal.valueOf(sold));
            // OrderServiceImpl records line profit BEFORE the order-level discount.
            BigDecimal lineCost = lineGross.subtract(decimal(line.getLineProfit()));
            if (money(lineCost).signum() < 0) throw inconsistent();
            gross = gross.add(lineGross);

            long previous = returned.getOrDefault(product, 0L);
            int used = (int) Math.min(previous, sold);
            if (previous > used) returned.put(product, previous - used);
            else returned.remove(product);

            int take = 0;
            if (product.equals(requested)) {
                found = true;
                available += sold - used;
                take = Math.min(needed, sold - used);
                needed -= take;
                requestedGross = requestedGross.add(price.multiply(BigDecimal.valueOf(take)));
            }
            returnedGross = returnedGross.add(price.multiply(BigDecimal.valueOf(used + take)));
            costBefore = costBefore.add(remainingCost(lineCost, sold - used, sold));
            costAfter = costAfter.add(remainingCost(lineCost, sold - used - take, sold));
        }
        if (!found) throw new BadRequestException("This item was not part of order #" + order.getOrderId() + ".");
        if (!returned.isEmpty()) throw inconsistent();
        if (available == 0) throw new BadRequestException("This item has already been fully returned for this order.");
        if (needed != 0) throw new BadRequestException("Only " + available + " unit(s) of this item can still be returned for this order.");

        BigDecimal discount = decimal(order.getDiscountAmount());
        if (discount.signum() < 0 || money(discount).compareTo(money(gross)) > 0) throw inconsistent();
        BigDecimal net = money(gross.subtract(discount));
        BigDecimal balance = money(decimal(order.getTotalAmount()));
        // Do not silently rewrite a previous refund or conflicting historical profit.
        if (balance.signum() < 0 || money(balance.add(paidBack)).compareTo(net) != 0
                || money(decimal(order.getTotalProfit())).compareTo(money(balance.subtract(costBefore))) != 0) {
            throw inconsistent();
        }

        // Round the cumulative entitlement only once, then subtract actual prior payouts.
        // The last unit therefore consumes the exact outstanding cents.
        BigDecimal cumulative = gross.signum() == 0 ? net
                : net.multiply(returnedGross).divide(gross, 2, RoundingMode.HALF_UP);
        BigDecimal refund = money(cumulative.subtract(paidBack));
        if (refund.signum() < 0 || refund.compareTo(balance) > 0
                || refund.compareTo(requestedGross.setScale(2, RoundingMode.CEILING)) > 0) {
            throw inconsistent();
        }
        BigDecimal remaining = balance.subtract(refund);
        return new Result(refund, remaining, money(remaining.subtract(costAfter)),
                gross, returnedGross.subtract(requestedGross), returnedGross);
    }

    private static Product productOf(OrderDetails line) {
        if ((line.getMobilePhone() == null) == (line.getAccessory() == null)) throw inconsistent();
        return line.getMobilePhone() != null
                ? new Product("MOBILE_PHONE", line.getMobilePhone().getPhoneId())
                : new Product("ACCESSORY", line.getAccessory().getAccessoryId());
    }

    private static BigDecimal remainingCost(BigDecimal cost, int left, int sold) {
        return cost.multiply(BigDecimal.valueOf(left)).divide(BigDecimal.valueOf(sold), 12, RoundingMode.HALF_UP);
    }

    private static BigDecimal decimal(double value) {
        if (!Double.isFinite(value)) throw inconsistent();
        return BigDecimal.valueOf(value);
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private static BadRequestException inconsistent() {
        return new BadRequestException("Order totals or earlier returns need review. No refund was recorded.");
    }
}
