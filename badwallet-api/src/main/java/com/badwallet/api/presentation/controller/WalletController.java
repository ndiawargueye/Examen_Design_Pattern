package com.badwallet.api.presentation.controller;

import com.badwallet.api.application.dto.request.*;
import com.badwallet.api.application.dto.response.*;
import com.badwallet.api.application.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
@Tag(name = "Wallets", description = "Gestion des portefeuilles électroniques")
public class WalletController {

    private final WalletService walletService;

    @PostMapping("/seed")
    @Operation(summary = "Initialiser la base de données")
    public ResponseEntity<ApiResponse<String>> seed(
            @RequestParam(defaultValue = "10") int numWallets,
            @RequestParam(defaultValue = "100") int eventsPerWallet) {
        walletService.seed(numWallets, eventsPerWallet);
        return ResponseEntity.ok(ApiResponse.success("Seed terminé", "OK"));
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau portefeuille")
    public ResponseEntity<ApiResponse<WalletResponse>> createWallet(
            @Valid @RequestBody CreateWalletRequest request) {
        WalletResponse response = walletService.createWallet(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Portefeuille créé avec succès"));
    }

    @GetMapping
    @Operation(summary = "Lister tous les portefeuilles (paginé)")
    public ResponseEntity<ApiResponse<Page<WalletResponse>>> listWallets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<WalletResponse> wallets = walletService.listWallets(PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(wallets, "Liste des portefeuilles"));
    }

    @GetMapping("/{phone}")
    @Operation(summary = "Consulter un portefeuille par téléphone")
    public ResponseEntity<ApiResponse<WalletResponse>> getByPhone(@PathVariable String phone) {
        return ResponseEntity.ok(ApiResponse.success(walletService.getByPhone(phone), "Portefeuille trouvé"));
    }

    @GetMapping("/{phone}/balance")
    @Operation(summary = "Consulter le solde")
    public ResponseEntity<ApiResponse<BalanceResponse>> getBalance(@PathVariable String phone) {
        return ResponseEntity.ok(ApiResponse.success(walletService.getBalance(phone), "Solde récupéré"));
    }

    @PostMapping("/{id}/deposit")
    @Operation(summary = "Effectuer un dépôt")
    public ResponseEntity<ApiResponse<TransactionResponse>> deposit(
            @PathVariable Long id,
            @Valid @RequestBody DepositRequest request) {
        TransactionResponse tx = walletService.deposit(id, request.getAmount(), request.getPaymentMethod());
        return ResponseEntity.ok(ApiResponse.success(tx, "Dépôt effectué"));
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Effectuer un retrait (frais 1%, plafond 5000 XOF)")
    public ResponseEntity<ApiResponse<TransactionResponse>> withdraw(
            @Valid @RequestBody WithdrawRequest request) {
        TransactionResponse tx = walletService.withdraw(request.getPhoneNumber(), request.getAmount());
        return ResponseEntity.ok(ApiResponse.success(tx, "Retrait effectué"));
    }

    @PostMapping("/transfer")
    @Operation(summary = "Effectuer un transfert")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> transfer(
            @Valid @RequestBody TransferRequest request) {
        List<TransactionResponse> txs = walletService.transfer(
                request.getSenderPhone(), request.getReceiverPhone(), request.getAmount());
        return ResponseEntity.ok(ApiResponse.success(txs, "Transfert effectué"));
    }

    @PostMapping("/pay")
    @Operation(summary = "Payer la facture du mois en cours (ISM, WOYAFAL)")
    public ResponseEntity<ApiResponse<PaymentResponse>> payBill(
            @Valid @RequestBody PaymentRequest request) {
        PaymentResponse resp = walletService.payBill(
                request.getPhoneNumber(), request.getServiceName(), request.getAmount());
        return ResponseEntity.ok(ApiResponse.success(resp, "Paiement effectué"));
    }

    @PostMapping("/pay-factures")
    @Operation(summary = "Payer des factures spécifiques")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> payFactures(
            @Valid @RequestBody PayFacturesRequest request) {
        List<PaymentResponse> responses = walletService.payFactures(request);
        return ResponseEntity.ok(ApiResponse.success(responses, "Factures payées"));
    }

    @GetMapping("/{phone}/transactions")
    @Operation(summary = "Historique des transactions")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactions(
            @PathVariable String phone) {
        return ResponseEntity.ok(
                ApiResponse.success(walletService.getTransactions(phone), "Historique récupéré"));
    }
}
