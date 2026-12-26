# IA Additional Budget — Feature Summary

## Overview

Added an **Additional Budget** module for Industry Associations (IA) to track extra budget allocations beyond the original sanctioned amounts (Capex, BSE Salary, Capacity Building). The grant proposal API was updated to include totals, and the IA appraisal GET API was enriched with additional budget data.

---

## Database

### New Table: `IA_ADDITIONAL_BUDGET`

**Migration file:** `src/main/resources/db/ia-additional-budget.sql`

```sql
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
```

**Relationship:** One IA → Many Additional Budget records (history preserved, never overwritten).

---

### New Endpoint Role Policies

**Migration file:** `src/main/resources/db/ia-additional-budget-policies.sql`

| Policy Key | Roles | Description |
|---|---|---|
| `additionalBudgetRead` | `SIDBI_HO_MAKER`, `SIDBI_HO_CHECKER` | View IA additional budget records |
| `additionalBudgetCreate` | `SIDBI_HO_MAKER` | Create IA additional budget record |
| `additionalBudgetUpdate` | `SIDBI_HO_MAKER` | Update IA additional budget record |
| `additionalBudgetStageUpdate` | `SIDBI_HO_MAKER`, `SIDBI_HO_CHECKER` | Move to next workflow stage (approve/reject) |
| `additionalBudgetDelete` | `SIDBI_HO_MAKER`, `SIDBI_HO_CHECKER` | Delete IA additional budget record |

> These are auto-seeded on application startup if missing (via `EndpointRolePolicyBootstrapServiceImpl`).

---

## New Files

### Entity
**`src/main/java/org/emat/entity/AdditionalBudget.java`**
- Extends `BaseEntity` (auto-fills `createdAt`, `updatedAt`, `createdBy`, `updatedBy`, `isActive`)
- `ManyToOne` → `IndustryAssociationRegistration`
- `ManyToOne` → `Stage` (for HO Maker / HO Checker workflow)
- Fields: `capexAdditionalAmount`, `bseSalaryAdditionalAmount`, `capacityBuildingAdditionalAmount`, `remarks`, `stageRemark`

### DTOs
**`src/main/java/org/emat/dto/AdditionalBudgetRequest.java`**
- `registrationId` (encrypted)
- `capexAdditionalAmount`, `bseSalaryAdditionalAmount`, `capacityBuildingAdditionalAmount`
- `remarks`

**`src/main/java/org/emat/dto/AdditionalBudgetResponse.java`**
- `id`, `registrationId` (encrypted), `industryAssociationName`
- `capexAdditionalAmount`, `bseSalaryAdditionalAmount`, `capacityBuildingAdditionalAmount`
- `remarks`, `currentStageId`, `currentStage`, `stageRemark`
- `createdAt`, `updatedAt`, `createdBy`, `updatedBy`

### Repository
**`src/main/java/org/emat/repository/AdditionalBudgetRepository.java`**
- `findAllByRegistrationIdAndIsActiveTrueOrderByIdDesc(Long registrationId)`
- `sumCapexAdditionalAmountByRegistrationId(Long registrationId)`
- `sumBseSalaryAdditionalAmountByRegistrationId(Long registrationId)`
- `sumCapacityBuildingAdditionalAmountByRegistrationId(Long registrationId)`

### Mapper
**`src/main/java/org/emat/mapper/AdditionalBudgetMapper.java`**
- `toEntity(request, registration)`
- `applyUpdate(entity, request)`
- `toResponse(entity)`

### Validator
**`src/main/java/org/emat/validator/AdditionalBudgetValidator.java`**
- `getByIdOrThrow(Long id)`
- `getRegistrationOrThrow(Long registrationId)`

### Service Interface
**`src/main/java/org/emat/service/AdditionalBudgetService.java`**
```
create / getById / getAllByRegistrationId / update / updateStage / delete
```

### Service Implementation
**`src/main/java/org/emat/service/impl/AdditionalBudgetServiceImpl.java`**

### Controller
**`src/main/java/org/emat/controller/AdditionalBudgetController.java`**

---

## REST API Endpoints

---

### 1. Create Additional Budget

**`POST /emat/v1/additional-budgets`**
**Role:** `SIDBI_HO_MAKER`

**Request Body:**
```json
{
  "registrationId": "<encrypted-id>",
  "capexAdditionalAmount": 10000000,
  "bseSalaryAdditionalAmount": 10000000,
  "capacityBuildingAdditionalAmount": 10000000,
  "remarks": "Additional budget for FY 2026-27"
}
```

**Response `201 Created`:**
```json
{
  "status": 201,
  "message": "Additional budget created successfully",
  "data": {
    "id": "<encrypted-id>",
    "registrationId": "<encrypted-id>",
    "industryAssociationName": "Balanagar IA",
    "capexAdditionalAmount": 10000000,
    "bseSalaryAdditionalAmount": 10000000,
    "capacityBuildingAdditionalAmount": 10000000,
    "remarks": "Additional budget for FY 2026-27",
    "currentStageId": null,
    "currentStage": null,
    "stageRemark": null,
    "createdAt": "2026-12-26T21:47:42",
    "updatedAt": "2026-12-26T21:47:42",
    "createdBy": "sidbi_ho_maker",
    "updatedBy": "sidbi_ho_maker"
  }
}
```

---

### 2. Get Additional Budget by ID

**`GET /emat/v1/additional-budgets/{id}`**
**Role:** `SIDBI_HO_MAKER`, `SIDBI_HO_CHECKER`

**Path Param:** `id` — encrypted additional budget ID

**Response `200 OK`:**
```json
{
  "status": 200,
  "message": "Additional budget fetched successfully",
  "data": {
    "id": "<encrypted-id>",
    "registrationId": "<encrypted-id>",
    "industryAssociationName": "Balanagar IA",
    "capexAdditionalAmount": 10000000,
    "bseSalaryAdditionalAmount": 10000000,
    "capacityBuildingAdditionalAmount": 10000000,
    "remarks": "Additional budget for FY 2026-27",
    "currentStageId": "<encrypted-id>",
    "currentStage": "HO_MAKER_SUBMITTED",
    "stageRemark": "Submitted for review",
    "createdAt": "2026-12-26T21:47:42",
    "updatedAt": "2026-12-26T21:47:42",
    "createdBy": "sidbi_ho_maker",
    "updatedBy": "sidbi_ho_maker"
  }
}
```

---

### 3. Get All Additional Budgets for an IA (History)

**`GET /emat/v1/additional-budgets/registration/{registrationId}`**
**Role:** `SIDBI_HO_MAKER`, `SIDBI_HO_CHECKER`

**Path Param:** `registrationId` — encrypted IA registration ID

Returns all active additional budget records for the IA, ordered newest first.

**Response `200 OK`:**
```json
{
  "status": 200,
  "message": "Additional budgets fetched successfully",
  "data": [
    {
      "id": "<encrypted-id>",
      "registrationId": "<encrypted-id>",
      "industryAssociationName": "Balanagar IA",
      "capexAdditionalAmount": 10000000,
      "bseSalaryAdditionalAmount": 10000000,
      "capacityBuildingAdditionalAmount": 10000000,
      "remarks": "Additional budget for FY 2026-27",
      "currentStageId": null,
      "currentStage": null,
      "stageRemark": null,
      "createdAt": "2026-12-26T21:47:42",
      "updatedAt": "2026-12-26T21:47:42",
      "createdBy": "sidbi_ho_maker",
      "updatedBy": "sidbi_ho_maker"
    }
  ]
}
```

---

### 4. Update Additional Budget

**`PUT /emat/v1/additional-budgets/{id}`**
**Role:** `SIDBI_HO_MAKER`

**Path Param:** `id` — encrypted additional budget ID

**Request Body:**
```json
{
  "registrationId": "<encrypted-id>",
  "capexAdditionalAmount": 12000000,
  "bseSalaryAdditionalAmount": 11000000,
  "capacityBuildingAdditionalAmount": 9000000,
  "remarks": "Revised budget"
}
```

**Response `200 OK`:**
```json
{
  "status": 200,
  "message": "Additional budget updated successfully",
  "data": { ... }
}
```

---

### 5. Update Stage (HO Maker Submit / HO Checker Approve or Reject)

**`PATCH /emat/v1/additional-budgets/{id}/stage`**
**Role:** `SIDBI_HO_MAKER`, `SIDBI_HO_CHECKER`

**Path Param:** `id` — encrypted additional budget ID

**Request Body:**
```json
{
  "stageId": "<encrypted-stage-id>",
  "stageRemark": "Approved"
}
```

**Response `200 OK`:**
```json
{
  "status": 200,
  "message": "Additional budget stage updated successfully",
  "data": {
    "id": "<encrypted-id>",
    "currentStageId": "<encrypted-stage-id>",
    "currentStage": "HO_CHECKER_APPROVED",
    "stageRemark": "Approved",
    ...
  }
}
```

**Workflow:**
```
HO_MAKER  →  POST (create)  →  PATCH /stage (submit for HO Checker review)
HO_CHECKER →  PATCH /stage (approve or reject)
```

---

### 6. Delete Additional Budget

**`DELETE /emat/v1/additional-budgets/{id}`**
**Role:** `SIDBI_HO_MAKER`, `SIDBI_HO_CHECKER`

**Path Param:** `id` — encrypted additional budget ID

**Response `200 OK`:**
```json
{
  "status": 200,
  "message": "Additional budget deleted successfully",
  "data": null
}
```

---

### 7. Get Grant Proposal (Updated)

**`GET /emat/v1/industry-association-appraisals/registration/{registrationId}/grant-proposal`**
**Role:** `industryAssociationAppraisalRead`

**Path Param:** `registrationId` — encrypted IA registration ID

**Response `200 OK`:**
```json
{
  "status": 200,
  "message": "Grant proposal fetched successfully",
  "data": {
    "grantProposedSalary": 10720000,
    "grantProposedCapex": 10150000,
    "grantProposedCapacityBuilding": 10060000,
    "sanctionAmount": 930000,
    "additionalCapexAmount": 10000000,
    "additionalBseSalaryAmount": 10000000,
    "additionalCapacityBuildingAmount": 10000000,
    "totalAdditionalAmount": 30000000,
    "totalBudget": 30930000,
    "totalCapex": 10150000,
    "totalSalary": 10720000,
    "totalCapacityBuilding": 10060000,
    "additionalBudgets": [
      {
        "id": "<encrypted-id>",
        "registrationId": "<encrypted-id>",
        "industryAssociationName": "Balanagar IA",
        "capexAdditionalAmount": 10000000,
        "bseSalaryAdditionalAmount": 10000000,
        "capacityBuildingAdditionalAmount": 10000000,
        "remarks": "text",
        "currentStageId": null,
        "currentStage": null,
        "stageRemark": null,
        "createdAt": "2026-12-26T21:47:42",
        "createdBy": "sidbi_ho_maker"
      }
    ]
  }
}
```

| Field | Formula |
|---|---|
| `grantProposedSalary` | original salary + all additional BSE salary amounts |
| `grantProposedCapex` | original capex + all additional capex amounts |
| `grantProposedCapacityBuilding` | original CB + all additional CB amounts |
| `sanctionAmount` | original capex + original salary + original CB |
| `totalAdditionalAmount` | sum of all three additional amounts |
| `totalBudget` | `sanctionAmount` + `totalAdditionalAmount` |
| `totalCapex` | original capex + `additionalCapexAmount` |
| `totalSalary` | original salary + `additionalBseSalaryAmount` |
| `totalCapacityBuilding` | original CB + `additionalCapacityBuildingAmount` |

---

## Modified Files

### 1. `IndustryAssociationGrantProposalResponse.java`

New fields added:

| Field | Description |
|---|---|
| `sanctionAmount` | `grantProposedCapex + grantProposedCapacityBuilding + grantProposedSalary` |
| `additionalCapexAmount` | Sum of all additional capex budgets for this IA |
| `additionalBseSalaryAmount` | Sum of all additional BSE salary budgets |
| `additionalCapacityBuildingAmount` | Sum of all additional capacity building budgets |
| `totalAdditionalAmount` | Sum of all three additional amounts |
| `totalBudget` | `sanctionAmount + totalAdditionalAmount` |
| `totalCapex` | `grantProposedCapex + additionalCapexAmount` |
| `totalSalary` | `grantProposedSalary + additionalBseSalaryAmount` |
| `totalCapacityBuilding` | `grantProposedCapacityBuilding + additionalCapacityBuildingAmount` |
| `additionalBudgets` | Full history list of `AdditionalBudgetResponse` records (newest first) |

> `grantProposedSalary`, `grantProposedCapex`, `grantProposedCapacityBuilding` now return the **total value** (original + additional).

### Sample Response
```json
{
  "grantProposedSalary": 10720000,
  "grantProposedCapex": 10150000,
  "grantProposedCapacityBuilding": 10060000,
  "sanctionAmount": 930000,
  "additionalCapexAmount": 10000000,
  "additionalBseSalaryAmount": 10000000,
  "additionalCapacityBuildingAmount": 10000000,
  "totalAdditionalAmount": 30000000,
  "totalBudget": 30930000,
  "totalCapex": 10150000,
  "totalSalary": 10720000,
  "totalCapacityBuilding": 10060000,
  "additionalBudgets": [
    {
      "id": "...",
      "registrationId": "...",
      "industryAssociationName": "Balanagar IA",
      "capexAdditionalAmount": 10000000,
      "bseSalaryAdditionalAmount": 10000000,
      "capacityBuildingAdditionalAmount": 10000000,
      "remarks": "text",
      "currentStageId": null,
      "currentStage": null,
      "stageRemark": null,
      "createdAt": "2026-12-26T21:47:42",
      "createdBy": "sidbi_ho_maker"
    }
  ]
}
```

---

### 2. `IndustryAssociationAppraisalResponse.java`

New fields added to the IA appraisal GET API response:

```json
"additionalCapexAmount": ...,
"additionalBseSalaryAmount": ...,
"additionalCapacityBuildingAmount": ...,
"totalCapex": ...,
"totalSalary": ...,
"totalCapacityBuilding": ...,
"additionalBudgets": [ ... ]
```

Affects all four GET endpoints:
- `GET /industry-association-appraisals/{id}`
- `GET /industry-association-appraisals/registration/{registrationId}`
- `GET /industry-association-appraisals` (list)
- `GET /industry-association-appraisals/search`

---

### 3. `IndustryAssociationAppraisalMapper.java`

Added overloaded `toResponse(appraisal, additionalBudgets, additionalCapex, additionalSalary, additionalCb)` to populate the new fields.

---

### 4. `IndustryAssociationAppraisalServiceImpl.java`

- Injected `AdditionalBudgetRepository` and `AdditionalBudgetMapper`
- Added `toEnrichedResponse()` helper — fetches and aggregates additional budget data for all GET operations
- `getGrantProposalByRegistrationId()` updated to compute all totals

---

### 5. `EndpointRolePolicyBootstrapServiceImpl.java`

- Added `seedMissingPolicies()` called on `@PostConstruct`
- Automatically inserts the 5 `additionalBudget*` policies into the DB on startup if they don't exist
- Prevents "Policy not found" errors on fresh deployments without manual SQL execution

---

## Commits

| Commit | Description |
|---|---|
| `abb2713` | Add IA additional budget table, APIs and enrich grant proposal response |
| `64b93f5` | Include additional amounts in grantProposed salary/capex/capacityBuilding fields |

Branch: `prod`
