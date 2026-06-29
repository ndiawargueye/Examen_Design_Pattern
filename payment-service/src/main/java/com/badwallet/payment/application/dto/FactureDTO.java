package com.badwallet.payment.application.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FactureDTO {
    private String reference;
    private String serviceName;
    private String walletCode;
    private BigDecimal amount;
    private LocalDate dueDate;
    private String status;
    private String unite;
}
