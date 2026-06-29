package com.badwallet.api.patterns.facade;

import com.badwallet.api.application.dto.response.PaymentResponse;
import com.badwallet.api.application.dto.response.TransactionResponse;
import com.badwallet.api.application.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

/**
 * Facade Pattern - Simplifie les opérations complexes du wallet
 */
@Component
@RequiredArgsConstructor
public class WalletFacade {

    private final WalletService walletService;

    public TransactionResponse deposit(Long walletId, BigDecimal amount,
            com.badwallet.api.domain.enums.PaymentMethod method) {
        return walletService.deposit(walletId, amount, method);
    }

    public TransactionResponse withdraw(String phoneNumber, BigDecimal amount) {
        return walletService.withdraw(phoneNumber, amount);
    }

    public List<TransactionResponse> transfer(String senderPhone,
            String receiverPhone, BigDecimal amount) {
        return walletService.transfer(senderPhone, receiverPhone, amount);
    }

    public PaymentResponse payBill(String phoneNumber, String serviceName, BigDecimal amount) {
        return walletService.payBill(phoneNumber, serviceName, amount);
    }
}
