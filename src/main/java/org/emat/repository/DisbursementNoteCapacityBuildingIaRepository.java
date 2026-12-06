package org.emat.repository;

import java.math.BigDecimal;
import java.util.List;
import org.emat.entity.DisbursementNoteCapacityBuildingIa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DisbursementNoteCapacityBuildingIaRepository
        extends JpaRepository<DisbursementNoteCapacityBuildingIa, Long> {

    List<DisbursementNoteCapacityBuildingIa> findAllByIsActiveTrue();

    List<DisbursementNoteCapacityBuildingIa> findByRegistrationId(Long registrationId);

    @Query(
            "SELECT COALESCE(SUM(n.amountRecommendedForDisbursement), 0) FROM DisbursementNoteCapacityBuildingIa n"
                    + " WHERE n.registration.id = :registrationId AND n.isActive = true")
    BigDecimal sumAmountRecommendedForDisbursementByRegistrationId(
            @Param("registrationId") Long registrationId);
}