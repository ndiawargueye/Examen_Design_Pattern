package com.badwallet.api.application.dto.response;

import com.badwallet.api.domain.enums.TransactionStatus;
import com.badwallet.api.domain.enums.TransactionType;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponse {
    private Long id;
    private Long walletId;
    private TransactionType type;
    private BigDecimal amount;
    private BigDecimal fees;
    private TransactionStatus status;
    private String reference;
    private String description;
    private LocalDateTime createdAt;
}
