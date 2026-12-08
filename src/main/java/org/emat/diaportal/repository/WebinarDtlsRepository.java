package org.emat.diaportal.repository;

import java.util.List;
import org.emat.diaportal.entity.WebinarDtls;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repository for DIA portal webinars, queried by the owning industry association. */
@Repository
public interface WebinarDtlsRepository extends JpaRepository<WebinarDtls, Long> {

    /**
     * Find all webinars created by the given industry association, newest first.
     *
     * @param iaRegistrationId {@code INDUSTRY_ASSOCIATION_REGISTRATION.ID} in the EMAT database
     * @return matching webinars
     */
    List<WebinarDtls> findByIaRegistrationIdOrderByWebinarDateTimeDesc(Long iaRegistrationId);
}
