package com.badwallet.api.application.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class BalanceResponse {
    private String phoneNumber;
    private BigDecimal balance;
    private String currency;
}
