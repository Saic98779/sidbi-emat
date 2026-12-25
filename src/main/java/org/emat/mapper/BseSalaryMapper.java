package org.emat.mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import org.emat.dto.BseSalaryRequest;
import org.emat.dto.BseSalaryResponse;
import org.emat.dto.BseSalaryUpdateRequest;
import org.emat.dto.InvoiceDto;
import org.emat.dto.MonthlySalaryDetailsRequest;
import org.emat.dto.MonthlySalaryDetailsResponse;
import org.emat.dto.MonthlySalaryDetailsUpdateRequest;
import org.emat.entity.BseSalary;
import org.emat.entity.IndustryAssociationBseRecommendation;
import org.emat.entity.Invoice;
import org.emat.entity.MonthlySalaryDetails;
import org.springframework.stereotype.Component;

@Component
public class BseSalaryMapper {

    public void applyCreateFields(BseSalary entity, BseSalaryRequest request) {
        entity.setSalaryMonth(request.getSalaryMonth());
        entity.setSalaryYear(request.getSalaryYear());
        entity.setSelectedBseIds(
                request.getSelectedBseIds() == null
                        ? new ArrayList<>()
                        : new ArrayList<>(request.getSelectedBseIds()));
        entity.setDisbursementSoughtIn(request.getDisbursementSoughtIn());
        entity.setNatureOfPayment(request.getNatureOfPayment());
        entity.setInvoices(toInvoiceEntities(request.getInvoices()));
        entity.setTdsApplicable(request.getTdsApplicable());
        entity.setTdsNotApplicableReason(request.getTdsNotApplicableReason());
        entity.setGstinNotApplicableReason(request.getGstinNotApplicableReason());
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
        applyIfNotNull(request.getSalaryMonth(), entity::setSalaryMonth);
        applyIfNotNull(request.getSalaryYear(), entity::setSalaryYear);
        if (request.getSelectedBseIds() != null) {
            if (entity.getSelectedBseIds() == null) {
                entity.setSelectedBseIds(new ArrayList<>());
            }
            entity.getSelectedBseIds().clear();
            entity.getSelectedBseIds().addAll(request.getSelectedBseIds());
        }
        applyIfNotNull(request.getDisbursementSoughtIn(), entity::setDisbursementSoughtIn);
        applyIfNotNull(request.getNatureOfPayment(), entity::setNatureOfPayment);
        if (request.getInvoices() != null) {
            if (entity.getInvoices() == null) {
                entity.setInvoices(new ArrayList<>());
            }
            entity.getInvoices().clear();
            entity.getInvoices().addAll(toInvoiceEntities(request.getInvoices()));
        }
        applyIfNotNull(request.getTdsApplicable(), entity::setTdsApplicable);
        applyIfNotNull(request.getTdsNotApplicableReason(), entity::setTdsNotApplicableReason);
        applyIfNotNull(
                request.getGstinNotApplicableReason(), entity::setGstinNotApplicableReason);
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
            List<MonthlySalaryDetailsRequest> requests,
            BseSalary parent,
            Function<Long, IndustryAssociationBseRecommendation> bseResolver) {
        if (requests == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(
                requests.stream()
                        .map(
                                r -> {
                                    MonthlySalaryDetails detail = new MonthlySalaryDetails();
                                    detail.setBseSalary(parent);
                                    detail.setBse(resolveBse(r.getBseId(), bseResolver));
                                    detail.setSalaryMonth(r.getSalaryMonth());
                                    detail.setSalaryYear(r.getSalaryYear());
                                    detail.setWorkingDays(r.getWorkingDays());
                                    detail.setPf(r.getPf());
                                    detail.setDeductionAmount(r.getDeductionAmount());
                                    detail.setAdditionalAmount(r.getAdditionalAmount());
                                    detail.setAdditionalAmountReason(
                                            r.getAdditionalAmountReason());
                                    detail.setPaymentToBse(r.getPaymentToBse());
                                    detail.setMonthlySalary(r.getMonthlySalary());
                                    detail.setStageRemark(r.getStageRemark());
                                    return detail;
                                })
                        .toList());
    }

    /**
     * Applies the requested rows to the saved ones, matching by row ID: a row with an ID is updated
     * (fields left out keep their value), a row without one is added, and saved rows missing from
     * the request are removed.
     */
    public void applyUpdateDetails(
            BseSalary parent,
            List<MonthlySalaryDetailsUpdateRequest> requests,
            Function<Long, IndustryAssociationBseRecommendation> bseResolver) {
        if (parent.getMonthlySalaryDetails() == null) {
            parent.setMonthlySalaryDetails(new ArrayList<>());
        }
        List<MonthlySalaryDetails> saved = parent.getMonthlySalaryDetails();
        Map<Long, MonthlySalaryDetails> savedById = new HashMap<>();
        saved.forEach(detail -> savedById.put(detail.getId(), detail));

        Set<Long> keptIds = new HashSet<>();
        List<MonthlySalaryDetails> added = new ArrayList<>();
        for (MonthlySalaryDetailsUpdateRequest request : requests) {
            MonthlySalaryDetails detail;
            if (request.getId() == null) {
                detail = new MonthlySalaryDetails();
                detail.setBseSalary(parent);
                added.add(detail);
            } else {
                detail = savedById.get(request.getId());
                if (detail == null) {
                    throw new IllegalArgumentException(
                            "Monthly salary detail does not belong to this salary record");
                }
                if (!keptIds.add(request.getId())) {
                    throw new IllegalArgumentException(
                            "The same monthly salary detail was sent more than once");
                }
            }
            applyDetailFields(detail, request, bseResolver);
        }
        saved.removeIf(detail -> !keptIds.contains(detail.getId()));
        saved.addAll(added);
    }

    private void applyDetailFields(
            MonthlySalaryDetails detail,
            MonthlySalaryDetailsUpdateRequest request,
            Function<Long, IndustryAssociationBseRecommendation> bseResolver) {
        applyIfNotNull(resolveBse(request.getBseId(), bseResolver), detail::setBse);
        applyIfNotNull(request.getSalaryMonth(), detail::setSalaryMonth);
        applyIfNotNull(request.getSalaryYear(), detail::setSalaryYear);
        applyIfNotNull(request.getWorkingDays(), detail::setWorkingDays);
        applyIfNotNull(request.getPf(), detail::setPf);
        applyIfNotNull(request.getDeductionAmount(), detail::setDeductionAmount);
        applyIfNotNull(request.getAdditionalAmount(), detail::setAdditionalAmount);
        applyIfNotNull(request.getAdditionalAmountReason(), detail::setAdditionalAmountReason);
        applyIfNotNull(request.getPaymentToBse(), detail::setPaymentToBse);
        applyIfNotNull(request.getMonthlySalary(), detail::setMonthlySalary);
        applyIfNotNull(request.getStageRemark(), detail::setStageRemark);
    }

    private IndustryAssociationBseRecommendation resolveBse(
            Long bseId, Function<Long, IndustryAssociationBseRecommendation> bseResolver) {
        return bseId != null && bseResolver != null ? bseResolver.apply(bseId) : null;
    }

    public BseSalaryResponse toResponse(BseSalary entity) {
        return BseSalaryResponse.builder()
                .id(entity.getId())
                .vendorId(entity.getVendor() != null ? entity.getVendor().getId() : null)
                .manpowerAgencyName(
                        entity.getVendor() != null ? entity.getVendor().getVendorName() : null)
                .salaryMonth(entity.getSalaryMonth())
                .salaryYear(entity.getSalaryYear())
                .selectedBseIds(
                        entity.getSelectedBseIds() == null
                                ? new ArrayList<>()
                                : new ArrayList<>(entity.getSelectedBseIds()))
                .disbursementSoughtIn(entity.getDisbursementSoughtIn())
                .natureOfPayment(entity.getNatureOfPayment())
                .invoices(toInvoiceDtos(entity.getInvoices()))
                .tdsApplicable(entity.getTdsApplicable())
                .tdsNotApplicableReason(entity.getTdsNotApplicableReason())
                .gstinNotApplicableReason(entity.getGstinNotApplicableReason())
                .complianceTerms(entity.getComplianceTerms())
                .recommendedDisbursementAmount(entity.getRecommendedDisbursementAmount())
                .accountCode(entity.getAccountCode())
                .recommendation(entity.getRecommendation())
                .status(entity.getStatus())
                .createdBy(entity.getCreatedBy())
                .verifiedBy(entity.getVerifiedBy())
                .approvedBy(entity.getApprovedBy())
                .currentStageId(StageLabels.idOf(entity.getCurrentStage()))
                .currentStage(StageLabels.labelOf(entity.getCurrentStage()))
                .stageRemark(entity.getStageRemark())
                .monthlySalaryDetails(
                        entity.getMonthlySalaryDetails() == null
                                ? new ArrayList<>()
                                : entity.getMonthlySalaryDetails().stream()
                                        .map(this::toDetailResponse)
                                        .toList())
                .build();
    }

    private MonthlySalaryDetailsResponse toDetailResponse(MonthlySalaryDetails d) {
        BseSalary parent = d.getBseSalary();
        return MonthlySalaryDetailsResponse.builder()
                .id(d.getId())
                .bseId(d.getBse() != null ? d.getBse().getId() : null)
                .bseName(d.getBse() != null ? d.getBse().getBseName() : null)
                .manpowerAgencyName(
                        parent != null && parent.getVendor() != null
                                ? parent.getVendor().getVendorName()
                                : null)
                .salaryMonth(d.getSalaryMonth())
                .salaryYear(d.getSalaryYear())
                .workingDays(d.getWorkingDays())
                .pf(d.getPf())
                .deductionAmount(d.getDeductionAmount())
                .additionalAmount(d.getAdditionalAmount())
                .additionalAmountReason(d.getAdditionalAmountReason())
                .paymentToBse(d.getPaymentToBse())
                .monthlySalary(d.getMonthlySalary())
                .stageRemark(d.getStageRemark())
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

    private <T> void applyIfNotNull(T value, Consumer<T> setter) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
