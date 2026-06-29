package com.badwallet.api.patterns.factory;

import com.badwallet.api.domain.enums.TransactionStatus;
import com.badwallet.api.domain.enums.TransactionType;
import com.badwallet.api.domain.model.Transaction;
import com.badwallet.api.domain.model.Wallet;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Factory Pattern - Crée les transactions selon leur type
 */
@Component
public class TransactionFactory {

    public Transaction createDeposit(Wallet wallet, BigDecimal amount) {
        return Transaction.builder()
                .wallet(wallet)
                .type(TransactionType.DEPOSIT)
                .amount(amount)
                .fees(BigDecimal.ZERO)
                .status(TransactionStatus.SUCCESS)
                .reference("DEP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .description("Dépôt de " + amount + " " + wallet.getCurrency())
                .build();
    }

    public Transaction createWithdraw(Wallet wallet, BigDecimal amount, BigDecimal fees) {
        return Transaction.builder()
                .wallet(wallet)
                .type(TransactionType.WITHDRAW)
                .amount(amount)
                .fees(fees)
                .status(TransactionStatus.SUCCESS)
                .reference("WIT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .description("Retrait de " + amount + " (frais: " + fees + ") " + wallet.getCurrency())
                .build();
    }

    public Transaction createTransfer(Wallet wallet, BigDecimal amount, String description) {
        return Transaction.builder()
                .wallet(wallet)
                .type(TransactionType.TRANSFER)
                .amount(amount)
                .fees(BigDecimal.ZERO)
                .status(TransactionStatus.SUCCESS)
                .reference("TRF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .description(description)
                .build();
    }

    public Transaction createBillPayment(Wallet wallet, BigDecimal amount, String serviceName, String factureRef) {
        return Transaction.builder()
                .wallet(wallet)
                .type(TransactionType.BILL_PAYMENT)
                .amount(amount)
                .fees(BigDecimal.ZERO)
                .status(TransactionStatus.SUCCESS)
                .reference("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .description("Paiement facture " + serviceName + " ref: " + factureRef)
                .build();
    }
}
