package com.badwallet.api.domain.repository;

import com.badwallet.api.domain.model.Transaction;
import com.badwallet.api.domain.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByWalletOrderByCreatedAtDesc(Wallet wallet);
    List<Transaction> findByWalletPhoneNumberOrderByCreatedAtDesc(String phoneNumber);
}
