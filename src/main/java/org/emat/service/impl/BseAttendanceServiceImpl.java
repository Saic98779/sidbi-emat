package org.emat.service.impl;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.emat.dto.BseAttendanceDTO;
import org.emat.dto.BseWorkingDaysResponse;
import org.emat.entity.BseAttendance;
import org.emat.entity.IndustryAssociationBseRecommendation;
import org.emat.entity.User;
import org.emat.enums.Role;
import org.emat.mapper.BseAttendanceMapper;
import org.emat.repository.BseAttendanceRepository;
import org.emat.repository.IndustryAssociationBseRecommendationRepository;
import org.emat.service.BseAttendanceService;
import org.emat.util.CommonUtil;
import org.emat.util.SalaryMonthParser;
import org.emat.validator.BseAttendanceValidator;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BseAttendanceServiceImpl implements BseAttendanceService {

    private final BseAttendanceRepository attendanceRepository;
    private final BseAttendanceMapper bseAttendanceMapper;
    private final BseAttendanceValidator bseAttendanceValidator;
    private final IndustryAssociationBseRecommendationRepository bseRepository;
    private final CommonUtil commonUtil;

    @Override
    public BseAttendanceDTO save(BseAttendanceDTO dto) {
        IndustryAssociationBseRecommendation recommendation =
                bseAttendanceValidator.getRecommendationOrThrow(dto.getBseRecommendationId());

        BseAttendance attendance = bseAttendanceMapper.toEntity(dto, recommendation);

        attendance = attendanceRepository.save(attendance);

        return bseAttendanceMapper.toDto(attendance);
    }

    @Override
    public BseAttendanceDTO update(Long id, BseAttendanceDTO dto) {
        BseAttendance attendance = bseAttendanceValidator.getAttendanceOrThrow(id);
        IndustryAssociationBseRecommendation recommendation =
                bseAttendanceValidator.getRecommendationOrThrow(dto.getBseRecommendationId());

        bseAttendanceMapper.updateEntityFromRequest(dto, attendance, recommendation);

        attendance = attendanceRepository.save(attendance);

        return bseAttendanceMapper.toDto(attendance);
    }

    @Override
    public BseAttendanceDTO getById(Long id) {
        return bseAttendanceMapper.toDto(bseAttendanceValidator.getAttendanceOrThrow(id));
    }

    @Override
    public List<BseAttendanceDTO> getByRecommendation(Long recommendationId) {
        return attendanceRepository.findByBseRecommendationId(recommendationId).stream()
                .map(bseAttendanceMapper::toDto)
                .toList();
    }

    @Override
    public List<BseAttendanceDTO> getAll() {
        return attendanceRepository.findAll().stream().map(bseAttendanceMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BseWorkingDaysResponse> getWorkingDaysForCurrentAgency(String month, Integer year) {
        User agencyUser =
                commonUtil
                        .resolveCurrentUser()
                        .filter(user -> user.getRole() == Role.MANPOWER_AGENCY)
                        .orElseThrow(
                                () ->
                                        new AccessDeniedException(
                                                "Only a manpower agency can view its BSEs' working"
                                                        + " days"));
        YearMonth salaryMonth =
                SalaryMonthParser.parse(month, year)
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "A valid month and year are required"));

        Map<Long, Long> workingDays =
                attendanceRepository
                        .countWorkingDaysByAgencyUser(
                                agencyUser.getId(),
                                salaryMonth.atDay(1),
                                salaryMonth.plusMonths(1).atDay(1))
                        .stream()
                        .collect(
                                Collectors.toMap(
                                        BseAttendanceRepository.BseWorkingDays::getBseId,
                                        BseAttendanceRepository.BseWorkingDays::getWorkingDays));
        String monthName = salaryMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);

        return bseRepository
                .findByVendor_User_IdAndIsActiveTrueOrderByBseNameAsc(agencyUser.getId())
                .stream()
                .map(
                        bse ->
                                BseWorkingDaysResponse.builder()
                                        .bseId(bse.getId())
                                        .bseName(bse.getBseName())
                                        .salaryMonth(monthName)
                                        .salaryYear(salaryMonth.getYear())
                                        .workingDays(
                                                workingDays.getOrDefault(bse.getId(), 0L).intValue())
                                        .build())
                .toList();
    }

    @Override
    public void delete(Long id) {
        attendanceRepository.deleteById(id);
    }
}
