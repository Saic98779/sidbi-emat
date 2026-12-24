package org.emat.mapper;

import java.util.List;
import org.emat.dto.CreateDisbursementNoteCapacityBuildingIaRequest;
import org.emat.dto.DisbursementNoteCapacityBuildingIaResponse;
import org.emat.dto.InvoiceDto;
import org.emat.dto.UpdateDisbursementNoteCapacityBuildingIaRequest;
import org.emat.entity.DiaExposureVisit;
import org.emat.entity.DisbursementNoteCapacityBuildingIa;
import org.emat.entity.IndustryAssociationRegistration;
import org.emat.entity.Invoice;
import org.springframework.stereotype.Component;

@Component
public class DisbursementNoteCapacityBuildingIaMapper {

    public DisbursementNoteCapacityBuildingIa toEntity(
            CreateDisbursementNoteCapacityBuildingIaRequest request,
            IndustryAssociationRegistration registration,
            DiaExposureVisit exposureVisit) {
        return DisbursementNoteCapacityBuildingIa.builder()
                .registration(registration)
                .eventId(request.getEventId())
                .webinarId(request.getWebinarId())
                .diaExposureVisit(exposureVisit)
                .disbursementSought(request.getDisbursementSought())
                .natureOfPayment(request.getNatureOfPayment())
                .invoices(toInvoiceEntities(request.getInvoices()))
                .tdsApplicable(request.getTdsApplicable())
                .tdsNotApplicableReason(request.getTdsNotApplicableReason())
                .amountRecommendedForDisbursement(request.getAmountRecommendedForDisbursement())
                .accountCodeForPayment(request.getAccountCodeForPayment())
                .gtCommentsOnEventOutcomeImpact(request.getGtCommentsOnEventOutcomeImpact())
                .compliancePreDisbursementTerms(request.getCompliancePreDisbursementTerms())
                .recommendation(request.getRecommendation())
                .isActive(true)
                .build();
    }

    public void applyUpdateRequest(
            DisbursementNoteCapacityBuildingIa note,
            UpdateDisbursementNoteCapacityBuildingIaRequest request) {
        if (request.getEventId() != null) note.setEventId(request.getEventId());
        if (request.getWebinarId() != null) note.setWebinarId(request.getWebinarId());
        if (request.getDisbursementSought() != null)
            note.setDisbursementSought(request.getDisbursementSought());
        if (request.getNatureOfPayment() != null)
            note.setNatureOfPayment(request.getNatureOfPayment());
        if (request.getInvoices() != null) {
            if (note.getInvoices() == null) {
                note.setInvoices(new java.util.ArrayList<>());
            }
            note.getInvoices().clear();
            note.getInvoices().addAll(toInvoiceEntities(request.getInvoices()));
        }
        if (request.getTdsApplicable() != null) note.setTdsApplicable(request.getTdsApplicable());
        if (request.getTdsNotApplicableReason() != null)
            note.setTdsNotApplicableReason(request.getTdsNotApplicableReason());
        if (request.getAmountRecommendedForDisbursement() != null)
            note.setAmountRecommendedForDisbursement(
                    request.getAmountRecommendedForDisbursement());
        if (request.getAccountCodeForPayment() != null)
            note.setAccountCodeForPayment(request.getAccountCodeForPayment());
        if (request.getGtCommentsOnEventOutcomeImpact() != null)
            note.setGtCommentsOnEventOutcomeImpact(
                    request.getGtCommentsOnEventOutcomeImpact());
        if (request.getCompliancePreDisbursementTerms() != null)
            note.setCompliancePreDisbursementTerms(
                    request.getCompliancePreDisbursementTerms());
        if (request.getRecommendation() != null)
            note.setRecommendation(request.getRecommendation());
    }

    public DisbursementNoteCapacityBuildingIaResponse toResponse(
            DisbursementNoteCapacityBuildingIa note) {
        return DisbursementNoteCapacityBuildingIaResponse.builder()
                .id(note.getId())
                .registrationId(note.getRegistration() != null ? note.getRegistration().getId() : null)
                .registrationName(
                        note.getRegistration() != null
                                ? note.getRegistration().getIndustryAssociationName()
                                : null)
                .eventId(note.getEventId())
                .webinarId(note.getWebinarId())
                .exposureVisitId(
                        note.getDiaExposureVisit() != null
                                ? note.getDiaExposureVisit().getId()
                                : null)
                .disbursementSought(note.getDisbursementSought())
                .natureOfPayment(note.getNatureOfPayment())
                .invoices(toInvoiceDtos(note.getInvoices()))
                .tdsApplicable(note.getTdsApplicable())
                .tdsNotApplicableReason(note.getTdsNotApplicableReason())
                .amountRecommendedForDisbursement(note.getAmountRecommendedForDisbursement())
                .accountCodeForPayment(note.getAccountCodeForPayment())
                .gtCommentsOnEventOutcomeImpact(note.getGtCommentsOnEventOutcomeImpact())
                .compliancePreDisbursementTerms(note.getCompliancePreDisbursementTerms())
                .recommendation(note.getRecommendation())
                .status(note.getStatus())
                .remark(note.getRemark())
                .approvedDate(note.getApprovedDate())
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .createdBy(note.getCreatedBy())
                .updatedBy(note.getUpdatedBy())
                .isActive(note.getIsActive())
                .currentStageId(StageLabels.idOf(note.getCurrentStage()))
                .currentStage(StageLabels.labelOf(note.getCurrentStage()))
                .stageRemark(note.getStageRemark())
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
                                        .invoiceFile(invoice.getInvoiceFile())
                                        .detailsOfItems(invoice.getDetailsOfItems())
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
                                        .invoiceFile(invoice.getInvoiceFile())
                                        .detailsOfItems(invoice.getDetailsOfItems())
                                        .build())
                .toList();
    }
}