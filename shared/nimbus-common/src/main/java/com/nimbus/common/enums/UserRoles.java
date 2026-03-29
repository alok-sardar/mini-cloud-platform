package com.nimbus.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public enum UserRoles {
    ADMIN("ADMIN","SYSTEM_ADMINISTRATOR"),
    USER("USER","REGULAR_USER");
    private final String role;
    private final String roleDescription;

    UserRoles(String role, String roleDescription) {
        this.role = role;
        this.roleDescription = roleDescription;
    }
}
