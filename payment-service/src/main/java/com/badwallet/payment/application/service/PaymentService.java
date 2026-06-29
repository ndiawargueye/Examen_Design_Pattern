package com.badwallet.payment.application.service;

import com.badwallet.payment.application.dto.FactureDTO;
import com.badwallet.payment.application.dto.PaymentDTO;
import com.badwallet.payment.domain.enums.FactureStatus;
import com.badwallet.payment.domain.enums.PaymentStatus;
import com.badwallet.payment.domain.model.Facture;
import com.badwallet.payment.domain.model.Payment;
import com.badwallet.payment.domain.repository.FactureRepository;
import com.badwallet.payment.domain.repository.PaymentRepository;
import com.badwallet.payment.presentation.exception.FactureNotFoundException;
import com.badwallet.payment.presentation.exception.PaymentProcessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service principal du payment-service.
 * Gère les factures et les paiements.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaymentService {

    private final FactureRepository factureRepository;
    private final PaymentRepository paymentRepository;

    // ─── FACTURES DU MOIS EN COURS ────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<FactureDTO> getCurrentFactures(String walletCode, String unite) {
        log.info("[PaymentService] getCurrentFactures walletCode={}, unite={}", walletCode, unite);
        List<Facture> factures;
        if (unite != null && !unite.isBlank()) {
            factures = factureRepository.findByWalletCodeAndStatusAndUnite(
                    walletCode, FactureStatus.UNPAID, unite.toUpperCase());
        } else {
            factures = factureRepository.findByWalletCodeAndStatus(walletCode, FactureStatus.UNPAID);
        }
        // Filtrer sur le mois en cours
        String currentPeriode = YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        return factures.stream()
                .filter(f -> f.getPeriode().equals(currentPeriode))
                .map(this::toFactureDTO)
                .collect(Collectors.toList());
    }

    // ─── FACTURES PAR PÉRIODE ─────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<FactureDTO> getFacturesByPeriod(String walletCode, LocalDate debut, LocalDate fin) {
        log.info("[PaymentService] getFacturesByPeriod walletCode={}, debut={}, fin={}", walletCode, debut, fin);
        return factureRepository.findByPeriod(walletCode, debut, fin)
                .stream().map(this::toFactureDTO).collect(Collectors.toList());
    }

    // ─── TRAITEMENT D'UN PAIEMENT ─────────────────────────────────────────────
    public PaymentDTO processPayment(String walletCode, String serviceName,
                                     BigDecimal amount, String factureRef) {
        log.info("[PaymentService] processPayment walletCode={}, service={}, ref={}", walletCode, serviceName, factureRef);

        Payment payment = Payment.builder()
                .walletCode(walletCode)
                .serviceName(serviceName.toUpperCase())
                .factureReference(factureRef)
                .amount(amount)
                .status(PaymentStatus.PENDING)
                .message("Paiement en cours de traitement")
                .build();
        paymentRepository.save(payment);

        try {
            // Si la référence n'est pas "CURRENT", marquer la facture comme payée
            if (!"CURRENT".equals(factureRef)) {
                Facture facture = factureRepository.findByReference(factureRef)
                        .orElseThrow(() -> new FactureNotFoundException("Facture introuvable: " + factureRef));
                if (facture.getStatus() == FactureStatus.PAID) {
                    throw new PaymentProcessException("Facture déjà payée: " + factureRef);
                }
                facture.setStatus(FactureStatus.PAID);
                factureRepository.save(facture);
            }

            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setMessage("Paiement effectué avec succès");
            paymentRepository.save(payment);
            log.info("[PaymentService] Paiement réussi: {}", payment.getId());

        } catch (FactureNotFoundException | PaymentProcessException e) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setMessage(e.getMessage());
            paymentRepository.save(payment);
            throw e;
        } catch (Exception e) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setMessage("Erreur interne: " + e.getMessage());
            paymentRepository.save(payment);
            throw new PaymentProcessException("Erreur lors du traitement du paiement", e);
        }

        return toPaymentDTO(payment);
    }

    // ─── SEED ─────────────────────────────────────────────────────────────────
    public void seedFactures(int numWallets, int facturesPerWallet) {
        String[] services = {"ISM", "WOYAFAL", "SENELEC", "SDE"};
        String currentPeriode = YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        LocalDate dueDate = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());

        for (int w = 0; w < numWallets; w++) {
            String walletCode = "WLT-" + String.format("%07d", w);
            for (int f = 0; f < facturesPerWallet; f++) {
                String service = services[f % services.length];
                String ref = "FAC-" + service + "-" + w + "-" + f;
                if (!factureRepository.existsByReference(ref)) {
                    Facture facture = Facture.builder()
                            .reference(ref)
                            .walletCode(walletCode)
                            .serviceName(service)
                            .unite(service)
                            .amount(BigDecimal.valueOf(5000 + (f * 500L)))
                            .dueDate(dueDate)
                            .periode(currentPeriode)
                            .status(FactureStatus.UNPAID)
                            .build();
                    factureRepository.save(facture);
                }
            }
        }
        log.info("[PaymentService] Seed terminé: {} wallets x {} factures", numWallets, facturesPerWallet);
    }

    // ─── HELPERS ──────────────────────────────────────────────────────────────
    private FactureDTO toFactureDTO(Facture f) {
        return FactureDTO.builder()
                .reference(f.getReference())
                .serviceName(f.getServiceName())
                .walletCode(f.getWalletCode())
                .amount(f.getAmount())
                .dueDate(f.getDueDate())
                .status(f.getStatus().name())
                .unite(f.getUnite())
                .build();
    }

    private PaymentDTO toPaymentDTO(Payment p) {
        return PaymentDTO.builder()
                .id(p.getId())
                .walletCode(p.getWalletCode())
                .serviceName(p.getServiceName())
                .factureReference(p.getFactureReference())
                .amount(p.getAmount())
                .status(p.getStatus())
                .message(p.getMessage())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
