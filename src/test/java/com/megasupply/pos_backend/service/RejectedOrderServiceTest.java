package com.megasupply.pos_backend.service;

import com.megasupply.pos_backend.dto.RejectedOrderDTO;
import com.megasupply.pos_backend.dto.RejectedOrderRequestDTO;
import com.megasupply.pos_backend.entity.Orders;
import com.megasupply.pos_backend.entity.RejectedOrder;
import com.megasupply.pos_backend.exception.BadRequestException;
import com.megasupply.pos_backend.exception.NotFoundException;
import com.megasupply.pos_backend.repo.OrdersRepo;
import com.megasupply.pos_backend.repo.RejectedOrderRepo;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for RejectedOrderService. Fake repositories (Mockito) are used, so no database is needed.
 */
class RejectedOrderServiceTest {

    private final RejectedOrderRepo rejectedOrderRepo = mock(RejectedOrderRepo.class);
    private final OrdersRepo ordersRepo = mock(OrdersRepo.class);
    private final RejectedOrderService service = new RejectedOrderService(rejectedOrderRepo, ordersRepo);

    private RejectedOrderRequestDTO request(String clientOrderId) {
        RejectedOrderRequestDTO dto = new RejectedOrderRequestDTO();
        dto.setClientOrderId(clientOrderId);
        dto.setCustomerId(3L);
        dto.setTotalAmount(5000);
        dto.setReason("Discounts above 10.0% of the bill need an administrator.");
        dto.setOrderJson("{\"clientOrderId\":\"" + clientOrderId + "\"}");
        return dto;
    }

    private RejectedOrder pending(String clientOrderId) {
        RejectedOrder entity = new RejectedOrder();
        entity.setRejectedId(9L);
        entity.setClientOrderId(clientOrderId);
        entity.setStatus(RejectedOrderService.PENDING);
        return entity;
    }

    @Test
    void aNewRefusedOrderIsStoredAsPending() {
        when(rejectedOrderRepo.findByClientOrderId("c1")).thenReturn(Optional.empty());
        when(rejectedOrderRepo.save(any(RejectedOrder.class))).thenAnswer(call -> call.getArgument(0));

        RejectedOrderDTO stored = service.record(request("c1"));

        assertEquals("PENDING", stored.getStatus());
        assertEquals("c1", stored.getClientOrderId());
    }

    @Test
    void reportingTheSameOrderTwiceStoresItOnce() {
        when(rejectedOrderRepo.findByClientOrderId("c1")).thenReturn(Optional.of(pending("c1")));

        service.record(request("c1"));

        verify(rejectedOrderRepo, never()).save(any(RejectedOrder.class));
    }

    @Test
    void anOrderWithoutAnIdIsRefused() {
        assertThrows(BadRequestException.class, () -> service.record(request(" ")));
    }

    @Test
    void resolveIsRefusedWhileTheOrderIsNotSaved() {
        when(rejectedOrderRepo.findById(9L)).thenReturn(Optional.of(pending("c1")));
        when(ordersRepo.findByClientOrderId("c1")).thenReturn(Optional.empty());

        assertThrows(BadRequestException.class, () -> service.resolve(9L));
    }

    @Test
    void resolveWorksOnceTheOrderIsSaved() {
        RejectedOrder entity = pending("c1");
        when(rejectedOrderRepo.findById(9L)).thenReturn(Optional.of(entity));
        when(ordersRepo.findByClientOrderId("c1")).thenReturn(Optional.of(new Orders()));

        service.resolve(9L);

        assertEquals("RESOLVED", entity.getStatus());
    }

    @Test
    void dismissClosesAPendingOrder() {
        RejectedOrder entity = pending("c1");
        when(rejectedOrderRepo.findById(9L)).thenReturn(Optional.of(entity));

        service.dismiss(9L);

        assertEquals("DISMISSED", entity.getStatus());
    }

    @Test
    void anUnknownRefusedOrderIsNotFound() {
        when(rejectedOrderRepo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.dismiss(99L));
    }
}
