package org.emat.repository;

import java.math.BigDecimal;
import java.util.List;
import org.emat.entity.AdditionalBudget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AdditionalBudgetRepository extends JpaRepository<AdditionalBudget, Long> {

    List<AdditionalBudget> findAllByRegistrationIdAndIsActiveTrueOrderByIdDesc(Long registrationId);

    @Query(
            "SELECT COALESCE(SUM(a.capexAdditionalAmount), 0) FROM AdditionalBudget a"
                    + " WHERE a.registration.id = :registrationId AND a.isActive = true"
                    + " AND a.currentStage IS NOT NULL"
                    + " AND UPPER(a.currentStage.stage) = 'HO_CHECKER_APPROVED'")
    BigDecimal sumCapexAdditionalAmountByRegistrationId(@Param("registrationId") Long registrationId);

    @Query(
            "SELECT COALESCE(SUM(a.bseSalaryAdditionalAmount), 0) FROM AdditionalBudget a"
                    + " WHERE a.registration.id = :registrationId AND a.isActive = true"
                    + " AND a.currentStage IS NOT NULL"
                    + " AND UPPER(a.currentStage.stage) = 'HO_CHECKER_APPROVED'")
    BigDecimal sumBseSalaryAdditionalAmountByRegistrationId(
            @Param("registrationId") Long registrationId);

    @Query(
            "SELECT COALESCE(SUM(a.capacityBuildingAdditionalAmount), 0) FROM AdditionalBudget a"
                    + " WHERE a.registration.id = :registrationId AND a.isActive = true"
                    + " AND a.currentStage IS NOT NULL"
                    + " AND UPPER(a.currentStage.stage) = 'HO_CHECKER_APPROVED'")
    BigDecimal sumCapacityBuildingAdditionalAmountByRegistrationId(
            @Param("registrationId") Long registrationId);
}
