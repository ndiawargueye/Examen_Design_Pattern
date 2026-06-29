package com.badwallet.api;

import com.badwallet.api.application.dto.request.*;
import com.badwallet.api.application.dto.response.*;
import com.badwallet.api.application.service.WalletService;
import com.badwallet.api.domain.enums.*;
import com.badwallet.api.domain.model.*;
import com.badwallet.api.domain.repository.*;
import com.badwallet.api.patterns.decorator.BaseFeeCalculator;
import com.badwallet.api.patterns.decorator.WithdrawFeeDecorator;
import com.badwallet.api.patterns.factory.TransactionFactory;
import com.badwallet.api.patterns.observer.TransactionEventManager;
import com.badwallet.api.patterns.proxy.PaymentServiceProxy;
import com.badwallet.api.patterns.strategy.*;
import com.badwallet.api.presentation.exception.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WalletService - Tests Unitaires")
class WalletServiceTest {

    @Mock private WalletRepository walletRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private PaymentRepository paymentRepository;
    @Mock private TransactionFactory transactionFactory;
    @Mock private DepositStrategyContext depositStrategyContext;
    @Mock private TransactionEventManager eventManager;
    @Mock private PaymentServiceProxy paymentServiceProxy;

    @InjectMocks
    private WalletService walletService;

    private Wallet wallet;
    private Transaction transaction;

    @BeforeEach
    void setUp() {
        wallet = Wallet.builder()
                .id(1L)
                .phoneNumber("+221770000001")
                .email("test@badwallet.sn")
                .code("WLT-0000001")
                .balance(BigDecimal.valueOf(50000))
                .currency("XOF")
                .status(WalletStatus.ACTIVE)
                .build();

        transaction = Transaction.builder()
                .id(1L)
                .wallet(wallet)
                .type(TransactionType.DEPOSIT)
                .amount(BigDecimal.valueOf(10000))
                .fees(BigDecimal.ZERO)
                .status(TransactionStatus.PENDING)
                .reference("TXN-001")
                .description("Dépôt test")
                .build();
    }

    // ─── createWallet ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("createWallet - succès avec données valides")
    void createWallet_success() {
        CreateWalletRequest request = new CreateWalletRequest();
        request.setPhoneNumber("+221779998877");
        request.setEmail("nouveau@test.sn");
        request.setCode("WLT-TEST001");
        request.setInitialBalance(BigDecimal.valueOf(25000));
        request.setCurrency("XOF");

        when(walletRepository.existsByPhoneNumber(any())).thenReturn(false);
        when(walletRepository.existsByEmail(any())).thenReturn(false);
        when(walletRepository.existsByCode(any())).thenReturn(false);
        when(walletRepository.save(any())).thenAnswer(i -> {
            Wallet w = i.getArgument(0);
            w.setId(99L);
            return w;
        });

        WalletResponse response = walletService.createWallet(request);

        assertThat(response).isNotNull();
        assertThat(response.getPhoneNumber()).isEqualTo("+221779998877");
        assertThat(response.getBalance()).isEqualByComparingTo("25000");
        verify(walletRepository).save(any(Wallet.class));
    }

    @Test
    @DisplayName("createWallet - téléphone déjà utilisé lève TransactionException")
    void createWallet_duplicatePhone_throws() {
        CreateWalletRequest request = new CreateWalletRequest();
        request.setPhoneNumber("+221770000001");
        request.setEmail("new@test.sn");
        request.setCode("WLT-NEW");

        when(walletRepository.existsByPhoneNumber("+221770000001")).thenReturn(true);

        assertThatThrownBy(() -> walletService.createWallet(request))
                .isInstanceOf(TransactionException.class)
                .hasMessageContaining("Numéro déjà utilisé");
    }

    // ─── getBalance ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("getBalance - retourne le solde du wallet")
    void getBalance_returnsBalance() {
        when(walletRepository.findByPhoneNumber("+221770000001")).thenReturn(Optional.of(wallet));

        BalanceResponse balance = walletService.getBalance("+221770000001");

        assertThat(balance.getBalance()).isEqualByComparingTo("50000");
        assertThat(balance.getCurrency()).isEqualTo("XOF");
    }

    @Test
    @DisplayName("getBalance - wallet introuvable lève WalletNotFoundException")
    void getBalance_notFound_throws() {
        when(walletRepository.findByPhoneNumber(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> walletService.getBalance("+221770000099"))
                .isInstanceOf(WalletNotFoundException.class);
    }

    // ─── deposit ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deposit - dépôt réussi avec CREDIT_CARD")
    void deposit_creditCard_success() {
        DepositStrategy strategy = mock(DepositStrategy.class);
        when(walletRepository.findById(1L)).thenReturn(Optional.of(wallet));
        when(depositStrategyContext.getStrategy(PaymentMethod.CREDIT_CARD)).thenReturn(strategy);
        when(transactionFactory.createDeposit(any(), any())).thenReturn(transaction);
        when(transactionRepository.save(any())).thenReturn(transaction);
        when(walletRepository.save(any())).thenReturn(wallet);

        TransactionResponse response = walletService.deposit(1L, BigDecimal.valueOf(10000), PaymentMethod.CREDIT_CARD);

        assertThat(response).isNotNull();
        verify(strategy).execute(wallet, BigDecimal.valueOf(10000));
        verify(eventManager).notifyCreated(transaction);
        verify(eventManager).notifyCompleted(transaction);
    }

    @Test
    @DisplayName("deposit - wallet introuvable lève WalletNotFoundException")
    void deposit_notFound_throws() {
        when(walletRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> walletService.deposit(99L, BigDecimal.valueOf(1000), PaymentMethod.CREDIT_CARD))
                .isInstanceOf(WalletNotFoundException.class);
    }

    // ─── withdraw ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("withdraw - retrait réussi avec frais 1%")
    void withdraw_success() {
        // solde 50000, retrait 10000, frais = 100 FCFA (plafond 5000)
        when(walletRepository.findByPhoneNumber("+221770000001")).thenReturn(Optional.of(wallet));
        when(transactionFactory.createWithdraw(any(), any(), any())).thenReturn(transaction);
        when(transactionRepository.save(any())).thenReturn(transaction);
        when(walletRepository.save(any())).thenReturn(wallet);

        TransactionResponse response = walletService.withdraw("+221770000001", BigDecimal.valueOf(10000));

        assertThat(response).isNotNull();
        // Vérifier que le solde a été débité (montant + frais)
        BigDecimal expectedBalance = BigDecimal.valueOf(50000)
                .subtract(BigDecimal.valueOf(10000))
                .subtract(BigDecimal.valueOf(100)); // 1% de 10000 = 100
        assertThat(wallet.getBalance()).isEqualByComparingTo(expectedBalance);
    }

    @Test
    @DisplayName("withdraw - solde insuffisant lève InsufficientBalanceException")
    void withdraw_insufficientBalance_throws() {
        wallet.setBalance(BigDecimal.valueOf(500));
        when(walletRepository.findByPhoneNumber("+221770000001")).thenReturn(Optional.of(wallet));

        assertThatThrownBy(() -> walletService.withdraw("+221770000001", BigDecimal.valueOf(10000)))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessageContaining("Solde insuffisant");
    }

    // ─── transfer ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("transfer - transfert réussi entre deux wallets")
    void transfer_success() {
        Wallet receiver = Wallet.builder()
                .id(2L).phoneNumber("+221770000002").balance(BigDecimal.valueOf(10000))
                .currency("XOF").status(WalletStatus.ACTIVE).build();

        Transaction txSend = Transaction.builder().id(1L).wallet(wallet)
                .type(TransactionType.TRANSFER).amount(BigDecimal.valueOf(2000))
                .fees(BigDecimal.ZERO).status(TransactionStatus.PENDING)
                .reference("TXN-SEND").build();
        Transaction txReceive = Transaction.builder().id(2L).wallet(receiver)
                .type(TransactionType.TRANSFER).amount(BigDecimal.valueOf(2000))
                .fees(BigDecimal.ZERO).status(TransactionStatus.PENDING)
                .reference("TXN-RECV").build();

        when(walletRepository.findByPhoneNumber("+221770000001")).thenReturn(Optional.of(wallet));
        when(walletRepository.findByPhoneNumber("+221770000002")).thenReturn(Optional.of(receiver));
        when(transactionFactory.createTransfer(wallet, BigDecimal.valueOf(2000), "+221770000002")).thenReturn(txSend);
        when(transactionFactory.createTransfer(receiver, BigDecimal.valueOf(2000), "+221770000001")).thenReturn(txReceive);
        when(transactionRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(walletRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        List<TransactionResponse> result = walletService.transfer(
                "+221770000001", "+221770000002", BigDecimal.valueOf(2000));

        assertThat(result).hasSize(2);
        assertThat(wallet.getBalance()).isEqualByComparingTo("48000");
        assertThat(receiver.getBalance()).isEqualByComparingTo("12000");
    }

    @Test
    @DisplayName("transfer - solde insuffisant lève InsufficientBalanceException")
    void transfer_insufficientBalance_throws() {
        Wallet receiver = Wallet.builder().id(2L).phoneNumber("+221770000002")
                .balance(BigDecimal.ZERO).build();
        wallet.setBalance(BigDecimal.valueOf(100));
        when(walletRepository.findByPhoneNumber("+221770000001")).thenReturn(Optional.of(wallet));
        when(walletRepository.findByPhoneNumber("+221770000002")).thenReturn(Optional.of(receiver));

        assertThatThrownBy(() -> walletService.transfer("+221770000001", "+221770000002", BigDecimal.valueOf(5000)))
                .isInstanceOf(InsufficientBalanceException.class);
    }

    // ─── listWallets ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("listWallets - retourne une page paginée")
    void listWallets_returnsPaged() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Wallet> page = new PageImpl<>(List.of(wallet), pageable, 1);
        when(walletRepository.findAll(pageable)).thenReturn(page);

        Page<WalletResponse> result = walletService.listWallets(pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getPhoneNumber()).isEqualTo("+221770000001");
    }
}
