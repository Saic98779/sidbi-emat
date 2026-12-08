package org.emat.mapper;

import org.emat.diaportal.entity.EventDetails;
import org.emat.dto.EventDetailsResponse;
import org.springframework.stereotype.Component;

@Component
public class EventDetailsMapper {

    public EventDetailsResponse toResponse(EventDetails event) {
        return EventDetailsResponse.builder()
                .id(event.getEventId())
                .registrationId(event.getIaRegistrationId())
                .eventName(event.getEventName())
                .organizerName(event.getOrganizerName())
                .venueAddress(event.getVenueAddress())
                .state(event.getState())
                .district(event.getDistrict())
                .pincode(event.getPincode())
                .eventStartDateTime(event.getEventStartDateTime())
                .eventEndDateTime(event.getEventEndDateTime())
                .organizerContactNo(event.getOrganizerContactNo())
                .eventDescription(event.getEventDescription())
                .eventPerformance(event.getEventPerformance())
                .notification(event.getNotification())
                .createdOn(event.getCreatedOn())
                .brochureUrl(event.getBrochureUrl())
                .coverImageUrl(event.getCoverImageUrl())
                .totalParticipants(event.getTotalParticipants())
                .updatedOn(event.getUpdatedOn())
                .sidbiEvent(event.getSidbiEvent())
                .build();
    }
}
