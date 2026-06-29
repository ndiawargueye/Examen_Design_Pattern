package com.badwallet.payment.presentation.controller;

import com.badwallet.payment.application.dto.FactureDTO;
import com.badwallet.payment.application.dto.PaymentDTO;
import com.badwallet.payment.application.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller du payment-service
 * Expose les endpoints appelés par badwallet-api via Feign (Adapter + Proxy Pattern)
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Payment Service", description = "Gestion des factures et paiements")
public class PaymentController {

    private final PaymentService paymentService;

    // ─── SEED ─────────────────────────────────────────────────────────────────
    @PostMapping("/factures/seed")
    @Operation(summary = "Seeder la base de données avec des factures de test")
    public ResponseEntity<String> seed(
            @RequestParam(defaultValue = "10") int numWallets,
            @RequestParam(defaultValue = "5") int facturesPerWallet) {
        paymentService.seedFactures(numWallets, facturesPerWallet);
        return ResponseEntity.ok("Seed terminé: " + numWallets + " wallets x " + facturesPerWallet + " factures");
    }

    // ─── FACTURES DU MOIS EN COURS ────────────────────────────────────────────
    @GetMapping("/factures/{walletCode}/current")
    @Operation(summary = "Consulter les factures impayées du mois en cours")
    public ResponseEntity<List<FactureDTO>> getCurrentFactures(
            @PathVariable String walletCode,
            @RequestParam(value = "unite", required = false) String unite) {
        log.info("[CONTROLLER] getCurrentFactures walletCode={}, unite={}", walletCode, unite);
        return ResponseEntity.ok(paymentService.getCurrentFactures(walletCode, unite));
    }

    // ─── FACTURES PAR PÉRIODE ─────────────────────────────────────────────────
    @GetMapping("/factures/{walletCode}/periode")
    @Operation(summary = "Consulter les factures impayées sur une période donnée")
    public ResponseEntity<List<FactureDTO>> getFacturesByPeriod(
            @PathVariable String walletCode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        log.info("[CONTROLLER] getFacturesByPeriod walletCode={}, debut={}, fin={}", walletCode, debut, fin);
        return ResponseEntity.ok(paymentService.getFacturesByPeriod(walletCode, debut, fin));
    }

    // ─── TRAITEMENT PAIEMENT ──────────────────────────────────────────────────
    @PostMapping("/payments/process")
    @Operation(summary = "Traiter un paiement de facture")
    public ResponseEntity<PaymentDTO> processPayment(
            @RequestParam String walletCode,
            @RequestParam String serviceName,
            @RequestParam BigDecimal amount,
            @RequestParam String factureRef) {
        log.info("[CONTROLLER] processPayment walletCode={}, service={}, ref={}", walletCode, serviceName, factureRef);
        return ResponseEntity.ok(paymentService.processPayment(walletCode, serviceName, amount, factureRef));
    }

    // ─── HISTORIQUE PAIEMENTS ─────────────────────────────────────────────────
    @GetMapping("/payments/{walletCode}/history")
    @Operation(summary = "Consulter l'historique des paiements d'un wallet")
    public ResponseEntity<List<PaymentDTO>> getPaymentHistory(@PathVariable String walletCode) {
        // Délégué directement via le repo (via service futur si besoin)
        return ResponseEntity.ok(List.of());
    }
}
