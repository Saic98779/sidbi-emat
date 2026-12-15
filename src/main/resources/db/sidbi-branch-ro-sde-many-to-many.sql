-- =====================================================================================
-- SIDBI Branch / Regional Office / SDE  ->  Many-to-Many
--
-- 1. Master tables: a Branch and an SDE can each belong to many Regional Offices.
--      BRANCH.RO_ID    -> BRANCH_RO_MAP (BRANCH_ID, RO_ID)
--      SIDBI_SDE.RO_ID -> SDE_RO_MAP    (SIDBI_SDE_ID, RO_ID)
--
-- 2. Industry Association Registration: an IA can be mapped to many Branches, ROs and SDEs.
--      SIDBI_BRANCH / SIDBI_BRANCH_NAME -> IA_REGISTRATION_BRANCH_MAP (REGISTRATION_ID, BRANCH_ID)
--      (new)                            -> IA_REGISTRATION_RO_MAP     (REGISTRATION_ID, RO_ID)
--      SDE                              -> IA_REGISTRATION_SDE_MAP    (REGISTRATION_ID, SIDBI_SDE_ID)
--
-- The legacy columns are kept (no longer mapped by JPA) so the backfill can be verified.
-- Drop them with the statements at the bottom once the data has been checked.
--
-- Run once against the Oracle schema (spring.jpa.hibernate.ddl-auto = none).
-- =====================================================================================

-- ----------------------------------------------------------------------------------
-- 1a. BRANCH <-> REGIONAL_OFFICE
-- ----------------------------------------------------------------------------------
CREATE TABLE BRANCH_RO_MAP (
    BRANCH_ID NUMBER(19) NOT NULL,
    RO_ID     NUMBER(19) NOT NULL,
    CONSTRAINT PK_BRANCH_RO_MAP PRIMARY KEY (BRANCH_ID, RO_ID),
    CONSTRAINT FK_BRANCH_RO_MAP_BRANCH
        FOREIGN KEY (BRANCH_ID) REFERENCES BRANCH (ID) ON DELETE CASCADE,
    CONSTRAINT FK_BRANCH_RO_MAP_RO
        FOREIGN KEY (RO_ID) REFERENCES REGIONAL_OFFICE (ID) ON DELETE CASCADE
);

CREATE INDEX IDX_BRANCH_RO_MAP_RO ON BRANCH_RO_MAP (RO_ID);

INSERT INTO BRANCH_RO_MAP (BRANCH_ID, RO_ID)
SELECT ID, RO_ID FROM BRANCH WHERE RO_ID IS NOT NULL;

-- JPA no longer writes BRANCH.RO_ID, so new branches must be insertable without it.
ALTER TABLE BRANCH MODIFY (RO_ID NULL);

-- ----------------------------------------------------------------------------------
-- 1b. SIDBI_SDE <-> REGIONAL_OFFICE
-- ----------------------------------------------------------------------------------
CREATE TABLE SDE_RO_MAP (
    SIDBI_SDE_ID NUMBER(19) NOT NULL,
    RO_ID        NUMBER(19) NOT NULL,
    CONSTRAINT PK_SDE_RO_MAP PRIMARY KEY (SIDBI_SDE_ID, RO_ID),
    CONSTRAINT FK_SDE_RO_MAP_SDE
        FOREIGN KEY (SIDBI_SDE_ID) REFERENCES SIDBI_SDE (ID) ON DELETE CASCADE,
    CONSTRAINT FK_SDE_RO_MAP_RO
        FOREIGN KEY (RO_ID) REFERENCES REGIONAL_OFFICE (ID) ON DELETE CASCADE
);

CREATE INDEX IDX_SDE_RO_MAP_RO ON SDE_RO_MAP (RO_ID);

INSERT INTO SDE_RO_MAP (SIDBI_SDE_ID, RO_ID)
SELECT ID, RO_ID FROM SIDBI_SDE WHERE RO_ID IS NOT NULL;

-- ----------------------------------------------------------------------------------
-- 2a. INDUSTRY_ASSOCIATION_REGISTRATION <-> BRANCH
-- ----------------------------------------------------------------------------------
CREATE TABLE IA_REGISTRATION_BRANCH_MAP (
    REGISTRATION_ID NUMBER(19) NOT NULL,
    BRANCH_ID       NUMBER(19) NOT NULL,
    CONSTRAINT PK_IA_REG_BRANCH_MAP PRIMARY KEY (REGISTRATION_ID, BRANCH_ID),
    CONSTRAINT FK_IA_REG_BRANCH_MAP_REG
        FOREIGN KEY (REGISTRATION_ID)
        REFERENCES INDUSTRY_ASSOCIATION_REGISTRATION (ID) ON DELETE CASCADE,
    CONSTRAINT FK_IA_REG_BRANCH_MAP_BRANCH
        FOREIGN KEY (BRANCH_ID) REFERENCES BRANCH (ID) ON DELETE CASCADE
);

CREATE INDEX IDX_IA_REG_BRANCH_MAP_BRANCH ON IA_REGISTRATION_BRANCH_MAP (BRANCH_ID);

-- Best-effort backfill: the legacy columns were free text, so match on ID, BO_ID or name.
INSERT INTO IA_REGISTRATION_BRANCH_MAP (REGISTRATION_ID, BRANCH_ID)
SELECT DISTINCT r.ID, b.ID
FROM INDUSTRY_ASSOCIATION_REGISTRATION r
JOIN BRANCH b
  ON TO_CHAR(b.ID) = TRIM(r.SIDBI_BRANCH)
  OR UPPER(b.BO_ID) = UPPER(TRIM(r.SIDBI_BRANCH))
  OR UPPER(b.BRANCH_NAME) = UPPER(TRIM(r.SIDBI_BRANCH))
  OR UPPER(b.BRANCH_NAME) = UPPER(TRIM(r.SIDBI_BRANCH_NAME));

-- ----------------------------------------------------------------------------------
-- 2b. INDUSTRY_ASSOCIATION_REGISTRATION <-> REGIONAL_OFFICE
-- ----------------------------------------------------------------------------------
CREATE TABLE IA_REGISTRATION_RO_MAP (
    REGISTRATION_ID NUMBER(19) NOT NULL,
    RO_ID           NUMBER(19) NOT NULL,
    CONSTRAINT PK_IA_REG_RO_MAP PRIMARY KEY (REGISTRATION_ID, RO_ID),
    CONSTRAINT FK_IA_REG_RO_MAP_REG
        FOREIGN KEY (REGISTRATION_ID)
        REFERENCES INDUSTRY_ASSOCIATION_REGISTRATION (ID) ON DELETE CASCADE,
    CONSTRAINT FK_IA_REG_RO_MAP_RO
        FOREIGN KEY (RO_ID) REFERENCES REGIONAL_OFFICE (ID) ON DELETE CASCADE
);

CREATE INDEX IDX_IA_REG_RO_MAP_RO ON IA_REGISTRATION_RO_MAP (RO_ID);

-- Backfill: an IA belongs to the ROs of the branches it was mapped to above.
INSERT INTO IA_REGISTRATION_RO_MAP (REGISTRATION_ID, RO_ID)
SELECT DISTINCT rb.REGISTRATION_ID, bro.RO_ID
FROM IA_REGISTRATION_BRANCH_MAP rb
JOIN BRANCH_RO_MAP bro ON bro.BRANCH_ID = rb.BRANCH_ID;

-- ----------------------------------------------------------------------------------
-- 2c. INDUSTRY_ASSOCIATION_REGISTRATION <-> SIDBI_SDE
-- ----------------------------------------------------------------------------------
CREATE TABLE IA_REGISTRATION_SDE_MAP (
    REGISTRATION_ID NUMBER(19) NOT NULL,
    SIDBI_SDE_ID    NUMBER(19) NOT NULL,
    CONSTRAINT PK_IA_REG_SDE_MAP PRIMARY KEY (REGISTRATION_ID, SIDBI_SDE_ID),
    CONSTRAINT FK_IA_REG_SDE_MAP_REG
        FOREIGN KEY (REGISTRATION_ID)
        REFERENCES INDUSTRY_ASSOCIATION_REGISTRATION (ID) ON DELETE CASCADE,
    CONSTRAINT FK_IA_REG_SDE_MAP_SDE
        FOREIGN KEY (SIDBI_SDE_ID) REFERENCES SIDBI_SDE (ID) ON DELETE CASCADE
);

CREATE INDEX IDX_IA_REG_SDE_MAP_SDE ON IA_REGISTRATION_SDE_MAP (SIDBI_SDE_ID);

-- Best-effort backfill: the legacy SDE column was free text, so match on ID, SDE_ID or name.
INSERT INTO IA_REGISTRATION_SDE_MAP (REGISTRATION_ID, SIDBI_SDE_ID)
SELECT DISTINCT r.ID, s.ID
FROM INDUSTRY_ASSOCIATION_REGISTRATION r
JOIN SIDBI_SDE s
  ON TO_CHAR(s.ID) = TRIM(r.SDE)
  OR UPPER(s.SDE_ID) = UPPER(TRIM(r.SDE))
  OR UPPER(s.NAME) = UPPER(TRIM(r.SDE));

COMMIT;

-- ----------------------------------------------------------------------------------
-- Verify: registrations that had legacy values but did not get mapped.
-- ----------------------------------------------------------------------------------
-- SELECT ID, SIDBI_BRANCH, SIDBI_BRANCH_NAME FROM INDUSTRY_ASSOCIATION_REGISTRATION r
--  WHERE (SIDBI_BRANCH IS NOT NULL OR SIDBI_BRANCH_NAME IS NOT NULL)
--    AND NOT EXISTS (SELECT 1 FROM IA_REGISTRATION_BRANCH_MAP m WHERE m.REGISTRATION_ID = r.ID);
-- SELECT ID, SDE FROM INDUSTRY_ASSOCIATION_REGISTRATION r
--  WHERE SDE IS NOT NULL
--    AND NOT EXISTS (SELECT 1 FROM IA_REGISTRATION_SDE_MAP m WHERE m.REGISTRATION_ID = r.ID);

-- ----------------------------------------------------------------------------------
-- Cleanup (run only after verifying the backfill):
-- ----------------------------------------------------------------------------------
-- ALTER TABLE BRANCH DROP COLUMN RO_ID;
-- ALTER TABLE SIDBI_SDE DROP COLUMN RO_ID;
-- ALTER TABLE INDUSTRY_ASSOCIATION_REGISTRATION DROP (SIDBI_BRANCH, SIDBI_BRANCH_NAME, SDE);
