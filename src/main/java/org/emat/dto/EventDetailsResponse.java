package org.emat.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import tools.jackson.databind.annotation.JsonSerialize;

/** DTO for a DIA portal event created by an industry association. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventDetailsResponse {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long id;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long registrationId;

    private String eventName;
    private String organizerName;
    private String venueAddress;
    private String state;
    private String district;
    private Long pincode;
    private LocalDateTime eventStartDateTime;
    private LocalDateTime eventEndDateTime;
    private String organizerContactNo;
    private String eventDescription;
    private String eventPerformance;
    private String notification;
    private LocalDateTime createdOn;
    private String brochureUrl;
    private String coverImageUrl;
    private Long totalParticipants;
    private LocalDateTime updatedOn;
    private String sidbiEvent;
}
