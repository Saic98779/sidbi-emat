-- Adds the workflow stage and its remark to the Capacity Building of IA Officials note.
-- Reuses the existing STAGE rows; existing notes start without a stage.
-- Run once against the Oracle schema (spring.jpa.hibernate.ddl-auto = none), before deploying
-- the application version that maps these columns.

ALTER TABLE DISBURSEMENT_NOTE_CB_IA_OFFICIALS ADD (
    CURRENT_STAGE_ID NUMBER(19),
    STAGE_REMARK     VARCHAR2(255 CHAR),
    CONSTRAINT FK_CB_IA_OFFICIALS_STAGE FOREIGN KEY (CURRENT_STAGE_ID) REFERENCES STAGE (ID)
);
