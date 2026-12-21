package org.emat.service;

import java.math.BigDecimal;
import java.util.List;
import org.emat.dto.DisbursementCapexRequest;
import org.emat.dto.DisbursementCapexResponse;
import org.emat.dto.StageUpdateRequest;

public interface DisbursementCapexService {

    DisbursementCapexResponse create(DisbursementCapexRequest request);

    DisbursementCapexResponse getById(Long id);

    DisbursementCapexResponse getByRegistrationId(Long registrationId);

    BigDecimal getDisbursedTillDateByRegistrationId(Long registrationId);

    List<DisbursementCapexResponse> getAll();

    DisbursementCapexResponse update(Long id, DisbursementCapexRequest request);

    DisbursementCapexResponse updateStage(Long id, StageUpdateRequest request);

    void delete(Long id);
}
