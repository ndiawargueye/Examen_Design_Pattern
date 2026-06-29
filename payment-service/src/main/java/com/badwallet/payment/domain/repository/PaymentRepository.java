package com.badwallet.payment.domain.repository;

import com.badwallet.payment.domain.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByWalletCodeOrderByCreatedAtDesc(String walletCode);
    List<Payment> findByWalletCodeAndServiceName(String walletCode, String serviceName);
}
