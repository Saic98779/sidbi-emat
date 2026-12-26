-- Creates the IA_ADDITIONAL_BUDGET table to track additional budget allocations for an IA.
-- One IA (INDUSTRY_ASSOCIATION_REGISTRATION) can have many additional budget records.
-- Each record is immutable history — do not update; create a new record instead.
-- Run once against the Oracle schema (spring.jpa.hibernate.ddl-auto = none) before deploying
-- the application version that maps this table.

CREATE SEQUENCE SEQ_IA_ADDITIONAL_BUDGET START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

CREATE TABLE IA_ADDITIONAL_BUDGET (
    ID                                  NUMBER(19)       NOT NULL,
    REGISTRATION_ID                     NUMBER(19)       NOT NULL,
    CAPEX_ADDITIONAL_AMOUNT             NUMBER(15, 2),
    BSE_SALARY_ADDITIONAL_AMOUNT        NUMBER(15, 2),
    CAPACITY_BUILDING_ADDITIONAL_AMOUNT NUMBER(15, 2),
    REMARKS                             VARCHAR2(2500 CHAR),
    CURRENT_STAGE_ID                    NUMBER(19),
    STAGE_REMARK                        VARCHAR2(255 CHAR),
    -- BaseEntity audit columns
    CREATED_AT                          TIMESTAMP        NOT NULL,
    UPDATED_AT                          TIMESTAMP,
    CREATED_BY                          VARCHAR2(125 CHAR),
    UPDATED_BY                          VARCHAR2(125 CHAR),
    IS_ACTIVE                           NUMBER(1)        DEFAULT 1,
    CONSTRAINT PK_IA_ADDITIONAL_BUDGET  PRIMARY KEY (ID),
    CONSTRAINT FK_ADDL_BUDGET_REG       FOREIGN KEY (REGISTRATION_ID)
        REFERENCES INDUSTRY_ASSOCIATION_REGISTRATION (ID),
    CONSTRAINT FK_ADDL_BUDGET_STAGE     FOREIGN KEY (CURRENT_STAGE_ID)
        REFERENCES STAGE (ID)
);

CREATE INDEX IDX_ADDL_BUDGET_REG_ID ON IA_ADDITIONAL_BUDGET (REGISTRATION_ID);
