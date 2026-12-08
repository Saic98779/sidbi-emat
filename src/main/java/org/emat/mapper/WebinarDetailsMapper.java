package org.emat.mapper;

import org.emat.diaportal.entity.WebinarDtls;
import org.emat.dto.WebinarDetailsResponse;
import org.springframework.stereotype.Component;

@Component
public class WebinarDetailsMapper {

    public WebinarDetailsResponse toResponse(WebinarDtls webinar) {
        return WebinarDetailsResponse.builder()
                .id(webinar.getWebinarId())
                .registrationId(webinar.getIaRegistrationId())
                .webinarName(webinar.getWebinarName())
                .organizerName(webinar.getOrganizerName())
                .webinarDateTime(webinar.getWebinarDateTime())
                .speakersExpert(webinar.getSpeakersExpert())
                .webinarDesc(webinar.getWebinarDesc())
                .webinarLink(webinar.getWebinarLink())
                .coverImageUrl(webinar.getCoverImageUrl())
                .totalParticipants(webinar.getTotalParticipants())
                .status(webinar.getStatus())
                .createdOn(webinar.getCreatedOn())
                .updatedOn(webinar.getUpdatedOn())
                .sidbiWebinar(webinar.getSidbiWebinar())
                .webinarEndDate(webinar.getWebinarEndDate())
                .build();
    }
}
