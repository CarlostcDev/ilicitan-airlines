package com.ilicitan_airlines.backend.identify.enums;

public enum AuthSessionRevocationReason {
    ROTATED,
    LOGOUT,
    TOKEN_REUSE,
    PASSWORD_CHANGED,
    ACCOUNT_DISABLED
}