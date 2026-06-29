package com.badwallet.api.domain.model;

import com.badwallet.api.domain.enums.TransactionStatus;
import com.badwallet.api.domain.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(precision = 15, scale = 2)
    private BigDecimal fees = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status = TransactionStatus.PENDING;

    @Column(unique = true)
    private String reference;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Builder Pattern
    public static TransactionBuilder builder() {
        return new TransactionBuilder();
    }

    public static class TransactionBuilder {
        private Wallet wallet;
        private TransactionType type;
        private BigDecimal amount;
        private BigDecimal fees = BigDecimal.ZERO;
        private TransactionStatus status = TransactionStatus.PENDING;
        private String reference;
        private String description;

        public TransactionBuilder wallet(Wallet wallet) { this.wallet = wallet; return this; }
        public TransactionBuilder type(TransactionType type) { this.type = type; return this; }
        public TransactionBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public TransactionBuilder fees(BigDecimal fees) { this.fees = fees; return this; }
        public TransactionBuilder status(TransactionStatus status) { this.status = status; return this; }
        public TransactionBuilder reference(String reference) { this.reference = reference; return this; }
        public TransactionBuilder description(String description) { this.description = description; return this; }

        public Transaction build() {
            Transaction t = new Transaction();
            t.wallet = this.wallet;
            t.type = this.type;
            t.amount = this.amount;
            t.fees = this.fees;
            t.status = this.status;
            t.reference = this.reference;
            t.description = this.description;
            return t;
        }
    }
}
