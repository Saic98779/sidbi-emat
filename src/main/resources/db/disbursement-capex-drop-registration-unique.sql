-- Allows more than one CAPEX note per IA: drops the unique constraint on
-- DISBURSEMENT_CAPEX.REGISTRATION_ID, left over from when the relation was one-to-one.
-- The constraint name is system generated (SYS_C008475 in one environment) and differs per
-- database, so it is looked up by table and column.
-- Run once, connected as the schema owner (EMAT) (spring.jpa.hibernate.ddl-auto = none).

-- Check first: should list the constraint named in the ORA-00001 error.
SELECT c.CONSTRAINT_NAME, c.TABLE_NAME, cc.COLUMN_NAME
FROM USER_CONSTRAINTS c
JOIN USER_CONS_COLUMNS cc ON cc.CONSTRAINT_NAME = c.CONSTRAINT_NAME
WHERE c.TABLE_NAME = 'DISBURSEMENT_CAPEX' AND c.CONSTRAINT_TYPE = 'U';

DECLARE
    v_name USER_CONSTRAINTS.CONSTRAINT_NAME%TYPE;
BEGIN
    -- Unique constraint on REGISTRATION_ID alone; fails with ORA-01403 if there is none.
    SELECT c.CONSTRAINT_NAME
    INTO v_name
    FROM USER_CONSTRAINTS c
    JOIN USER_CONS_COLUMNS cc ON cc.CONSTRAINT_NAME = c.CONSTRAINT_NAME
    WHERE c.TABLE_NAME = 'DISBURSEMENT_CAPEX' AND c.CONSTRAINT_TYPE = 'U'
    GROUP BY c.CONSTRAINT_NAME
    HAVING COUNT(*) = 1 AND MAX(cc.COLUMN_NAME) = 'REGISTRATION_ID';

    EXECUTE IMMEDIATE
        'ALTER TABLE DISBURSEMENT_CAPEX DROP CONSTRAINT "' || v_name || '" DROP INDEX';
END;
/

-- Dropping the constraint also drops its index; keep registration lookups indexed.
CREATE INDEX IDX_DISB_CAPEX_REGISTRATION ON DISBURSEMENT_CAPEX (REGISTRATION_ID);
