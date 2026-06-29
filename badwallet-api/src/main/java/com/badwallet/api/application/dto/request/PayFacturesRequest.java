package com.badwallet.api.application.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayFacturesRequest {

    @NotBlank(message = "Le numéro de téléphone est obligatoire")
    private String phoneNumber;

    @NotBlank(message = "Le nom du service est obligatoire")
    private String serviceName;

    @NotEmpty(message = "La liste des références de factures est obligatoire")
    private List<String> factureReferences;
}
