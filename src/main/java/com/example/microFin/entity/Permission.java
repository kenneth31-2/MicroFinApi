package com.example.microFin.entity;

public enum Permission {
    // Client management
    CLIENT_READ,
    CLIENT_CREATE,
    CLIENT_UPDATE,
    CLIENT_DELETE,

    // Account management
    ACCOUNT_READ,
    ACCOUNT_CREATE,
    ACCOUNT_UPDATE,
    ACCOUNT_DELETE,
    ACCOUNT_DEPOSIT,
    ACCOUNT_WITHDRAW,

    // Loan management
    LOAN_READ,
    LOAN_CREATE,
    LOAN_UPDATE,
    LOAN_DELETE,
    LOAN_APPROVE,
    LOAN_REJECT,
    LOAN_DISBURSE,

    // Repayment management
    REPAYMENT_READ,
    REPAYMENT_CREATE,

    // Reports
    REPORT_READ,
    REPORT_EXPORT,

    // User management (admin only)
    USER_READ,
    USER_CREATE,
    USER_UPDATE,
    USER_DELETE
}
