package com.badwallet.api.patterns.decorator;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Decorator Pattern - Décorateur frais de retrait (1%, plafonné à 5000 XOF)
 */
public class WithdrawFeeDecorator implements FeeCalculator {

    private static final BigDecimal FEE_RATE = new BigDecimal("0.01");
    private static final BigDecimal FEE_CAP = new BigDecimal("5000");

    private final FeeCalculator wrapped;

    public WithdrawFeeDecorator(FeeCalculator wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public BigDecimal calculate(BigDecimal amount) {
        BigDecimal fee = amount.multiply(FEE_RATE).setScale(2, RoundingMode.HALF_UP);
        return fee.compareTo(FEE_CAP) > 0 ? FEE_CAP : fee;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Frais retrait 1% (plafond 5000 XOF)";
    }
}
