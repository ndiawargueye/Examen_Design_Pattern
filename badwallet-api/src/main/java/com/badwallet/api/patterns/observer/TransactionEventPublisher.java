package com.badwallet.api.patterns.observer;

import com.badwallet.api.domain.model.Transaction;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

/**
 * Observer Pattern - Publisher de transactions
 */
@Component
public class TransactionEventPublisher {

    private final List<TransactionObserver> observers;

    public TransactionEventPublisher(List<TransactionObserver> observers) {
        this.observers = new ArrayList<>(observers);
    }

    public void notifyObservers(Transaction transaction) {
        observers.forEach(observer -> observer.onTransactionCompleted(transaction));
    }

    public void addObserver(TransactionObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(TransactionObserver observer) {
        observers.remove(observer);
    }
}
