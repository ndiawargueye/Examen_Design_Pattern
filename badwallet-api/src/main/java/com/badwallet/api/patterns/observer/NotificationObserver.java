package com.badwallet.api.patterns.observer;

import com.badwallet.api.domain.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Observer Pattern - Observateur pour les notifications
 */
@Component
@Slf4j
public class NotificationObserver implements TransactionObserver {

    @Override
    public void onTransactionCompleted(Transaction transaction) {
        log.info("[NOTIFICATION] Transaction {} de type {} pour un montant de {} est {}",
                transaction.getReference(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getStatus());
        // En production: envoi SMS/Email via service de notification
    }
}
