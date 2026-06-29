package com.badwallet.api.domain.repository;

import com.badwallet.api.domain.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByWalletPhoneNumberOrderByCreatedAtDesc(String phoneNumber);
}
