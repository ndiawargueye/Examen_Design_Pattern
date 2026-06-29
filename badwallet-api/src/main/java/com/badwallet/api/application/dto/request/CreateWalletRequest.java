package com.badwallet.api.application.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateWalletRequest {

    @NotBlank(message = "Le numéro de téléphone est obligatoire")
    @Pattern(regexp = "^\\+221[0-9]{9}$", message = "Format téléphone invalide (+221XXXXXXXXX)")
    private String phoneNumber;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format email invalide")
    private String email;

    @NotNull(message = "Le solde initial est obligatoire")
    @DecimalMin(value = "0.0", inclusive = true, message = "Le solde initial doit être >= 0")
    private BigDecimal initialBalance;

    @NotBlank(message = "Le code est obligatoire")
    private String code;

    @NotBlank(message = "La devise est obligatoire")
    private String currency;
}
