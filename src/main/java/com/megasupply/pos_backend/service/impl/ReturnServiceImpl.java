package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.ReturnRequestDTO;
import com.megasupply.pos_backend.entity.Accessory;
import com.megasupply.pos_backend.entity.MobilePhone;
import com.megasupply.pos_backend.entity.OrderDetails;
import com.megasupply.pos_backend.entity.Orders;
import com.megasupply.pos_backend.entity.ReturnTransaction;
import com.megasupply.pos_backend.exception.BadRequestException;
import com.megasupply.pos_backend.exception.NotFoundException;
import com.megasupply.pos_backend.repo.AccessoryRepo;
import com.megasupply.pos_backend.repo.MobilePhoneRepo;
import com.megasupply.pos_backend.repo.OrdersRepo;
import com.megasupply.pos_backend.repo.ReturnTransactionRepo;
import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import com.megasupply.pos_backend.util.SecurityUtils;
import com.megasupply.pos_backend.dto.ReturnHistoryDTO;

/**
 * Service implementation handling complex return and refund operations for the Mega Supply POS.
 * Orchestrates inventory replenishment, financial deduplication (including net profit adjustments),
 * and strictly audits the transaction acting as a digital credit note.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
@Slf4j
public class ReturnServiceImpl {

    private final ReturnTransactionRepo returnRepo;
    private final OrdersRepo ordersRepo;
    private final MobilePhoneRepo mobilePhoneRepo;
    private final AccessoryRepo accessoryRepo;

    /**
     * Constructor-based dependency injection for required repositories.
     */
    public ReturnServiceImpl(ReturnTransactionRepo returnRepo,
                             OrdersRepo ordersRepo,
                             MobilePhoneRepo mobilePhoneRepo,
                             AccessoryRepo accessoryRepo) {
        this.returnRepo = returnRepo;
        this.ordersRepo = ordersRepo;
        this.mobilePhoneRepo = mobilePhoneRepo;
        this.accessoryRepo = accessoryRepo;
    }

    /**
     * Processes a product return ensuring strict ACID compliance.
     * Uses @Transactional so that if any step fails the whole operation is rolled back.
     *
     * @param requestDTO The payload containing return specifics (Order ID, Item ID/type, Quantity, Reason).
     * @return A success confirmation message upon successful completion.
     */
    @CacheEvict(value = {"mobilePhonesCache", "accessoriesCache"}, allEntries = true) // stock changes -> clear cached lists
    @Transactional
    public String processReturn(ReturnRequestDTO requestDTO) {

        // 0. Validate the incoming request (never trust the client)
        if (requestDTO.getOrderId() == null || requestDTO.getItemId() == null || requestDTO.getItemType() == null) {
            throw new BadRequestException("Order ID, Item ID and Item Type are required.");
        }
        if (requestDTO.getReturnedQuantity() <= 0) {
            throw new BadRequestException("Returned quantity must be at least 1.");
        }
        String itemType = requestDTO.getItemType().trim().toUpperCase();
        if (!itemType.equals("MOBILE_PHONE") && !itemType.equals("ACCESSORY")) {
            throw new BadRequestException("Invalid item type provided for return.");
        }
        if (requestDTO.getReturnReason() != null && requestDTO.getReturnReason().length() > 255) {
            throw new BadRequestException("Return reason must be 255 characters or fewer.");
        }

        Long itemId = requestDTO.getItemId();
        int quantity = requestDTO.getReturnedQuantity();

        // 1. Fetch the original order and LOCK it so two refunds cannot run at the same time
        Orders existingOrder = ordersRepo.findByIdForUpdate(requestDTO.getOrderId())
                .orElseThrow(() -> new NotFoundException("Original order not found in the database!"));

        // 2. Find what the customer really bought on this order (quantity and price paid per unit)
        int purchasedQty = 0;
        double unitPrice = 0.0;
        double grossTotal = 0.0;
        for (OrderDetails line : existingOrder.getOrderDetails()) {
            grossTotal += line.getUnitPrice() * line.getOrderQty();

            boolean sameItem = itemType.equals("MOBILE_PHONE")
                    ? line.getMobilePhone() != null && itemId.equals(line.getMobilePhone().getPhoneId())
                    : line.getAccessory() != null && itemId.equals(line.getAccessory().getAccessoryId());

            if (sameItem) {
                purchasedQty += line.getOrderQty();
                unitPrice = line.getUnitPrice();
            }
        }
        if (purchasedQty == 0) {
            throw new BadRequestException("This item was not part of order #" + existingOrder.getOrderId() + ".");
        }

        // 3. Stop over-returning: earlier returns + this one must not exceed the quantity bought
        int alreadyReturned = 0;
        List<ReturnTransaction> earlierReturns =
                returnRepo.findByOrderIdAndItemIdAndItemType(existingOrder.getOrderId(), itemId, itemType);
        for (ReturnTransaction earlier : earlierReturns) {
            alreadyReturned += earlier.getReturnedQuantity();
        }
        int returnable = purchasedQty - alreadyReturned;
        if (returnable <= 0) {
            throw new BadRequestException("This item has already been fully returned for this order.");
        }
        if (quantity > returnable) {
            throw new BadRequestException("Only " + returnable + " unit(s) of this item can still be returned for this order.");
        }

        // 4. The SERVER calculates the refund: price paid x quantity, minus this item's share of the order discount
        double discountRate = grossTotal > 0 ? existingOrder.getDiscountAmount() / grossTotal : 0.0;
        double refundAmount = round2(Math.max(0.0, unitPrice * quantity * (1.0 - discountRate)));

        double itemBuyingPrice;

        // 5. Replenish inventory and fetch the item's buying price
        if (itemType.equals("MOBILE_PHONE")) {
            MobilePhone phone = mobilePhoneRepo.findById(itemId)
                    .orElseThrow(() -> new NotFoundException("Mobile Phone not found in inventory!"));
            itemBuyingPrice = phone.getBuyingPrice();

            phone.setStockQuantity(phone.getStockQuantity() + quantity);
            mobilePhoneRepo.save(phone);
        } else {
            Accessory accessory = accessoryRepo.findById(itemId)
                    .orElseThrow(() -> new NotFoundException("Accessory not found in inventory!"));
            itemBuyingPrice = accessory.getBuyingPrice();

            accessory.setStockQuantity(accessory.getStockQuantity() + quantity);
            accessoryRepo.save(accessory);
        }

        // 6. Lost Profit = Refunded Amount - (Cost Price * Returned Quantity)
        double returnedItemTotalCost = itemBuyingPrice * quantity;
        double lostProfit = refundAmount - returnedItemTotalCost;

        // 7. Adjust the total revenue and total net profit of the original order
        existingOrder.setTotalAmount(Math.max(0.0, existingOrder.getTotalAmount() - refundAmount));
        existingOrder.setTotalProfit(existingOrder.getTotalProfit() - lostProfit);
        ordersRepo.save(existingOrder);

        // 8. Log the official return transaction for strict auditing and compliance
        ReturnTransaction returnTx = new ReturnTransaction();
        returnTx.setOrderId(existingOrder.getOrderId());
        returnTx.setItemId(itemId);
        returnTx.setItemType(itemType);
        returnTx.setReturnedQuantity(quantity);
        returnTx.setRefundAmount(refundAmount);
        returnTx.setReturnReason(requestDTO.getReturnReason());
        returnRepo.save(returnTx);

        // Audit trail: refunds are money going OUT, so they are always logged
        log.info("Return processed by '{}': order #{}, {} x {} #{}, refund Rs. {}",
                SecurityUtils.currentUsername(), existingOrder.getOrderId(), quantity, itemType, itemId, refundAmount);

        return "Return processed successfully. Refund amount: Rs. " + String.format("%.2f", refundAmount)
                + ". Inventory replenished and financial ledgers updated.";
    }

    /** Rounds a money value to 2 decimal places. */
    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /**
     * Returns the 500 most recent returns, newest first. Used by the administrator's return history screen.
     *
     * @return The return history lines.
     */
    public List<ReturnHistoryDTO> getReturnHistory() {
        return returnRepo.findTop500ByOrderByReturnDateDesc().stream()
                .map(r -> new ReturnHistoryDTO(
                        r.getReturnId(), r.getOrderId(), r.getItemId(), r.getItemType(),
                        r.getReturnedQuantity(), r.getRefundAmount(), r.getReturnReason(),
                        r.getProcessedBy(), r.getReturnDate()))
                .toList();
    }
}
