package com.badwallet.api.patterns.template;

import com.badwallet.api.domain.enums.TransactionStatus;
import com.badwallet.api.domain.model.Transaction;
import com.badwallet.api.domain.model.Wallet;
import com.badwallet.api.domain.repository.TransactionRepository;
import com.badwallet.api.patterns.observer.TransactionEventManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.math.BigDecimal;

/**
 * Template Method Pattern - Traitement générique d'une transaction
 */
@Slf4j
@RequiredArgsConstructor
public abstract class AbstractTransactionTemplate {

    protected final TransactionRepository transactionRepository;
    protected final TransactionEventManager eventManager;

    // Template Method : algorithme générique
    public final Transaction process(Wallet wallet, BigDecimal amount) {
        validate(wallet, amount);
        Transaction transaction = createTransaction(wallet, amount);
        transactionRepository.save(transaction);
        eventManager.notifyCreated(transaction);
        try {
            executeTransaction(wallet, amount, transaction);
            transaction.setStatus(TransactionStatus.SUCCESS);
            transactionRepository.save(transaction);
            eventManager.notifyCompleted(transaction);
        } catch (Exception e) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            eventManager.notifyFailed(transaction);
            throw e;
        }
        return transaction;
    }

    protected abstract void validate(Wallet wallet, BigDecimal amount);
    protected abstract Transaction createTransaction(Wallet wallet, BigDecimal amount);
    protected abstract void executeTransaction(Wallet wallet, BigDecimal amount, Transaction transaction);
}
