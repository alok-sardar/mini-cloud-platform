package com.nimbus.common.enums;

import lombok.Getter;

@Getter
public enum AuditLogActions {
    NEW_USER_REGISTERED("USER_REGISTRATION","New User Registered");
    private final String action;
    private final String description;

    AuditLogActions(String action, String description) {
        this.action = action;
        this.description = description;
    }
}
