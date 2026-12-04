-- =====================================================================
-- Academic ERP - Student Fee Payment Module (Use Case 6.1)
-- create_fee_payment.sql
-- Implementation design: physical schema as per class-covered best practices
-- =====================================================================

CREATE DATABASE IF NOT EXISTS academic_erp_fees;
USE academic_erp_fees;

-- ---------------------------------------------------------------------
-- student: minimal fee-bearing entity (full admission fields live in the
-- broader Academic ERP schema; only fields needed by this module kept here)
-- ---------------------------------------------------------------------
CREATE TABLE student (
    roll_number   VARCHAR(20)  NOT NULL,
    full_name     VARCHAR(150) NOT NULL,
    email         VARCHAR(150) NOT NULL,
    domain        VARCHAR(50)  NULL,
    PRIMARY KEY (roll_number),
    UNIQUE KEY uq_student_email (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------
-- app_user: login-capable identities (Admin = Accounts dept employee,
-- Student = normal user), one row per Google account.
-- ---------------------------------------------------------------------
CREATE TABLE app_user (
    id           BIGINT AUTO_INCREMENT,
    email        VARCHAR(150) NOT NULL,
    full_name    VARCHAR(150) NOT NULL,
    role         ENUM('ADMIN', 'STUDENT') NOT NULL,
    roll_number  VARCHAR(20)  NULL,
    enabled      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   DATETIME     NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_app_user_email (email),
    CONSTRAINT fk_app_user_student
        FOREIGN KEY (roll_number) REFERENCES student (roll_number)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------
-- fee_bill: one bill raised against a student (a student may have many)
-- ---------------------------------------------------------------------
CREATE TABLE fee_bill (
    id            BIGINT AUTO_INCREMENT,
    roll_number   VARCHAR(20)   NOT NULL,
    bill_title    VARCHAR(100)  NOT NULL,
    total_amount  DECIMAL(12,2) NOT NULL,
    amount_paid   DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    due_date      DATE          NOT NULL,
    status        ENUM('PENDING','PARTIALLY_PAID','PAID','OVERDUE') NOT NULL DEFAULT 'PENDING',
    created_at    DATETIME      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_fee_bill_student
        FOREIGN KEY (roll_number) REFERENCES student (roll_number)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_fee_bill_amounts
        CHECK (total_amount > 0 AND amount_paid >= 0 AND amount_paid <= total_amount)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE INDEX idx_fee_bill_roll_number ON fee_bill (roll_number);
CREATE INDEX idx_fee_bill_status ON fee_bill (status);

-- ---------------------------------------------------------------------
-- payment: one instalment payment against a fee_bill. Multiple rows per
-- bill support "pay in multiple instalments, track all towards total".
-- ---------------------------------------------------------------------
CREATE TABLE payment (
    id                    BIGINT AUTO_INCREMENT,
    fee_bill_id           BIGINT        NOT NULL,
    amount                DECIMAL(12,2) NOT NULL,
    status                ENUM('SUCCESS','FAILED') NOT NULL,
    transaction_reference VARCHAR(50)   NULL,
    paid_at               DATETIME      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_payment_fee_bill
        FOREIGN KEY (fee_bill_id) REFERENCES fee_bill (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT chk_payment_amount CHECK (amount > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE INDEX idx_payment_fee_bill_id ON payment (fee_bill_id);
CREATE UNIQUE INDEX uq_payment_txn_ref ON payment (transaction_reference);
