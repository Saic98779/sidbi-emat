package org.emat.diaportal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Maps dia_portal.EVENT_DETAILS. BLOB columns PED_UPLOAD_BROCHURE and PED_COVER_IMAGE are
 * intentionally not mapped: the app uses BROCHURE_URL and COVER_IMAGE_URL instead.
 */
@Entity
@Table(name = "EVENT_DETAILS")
@Getter
@Setter
@NoArgsConstructor
public class EventDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_EVENT_DETAILS")
    @SequenceGenerator(
            name = "SEQ_EVENT_DETAILS",
            sequenceName = "SEQ_EVENT_DETAILS",
            allocationSize = 1)
    @Column(name = "PED_EVENT_ID")
    private Long eventId;

    @Column(name = "PED_USER_ID")
    private Long userId;

    /**
     * Logical reference to {@code INDUSTRY_ASSOCIATION_REGISTRATION.ID} in the EMAT database. The
     * DIA portal lives in a separate Oracle database, so this is a cross-database reference rather
     * than a JPA association (a foreign key cannot span the two datasources).
     */
    @Column(name = "IA_REGISTRATION_ID")
    private Long iaRegistrationId;

    @Column(name = "PED_EVENT_NAME", length = 1000)
    private String eventName;

    @Column(name = "PED_ORGANIZER_NAME", length = 500)
    private String organizerName;

    @Column(name = "PED_VENUE_ADDR", length = 500)
    private String venueAddress;

    @Column(name = "PED_STATE", length = 100)
    private String state;

    @Column(name = "PED_DISTRICT", length = 100)
    private String district;

    @Column(name = "PED_PINCODE")
    private Long pincode;

    @Column(name = "PED_EVENT_START_DATE_TIME")
    private LocalDateTime eventStartDateTime;

    @Column(name = "PED_EVENT_END_DATE_TIME")
    private LocalDateTime eventEndDateTime;

    @Column(name = "PED_ORGANIZER_CONTACT_NO", length = 60)
    private String organizerContactNo;

    @Column(name = "PED_EVENT_DESCRIPTION", length = 4000)
    private String eventDescription;

    /** Column name is spelled PERFOMANCE in the database. */
    @Column(name = "PED_EVENT_PERFOMANCE", length = 4000)
    private String eventPerformance;

    /** Yes / No */
    @Column(name = "PED_NOTIFICATION", length = 3)
    private String notification;

    @Column(name = "PED_CREATED_ON")
    private LocalDateTime createdOn;

    @Column(name = "BROCHURE_URL", length = 200)
    private String brochureUrl;

    @Column(name = "COVER_IMAGE_URL", length = 200)
    private String coverImageUrl;

    @Column(name = "TOTAL_PARTICIPANTS")
    private Long totalParticipants;

    @Column(name = "UPDATED_ON")
    private LocalDateTime updatedOn;

    /** Yes / No */
    @Column(name = "PED_SIDBI_EVENT", length = 3)
    private String sidbiEvent;
}
