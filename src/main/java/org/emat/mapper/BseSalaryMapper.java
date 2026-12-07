package org.emat.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.emat.dto.BseSalaryRequest;
import org.emat.dto.BseSalaryResponse;
import org.emat.dto.BseSalaryUpdateRequest;
import org.emat.dto.InvoiceDto;
import org.emat.dto.MonthlySalaryDetailsRequest;
import org.emat.dto.MonthlySalaryDetailsResponse;
import org.emat.dto.MonthlySalaryDetailsUpdateRequest;
import org.emat.entity.BseSalary;
import org.emat.entity.Invoice;
import org.emat.entity.MonthlySalaryDetails;
import org.springframework.stereotype.Component;

@Component
public class BseSalaryMapper {

    public void applyCreateFields(BseSalary entity, BseSalaryRequest request) {
        entity.setDisbursementSoughtIn(request.getDisbursementSoughtIn());
        entity.setNatureOfPayment(request.getNatureOfPayment());
        entity.setInvoices(toInvoiceEntities(request.getInvoices()));
        entity.setComplianceTerms(request.getComplianceTerms());
        entity.setRecommendedDisbursementAmount(request.getRecommendedDisbursementAmount());
        entity.setAccountCode(request.getAccountCode());
        entity.setRecommendation(request.getRecommendation());
        entity.setStatus(request.getStatus());
        entity.setCreatedBy(request.getCreatedBy());
        entity.setVerifiedBy(request.getVerifiedBy());
        entity.setApprovedBy(request.getApprovedBy());
    }

    public void applyUpdateFields(BseSalary entity, BseSalaryUpdateRequest request) {
        applyIfNotNull(request.getDisbursementSoughtIn(), entity::setDisbursementSoughtIn);
        applyIfNotNull(request.getNatureOfPayment(), entity::setNatureOfPayment);
        if (request.getInvoices() != null) {
            if (entity.getInvoices() == null) {
                entity.setInvoices(new ArrayList<>());
            }
            entity.getInvoices().clear();
            entity.getInvoices().addAll(toInvoiceEntities(request.getInvoices()));
        }
        applyIfNotNull(request.getComplianceTerms(), entity::setComplianceTerms);
        applyIfNotNull(
                request.getRecommendedDisbursementAmount(), entity::setRecommendedDisbursementAmount);
        applyIfNotNull(request.getAccountCode(), entity::setAccountCode);
        applyIfNotNull(request.getRecommendation(), entity::setRecommendation);
        applyIfNotNull(request.getStatus(), entity::setStatus);
        applyIfNotNull(request.getCreatedBy(), entity::setCreatedBy);
        applyIfNotNull(request.getVerifiedBy(), entity::setVerifiedBy);
        applyIfNotNull(request.getApprovedBy(), entity::setApprovedBy);
    }

    public List<MonthlySalaryDetails> mapCreateDetails(
            List<MonthlySalaryDetailsRequest> requests, BseSalary parent) {
        if (requests == null) {
            return new ArrayList<>();
        }
        return requests.stream().map(r -> mapCreateDetail(r, parent)).toList();
    }

    public List<MonthlySalaryDetails> mapUpdateDetails(
            List<MonthlySalaryDetailsUpdateRequest> requests, BseSalary parent) {
        if (requests == null) {
            return new ArrayList<>();
        }
        return requests.stream()
                .map(
                        r -> {
                            MonthlySalaryDetails detail = new MonthlySalaryDetails();
                            detail.setBseSalary(parent);
                            detail.setSalaryMonth(r.getSalaryMonth());
                            detail.setSalaryDays(r.getSalaryDays());
                            detail.setPaidDays(r.getPaidDays());
                            detail.setAdditionalAmount(r.getAdditionalAmount());
                            detail.setAdditionalAmountReason(r.getAdditionalAmountReason());
                            detail.setPaymentToBse(r.getPaymentToBse());
                            detail.setGtAttendanceComments(r.getGtAttendanceComments());
                            detail.setGtAdditionalComments(r.getGtAdditionalComments());
                            return detail;
                        })
                .toList();
    }

    private MonthlySalaryDetails mapCreateDetail(
            MonthlySalaryDetailsRequest request, BseSalary parent) {
        MonthlySalaryDetails detail = new MonthlySalaryDetails();
        detail.setBseSalary(parent);
        detail.setSalaryMonth(request.getSalaryMonth());
        detail.setSalaryDays(request.getSalaryDays());
        detail.setPaidDays(request.getPaidDays());
        detail.setAdditionalAmount(request.getAdditionalAmount());
        detail.setAdditionalAmountReason(request.getAdditionalAmountReason());
        detail.setPaymentToBse(request.getPaymentToBse());
        detail.setGtAttendanceComments(request.getGtAttendanceComments());
        detail.setGtAdditionalComments(request.getGtAdditionalComments());
        return detail;
    }

    public BseSalaryResponse toResponse(BseSalary entity) {
        return BseSalaryResponse.builder()
                .id(entity.getId())
                .vendorId(entity.getVendor() != null ? entity.getVendor().getId() : null)
                .manpowerAgencyName(
                        entity.getVendor() != null ? entity.getVendor().getVendorName() : null)
                .disbursementSoughtIn(entity.getDisbursementSoughtIn())
                .natureOfPayment(entity.getNatureOfPayment())
                .invoices(toInvoiceDtos(entity.getInvoices()))
                .complianceTerms(entity.getComplianceTerms())
                .recommendedDisbursementAmount(entity.getRecommendedDisbursementAmount())
                .accountCode(entity.getAccountCode())
                .recommendation(entity.getRecommendation())
                .status(entity.getStatus())
                .createdBy(entity.getCreatedBy())
                .verifiedBy(entity.getVerifiedBy())
                .approvedBy(entity.getApprovedBy())
                .monthlySalaryDetails(
                        entity.getMonthlySalaryDetails() == null
                                ? new ArrayList<>()
                                : entity.getMonthlySalaryDetails().stream()
                                        .map(
                                                d ->
                                                        MonthlySalaryDetailsResponse.builder()
                                                                .id(d.getId())
                                                                .bseName(null)
                                                                .manpowerAgencyName(null)
                                                                .salaryMonth(d.getSalaryMonth())
                                                                .salaryDays(d.getSalaryDays())
                                                                .paidDays(d.getPaidDays())
                                                                .additionalAmount(
                                                                        d.getAdditionalAmount())
                                                                .additionalAmountReason(
                                                                        d.getAdditionalAmountReason())
                                                                .paymentToBse(d.getPaymentToBse())
                                                                .gtAttendanceComments(
                                                                        d.getGtAttendanceComments())
                                                                .gtAdditionalComments(
                                                                        d.getGtAdditionalComments())
                                                                .build())
                                        .toList())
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

    private <T> void applyIfNotNull(T value, Consumer<T> setter) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
