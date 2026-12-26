-- Endpoint role policies for the IA Additional Budget APIs.
-- HO_MAKER submits; HO_CHECKER approves/rejects via the stage endpoint.
-- Run once against the Oracle schema before deploying this feature.

INSERT INTO endpoint_role_policy (policy_key, roles_csv, description, updated_at)
VALUES ('additionalBudgetRead', 'SIDBI_HO_MAKER,SIDBI_HO_CHECKER', 'View IA additional budget records', SYSTIMESTAMP);

INSERT INTO endpoint_role_policy (policy_key, roles_csv, description, updated_at)
VALUES ('additionalBudgetCreate', 'SIDBI_HO_MAKER', 'Create IA additional budget record', SYSTIMESTAMP);

INSERT INTO endpoint_role_policy (policy_key, roles_csv, description, updated_at)
VALUES ('additionalBudgetUpdate', 'SIDBI_HO_MAKER', 'Update IA additional budget record', SYSTIMESTAMP);

INSERT INTO endpoint_role_policy (policy_key, roles_csv, description, updated_at)
VALUES ('additionalBudgetStageUpdate', 'SIDBI_HO_MAKER,SIDBI_HO_CHECKER', 'Move IA additional budget to next workflow stage (approve/reject)', SYSTIMESTAMP);

INSERT INTO endpoint_role_policy (policy_key, roles_csv, description, updated_at)
VALUES ('additionalBudgetDelete', 'SIDBI_HO_MAKER,SIDBI_HO_CHECKER', 'Delete IA additional budget record', SYSTIMESTAMP);
