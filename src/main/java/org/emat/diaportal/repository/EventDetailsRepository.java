package org.emat.diaportal.repository;

import java.util.List;
import org.emat.diaportal.entity.EventDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Repository for DIA portal events, queried by the owning industry association. */
@Repository
public interface EventDetailsRepository extends JpaRepository<EventDetails, Long> {

    /**
     * Find all events created by the given industry association, newest first.
     *
     * @param iaRegistrationId {@code INDUSTRY_ASSOCIATION_REGISTRATION.ID} in the EMAT database
     * @return matching events
     */
    List<EventDetails> findByIaRegistrationIdOrderByEventStartDateTimeDesc(Long iaRegistrationId);
}
