package com.badwallet.api.patterns.strategy;

import com.badwallet.api.domain.model.Wallet;
import java.math.BigDecimal;

/**
 * Strategy Pattern - Interface pour les méthodes de paiement
 */
public interface DepositStrategy {
    void deposit(Wallet wallet, BigDecimal amount);
    String getMethodName();
}
