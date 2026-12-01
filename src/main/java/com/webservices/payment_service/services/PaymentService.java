package com.webservices.payment_service.services;

import com.webservices.payment_service.dto.PageResponse;
import com.webservices.payment_service.dto.PaymentRequest;
import com.webservices.payment_service.dto.PaymentResponse;
import com.webservices.payment_service.entities.Payment;
import com.webservices.payment_service.enums.PaymentStatus;
import com.webservices.payment_service.repositories.PaymentRepository;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.webservices.payment_service.exceptions.PaymentConflictException;
import com.webservices.payment_service.exceptions.PaymentNotFoundException;


import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
@Service
@RequiredArgsConstructor    
public class PaymentService {

    private final PaymentRepository paymentRepository;

    private PaymentResponse toResponse(Payment payment) {

    return new PaymentResponse(
        payment.getId(),
        payment.getReservationId(),
        payment.getMontant(),
        payment.getStatus(),
        payment.getDatePaiement()
    );
    }




    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {

        boolean alreadyPaid =
            paymentRepository.existsByReservationIdAndStatus(
                request.getReservationId(),
                PaymentStatus.ACCEPTE
            );

        if (alreadyPaid) {
            throw new PaymentConflictException(
                "Paiement déjà effectué pour cette réservation"
            );
        }

        Payment payment = new Payment();

        payment.setReservationId(request.getReservationId());
        payment.setMontant(request.getMontant());

        payment.setStatus(
            Math.random() < 0.8
                ? PaymentStatus.ACCEPTE
                : PaymentStatus.REFUSE
        );

        Payment savedPayment = paymentRepository.save(payment);

        return toResponse(savedPayment);
    }
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(UUID id) {

        Payment payment = paymentRepository.findById(id)
            .orElseThrow(() -> new PaymentNotFoundException(
                "Paiement introuvable"
            ));

        return toResponse(payment);
    }
    @Transactional(readOnly = true)
    public PageResponse<PaymentResponse> getPayments(
            UUID reservationId,
            PaymentStatus status,
            Pageable pageable) {

        Page<Payment> payments;

        if (reservationId != null && status != null) {

            payments = paymentRepository
                .findByReservationIdAndStatus(
                    reservationId, status, pageable);

        } else if (reservationId != null) {

            payments = paymentRepository
                .findByReservationId(reservationId, pageable);

        } else if (status != null) {

            payments = paymentRepository
                .findByStatus(status, pageable);

        } else {

            payments = paymentRepository.findAll(pageable);
        }

        Page<PaymentResponse> responses = payments.map(this::toResponse);

        return new PageResponse<>(
            responses.getContent(),
            responses.getNumber(),
            responses.getSize(),
            responses.getTotalElements(),
            responses.getTotalPages()
        );
    }
    @Transactional
    public PaymentResponse refundPayment(UUID id) {

        Payment payment = paymentRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException(
                "Paiement introuvable"
            ));

        if (payment.getStatus() == PaymentStatus.REFUSE) {
            throw new IllegalStateException(
                "Remboursement impossible"
            );
        }

        if (payment.getStatus() == PaymentStatus.REMBOURSE) {
            return toResponse(payment);
        }

        payment.setStatus(PaymentStatus.REMBOURSE);

        return toResponse(payment);
    }
}