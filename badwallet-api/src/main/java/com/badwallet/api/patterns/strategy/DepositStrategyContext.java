package com.badwallet.api.patterns.strategy;

import com.badwallet.api.domain.enums.PaymentMethod;
import com.badwallet.api.presentation.exception.TransactionException;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Strategy Pattern - Context : sélectionne la stratégie selon la méthode de paiement
 */
@Component
public class DepositStrategyContext {

    private final Map<String, DepositStrategy> strategies;

    public DepositStrategyContext(List<DepositStrategy> strategyList) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(DepositStrategy::getMethodName, Function.identity()));
    }

    public DepositStrategy getStrategy(PaymentMethod method) {
        DepositStrategy strategy = strategies.get(method.name());
        if (strategy == null) {
            throw new TransactionException("Méthode de paiement non supportée: " + method);
        }
        return strategy;
    }
}
