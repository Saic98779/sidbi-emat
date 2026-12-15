-- Stores the capacity building event name directly on each MSME participant.
-- Run once against the Oracle schema (spring.jpa.hibernate.ddl-auto = none).

ALTER TABLE DIA_MSME_PARTICIPANT ADD EVENT_NAME VARCHAR2(1000 BYTE);

UPDATE DIA_MSME_PARTICIPANT p
   SET EVENT_NAME = (
           SELECT c.EVENT_NAME
             FROM DIA_CAPACITY_BUILDING_PROGRAM c
            WHERE c.ID = p.EVENT_ID
       )
 WHERE EVENT_NAME IS NULL
   AND EVENT_ID IS NOT NULL;

COMMIT;
