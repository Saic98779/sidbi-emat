package org.emat.service.impl;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.emat.dto.BseSalaryRequest;
import org.emat.dto.BseSalaryResponse;
import org.emat.dto.BseSalaryUpdateRequest;
import org.emat.dto.StageUpdateRequest;
import org.emat.entity.BseSalary;
import org.emat.entity.IndustryAssociationRegistration;
import org.emat.mapper.BseSalaryMapper;
import org.emat.repository.BseSalaryRepository;
import org.emat.repository.IndustryAssociationRegistrationRepository;
import org.emat.service.BseSalaryService;
import org.emat.service.StageService;
import org.emat.validator.BseSalaryValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BseSalaryServiceImpl implements BseSalaryService {

    private final BseSalaryRepository vendorDisbursementRepository;
    private final IndustryAssociationRegistrationRepository registrationRepository;
    private final BseSalaryMapper bseSalaryMapper;
    private final BseSalaryValidator bseSalaryValidator;
    private final StageService stageService;

    @Override
    @Transactional
    public BseSalaryResponse create(BseSalaryRequest request) {
        BseSalary entity = new BseSalary();
        bseSalaryMapper.applyCreateFields(entity, request);
        if (request.getVendorId() != null) {
            entity.setVendor(bseSalaryValidator.getVendorOrThrow(request.getVendorId()));
        }
        entity.setMonthlySalaryDetails(
                bseSalaryMapper.mapCreateDetails(
                        request.getDetails(), entity, bseSalaryValidator::getBseOrThrow));
        return bseSalaryMapper.toResponse(vendorDisbursementRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public BseSalaryResponse getById(Long id) {
        return bseSalaryMapper.toResponse(bseSalaryValidator.getByIdOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BseSalaryResponse> getAll() {
        return vendorDisbursementRepository.findAll().stream()
                .map(bseSalaryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getDisbursedTillDateByVendorId(Long vendorId) {
        bseSalaryValidator.getVendorOrThrow(vendorId);
        return vendorDisbursementRepository.sumRecommendedDisbursementAmountByVendorId(vendorId);
    }

    @Override
    @Transactional
    public BseSalaryResponse update(Long id, BseSalaryUpdateRequest request) {
        BseSalary entity = bseSalaryValidator.getByIdOrThrow(id);
        bseSalaryMapper.applyUpdateFields(entity, request);
        if (request.getVendorId() != null) {
            entity.setVendor(bseSalaryValidator.getVendorOrThrow(request.getVendorId()));
        }
        if (request.getDetails() != null) {
            if (entity.getMonthlySalaryDetails() == null) {
                entity.setMonthlySalaryDetails(new java.util.ArrayList<>());
            }
            entity.getMonthlySalaryDetails().clear();
            entity.getMonthlySalaryDetails()
                    .addAll(
                            bseSalaryMapper.mapUpdateDetails(
                                    request.getDetails(),
                                    entity,
                                    bseSalaryValidator::getBseOrThrow));
        }
        return bseSalaryMapper.toResponse(vendorDisbursementRepository.save(entity));
    }

    @Override
    @Transactional
    public BseSalaryResponse updateStage(Long id, StageUpdateRequest request) {
        BseSalary entity = bseSalaryValidator.getByIdOrThrow(id);
        entity.setCurrentStage(stageService.getStageOrThrow(request.getStageId()));
        entity.setStageRemark(request.getStageRemark());
        return bseSalaryMapper.toResponse(vendorDisbursementRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        vendorDisbursementRepository.delete(bseSalaryValidator.getByIdOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getApprovedIndustryAssociationNames() {
        return registrationRepository.findAllByIsActiveTrueAndCurrentStageId(18L).stream()
                .map(IndustryAssociationRegistration::getIndustryAssociationName)
                .filter(name -> name != null && !name.isBlank())
                .toList();
    }
}
