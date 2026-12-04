-- =====================================================================
-- Academic ERP - Student Fee Payment Module (Use Case 6.1)
-- insert_fee_payment.sql
-- Seed data for demo / viva voce (normal flow + exception flow scenarios)
-- =====================================================================

USE academic_erp_fees;

-- ---------------------------------------------------------------------
-- Students (replace emails with real Gmail accounts you control, since
-- Google OAuth requires a real, reachable Google account per the project's
-- "separate email accounts for Admin and Normal User login" requirement)
-- ---------------------------------------------------------------------
INSERT INTO student (roll_number, full_name, email, domain) VALUES
    ('MT2024001', 'Aarav Sharma',  'romirbedekar60334@gmail.com', 'M.Tech CSE'),
    ('MT2024002', 'Priya Nair',    'msoul5368@gmail.com', 'M.Tech ECE');

-- ---------------------------------------------------------------------
-- app_user seed note:
-- Do NOT pre-insert app_user rows for OAuth accounts. Users are
-- auto-provisioned on first successful Google login:
--   - an email matching a student.email row -> provisioned as STUDENT
--   - an email in app.oauth.admin-emails    -> provisioned as ADMIN
-- This keeps the demo faithful to "Google OAuth with RBAC" rather than
-- faking a pre-existing session.
-- ---------------------------------------------------------------------

-- ---------------------------------------------------------------------
-- Fee bills: mix of pending, partially paid and overdue, to exercise
-- both the normal flow and the exception flow during the viva.
-- ---------------------------------------------------------------------
INSERT INTO fee_bill (roll_number, bill_title, total_amount, amount_paid, due_date, status, created_at) VALUES
    ('MT2024001', 'Tuition Fee - Semester 1', 150000.00,      0.00, '2026-12-31', 'PENDING',        NOW()),
    ('MT2024001', 'Hostel Fee - Semester 1',   45000.00,  20000.00, '2026-12-15', 'PARTIALLY_PAID', NOW()),
    ('MT2024002', 'Tuition Fee - Semester 1', 150000.00, 150000.00, '2026-11-30', 'PAID',           NOW()),
    ('MT2024002', 'Library Fee - Semester 1',   5000.00,      0.00, '2026-01-10', 'PENDING',        NOW());

-- ---------------------------------------------------------------------
-- Payments already recorded for the partially-paid and paid bills above,
-- demonstrating multi-instalment tracking (6.1) and bill history (6.3).
-- ---------------------------------------------------------------------
-- Payments already recorded for the partially-paid and paid bills.

INSERT INTO payment
    (fee_bill_id, amount, status, transaction_reference, paid_at)
SELECT
    id, 20000.00, 'SUCCESS', 'TXN-SEED0001AB', '2026-10-01 10:15:00'
FROM fee_bill
WHERE roll_number = 'MT2024001'
  AND bill_title = 'Hostel Fee - Semester 1';

INSERT INTO payment
    (fee_bill_id, amount, status, transaction_reference, paid_at)
SELECT
    id, 100000.00, 'SUCCESS', 'TXN-SEED0002CD', '2026-09-01 09:00:00'
FROM fee_bill
WHERE roll_number = 'MT2024002'
  AND bill_title = 'Tuition Fee - Semester 1';

INSERT INTO payment
    (fee_bill_id, amount, status, transaction_reference, paid_at)
SELECT
    id, 50000.00, 'SUCCESS', 'TXN-SEED0003EF', '2026-10-01 09:00:00'
FROM fee_bill
WHERE roll_number = 'MT2024002'
  AND bill_title = 'Tuition Fee - Semester 1';
