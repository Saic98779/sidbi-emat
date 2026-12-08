package org.emat.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import tools.jackson.databind.annotation.JsonSerialize;

/** DTO for a DIA portal webinar created by an industry association. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebinarDetailsResponse {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long id;

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long registrationId;

    private String webinarName;
    private String organizerName;
    private LocalDateTime webinarDateTime;
    private String speakersExpert;
    private String webinarDesc;
    private String webinarLink;
    private String coverImageUrl;
    private Long totalParticipants;
    private String status;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    private String sidbiWebinar;
    private LocalDateTime webinarEndDate;
}
