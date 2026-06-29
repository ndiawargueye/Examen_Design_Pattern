package com.badwallet.api.patterns.command;

import com.badwallet.api.domain.model.Wallet;
import java.math.BigDecimal;

/**
 * Command Pattern - Commande de dépôt
 */
public class DepositCommand implements WalletCommand {

    private final Wallet wallet;
    private final BigDecimal amount;

    public DepositCommand(Wallet wallet, BigDecimal amount) {
        this.wallet = wallet;
        this.amount = amount;
    }

    @Override
    public void execute() {
        wallet.setBalance(wallet.getBalance().add(amount));
    }

    @Override
    public void undo() {
        wallet.setBalance(wallet.getBalance().subtract(amount));
    }
}
