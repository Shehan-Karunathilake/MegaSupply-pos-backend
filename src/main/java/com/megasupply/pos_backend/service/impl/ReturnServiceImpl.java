package com.megasupply.pos_backend.service.impl;

import com.megasupply.pos_backend.dto.ReturnRequestDTO;
import com.megasupply.pos_backend.entity.Accessory;
import com.megasupply.pos_backend.entity.MobilePhone;
import com.megasupply.pos_backend.entity.Orders;
import com.megasupply.pos_backend.entity.ReturnTransaction;
import com.megasupply.pos_backend.repo.AccessoryRepo;
import com.megasupply.pos_backend.repo.MobilePhoneRepo;
import com.megasupply.pos_backend.repo.OrdersRepo;
import com.megasupply.pos_backend.repo.ReturnTransactionRepo;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.CacheEvict;

/**
 * Service implementation handling complex return and refund operations for the Mega Supply POS.
 * Orchestrates inventory replenishment, financial deduplication (including net profit adjustments),
 * and strictly audits the transaction acting as a digital credit note.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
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
     * Uses @Transactional to ensure that if any step fails (e.g., inventory save fails),
     * the entire financial operation is rolled back to prevent data inconsistency.
     *
     * @param requestDTO The payload containing return specifics (Order ID, Item Details, Refund Amount).
     * @return A success confirmation message upon successful completion.
     */

    @CacheEvict(value = {"mobilePhonesCache", "accessoriesCache"}, allEntries = true)
    @Transactional
    public String processReturn(ReturnRequestDTO requestDTO) {

        // 1. Fetch the original order to adjust financial metrics
        Orders existingOrder = ordersRepo.findById(requestDTO.getOrderId())
                .orElseThrow(() -> new RuntimeException("Original order not found in the database!"));

        double itemBuyingPrice = 0.0;

        // 2. Identify the item type, replenish inventory, and fetch its original buying price
        if (requestDTO.getItemType().equalsIgnoreCase("MOBILE_PHONE")) {
            MobilePhone phone = mobilePhoneRepo.findById(requestDTO.getItemId())
                    .orElseThrow(() -> new RuntimeException("Mobile Phone not found in inventory!"));

            itemBuyingPrice = phone.getBuyingPrice();

            // Replenish the physical stock quantity
            phone.setStockQuantity(phone.getStockQuantity() + requestDTO.getReturnedQuantity());
            mobilePhoneRepo.save(phone);

        } else if (requestDTO.getItemType().equalsIgnoreCase("ACCESSORY")) {
            Accessory accessory = accessoryRepo.findById(requestDTO.getItemId())
                    .orElseThrow(() -> new RuntimeException("Accessory not found in inventory!"));

            itemBuyingPrice = accessory.getBuyingPrice();

            // Replenish the physical stock quantity
            accessory.setStockQuantity(accessory.getStockQuantity() + requestDTO.getReturnedQuantity());
            accessoryRepo.save(accessory);

        } else {
            throw new IllegalArgumentException("Invalid item type provided for return.");
        }

        // 3. Dynamically calculate the lost profit due to this return
        // Lost Profit = Refunded Amount - (Original Cost Price * Returned Quantity)
        double returnedItemTotalCost = itemBuyingPrice * requestDTO.getReturnedQuantity();
        double lostProfit = requestDTO.getRefundAmount() - returnedItemTotalCost;

        // 4. Adjust the total revenue and total net profit of the original order
        existingOrder.setTotalAmount(existingOrder.getTotalAmount() - requestDTO.getRefundAmount());
        existingOrder.setTotalProfit(existingOrder.getTotalProfit() - lostProfit);
        ordersRepo.save(existingOrder);

        // 5. Log the official return transaction for strict auditing and compliance
        ReturnTransaction returnTx = new ReturnTransaction();
        returnTx.setOrderId(requestDTO.getOrderId());
        returnTx.setItemId(requestDTO.getItemId());
        returnTx.setItemType(requestDTO.getItemType().toUpperCase());
        returnTx.setReturnedQuantity(requestDTO.getReturnedQuantity());
        returnTx.setRefundAmount(requestDTO.getRefundAmount());
        returnTx.setReturnReason(requestDTO.getReturnReason());

        returnRepo.save(returnTx);

        return "Return processed successfully. Inventory replenished and financial ledgers updated.";
    }
}