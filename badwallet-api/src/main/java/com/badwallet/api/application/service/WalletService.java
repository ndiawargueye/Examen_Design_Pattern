package com.badwallet.api.application.service;

import com.badwallet.api.application.dto.request.*;
import com.badwallet.api.application.dto.response.*;
import com.badwallet.api.domain.enums.PaymentMethod;
import com.badwallet.api.domain.enums.PaymentStatus;
import com.badwallet.api.domain.enums.TransactionStatus;
import com.badwallet.api.domain.enums.WalletStatus;
import com.badwallet.api.domain.model.Payment;
import com.badwallet.api.domain.model.Transaction;
import com.badwallet.api.domain.model.Wallet;
import com.badwallet.api.domain.repository.PaymentRepository;
import com.badwallet.api.domain.repository.TransactionRepository;
import com.badwallet.api.domain.repository.WalletRepository;
import com.badwallet.api.patterns.decorator.BaseFeeCalculator;
import com.badwallet.api.patterns.decorator.FeeCalculator;
import com.badwallet.api.patterns.decorator.WithdrawFeeDecorator;
import com.badwallet.api.patterns.factory.TransactionFactory;
import com.badwallet.api.patterns.observer.TransactionEventManager;
import com.badwallet.api.patterns.proxy.PaymentServiceProxy;
import com.badwallet.api.patterns.strategy.DepositStrategy;
import com.badwallet.api.patterns.strategy.DepositStrategyContext;
import com.badwallet.api.presentation.exception.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final PaymentRepository paymentRepository;
    private final TransactionFactory transactionFactory;
    private final DepositStrategyContext depositStrategyContext;
    private final TransactionEventManager eventManager;
    private final PaymentServiceProxy paymentServiceProxy;

    // ─── CREATE ────────────────────────────────────────────────────────────────
    public WalletResponse createWallet(CreateWalletRequest request) {
        if (walletRepository.existsByPhoneNumber(request.getPhoneNumber()))
            throw new TransactionException("Numéro déjà utilisé: " + request.getPhoneNumber());
        if (walletRepository.existsByEmail(request.getEmail()))
            throw new TransactionException("Email déjà utilisé: " + request.getEmail());
        if (walletRepository.existsByCode(request.getCode()))
            throw new TransactionException("Code déjà utilisé: " + request.getCode());

        Wallet wallet = Wallet.builder()
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .code(request.getCode())
                .balance(request.getInitialBalance() != null ? request.getInitialBalance() : BigDecimal.ZERO)
                .currency(request.getCurrency() != null ? request.getCurrency() : "XOF")
                .status(WalletStatus.ACTIVE)
                .build();
        walletRepository.save(wallet);
        log.info("Wallet créé: {}", wallet.getPhoneNumber());
        return toWalletResponse(wallet);
    }

    // ─── LIST ──────────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public Page<WalletResponse> listWallets(Pageable pageable) {
        return walletRepository.findAll(pageable).map(this::toWalletResponse);
    }

    // ─── GET BY PHONE ──────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public WalletResponse getByPhone(String phone) {
        return toWalletResponse(findWalletByPhone(phone));
    }

    // ─── BALANCE ───────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public BalanceResponse getBalance(String phone) {
        Wallet wallet = findWalletByPhone(phone);
        return BalanceResponse.builder()
                .phoneNumber(wallet.getPhoneNumber())
                .balance(wallet.getBalance())
                .currency(wallet.getCurrency())
                .build();
    }

    // ─── DEPOSIT ───────────────────────────────────────────────────────────────
    public TransactionResponse deposit(Long walletId, BigDecimal amount, PaymentMethod method) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet introuvable: " + walletId));

        // Strategy Pattern
        DepositStrategy strategy = depositStrategyContext.getStrategy(method);
        Transaction tx = transactionFactory.createDeposit(wallet, amount);
        transactionRepository.save(tx);
        eventManager.notifyCreated(tx);

        strategy.execute(wallet, amount);
        walletRepository.save(wallet);

        tx.setStatus(TransactionStatus.SUCCESS);
        transactionRepository.save(tx);
        eventManager.notifyCompleted(tx);
        return toTransactionResponse(tx);
    }

    // ─── WITHDRAW ──────────────────────────────────────────────────────────────
    public TransactionResponse withdraw(String phoneNumber, BigDecimal amount) {
        Wallet wallet = findWalletByPhone(phoneNumber);

        // Decorator Pattern - calcul des frais
        FeeCalculator feeCalc = new WithdrawFeeDecorator(new BaseFeeCalculator());
        BigDecimal fees = feeCalc.calculate(amount);
        BigDecimal total = amount.add(fees);

        if (wallet.getBalance().compareTo(total) < 0)
            throw new InsufficientBalanceException("Solde insuffisant. Requis: " + total);

        Transaction tx = transactionFactory.createWithdraw(wallet, amount, fees);
        transactionRepository.save(tx);
        eventManager.notifyCreated(tx);

        wallet.setBalance(wallet.getBalance().subtract(total));
        walletRepository.save(wallet);

        tx.setStatus(TransactionStatus.SUCCESS);
        transactionRepository.save(tx);
        eventManager.notifyCompleted(tx);
        return toTransactionResponse(tx);
    }

    // ─── TRANSFER ──────────────────────────────────────────────────────────────
    public List<TransactionResponse> transfer(String senderPhone, String receiverPhone, BigDecimal amount) {
        Wallet sender = findWalletByPhone(senderPhone);
        Wallet receiver = findWalletByPhone(receiverPhone);

        if (sender.getBalance().compareTo(amount) < 0)
            throw new InsufficientBalanceException("Solde insuffisant pour le transfert");

        Transaction txSend = transactionFactory.createTransfer(sender, amount, receiverPhone);
        Transaction txReceive = transactionFactory.createTransfer(receiver, amount, senderPhone);
        txReceive.setDescription("Reçu de " + senderPhone);

        transactionRepository.save(txSend);
        transactionRepository.save(txReceive);

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));
        walletRepository.save(sender);
        walletRepository.save(receiver);

        txSend.setStatus(TransactionStatus.SUCCESS);
        txReceive.setStatus(TransactionStatus.SUCCESS);
        transactionRepository.save(txSend);
        transactionRepository.save(txReceive);

        return List.of(toTransactionResponse(txSend), toTransactionResponse(txReceive));
    }

    // ─── PAY BILL (mois en cours via payment-service) ─────────────────────────
    public PaymentResponse payBill(String phoneNumber, String serviceName, BigDecimal amount) {
        Wallet wallet = findWalletByPhone(phoneNumber);
        if (wallet.getBalance().compareTo(amount) < 0)
            throw new InsufficientBalanceException("Solde insuffisant pour le paiement");

        // Appel au service externe via Proxy
        PaymentResponse extResp = paymentServiceProxy.processPayment(
                wallet.getCode(), serviceName, amount, "CURRENT");

        Transaction tx = transactionFactory.createBillPayment(wallet, amount, serviceName);
        transactionRepository.save(tx);

        wallet.setBalance(wallet.getBalance().subtract(amount));
        walletRepository.save(wallet);

        Payment payment = Payment.builder()
                .wallet(wallet).serviceName(serviceName)
                .factureReference("CURRENT")
                .amount(amount).status(PaymentStatus.SUCCESS)
                .build();
        paymentRepository.save(payment);

        tx.setStatus(TransactionStatus.SUCCESS);
        transactionRepository.save(tx);
        return extResp;
    }

    // ─── PAY FACTURES SPECIFIQUES ──────────────────────────────────────────────
    public List<PaymentResponse> payFactures(PayFacturesRequest request) {
        Wallet wallet = findWalletByPhone(request.getPhoneNumber());
        List<PaymentResponse> results = new ArrayList<>();

        for (String ref : request.getFactureReferences()) {
            // récupérer montant facture via proxy (simplification: montant fixe)
            BigDecimal amount = BigDecimal.valueOf(5000); // sera remplacé par API réelle
            if (wallet.getBalance().compareTo(amount) < 0)
                throw new InsufficientBalanceException("Solde insuffisant pour: " + ref);

            PaymentResponse resp = paymentServiceProxy.processPayment(
                    wallet.getCode(), request.getServiceName(), amount, ref);

            wallet.setBalance(wallet.getBalance().subtract(amount));
            Payment payment = Payment.builder()
                    .wallet(wallet).serviceName(request.getServiceName())
                    .factureReference(ref).amount(amount).status(PaymentStatus.SUCCESS)
                    .build();
            paymentRepository.save(payment);
            results.add(resp);
        }
        walletRepository.save(wallet);
        return results;
    }

    // ─── TRANSACTIONS HISTORY ─────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactions(String phoneNumber) {
        return transactionRepository.findByWalletPhoneNumberOrderByCreatedAtDesc(phoneNumber)
                .stream().map(this::toTransactionResponse).collect(Collectors.toList());
    }

    // ─── SEED ─────────────────────────────────────────────────────────────────
    public void seed(int numWallets, int eventsPerWallet) {
        for (int i = 0; i < numWallets; i++) {
            String phone = "+22177000" + String.format("%04d", i);
            if (!walletRepository.existsByPhoneNumber(phone)) {
                Wallet w = Wallet.builder()
                        .phoneNumber(phone)
                        .email("user" + i + "@badwallet.sn")
                        .code("WLT-" + String.format("%07d", i))
                        .balance(BigDecimal.valueOf(50000))
                        .currency("XOF")
                        .status(WalletStatus.ACTIVE)
                        .build();
                walletRepository.save(w);
            }
        }
        log.info("Seed terminé: {} wallets créés", numWallets);
    }

    // ─── EXTERNAL FACTURES ────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<FactureResponse> getCurrentFactures(String walletCode, String unite) {
        return paymentServiceProxy.getCurrentFactures(walletCode, unite);
    }

    @Transactional(readOnly = true)
    public List<FactureResponse> getFacturesByPeriod(String walletCode,
            LocalDate debut, LocalDate fin) {
        return paymentServiceProxy.getFacturesByPeriod(walletCode, debut, fin);
    }

    // ─── HELPERS ──────────────────────────────────────────────────────────────
    private Wallet findWalletByPhone(String phone) {
        return walletRepository.findByPhoneNumber(phone)
                .orElseThrow(() -> new WalletNotFoundException("Wallet introuvable: " + phone));
    }

    private WalletResponse toWalletResponse(Wallet w) {
        return WalletResponse.builder()
                .id(w.getId()).phoneNumber(w.getPhoneNumber())
                .email(w.getEmail()).code(w.getCode())
                .balance(w.getBalance()).currency(w.getCurrency())
                .status(w.getStatus()).createdAt(w.getCreatedAt())
                .updatedAt(w.getUpdatedAt()).build();
    }

    private TransactionResponse toTransactionResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId()).walletId(t.getWallet().getId())
                .type(t.getType()).amount(t.getAmount())
                .fees(t.getFees()).status(t.getStatus())
                .reference(t.getReference()).description(t.getDescription())
                .createdAt(t.getCreatedAt()).build();
    }
}
