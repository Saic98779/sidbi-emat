package org.emat.service;

import java.math.BigDecimal;
import java.util.List;
import org.emat.dto.BseSalaryRequest;
import org.emat.dto.BseSalaryResponse;
import org.emat.dto.BseSalaryUpdateRequest;
import org.emat.dto.StageUpdateRequest;

public interface BseSalaryService {

    BseSalaryResponse create(BseSalaryRequest request);

    BseSalaryResponse getById(Long id);

    List<BseSalaryResponse> getAll();

    BigDecimal getDisbursedTillDateByVendorId(Long vendorId);

    BseSalaryResponse update(Long id, BseSalaryUpdateRequest request);

    BseSalaryResponse updateStage(Long id, StageUpdateRequest request);

    void delete(Long id);

    List<String> getApprovedIndustryAssociationNames();
}
