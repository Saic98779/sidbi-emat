package org.emat.repository;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.emat.entity.IndustryAssociationBseRecommendation;
import org.emat.entity.IndustryAssociationRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IndustryAssociationBseRecommendationRepository
        extends JpaRepository<IndustryAssociationBseRecommendation, Long> {

    /** Locks the given BSEs until the transaction ends; ordered so that callers cannot deadlock. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM IndustryAssociationBseRecommendation b WHERE b.id IN :ids ORDER BY b.id")
    List<IndustryAssociationBseRecommendation> lockAllByIds(@Param("ids") Collection<Long> ids);

    /** Find all active BSE recommendations */
    List<IndustryAssociationBseRecommendation> findByIsActiveTrue();

    /** Find BSE recommendation by ID and active status */
    Optional<IndustryAssociationBseRecommendation> findByIdAndIsActiveTrue(Long id);

    /** Find all BSE recommendations for a specific registration */
    @Query(
            "SELECT b FROM IndustryAssociationBseRecommendation b WHERE b.registration.id ="
                    + " :registrationId AND b.isActive = true")
    List<IndustryAssociationBseRecommendation> findByRegistrationId(
            @Param("registrationId") Long registrationId);

    /** Find BSE recommendations by BSE name */
    List<IndustryAssociationBseRecommendation> findByBseNameContainingIgnoreCaseAndIsActiveTrue(
            String bseName);

    /** Find BSE recommendations by email */
    Optional<IndustryAssociationBseRecommendation> findByEmailIdAndIsActiveTrue(String emailId);

    boolean existsByEmailIdIgnoreCaseAndIsActiveTrue(String emailId);

    /** Same check, ignoring the record that is being updated */
    boolean existsByEmailIdIgnoreCaseAndIdNotAndIsActiveTrue(String emailId, Long id);

    /** Find BSE recommendations by mobile number */
    Optional<IndustryAssociationBseRecommendation> findByMobileNumberAndIsActiveTrue(
            String mobileNumber);

    /** Find BSE recommendations by GT recommendation status */
    List<IndustryAssociationBseRecommendation> findByGtRecommendationAndIsActiveTrue(
            String gtRecommendation);

    /** Find BSE recommendations by GT recommendation set */
    List<IndustryAssociationBseRecommendation> findByGtRecommendationIsNotNullAndIsActiveTrue();

    List<IndustryAssociationBseRecommendation> findByGtRecommendationIsNullAndIsActiveTrue();

    /** Find BSE recommendations by PMU recommendation status */
    List<IndustryAssociationBseRecommendation> findByPmuRecommendationAndIsActiveTrue(
            String pmuRecommendation);

    /** Find BSE recommendations by PMU recommendation set */
    List<IndustryAssociationBseRecommendation> findByPmuRecommendationIsNotNullAndIsActiveTrue();

    List<IndustryAssociationBseRecommendation> findByPmuRecommendationIsNullAndIsActiveTrue();

    /** Find BSE recommendations by HO recommendation status */
    List<IndustryAssociationBseRecommendation> findByHoRecommendationAndIsActiveTrue(
            String hoRecommendation);

    /** Find BSE recommendations by committee recommendation status */
    List<IndustryAssociationBseRecommendation> findByCommitteeRecommendationAndIsActiveTrue(
            String committeeRecommendation);

    /** Find mapped BSE recommendations */
    List<IndustryAssociationBseRecommendation> findByIaMappedAndIsActiveTrue(Boolean iaMapped);

    /** Find BSE recommendations with HO recommendation set */
    List<IndustryAssociationBseRecommendation> findByHoRecommendationIsNotNullAndIsActiveTrue();

    List<IndustryAssociationBseRecommendation> findByHoRecommendationIsNullAndIsActiveTrue();

    List<IndustryAssociationBseRecommendation> findByVendorId(
            Long userId);

    /** Active BSEs of the manpower agency that logs in as the given user. */
    List<IndustryAssociationBseRecommendation> findByVendor_User_IdAndIsActiveTrueOrderByBseNameAsc(
            Long userId);

    /** Find active industry associations mapped to a BSE by username or email. */
    @Query(
            """
            SELECT DISTINCT r
            FROM IndustryAssociationBseRecommendation b
            JOIN b.registration r
            WHERE b.isActive = true
              AND r.isActive = true
              AND (
                    LOWER(b.emailId) = LOWER(:username)
                    OR LOWER(b.emailId) = LOWER(:email)
                  )
            ORDER BY r.industryAssociationName
            """)
    List<IndustryAssociationRegistration> findActiveRegistrationsByBseIdentity(
            @Param("username") String username, @Param("email") String email);
}
