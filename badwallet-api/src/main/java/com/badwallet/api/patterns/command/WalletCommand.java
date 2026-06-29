package com.badwallet.api.patterns.command;

/**
 * Command Pattern - Interface commande
 */
public interface WalletCommand {
    void execute();
    void undo();
}
