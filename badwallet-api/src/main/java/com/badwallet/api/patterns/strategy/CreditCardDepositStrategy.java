package com.badwallet.api.patterns.strategy;

import com.badwallet.api.domain.model.Wallet;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

/**
 * Strategy Pattern - Dépôt par carte de crédit
 */
@Component
public class CreditCardDepositStrategy implements DepositStrategy {

    @Override
    public void deposit(Wallet wallet, BigDecimal amount) {
        // Logique de dépôt par carte de crédit
        // Pas de frais supplémentaires pour la carte de crédit
        wallet.setBalance(wallet.getBalance().add(amount));
    }

    @Override
    public String getMethodName() {
        return "CREDIT_CARD";
    }
}
