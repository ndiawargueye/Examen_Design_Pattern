package com.badwallet.api.patterns.decorator;

import java.math.BigDecimal;

/**
 * Decorator Pattern - Interface de calcul des frais
 */
public interface FeeCalculator {
    BigDecimal calculate(BigDecimal amount);
    String getDescription();
}
