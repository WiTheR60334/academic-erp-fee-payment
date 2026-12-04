-- =====================================================================
-- Academic ERP - Student Fee Payment Module (Use Case 6.1)
-- alter_fee_payment.sql
-- Captures schema evolution after initial creation, as required by the
-- deliverable's "create / alter / insert" script separation.
-- =====================================================================

USE academic_erp_fees;

-- Example evolution #1: allow filtering bills raised in a given academic
-- term without parsing bill_title text.
ALTER TABLE fee_bill
    ADD COLUMN academic_term VARCHAR(20) NULL AFTER bill_title;

-- Example evolution #2: capture which admin (Accounts employee) created or
-- last modified a bill, for audit purposes during the viva demo.
ALTER TABLE fee_bill
    ADD COLUMN created_by_user_id BIGINT NULL AFTER status,
    ADD CONSTRAINT fk_fee_bill_created_by
        FOREIGN KEY (created_by_user_id) REFERENCES app_user (id)
        ON UPDATE CASCADE ON DELETE SET NULL;

-- Example evolution #3: soft-disable a payment record instead of hard
-- delete, to preserve the audit trail required by exception-flow demos.
ALTER TABLE payment
    ADD COLUMN is_void BOOLEAN NOT NULL DEFAULT FALSE AFTER status;
