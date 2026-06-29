package com.badwallet.api.application.dto.request;

import com.badwallet.api.domain.enums.PaymentMethod;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepositRequest {

    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "1.0", message = "Le montant minimum de dépôt est 1")
    private BigDecimal amount;

    @NotNull(message = "La méthode de paiement est obligatoire")
    private PaymentMethod paymentMethod;
}
