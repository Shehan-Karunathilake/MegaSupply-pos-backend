package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.RejectedOrderDTO;
import com.megasupply.pos_backend.dto.RejectedOrderRequestDTO;
import com.megasupply.pos_backend.entity.RejectedOrder;
import com.megasupply.pos_backend.exception.BadRequestException;
import com.megasupply.pos_backend.exception.NotFoundException;
import com.megasupply.pos_backend.repo.OrdersRepo;
import com.megasupply.pos_backend.repo.RejectedOrderRepo;
import com.megasupply.pos_backend.util.SecurityUtils;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Keeps the offline orders that the server refused, so they are not lost when a browser is cleared or a
 * computer is replaced, and so a manager on ANY computer can review them.
 */
@Service
@Slf4j
public class RejectedOrderService {

    public static final String PENDING = "PENDING";
    public static final String RESOLVED = "RESOLVED";
    public static final String DISMISSED = "DISMISSED";

    private static final int MAX_REASON_LENGTH = 500;

    private final RejectedOrderRepo rejectedOrderRepo;
    private final OrdersRepo ordersRepo;

    public RejectedOrderService(RejectedOrderRepo rejectedOrderRepo, OrdersRepo ordersRepo) {
        this.rejectedOrderRepo = rejectedOrderRepo;
        this.ordersRepo = ordersRepo;
    }

    /**
     * Stores a refused order. Reporting the same order twice (for example after a retry) keeps only one record.
     *
     * @param request The order (as JSON) and the reason it was refused.
     * @return The stored record.
     */
    @Transactional
    public RejectedOrderDTO record(RejectedOrderRequestDTO request) {
        if (request.getClientOrderId() == null || request.getClientOrderId().isBlank()) {
            throw new BadRequestException("clientOrderId is required.");
        }
        if (request.getOrderJson() == null || request.getOrderJson().isBlank()) {
            throw new BadRequestException("The order data is required.");
        }

        Optional<RejectedOrder> existing = rejectedOrderRepo.findByClientOrderId(request.getClientOrderId());
        if (existing.isPresent()) {
            return toDto(existing.get());
        }

        RejectedOrder entity = new RejectedOrder();
        entity.setClientOrderId(request.getClientOrderId());
        entity.setCustomerId(request.getCustomerId());
        entity.setTotalAmount(request.getTotalAmount());
        entity.setReason(truncate(request.getReason()));
        entity.setOrderJson(request.getOrderJson());
        entity.setStatus(PENDING);
        RejectedOrder saved = rejectedOrderRepo.save(entity);

        log.warn("Offline order {} was refused and saved for review (reported by '{}'): {}",
                saved.getClientOrderId(), SecurityUtils.currentUsername(), saved.getReason());
        return toDto(saved);
    }

    /** @return the refused orders that still need attention, newest first. */
    public List<RejectedOrderDTO> listPending() {
        return rejectedOrderRepo.findByStatusOrderByReportedAtDesc(PENDING).stream()
                .map(this::toDto)
                .toList();
    }

    /**
     * Marks a refused order as resolved. This is only allowed when the order really exists in the sales
     * records now, so nobody can hide a refused order without saving it.
     */
    @Transactional
    public String resolve(Long rejectedId) {
        RejectedOrder rejected = find(rejectedId);
        if (!PENDING.equals(rejected.getStatus())) {
            return "Already " + rejected.getStatus().toLowerCase() + ".";
        }
        if (ordersRepo.findByClientOrderId(rejected.getClientOrderId()).isEmpty()) {
            throw new BadRequestException("This order has not been saved yet, so it cannot be marked as resolved.");
        }
        close(rejected, RESOLVED);
        return "Marked as resolved.";
    }

    /** Gives up on a refused order (the controller allows administrators only). */
    @Transactional
    public String dismiss(Long rejectedId) {
        RejectedOrder rejected = find(rejectedId);
        if (!PENDING.equals(rejected.getStatus())) {
            return "Already " + rejected.getStatus().toLowerCase() + ".";
        }
        close(rejected, DISMISSED);
        return "Dismissed.";
    }

    private RejectedOrder find(Long rejectedId) {
        return rejectedOrderRepo.findById(rejectedId)
                .orElseThrow(() -> new NotFoundException("Refused order not found with ID: " + rejectedId));
    }

    private void close(RejectedOrder rejected, String newStatus) {
        rejected.setStatus(newStatus);
        rejected.setResolvedBy(SecurityUtils.currentUsername());
        rejected.setResolvedAt(LocalDateTime.now());
        rejectedOrderRepo.save(rejected);
        log.info("Refused order {} marked {} by '{}'", rejected.getClientOrderId(), newStatus, rejected.getResolvedBy());
    }

    private String truncate(String reason) {
        if (reason == null) return null;
        return reason.length() > MAX_REASON_LENGTH ? reason.substring(0, MAX_REASON_LENGTH) : reason;
    }

    private RejectedOrderDTO toDto(RejectedOrder r) {
        return new RejectedOrderDTO(
                r.getRejectedId(), r.getClientOrderId(), r.getCustomerId(), r.getTotalAmount(), r.getReason(),
                r.getOrderJson(), r.getStatus(), r.getReportedBy(), r.getReportedAt(),
                r.getResolvedBy(), r.getResolvedAt());
    }
}
