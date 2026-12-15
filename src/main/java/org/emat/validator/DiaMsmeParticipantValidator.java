package org.emat.validator;

import lombok.RequiredArgsConstructor;
import org.emat.entity.DiaMsmeParticipant;
import org.emat.exception.EntityNotFoundException;
import org.emat.repository.DiaMsmeParticipantRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DiaMsmeParticipantValidator {

    private static final String NOT_FOUND_MESSAGE = "DIA MSME Participant not found with ID: ";
    private static final String EVENT_NAME_REQUIRED_MESSAGE = "Event name must not be blank";

    private final DiaMsmeParticipantRepository repository;

    public DiaMsmeParticipant getByIdOrThrow(Long id) {
        return repository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException(NOT_FOUND_MESSAGE + id));
    }

    public String validateEventName(String eventName) {
        if (eventName == null || eventName.isBlank()) {
            throw new IllegalArgumentException(EVENT_NAME_REQUIRED_MESSAGE);
        }
        return eventName.trim();
    }
}
