# Stage Update & Entity Changes

## Common (Stage)
- Added `StageUpdateRequest` DTO with encrypted `stageId` and `stageRemark`.
- Added `StageLabels` helper to format stage as `STAGE.SUB_STAGE` in responses.
- Added `getStageOrThrow(stageId)` to `StageService`.
- All stage update APIs are open to any authenticated user (`isAuthenticated()`).

## BSE Salary
- Fixed `BseSalaryMapper` compile errors caused by removed `MonthlySalaryDetails` fields.
- Added `salaryMonth`, `salaryYear`, `selectedBseIds` to request/update/response DTOs.
- Added `currentStageId`, `currentStage`, `stageRemark` to response.
- Monthly salary details now use `salaryYear`, `workingDays`, `pf`, `deductionAmount`, `monthlySalary`, `stageRemark`.
- Removed `salaryDays`, `paidDays`, `gtAttendanceComments`, `gtAdditionalComments` from monthly salary DTOs (`paidDays` → `workingDays`).
- Monthly salary detail now saves the BSE link from `bseId`.
- Monthly salary detail response now returns `bseId`, `bseName`, `manpowerAgencyName`.
- Added `getBseOrThrow()` to `BseSalaryValidator`.
- Added API `PATCH /bse-salary/{id}/stage`.
- Added `tdsApplicable`, `tdsNotApplicableReason`, `gstinNotApplicableReason` to request/update/response (requires `db/bse-salary-tds-gstin-reasons.sql`).
- Create and update now return `400` if a BSE would be paid more than once for the same calendar month, in the same note or across active notes. A valid salary month and year are required for every BSE in the note.
- Added API `GET /bse-attendance/working-days?month=June&year=2026` (`MANPOWER_AGENCY` only). Returns `bseId` (encrypted), `bseName`, `salaryMonth`, `salaryYear`, `workingDays` for every active BSE of the logged-in agency. Working days are the distinct dates in `BSE_ATTENDANCE` that have a record with both in-time and out-time; a BSE without any such day is returned with `0`.

## DIA Enhancement
- Added `currentStageId`, `currentStage`, `stageRemark` to response.
- Added API `PATCH /dia-enhancement/{id}/stage`.

## DIA Exposure Visit
- Added `currentStageId`, `currentStage`, `stageRemark` to response.
- Added API `PATCH /dia-exposure-visit/{id}/stage`.

## Disbursement Capex
- Added `currentStageId`, `currentStage`, `stageRemark` to response.
- Added API `PATCH /disbursement-capex/{id}/stage`.

## Disbursement Note Capacity Building IA
- Added `currentStageId`, `currentStage`, `stageRemark` to response.
- Added API `PATCH /disbursement-note-capacity-building-ia/{id}/stage`.

## Disbursement Note Capacity Building IA Officials
- Added `currentStageId`, `currentStage`, `stageRemark` to response.
- Added API `PATCH /disbursement-note-capacity-building-ia-officials/{id}/stage`.
- Requires `db/disbursement-note-cb-ia-officials-stage.sql`.

## BSE Recommendation
- Fixed column names `CONTRECT_START_DATE` / `CONTRECT_END_DATE` → `CONTRACT_START_DATE` / `CONTRACT_END_DATE`.
- Added `contractStartDate`, `contractEndDate` to create/update requests, mapper and response.
- Response now returns `momFile`.

## Stage Update API (all modules)
- Request body: `{ "stageId": "ENC:...", "stageRemark": "..." }`
- Sets `currentStage` and `stageRemark` on the record and returns the updated response.
