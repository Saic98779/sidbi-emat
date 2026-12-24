package org.emat.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.emat.dto.DisbursementCapexRequest;
import org.emat.dto.DisbursementCapexResponse;
import org.emat.dto.InvoiceDto;
import org.emat.entity.DisbursementCapex;
import org.junit.jupiter.api.Test;

class DisbursementCapexMapperTest {

    private final DisbursementCapexMapper mapper = new DisbursementCapexMapper();

    @Test
    void createKeepsAttachmentsAndInvoiceFields() {
        DisbursementCapexResponse response = mapper.toResponse(newCapex());

        assertEquals(List.of("a.pdf", "b.pdf"), response.getCapexItemAttachments());
        assertEquals("invoice.pdf", response.getInvoices().get(0).getInvoiceFile());
        assertEquals("2 laptops", response.getInvoices().get(0).getDetailsOfItems());
    }

    @Test
    void updateReplacesKeepsOrClearsAttachments() {
        DisbursementCapex capex = newCapex();

        mapper.updateEntityFromRequest(capex, withAttachments(List.of("c.pdf")));
        assertEquals(List.of("c.pdf"), capex.getCapexItemAttachments());

        mapper.updateEntityFromRequest(capex, withAttachments(null));
        assertEquals(List.of("c.pdf"), capex.getCapexItemAttachments());

        mapper.updateEntityFromRequest(capex, withAttachments(List.of()));
        assertEquals(List.of(), capex.getCapexItemAttachments());
    }

    private DisbursementCapex newCapex() {
        DisbursementCapexRequest request = withAttachments(List.of("a.pdf", "b.pdf"));
        request.setInvoices(
                List.of(
                        InvoiceDto.builder()
                                .invoiceFile("invoice.pdf")
                                .detailsOfItems("2 laptops")
                                .build()));
        return mapper.toEntity(request, null);
    }

    private DisbursementCapexRequest withAttachments(List<String> attachments) {
        return DisbursementCapexRequest.builder().capexItemAttachments(attachments).build();
    }
}
