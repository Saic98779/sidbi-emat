package org.emat.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.emat.dto.serializer.PiiIdEncryptSerializer;
import tools.jackson.databind.annotation.JsonSerialize;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegionalOfficeDropdownResponse {

    @JsonSerialize(using = PiiIdEncryptSerializer.class)
    private Long id;
    private String roName;
}
