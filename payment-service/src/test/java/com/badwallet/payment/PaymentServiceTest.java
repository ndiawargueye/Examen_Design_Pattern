package com.badwallet.payment;

import com.badwallet.payment.application.dto.FactureDTO;
import com.badwallet.payment.application.dto.PaymentDTO;
import com.badwallet.payment.application.service.PaymentService;
import com.badwallet.payment.domain.enums.FactureStatus;
import com.badwallet.payment.domain.enums.PaymentStatus;
import com.badwallet.payment.domain.model.Facture;
import com.badwallet.payment.domain.model.Payment;
import com.badwallet.payment.domain.repository.FactureRepository;
import com.badwallet.payment.domain.repository.PaymentRepository;
import com.badwallet.payment.presentation.exception.FactureNotFoundException;
import com.badwallet.payment.presentation.exception.PaymentProcessException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentService - Tests Unitaires")
class PaymentServiceTest {

    @Mock
    private FactureRepository factureRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    private Facture facture;
    private final String WALLET_CODE = "WLT-0000001";
    private final String PERIODE = YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));

    @BeforeEach
    void setUp() {
        facture = Facture.builder()
                .id(1L)
                .reference("FAC-ISM-1-0")
                .walletCode(WALLET_CODE)
                .serviceName("ISM")
                .unite("ISM")
                .amount(BigDecimal.valueOf(5000))
                .dueDate(LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()))
                .periode(PERIODE)
                .status(FactureStatus.UNPAID)
                .build();
    }

    // ─── getCurrentFactures ────────────────────────────────────────────────────

    @Test
    @DisplayName("getCurrentFactures - sans filtre retourne toutes les factures du mois")
    void getCurrentFactures_noFilter_returnsAll() {
        when(factureRepository.findByWalletCodeAndStatus(WALLET_CODE, FactureStatus.UNPAID))
                .thenReturn(List.of(facture));

        List<FactureDTO> result = paymentService.getCurrentFactures(WALLET_CODE, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getReference()).isEqualTo("FAC-ISM-1-0");
        assertThat(result.get(0).getServiceName()).isEqualTo("ISM");
        verify(factureRepository).findByWalletCodeAndStatus(WALLET_CODE, FactureStatus.UNPAID);
    }

    @Test
    @DisplayName("getCurrentFactures - avec filtre WOYAFAL retourne seulement WOYAFAL")
    void getCurrentFactures_withUnite_returnsFiltered() {
        when(factureRepository.findByWalletCodeAndStatusAndUnite(WALLET_CODE, FactureStatus.UNPAID, "WOYAFAL"))
                .thenReturn(List.of());

        List<FactureDTO> result = paymentService.getCurrentFactures(WALLET_CODE, "WOYAFAL");

        assertThat(result).isEmpty();
        verify(factureRepository).findByWalletCodeAndStatusAndUnite(WALLET_CODE, FactureStatus.UNPAID, "WOYAFAL");
    }

    // ─── getFacturesByPeriod ──────────────────────────────────────────────────

    @Test
    @DisplayName("getFacturesByPeriod - retourne les factures dans la période")
    void getFacturesByPeriod_returnsFactures() {
        LocalDate debut = LocalDate.now().minusMonths(1);
        LocalDate fin = LocalDate.now();

        when(factureRepository.findByPeriod(WALLET_CODE, debut, fin))
                .thenReturn(List.of(facture));

        List<FactureDTO> result = paymentService.getFacturesByPeriod(WALLET_CODE, debut, fin);

        assertThat(result).hasSize(1);
        verify(factureRepository).findByPeriod(WALLET_CODE, debut, fin);
    }

    // ─── processPayment ───────────────────────────────────────────────────────

    @Test
    @DisplayName("processPayment CURRENT - paiement réussi sans vérification de facture spécifique")
    void processPayment_current_success() {
        Payment saved = Payment.builder()
                .id(1L).walletCode(WALLET_CODE).serviceName("ISM")
                .factureReference("CURRENT").amount(BigDecimal.valueOf(5000))
                .status(PaymentStatus.SUCCESS).message("Paiement effectué avec succès")
                .build();
        when(paymentRepository.save(any())).thenReturn(saved);

        PaymentDTO result = paymentService.processPayment(WALLET_CODE, "ISM",
                BigDecimal.valueOf(5000), "CURRENT");

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        verify(paymentRepository, times(2)).save(any());
        verify(factureRepository, never()).findByReference(any());
    }

    @Test
    @DisplayName("processPayment référence spécifique - marque la facture comme PAID")
    void processPayment_specificRef_marksPaid() {
        Payment saved = Payment.builder()
                .id(2L).walletCode(WALLET_CODE).serviceName("ISM")
                .factureReference("FAC-ISM-1-0").amount(BigDecimal.valueOf(5000))
                .status(PaymentStatus.SUCCESS).message("Paiement effectué avec succès")
                .build();
        when(paymentRepository.save(any())).thenReturn(saved);
        when(factureRepository.findByReference("FAC-ISM-1-0")).thenReturn(Optional.of(facture));

        PaymentDTO result = paymentService.processPayment(WALLET_CODE, "ISM",
                BigDecimal.valueOf(5000), "FAC-ISM-1-0");

        assertThat(result.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
        assertThat(facture.getStatus()).isEqualTo(FactureStatus.PAID);
        verify(factureRepository).save(facture);
    }

    @Test
    @DisplayName("processPayment - facture introuvable lève FactureNotFoundException")
    void processPayment_factureNotFound_throwsException() {
        when(paymentRepository.save(any())).thenReturn(new Payment());
        when(factureRepository.findByReference("FAC-UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.processPayment(
                WALLET_CODE, "ISM", BigDecimal.valueOf(5000), "FAC-UNKNOWN"))
                .isInstanceOf(FactureNotFoundException.class)
                .hasMessageContaining("FAC-UNKNOWN");
    }

    @Test
    @DisplayName("processPayment - facture déjà payée lève PaymentProcessException")
    void processPayment_alreadyPaid_throwsException() {
        facture.setStatus(FactureStatus.PAID);
        when(paymentRepository.save(any())).thenReturn(new Payment());
        when(factureRepository.findByReference("FAC-ISM-1-0")).thenReturn(Optional.of(facture));

        assertThatThrownBy(() -> paymentService.processPayment(
                WALLET_CODE, "ISM", BigDecimal.valueOf(5000), "FAC-ISM-1-0"))
                .isInstanceOf(PaymentProcessException.class)
                .hasMessageContaining("déjà payée");
    }
}
