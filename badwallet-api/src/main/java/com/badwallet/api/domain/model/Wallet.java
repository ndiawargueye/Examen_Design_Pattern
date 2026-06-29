package com.badwallet.api.domain.model;

import com.badwallet.api.domain.enums.WalletStatus;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "wallets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "transactions")
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String phoneNumber;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(nullable = false, length = 10)
    private String currency = "XOF";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WalletStatus status = WalletStatus.ACTIVE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "wallet", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Transaction> transactions = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Builder Pattern
    public static WalletBuilder builder() {
        return new WalletBuilder();
    }

    public static class WalletBuilder {
        private String phoneNumber;
        private String email;
        private String code;
        private BigDecimal balance = BigDecimal.ZERO;
        private String currency = "XOF";
        private WalletStatus status = WalletStatus.ACTIVE;

        public WalletBuilder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber; return this;
        }
        public WalletBuilder email(String email) {
            this.email = email; return this;
        }
        public WalletBuilder code(String code) {
            this.code = code; return this;
        }
        public WalletBuilder balance(BigDecimal balance) {
            this.balance = balance; return this;
        }
        public WalletBuilder currency(String currency) {
            this.currency = currency; return this;
        }
        public WalletBuilder status(WalletStatus status) {
            this.status = status; return this;
        }
        public Wallet build() {
            Wallet w = new Wallet();
            w.phoneNumber = this.phoneNumber;
            w.email = this.email;
            w.code = this.code;
            w.balance = this.balance;
            w.currency = this.currency;
            w.status = this.status;
            return w;
        }
    }
}
