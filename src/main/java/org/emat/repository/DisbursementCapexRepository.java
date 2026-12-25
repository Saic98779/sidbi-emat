package org.emat.repository;

import java.math.BigDecimal;
import java.util.Optional;
import org.emat.entity.DisbursementCapex;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DisbursementCapexRepository extends JpaRepository<DisbursementCapex, Long> {

    // An IA can have many capex notes; this returns the most recent one.
    Optional<DisbursementCapex> findFirstByRegistrationIdOrderByIdDesc(Long registrationId);

    @Query(
            "SELECT COALESCE(SUM(d.amountRecommendedForDisbursement), 0) FROM DisbursementCapex d"
                    + " WHERE d.registration.id = :registrationId AND d.isActive = true")
    BigDecimal sumAmountRecommendedForDisbursementByRegistrationId(
            @Param("registrationId") Long registrationId);
}
