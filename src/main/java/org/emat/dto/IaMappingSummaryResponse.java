package org.emat.dto;

import tools.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.emat.dto.serializer.PiiIdEncryptSerializer;

/** Lightweight summary of an IA returned in user-IA mapping responses. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IaMappingSummaryResponse {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long id;

    private String industryAssociationName;
    private String state;
    private String district;
}
