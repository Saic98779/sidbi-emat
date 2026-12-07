package org.emat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import tools.jackson.databind.annotation.JsonSerialize;

/** Lightweight DIA Exposure Visit option for dropdowns. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiaExposureVisitDropdownResponse {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long id;

    private String name;
}
