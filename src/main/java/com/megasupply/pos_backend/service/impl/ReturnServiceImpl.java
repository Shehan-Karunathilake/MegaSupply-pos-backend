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
import java.util.Locale;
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
        if (requestDTO == null || requestDTO.getOrderId() == null || requestDTO.getItemId() == null || requestDTO.getItemType() == null) {
            throw new BadRequestException("Order ID, Item ID and Item Type are required.");
        }
        if (requestDTO.getReturnedQuantity() <= 0) {
            throw new BadRequestException("Returned quantity must be at least 1.");
        }
        String itemType = requestDTO.getItemType().trim().toUpperCase(Locale.ROOT);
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

        // Lock the inventory row before lazy order details can load a stale stock value.
        boolean isPhone = itemType.equals("MOBILE_PHONE");
        MobilePhone phone = isPhone ? mobilePhoneRepo.findByIdForUpdate(itemId)
                .orElseThrow(() -> new NotFoundException("Mobile phone not found in inventory!")) : null;
        Accessory accessory = isPhone ? null : accessoryRepo.findByIdForUpdate(itemId)
                .orElseThrow(() -> new NotFoundException("Accessory not found in inventory!"));

        RefundCalculator.Result amounts = RefundCalculator.calculate(existingOrder,
                returnRepo.findByOrderId(existingOrder.getOrderId()), itemType, itemId, quantity);
        double refundAmount = amounts.refund().doubleValue();

        int stock = isPhone ? phone.getStockQuantity() : accessory.getStockQuantity();
        if (stock > Integer.MAX_VALUE - quantity) {
            throw new BadRequestException("Returned quantity exceeds the inventory limit.");
        }
        if (isPhone) {
            phone.setStockQuantity(stock + quantity);
            mobilePhoneRepo.save(phone);
        } else {
            accessory.setStockQuantity(stock + quantity);
            accessoryRepo.save(accessory);
        }

        existingOrder.setTotalAmount(amounts.remainingAmount().doubleValue());
        existingOrder.setTotalProfit(amounts.remainingProfit().doubleValue());
        ordersRepo.save(existingOrder);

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

        return "Return processed successfully. Refund amount: Rs. " + amounts.refund().toPlainString()
                + ". Inventory replenished and financial ledgers updated.";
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
