-- =====================================================================================
-- DIA portal Event/Webinar -> Industry Association (one-to-many)
--
-- One industry association can create many events and many webinars. The association is
-- stored in the EMAT database (INDUSTRY_ASSOCIATION_REGISTRATION.ID) while events and
-- webinars live in the dia_portal database, so IA_REGISTRATION_ID is a logical reference
-- rather than a database foreign key (a constraint cannot span the two datasources).
--
-- Run once against the dia_portal schema (spring.jpa.hibernate.ddl-auto = none).
-- =====================================================================================

ALTER TABLE EVENT_DETAILS ADD IA_REGISTRATION_ID NUMBER;

ALTER TABLE WEBINAR ADD IA_REGISTRATION_ID NUMBER;

CREATE INDEX IDX_EVENT_DETAILS_IA ON EVENT_DETAILS (IA_REGISTRATION_ID);

CREATE INDEX IDX_WEBINAR_IA ON WEBINAR (IA_REGISTRATION_ID);

COMMIT;
