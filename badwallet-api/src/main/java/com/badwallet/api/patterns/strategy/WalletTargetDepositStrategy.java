package com.badwallet.api.patterns.strategy;

import com.badwallet.api.domain.model.Wallet;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

/**
 * Strategy Pattern - Dépôt depuis un wallet cible
 */
@Component
public class WalletTargetDepositStrategy implements DepositStrategy {

    @Override
    public void deposit(Wallet wallet, BigDecimal amount) {
        // Logique de dépôt depuis un autre portefeuille
        wallet.setBalance(wallet.getBalance().add(amount));
    }

    @Override
    public String getMethodName() {
        return "WALLET_TARGET";
    }
}
