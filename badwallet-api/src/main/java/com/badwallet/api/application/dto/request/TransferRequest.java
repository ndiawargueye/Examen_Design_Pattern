package com.badwallet.api.application.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferRequest {

    @NotBlank(message = "Le téléphone émetteur est obligatoire")
    private String senderPhone;

    @NotBlank(message = "Le téléphone récepteur est obligatoire")
    private String receiverPhone;

    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "1.0", message = "Le montant minimum de transfert est 1")
    private BigDecimal amount;
}
