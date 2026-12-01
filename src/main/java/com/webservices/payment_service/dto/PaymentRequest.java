package com.webservices.payment_service.dto;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;
@Getter 
@Setter 
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {
    @NotNull
    private UUID reservationId;

    @NotNull
    @Positive
    @Digits(integer = 10, fraction = 2)
    private BigDecimal montant;
}
