package org.emat.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.emat.dto.CreateDiaMsmeParticipantRequest;
import org.emat.dto.DiaMsmeParticipantImportResult;
import org.emat.dto.DiaMsmeParticipantImportRowResult;
import org.emat.dto.DiaMsmeParticipantImportRowResult.Status;
import org.emat.dto.DiaMsmeParticipantResponse;
import org.emat.dto.ParticipantImportRow;
import org.emat.dto.UpdateDiaMsmeParticipantRequest;
import org.emat.entity.DiaMsmeParticipant;
import org.emat.mapper.DiaMsmeParticipantMapper;
import org.emat.repository.DiaMsmeParticipantRepository;
import org.emat.service.DiaMsmeParticipantService;
import org.emat.util.ParticipantExcelParser;
import org.emat.util.ParticipantExcelParser.ParsedRow;
import org.emat.validator.DiaMsmeParticipantValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class DiaMsmeParticipantServiceImpl implements DiaMsmeParticipantService {

    private final DiaMsmeParticipantRepository repository;
    private final DiaMsmeParticipantMapper mapper;
    private final DiaMsmeParticipantValidator validator;
    private final ParticipantExcelParser excelParser;

    @Override
    public DiaMsmeParticipantResponse create(CreateDiaMsmeParticipantRequest request) {
        log.info("Creating DIA MSME Participant for event: {}", request.getEventName());
        DiaMsmeParticipant participant = mapper.toEntity(request);
        participant.setEventName(validator.validateEventName(request.getEventName()));
        return mapper.toResponse(repository.save(participant));
    }

    @Override
    @Transactional(readOnly = true)
    public DiaMsmeParticipantResponse getById(Long id) {
        log.debug("Fetching DIA MSME Participant with ID: {}", id);
        return mapper.toResponse(validator.getByIdOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiaMsmeParticipantResponse> getAll() {
        log.debug("Fetching all active DIA MSME Participants");
        return repository.findAllByIsActiveTrue().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiaMsmeParticipantResponse> getAllByEventName(String eventName) {
        String normalizedEventName = validator.validateEventName(eventName);
        log.debug("Fetching all active DIA MSME Participants for event: {}", normalizedEventName);
        return repository.findAllByEventNameAndIsActiveTrue(normalizedEventName).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public DiaMsmeParticipantResponse update(Long id, UpdateDiaMsmeParticipantRequest request) {
        log.info("Updating DIA MSME Participant with ID: {}", id);
        DiaMsmeParticipant participant = validator.getByIdOrThrow(id);
        if (request.getEventName() != null) {
            request.setEventName(validator.validateEventName(request.getEventName()));
        }
        mapper.applyUpdateRequest(participant, request);
        return mapper.toResponse(repository.save(participant));
    }

    @Override
    public void delete(Long id) {
        log.info("Deleting DIA MSME Participant with ID: {}", id);
        repository.delete(validator.getByIdOrThrow(id));
    }

    @Override
    public DiaMsmeParticipantImportResult importFromExcel(String eventName, MultipartFile file) {
        String normalizedEventName = validator.validateEventName(eventName);
        excelParser.validateFile(file);
        log.info(
                "Importing DIA MSME Participants for event: {} from file: {}",
                normalizedEventName,
                file.getOriginalFilename());

        List<ParsedRow> parsedRows = excelParser.parse(file);

        List<DiaMsmeParticipantImportRowResult> imported = new ArrayList<>();
        List<DiaMsmeParticipantImportRowResult> skipped = new ArrayList<>();
        List<DiaMsmeParticipantImportRowResult> invalid = new ArrayList<>();
        Set<String> seenKeys = new HashSet<>();

        for (ParsedRow parsedRow : parsedRows) {
            DiaMsmeParticipantImportRowResult result =
                    processImportRow(parsedRow, normalizedEventName, seenKeys);
            switch (result.getStatus()) {
                case IMPORTED -> imported.add(result);
                case SKIPPED -> skipped.add(result);
                default -> invalid.add(result);
            }
        }

        log.info(
                "DIA MSME Participant import completed for event {}: {} total, {} imported,"
                        + " {} skipped, {} invalid",
                normalizedEventName,
                parsedRows.size(),
                imported.size(),
                skipped.size(),
                invalid.size());

        return DiaMsmeParticipantImportResult.builder()
                .eventName(normalizedEventName)
                .totalRecords(parsedRows.size())
                .importedCount(imported.size())
                .skippedCount(skipped.size())
                .invalidCount(invalid.size())
                .imported(imported)
                .skipped(skipped)
                .invalid(invalid)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateImportTemplate() {
        log.debug("Generating DIA MSME Participant import template");
        return excelParser.buildTemplate();
    }

    private DiaMsmeParticipantImportRowResult processImportRow(
            ParsedRow parsedRow, String eventName, Set<String> seenKeys) {
        DiaMsmeParticipantImportRowResult result =
                DiaMsmeParticipantImportRowResult.builder()
                        .rowNumber(parsedRow.rowNumber())
                        .build();

        ParticipantImportRow row = parsedRow.row();
        if (row != null) {
            result.setMsmeName(row.msmeName());
        }
        if (parsedRow.hasError()) {
            return markInvalid(result, parsedRow.error());
        }

        List<String> keys = row.identifierKeys();
        if (keys.stream().anyMatch(seenKeys::contains)) {
            return markSkipped(result, "Duplicate participant record within the Excel file");
        }
        seenKeys.addAll(keys);

        Optional<DiaMsmeParticipant> existingForEvent = findExistingParticipant(row, eventName);
        if (existingForEvent.isPresent()) {
            result.setParticipantId(existingForEvent.get().getId());
            return markSkipped(result, "Participant already associated with this event");
        }

        boolean repeatedParticipant = findExistingParticipant(row).isPresent();
        CreateDiaMsmeParticipantRequest request =
                CreateDiaMsmeParticipantRequest.builder()
                        .eventName(eventName)
                        .msmeName(row.msmeName())
                        .firstTimeParticipant(!repeatedParticipant)
                        .designation(row.designation())
                        .gender(row.gender())
                        .fatherHusbandName(row.fatherHusbandName())
                        .dateOfBirth(row.dateOfBirth())
                        .email(row.email())
                        .contactNo(row.contactNo())
                        .panNo(row.panNo())
                        .udyamAadharNo(row.udyamAadharNo())
                        .build();
        DiaMsmeParticipant participant = mapper.toEntity(request);
        DiaMsmeParticipant saved = repository.save(participant);
        result.setParticipantId(saved.getId());
        result.setStatus(Status.IMPORTED);
        result.setMessage(
                repeatedParticipant
                        ? "Existing participant associated with this event"
                        : "New participant created and associated with this event");
        return result;
    }

    /**
     * Finds an existing participant for the event using, in priority order, PAN No, Udyam Aadhar No,
     * Email and Contact No.
     */
    private Optional<DiaMsmeParticipant> findExistingParticipant(
            ParticipantImportRow row, String eventName) {
        if (row.panNo() != null) {
            Optional<DiaMsmeParticipant> match =
                    repository
                            .findFirstByEventNameAndPanNoIgnoreCaseAndIsActiveTrueOrderByIdAsc(
                                    eventName, row.panNo());
            if (match.isPresent()) return match;
        }
        if (row.udyamAadharNo() != null) {
            Optional<DiaMsmeParticipant> match =
                    repository
                            .findFirstByEventNameAndUdyamAadharNoIgnoreCaseAndIsActiveTrueOrderByIdAsc(
                                    eventName, row.udyamAadharNo());
            if (match.isPresent()) return match;
        }
        if (row.email() != null) {
            Optional<DiaMsmeParticipant> match =
                    repository.findFirstByEventNameAndEmailIgnoreCaseAndIsActiveTrueOrderByIdAsc(
                            eventName, row.email());
            if (match.isPresent()) return match;
        }
        if (row.contactNo() != null) {
            return repository.findFirstByEventNameAndContactNoAndIsActiveTrueOrderByIdAsc(
                    eventName, row.contactNo());
        }
        return Optional.empty();
    }

    /**
     * Finds an existing participant using, in priority order, PAN No, Udyam Aadhar No, Email and
     * Contact No.
     */
    private Optional<DiaMsmeParticipant> findExistingParticipant(ParticipantImportRow row) {
        if (row.panNo() != null) {
            Optional<DiaMsmeParticipant> match =
                    repository.findFirstByPanNoIgnoreCaseAndIsActiveTrueOrderByIdAsc(row.panNo());
            if (match.isPresent()) return match;
        }
        if (row.udyamAadharNo() != null) {
            Optional<DiaMsmeParticipant> match =
                    repository.findFirstByUdyamAadharNoIgnoreCaseAndIsActiveTrueOrderByIdAsc(
                            row.udyamAadharNo());
            if (match.isPresent()) return match;
        }
        if (row.email() != null) {
            Optional<DiaMsmeParticipant> match =
                    repository.findFirstByEmailIgnoreCaseAndIsActiveTrueOrderByIdAsc(row.email());
            if (match.isPresent()) return match;
        }
        if (row.contactNo() != null) {
            return repository.findFirstByContactNoAndIsActiveTrueOrderByIdAsc(row.contactNo());
        }
        return Optional.empty();
    }

    private DiaMsmeParticipantImportRowResult markSkipped(
            DiaMsmeParticipantImportRowResult result, String message) {
        result.setStatus(Status.SKIPPED);
        result.setMessage(message);
        return result;
    }

    private DiaMsmeParticipantImportRowResult markInvalid(
            DiaMsmeParticipantImportRowResult result, String message) {
        result.setStatus(Status.INVALID);
        result.setMessage(message);
        return result;
    }
}
