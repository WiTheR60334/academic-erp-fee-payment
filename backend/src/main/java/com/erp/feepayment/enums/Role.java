package com.erp.feepayment.enums;

/**
 * RBAC roles for the Fee Payment module.
 * ADMIN  -> Accounts department employee: manages fee records, views all bills/payments.
 * STUDENT -> Normal user: views own dues, makes payments, views own bill history.
 */
public enum Role {
    ADMIN,
    STUDENT
}
