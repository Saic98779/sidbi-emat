package org.emat.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceDto {

    private LocalDate invoiceDate;
    private String invoiceNumber;
    private BigDecimal valueOfServiceItemsSupplied;
    private BigDecimal igstAt18Percent;
    private BigDecimal totalAmount;
    private String eventOrExposureVisitName;
    private String invoiceFile;
    private String detailsOfItems;
}
