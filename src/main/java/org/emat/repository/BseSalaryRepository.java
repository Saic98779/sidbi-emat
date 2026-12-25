package org.emat.repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import org.emat.entity.BseSalary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BseSalaryRepository extends JpaRepository<BseSalary, Long> {

    /** Salary notes of the manpower agency that logs in as the given user. */
    List<BseSalary> findByVendor_User_Id(Long userId);

    /** Active salary notes that include any of the given BSEs, as a detail row or as selected. */
    @Query(
            "SELECT DISTINCT s FROM BseSalary s"
                    + " LEFT JOIN s.monthlySalaryDetails d"
                    + " LEFT JOIN s.selectedBseIds selectedId"
                    + " WHERE s.isActive = true"
                    + " AND (d.bse.id IN :bseIds OR selectedId IN :bseIds)")
    List<BseSalary> findActiveByBseIds(@Param("bseIds") Collection<Long> bseIds);

    @Query(
            "SELECT COALESCE(SUM(b.recommendedDisbursementAmount), 0) FROM BseSalary b"
                    + " WHERE b.vendor.id = :vendorId AND b.isActive = true")
    BigDecimal sumRecommendedDisbursementAmountByVendorId(@Param("vendorId") Long vendorId);
}
