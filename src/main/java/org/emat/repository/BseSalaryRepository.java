package org.emat.repository;

import java.math.BigDecimal;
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

    @Query(
            "SELECT COALESCE(SUM(b.recommendedDisbursementAmount), 0) FROM BseSalary b"
                    + " WHERE b.vendor.id = :vendorId AND b.isActive = true")
    BigDecimal sumRecommendedDisbursementAmountByVendorId(@Param("vendorId") Long vendorId);
}
