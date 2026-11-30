package org.emat.repository;

import java.util.List;
import java.util.Optional;
import org.emat.entity.DiaMsmeParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DiaMsmeParticipantRepository extends JpaRepository<DiaMsmeParticipant, Long> {

    List<DiaMsmeParticipant> findAllByIsActiveTrue();

    List<DiaMsmeParticipant> findAllByEventNameAndIsActiveTrue(String eventName);

    Optional<DiaMsmeParticipant> findFirstByEventNameAndPanNoIgnoreCaseAndIsActiveTrueOrderByIdAsc(
            String eventName, String panNo);

    Optional<DiaMsmeParticipant>
            findFirstByEventNameAndUdyamAadharNoIgnoreCaseAndIsActiveTrueOrderByIdAsc(
                    String eventName, String udyamAadharNo);

    Optional<DiaMsmeParticipant> findFirstByEventNameAndEmailIgnoreCaseAndIsActiveTrueOrderByIdAsc(
            String eventName, String email);

    Optional<DiaMsmeParticipant> findFirstByEventNameAndContactNoAndIsActiveTrueOrderByIdAsc(
            String eventName, String contactNo);

    Optional<DiaMsmeParticipant> findFirstByPanNoIgnoreCaseAndIsActiveTrueOrderByIdAsc(
            String panNo);

    Optional<DiaMsmeParticipant> findFirstByUdyamAadharNoIgnoreCaseAndIsActiveTrueOrderByIdAsc(
            String udyamAadharNo);

    Optional<DiaMsmeParticipant> findFirstByEmailIgnoreCaseAndIsActiveTrueOrderByIdAsc(
            String email);

    Optional<DiaMsmeParticipant> findFirstByContactNoAndIsActiveTrueOrderByIdAsc(
            String contactNo);
}
