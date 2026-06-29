package com.badwallet.api.patterns.observer;

import com.badwallet.api.domain.model.Transaction;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

/**
 * Observer Pattern - Gestionnaire d'événements (Subject)
 */
@Component
public class TransactionEventManager {

    private final List<TransactionObserver> observers = new ArrayList<>();

    public TransactionEventManager(List<TransactionObserver> observers) {
        this.observers.addAll(observers);
    }

    public void notifyCreated(Transaction transaction) {
        observers.forEach(o -> o.onTransactionCreated(transaction));
    }

    public void notifyCompleted(Transaction transaction) {
        observers.forEach(o -> o.onTransactionCompleted(transaction));
    }

    public void notifyFailed(Transaction transaction) {
        observers.forEach(o -> o.onTransactionFailed(transaction));
    }
}
