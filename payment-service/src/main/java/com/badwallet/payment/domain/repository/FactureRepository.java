package com.badwallet.payment.domain.repository;

import com.badwallet.payment.domain.enums.FactureStatus;
import com.badwallet.payment.domain.model.Facture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FactureRepository extends JpaRepository<Facture, Long> {

    List<Facture> findByWalletCodeAndStatus(String walletCode, FactureStatus status);

    List<Facture> findByWalletCodeAndStatusAndUnite(String walletCode, FactureStatus status, String unite);

    @Query("SELECT f FROM Facture f WHERE f.walletCode = :code AND f.status = 'UNPAID' " +
           "AND f.dueDate BETWEEN :debut AND :fin")
    List<Facture> findByPeriod(@Param("code") String walletCode,
                               @Param("debut") LocalDate debut,
                               @Param("fin") LocalDate fin);

    Optional<Facture> findByReference(String reference);

    boolean existsByReference(String reference);
}
