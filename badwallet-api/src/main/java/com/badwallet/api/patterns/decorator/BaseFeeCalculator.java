package com.badwallet.api.patterns.decorator;

import java.math.BigDecimal;

/**
 * Decorator Pattern - Calculateur de base (frais zéro)
 */
public class BaseFeeCalculator implements FeeCalculator {

    @Override
    public BigDecimal calculate(BigDecimal amount) {
        return BigDecimal.ZERO;
    }

    @Override
    public String getDescription() {
        return "Sans frais";
    }
}
