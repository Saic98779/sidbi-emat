package org.emat.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Result for a single row during Industry Association Excel import. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndustryAssociationImportRowResult {

    private int rowNumber;
    private String industryAssociationName;
    private String status; // "SUCCESS" or "FAILED"
    private Long registrationId;
    private List<String> errors;
}
