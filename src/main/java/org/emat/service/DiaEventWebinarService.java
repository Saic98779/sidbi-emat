package org.emat.service;

import java.util.List;
import org.emat.dto.EventDetailsResponse;
import org.emat.dto.WebinarDetailsResponse;

/** Read APIs for DIA portal events and webinars owned by an industry association. */
public interface DiaEventWebinarService {

    List<EventDetailsResponse> getEventsByIndustryAssociation(Long iaRegistrationId);

    List<WebinarDetailsResponse> getWebinarsByIndustryAssociation(Long iaRegistrationId);
}
