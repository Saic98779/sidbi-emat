package org.emat.repository;

import java.util.List;
import java.util.Optional;
import org.emat.entity.IndustryAssociationBseRecommendation;
import org.emat.entity.IndustryAssociationRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IndustryAssociationBseRecommendationRepository
        extends JpaRepository<IndustryAssociationBseRecommendation, Long> {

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

    List<IndustryAssociationBseRecommendation> findByVendorIdAndIaSelectedTrueAndIsActiveTrue(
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
