-- Adds TDS applicability and the reasons why TDS / GSTIN do not apply to the BSE salary note.
-- Run once against the Oracle schema (spring.jpa.hibernate.ddl-auto = none), before deploying
-- the application version that maps these columns.

ALTER TABLE BSE_SALARY ADD (
    TDS_APPLICABLE              NUMBER(1),
    TDS_NOT_APPLICABLE_REASON   VARCHAR2(2500 CHAR),
    GSTIN_NOT_APPLICABLE_REASON VARCHAR2(2500 CHAR)
);
