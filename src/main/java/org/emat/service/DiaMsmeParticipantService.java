package org.emat.service;

import java.util.List;
import org.emat.dto.CreateDiaMsmeParticipantRequest;
import org.emat.dto.DiaMsmeParticipantImportResult;
import org.emat.dto.DiaMsmeParticipantResponse;
import org.emat.dto.UpdateDiaMsmeParticipantRequest;
import org.springframework.web.multipart.MultipartFile;

public interface DiaMsmeParticipantService {

    DiaMsmeParticipantResponse create(CreateDiaMsmeParticipantRequest request);

    DiaMsmeParticipantResponse getById(Long id);

    List<DiaMsmeParticipantResponse> getAll();

    List<DiaMsmeParticipantResponse> getAllByEventName(String eventName);

    DiaMsmeParticipantResponse update(Long id, UpdateDiaMsmeParticipantRequest request);

    void delete(Long id);

    /**
     * Imports MSME participants from an Excel file and associates them with the given event name.
     * Participants already associated with the event, or repeated within the file, are skipped;
     * invalid rows are reported without aborting the import.
     */
    DiaMsmeParticipantImportResult importFromExcel(String eventName, MultipartFile file);

    /** Builds the Excel (.xlsx) template expected by {@link #importFromExcel}. */
    byte[] generateImportTemplate();
}
