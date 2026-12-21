package org.emat.service;

import java.util.List;
import org.emat.dto.CreateDiaExposureVisitRequest;
import org.emat.dto.DiaExposureVisitDropdownResponse;
import org.emat.dto.DiaExposureVisitResponse;
import org.emat.dto.StageUpdateRequest;
import org.emat.dto.UpdateDiaExposureVisitRequest;

public interface DiaExposureVisitService {

    DiaExposureVisitResponse create(CreateDiaExposureVisitRequest request);

    DiaExposureVisitResponse getById(Long id);

    List<DiaExposureVisitResponse> getAll();

    List<DiaExposureVisitDropdownResponse> getDropdownByRegistrationId(Long registrationId);

    DiaExposureVisitResponse update(Long id, UpdateDiaExposureVisitRequest request);

    DiaExposureVisitResponse updateStage(Long id, StageUpdateRequest request);

    void delete(Long id);
}
