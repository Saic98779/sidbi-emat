package org.emat.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invoice {

    @Column(name = "INVOICE_DATE")
    private LocalDate invoiceDate;

    @Column(name = "INVOICE_NUMBER")
    private String invoiceNumber;

    @Column(name = "VALUE_OF_SERVICE_ITEMS_SUPPLIED")
    private BigDecimal valueOfServiceItemsSupplied;

    @Column(name = "IGST_AT_18_PERCENT")
    private BigDecimal igstAt18Percent;

    @Column(name = "TOTAL_AMOUNT")
    private BigDecimal totalAmount;

    @Column(name = "EVENT_OR_EXPOSURE_VISIT_NAME", length = 250)
    private String eventOrExposureVisitName;

    @Column(name = "INVOICE_FILE", length = 2050)
    private String invoiceFile;

    @Column(name = "DETAILS_OF_ITEMS", length = 2500)
    private String detailsOfItems;
}
