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

/** Maps dia_portal.WEBINAR. */
@Entity
@Table(name = "WEBINAR")
@Getter
@Setter
@NoArgsConstructor
public class WebinarDtls {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_WEBINAR_DTLS")
    @SequenceGenerator(
            name = "SEQ_WEBINAR_DTLS",
            sequenceName = "SEQ_WEBINAR_DTLS",
            allocationSize = 1)
    @Column(name = "WEBINAR_ID")
    private Long webinarId;

    @Column(name = "USER_ID")
    private Long userId;

    /**
     * Logical reference to {@code INDUSTRY_ASSOCIATION_REGISTRATION.ID} in the EMAT database. The
     * DIA portal lives in a separate Oracle database, so this is a cross-database reference rather
     * than a JPA association (a foreign key cannot span the two datasources).
     */
    @Column(name = "IA_REGISTRATION_ID")
    private Long iaRegistrationId;

    @Column(name = "WEBINAR_NAME", length = 1000)
    private String webinarName;

    @Column(name = "ORGANIZER_NAME", length = 500)
    private String organizerName;

    @Column(name = "DATE_TIME_WEBINAR")
    private LocalDateTime webinarDateTime;

    @Column(name = "SPEAKERS_EXPERT", length = 500)
    private String speakersExpert;

    @Column(name = "WEBINAR_DESC", length = 4000)
    private String webinarDesc;

    @Column(name = "WEBINAR_LINK", length = 1000)
    private String webinarLink;

    @Column(name = "COVER_IMAGE_URL", length = 500)
    private String coverImageUrl;

    @Column(name = "TOTAL_PARTICIPANTS")
    private Long totalParticipants;

    /** Y / N */
    @Column(name = "STATUS", length = 3)
    private String status;

    @Column(name = "CREATED_ON")
    private LocalDateTime createdOn;

    @Column(name = "UPDATED_ON")
    private LocalDateTime updatedOn;

    @Column(name = "UPDATED_BY")
    private Long updatedBy;

    /** Yes / No */
    @Column(name = "SIDBI_WEBINAR", length = 20)
    private String sidbiWebinar;

    @Column(name = "WEBINAR_END_DATE")
    private LocalDateTime webinarEndDate;
}
