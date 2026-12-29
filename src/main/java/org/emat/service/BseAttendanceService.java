package org.emat.service;

import java.util.List;
import org.emat.dto.BseAttendanceDTO;
import org.emat.dto.BseWorkingDaysResponse;

public interface BseAttendanceService {

    BseAttendanceDTO save(BseAttendanceDTO dto);

    BseAttendanceDTO update(Long id, BseAttendanceDTO dto);

    BseAttendanceDTO getById(Long id);

    List<BseAttendanceDTO> getByRecommendation(Long recommendationId);

    List<BseAttendanceDTO> getAll();

    /** Working days in the given month for every BSE of the logged-in manpower agency. */
    List<BseWorkingDaysResponse> getWorkingDaysForCurrentAgency(String month, Integer year);

    void delete(Long id);
}
