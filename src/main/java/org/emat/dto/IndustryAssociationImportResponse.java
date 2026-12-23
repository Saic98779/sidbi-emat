package org.emat.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Overall result of an Industry Association Excel import operation. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndustryAssociationImportResponse {

    private int totalRows;
    private int successCount;
    private int failedCount;
    private List<IndustryAssociationImportRowResult> results;
}
