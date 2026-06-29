package com.badwallet.api.patterns.command;

import com.badwallet.api.domain.model.Wallet;
import java.math.BigDecimal;

/**
 * Command Pattern - Commande de retrait
 */
public class WithdrawCommand implements WalletCommand {

    private final Wallet wallet;
    private final BigDecimal amount;
    private final BigDecimal fees;

    public WithdrawCommand(Wallet wallet, BigDecimal amount, BigDecimal fees) {
        this.wallet = wallet;
        this.amount = amount;
        this.fees = fees;
    }

    @Override
    public void execute() {
        wallet.setBalance(wallet.getBalance().subtract(amount).subtract(fees));
    }

    @Override
    public void undo() {
        wallet.setBalance(wallet.getBalance().add(amount).add(fees));
    }
}
