package com.badwallet.api.application.dto.response;

import com.badwallet.api.domain.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PaymentResponse {
    private Long id;
    private String walletCode;
    private String serviceName;
    private String factureReference;
    private BigDecimal amount;
    private PaymentStatus status;
    private String message;
    private LocalDateTime createdAt;
}
