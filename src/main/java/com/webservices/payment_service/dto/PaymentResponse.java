package com.webservices.payment_service.dto;

import com.webservices.payment_service.enums.PaymentStatus;
import lombok.*;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private UUID id;
    private UUID reservationId;
    private BigDecimal montant;
    private PaymentStatus statut;
    private LocalDateTime datePaiement;
}