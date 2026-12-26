-- Makes EMAIL_ID unique among active BSE recommendations, ignoring case and outer spaces.
-- Backs the check in IndustryAssociationBseRecommendationValidator, which alone cannot stop two
-- simultaneous requests from saving the same email.
-- Inactive rows and rows without an email are not indexed, so they never conflict.
-- Run once, connected as the schema owner (EMAT).

-- Check first: must return no rows, otherwise the index fails with ORA-01452.
-- Correct the listed records before going on.
SELECT b.ID, b.REGISTRATION_ID, b.BSE_NAME, b.EMAIL_ID, b.CREATED_AT
FROM IA_BSE_RECOMMENDATION b
WHERE b.IS_ACTIVE = 1
  AND LOWER(TRIM(b.EMAIL_ID)) IN (
      SELECT LOWER(TRIM(d.EMAIL_ID))
      FROM IA_BSE_RECOMMENDATION d
      WHERE d.IS_ACTIVE = 1
      GROUP BY LOWER(TRIM(d.EMAIL_ID))
      HAVING COUNT(*) > 1
  )
ORDER BY LOWER(TRIM(b.EMAIL_ID)), b.ID;

-- The index name is matched in GlobalExceptionHandler; keep the two in step.
CREATE UNIQUE INDEX UX_IA_BSE_REC_ACTIVE_EMAIL
    ON IA_BSE_RECOMMENDATION (CASE WHEN IS_ACTIVE = 1 THEN LOWER(TRIM(EMAIL_ID)) END);
