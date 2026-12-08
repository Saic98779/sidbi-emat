package org.emat.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.emat.diaportal.repository.EventDetailsRepository;
import org.emat.diaportal.repository.WebinarDtlsRepository;
import org.emat.dto.EventDetailsResponse;
import org.emat.dto.WebinarDetailsResponse;
import org.emat.entity.IndustryAssociationRegistration;
import org.emat.exception.EntityNotFoundException;
import org.emat.mapper.EventDetailsMapper;
import org.emat.mapper.WebinarDetailsMapper;
import org.emat.repository.IndustryAssociationRegistrationRepository;
import org.emat.service.DiaEventWebinarService;
import org.springframework.stereotype.Service;

/**
 * Reads DIA portal events and webinars for an industry association.
 *
 * <p>The events/webinars live in the {@code dia_portal} database while the industry association
 * lives in the EMAT database, so the two are joined logically through {@code IA_REGISTRATION_ID}
 * rather than by a database foreign key. Each lookup therefore runs against its own persistence
 * unit.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DiaEventWebinarServiceImpl implements DiaEventWebinarService {

    private final EventDetailsRepository eventDetailsRepository;
    private final WebinarDtlsRepository webinarDtlsRepository;
    private final IndustryAssociationRegistrationRepository registrationRepository;
    private final EventDetailsMapper eventDetailsMapper;
    private final WebinarDetailsMapper webinarDetailsMapper;

    @Override
    public List<EventDetailsResponse> getEventsByIndustryAssociation(Long iaRegistrationId) {
        requireActiveIndustryAssociation(iaRegistrationId);
        log.debug("Fetching DIA portal events for industry association: {}", iaRegistrationId);
        return eventDetailsRepository
                .findByIaRegistrationIdOrderByEventStartDateTimeDesc(iaRegistrationId)
                .stream()
                .map(eventDetailsMapper::toResponse)
                .toList();
    }

    @Override
    public List<WebinarDetailsResponse> getWebinarsByIndustryAssociation(Long iaRegistrationId) {
        requireActiveIndustryAssociation(iaRegistrationId);
        log.debug("Fetching DIA portal webinars for industry association: {}", iaRegistrationId);
        return webinarDtlsRepository
                .findByIaRegistrationIdOrderByWebinarDateTimeDesc(iaRegistrationId)
                .stream()
                .map(webinarDetailsMapper::toResponse)
                .toList();
    }

    private void requireActiveIndustryAssociation(Long iaRegistrationId) {
        IndustryAssociationRegistration registration =
                registrationRepository
                        .findById(iaRegistrationId)
                        .filter(r -> Boolean.TRUE.equals(r.getIsActive()))
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "Industry association not found with ID: "
                                                        + iaRegistrationId));
    }
}
