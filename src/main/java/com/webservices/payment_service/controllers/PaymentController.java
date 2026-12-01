package com.webservices.payment_service.controllers;


import com.webservices.payment_service.dto.PageResponse;
import com.webservices.payment_service.dto.PaymentRequest;
import com.webservices.payment_service.dto.PaymentResponse;
import com.webservices.payment_service.enums.PaymentStatus;
import com.webservices.payment_service.services.PaymentService;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.UUID;

import java.net.URI;

import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/paiements")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @Valid @RequestBody PaymentRequest request) {

        PaymentResponse response =
            paymentService.createPayment(request);

        URI location = URI.create(
            "/api/paiements/" + response.getId()
        );

        return ResponseEntity.created(location).body(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable UUID id) {

        PaymentResponse response =
            paymentService.getPaymentById(id);

        return ResponseEntity.ok(response);
    }
    @GetMapping
    public ResponseEntity<PageResponse<PaymentResponse>> getPayments(
            @RequestParam(required = false) UUID reservationId,
            @RequestParam(required = false) PaymentStatus status,
            @ParameterObject
            @PageableDefault(size = 10, sort = "datePaiement",
                            direction = Sort.Direction.DESC)
            Pageable pageable) {

        return ResponseEntity.ok(
            paymentService.getPayments(reservationId, status, pageable)
        );
    }
    @PatchMapping("/{id}/remboursement")
    public ResponseEntity<PaymentResponse> refundPayment(
            @PathVariable UUID id) {

        PaymentResponse response =
            paymentService.refundPayment(id);

        return ResponseEntity.ok(response);
    }

}