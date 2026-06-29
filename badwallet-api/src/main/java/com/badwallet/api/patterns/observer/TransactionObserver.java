package com.badwallet.api.patterns.observer;

import com.badwallet.api.domain.model.Transaction;

/**
 * Observer Pattern - Interface observateur de transactions
 */
public interface TransactionObserver {
    void onTransactionCompleted(Transaction transaction);
}
