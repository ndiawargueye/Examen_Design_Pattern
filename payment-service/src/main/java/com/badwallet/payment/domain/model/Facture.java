package com.badwallet.payment.domain.model;

import com.badwallet.payment.domain.enums.FactureStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entité Facture - modèle domaine du payment-service
 */
@Entity
@Table(name = "factures")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String reference;

    @Column(nullable = false)
    private String walletCode;

    @Column(nullable = false)
    private String serviceName;

    /** ISM, WOYAFAL, SENELEC, SDE … */
    @Column(nullable = false)
    private String unite;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate dueDate;

    /** Mois de facturation ex: 2026-06 */
    @Column(nullable = false)
    private String periode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private FactureStatus status = FactureStatus.UNPAID;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
