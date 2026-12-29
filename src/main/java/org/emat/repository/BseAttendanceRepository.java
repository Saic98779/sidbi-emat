package org.emat.repository;

import java.time.LocalDate;
import java.util.List;
import org.emat.entity.BseAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BseAttendanceRepository extends JpaRepository<BseAttendance, Long> {

    List<BseAttendance> findByBseRecommendationId(Long bseRecommendationId);

    /**
     * Days attended per BSE of the manpower agency that logs in as the given user. Only records with
     * both an in-time and an out-time count. A date counts once even if it has several such records,
     * e.g. a punch and an approved manual request. BSEs without a counted day are not returned.
     */
    @Query(
            """
            SELECT b.id AS bseId, COUNT(DISTINCT a.attendanceDate) AS workingDays
            FROM BseAttendance a
            JOIN a.bseRecommendation b
            WHERE b.vendor.user.id = :userId
              AND b.isActive = true
              AND a.isActive = true
              AND a.inTime IS NOT NULL
              AND a.outTime IS NOT NULL
              AND a.attendanceDate >= :fromDate
              AND a.attendanceDate < :beforeDate
            GROUP BY b.id
            """)
    List<BseWorkingDays> countWorkingDaysByAgencyUser(
            @Param("userId") Long userId,
            @Param("fromDate") LocalDate fromDate,
            @Param("beforeDate") LocalDate beforeDate);

    interface BseWorkingDays {
        Long getBseId();

        Long getWorkingDays();
    }
}
