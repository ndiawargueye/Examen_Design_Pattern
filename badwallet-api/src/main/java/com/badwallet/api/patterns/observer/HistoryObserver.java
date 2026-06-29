package com.badwallet.api.patterns.observer;

import com.badwallet.api.domain.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Observer Pattern - Observateur pour l'historique des transactions
 */
@Component
@Slf4j
public class HistoryObserver implements TransactionObserver {

    @Override
    public void onTransactionCompleted(Transaction transaction) {
        log.info("[HISTORY] Enregistrement historique - Ref: {} | Type: {} | Montant: {} | Status: {}",
                transaction.getReference(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getStatus());
        // La persistance est déjà faite via JPA, ici on peut ajouter un audit log
    }
}
