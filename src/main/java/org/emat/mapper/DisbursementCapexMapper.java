package org.emat.mapper;

import java.util.List;
import org.emat.dto.DisbursementCapexRequest;
import org.emat.dto.DisbursementCapexResponse;
import org.emat.dto.InvoiceDto;
import org.emat.entity.DisbursementCapex;
import org.emat.entity.IndustryAssociationRegistration;
import org.emat.entity.Invoice;
import org.springframework.stereotype.Component;

@Component
public class DisbursementCapexMapper {

    public DisbursementCapex toEntity(
            DisbursementCapexRequest request, IndustryAssociationRegistration registration) {
        return DisbursementCapex.builder()
                .registration(registration)
                .disbursementSought(request.getDisbursementSought())
                .invoiceDate(request.getInvoiceDate())
                .invoices(toInvoiceEntities(request.getInvoices()))
                .natureOfPayment(request.getNatureOfPayment())
                .preDisbursementCompliance(request.getPreDisbursementCompliance())
                .gtCapexVerificationComments(request.getGtCapexVerificationComments())
                .amountRecommendedForDisbursement(request.getAmountRecommendedForDisbursement())
                .accountCode(request.getAccountCode())
                .recommendation(request.getRecommendation())
                .build();
    }

    public void updateEntityFromRequest(
            DisbursementCapex existing, DisbursementCapexRequest request) {
        existing.setDisbursementSought(request.getDisbursementSought());
        existing.setInvoiceDate(request.getInvoiceDate());
        if (request.getInvoices() != null) {
            if (existing.getInvoices() == null) {
                existing.setInvoices(new java.util.ArrayList<>());
            }
            existing.getInvoices().clear();
            existing.getInvoices().addAll(toInvoiceEntities(request.getInvoices()));
        }
        existing.setNatureOfPayment(request.getNatureOfPayment());
        existing.setPreDisbursementCompliance(request.getPreDisbursementCompliance());
        existing.setGtCapexVerificationComments(request.getGtCapexVerificationComments());
        existing.setAmountRecommendedForDisbursement(request.getAmountRecommendedForDisbursement());
        existing.setAccountCode(request.getAccountCode());
        existing.setRecommendation(request.getRecommendation());
    }

    public DisbursementCapexResponse toResponse(DisbursementCapex expenditure) {
        return DisbursementCapexResponse.builder()
                .id(expenditure.getId())
                .registrationId(
                        expenditure.getRegistration() != null
                                ? expenditure.getRegistration().getId()
                                : null)
                .industryAssociationName(
                        expenditure.getRegistration() != null
                                ? expenditure.getRegistration().getIndustryAssociationName()
                                : null)
                .disbursementSought(expenditure.getDisbursementSought())
                .invoiceDate(expenditure.getInvoiceDate())
                .invoices(toInvoiceDtos(expenditure.getInvoices()))
                .natureOfPayment(expenditure.getNatureOfPayment())
                .preDisbursementCompliance(expenditure.getPreDisbursementCompliance())
                .gtCapexVerificationComments(expenditure.getGtCapexVerificationComments())
                .amountRecommendedForDisbursement(expenditure.getAmountRecommendedForDisbursement())
                .accountCode(expenditure.getAccountCode())
                .recommendation(expenditure.getRecommendation())
                .currentStageId(StageLabels.idOf(expenditure.getCurrentStage()))
                .currentStage(StageLabels.labelOf(expenditure.getCurrentStage()))
                .stageRemark(expenditure.getStageRemark())
                .build();
    }

    private List<Invoice> toInvoiceEntities(List<InvoiceDto> invoices) {
        if (invoices == null) return null;
        return invoices.stream()
                .map(
                        invoice ->
                                Invoice.builder()
                                        .invoiceDate(invoice.getInvoiceDate())
                                        .invoiceNumber(invoice.getInvoiceNumber())
                                        .valueOfServiceItemsSupplied(
                                                invoice.getValueOfServiceItemsSupplied())
                                        .igstAt18Percent(invoice.getIgstAt18Percent())
                                        .totalAmount(invoice.getTotalAmount())
                                        .eventOrExposureVisitName(
                                                invoice.getEventOrExposureVisitName())
                                        .build())
                .toList();
    }

    private List<InvoiceDto> toInvoiceDtos(List<Invoice> invoices) {
        if (invoices == null) return null;
        return invoices.stream()
                .map(
                        invoice ->
                                InvoiceDto.builder()
                                        .invoiceDate(invoice.getInvoiceDate())
                                        .invoiceNumber(invoice.getInvoiceNumber())
                                        .valueOfServiceItemsSupplied(
                                                invoice.getValueOfServiceItemsSupplied())
                                        .igstAt18Percent(invoice.getIgstAt18Percent())
                                        .totalAmount(invoice.getTotalAmount())
                                        .eventOrExposureVisitName(
                                                invoice.getEventOrExposureVisitName())
                                        .build())
                .toList();
    }
}
