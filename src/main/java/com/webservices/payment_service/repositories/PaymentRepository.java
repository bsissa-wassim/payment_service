package com.webservices.payment_service.repositories;
import com.webservices.payment_service.entities.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import com.webservices.payment_service.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    boolean existsByReservationIdAndStatus(
        UUID reservationId, PaymentStatus status
    );

    Page<Payment> findByStatus(
        PaymentStatus status, Pageable pageable
    );

    Page<Payment> findByReservationId(
        UUID reservationId, Pageable pageable
    );

    Page<Payment> findByReservationIdAndStatus(
        UUID reservationId, PaymentStatus status, Pageable pageable
    );
}