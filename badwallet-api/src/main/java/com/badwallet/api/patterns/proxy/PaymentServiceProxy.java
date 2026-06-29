package com.badwallet.api.patterns.proxy;

import com.badwallet.api.application.dto.response.FactureResponse;
import com.badwallet.api.application.dto.response.PaymentResponse;
import com.badwallet.api.infrastructure.adapter.external.PaymentServiceClient;
import com.badwallet.api.presentation.exception.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Proxy Pattern - Proxy vers le payment-service avec gestion d'erreurs et logging
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentServiceProxy {

    private final PaymentServiceClient paymentServiceClient;

    public List<FactureResponse> getCurrentFactures(String walletCode, String unite) {
        try {
            log.info("[PROXY] Appel getCurrentFactures walletCode={}, unite={}", walletCode, unite);
            return paymentServiceClient.getCurrentFactures(walletCode, unite);
        } catch (Exception e) {
            log.error("[PROXY] Erreur getCurrentFactures: {}", e.getMessage());
            throw new ExternalServiceException("Service de facturation indisponible", e);
        }
    }

    public List<FactureResponse> getFacturesByPeriod(String walletCode,
            LocalDate debut, LocalDate fin) {
        try {
            log.info("[PROXY] Appel getFacturesByPeriod walletCode={}", walletCode);
            return paymentServiceClient.getFacturesByPeriod(walletCode, debut, fin);
        } catch (Exception e) {
            log.error("[PROXY] Erreur getFacturesByPeriod: {}", e.getMessage());
            throw new ExternalServiceException("Service de facturation indisponible", e);
        }
    }

    public PaymentResponse processPayment(String walletCode, String serviceName,
            BigDecimal amount, String factureRef) {
        try {
            log.info("[PROXY] Appel processPayment service={}, montant={}", serviceName, amount);
            return paymentServiceClient.processPayment(walletCode, serviceName, amount, factureRef);
        } catch (Exception e) {
            log.error("[PROXY] Erreur processPayment: {}", e.getMessage());
            throw new ExternalServiceException("Échec du paiement externe", e);
        }
    }
}
