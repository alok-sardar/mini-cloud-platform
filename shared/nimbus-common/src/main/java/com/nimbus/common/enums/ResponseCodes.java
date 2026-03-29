package com.nimbus.common.enums;

import lombok.Getter;

public class ResponseCodes {

    @Getter
    public enum ErrorCode {
        INVALID_FIELD_VALUE(1001, "Invalid field value"),
        USER_ALREADY_EXISTS(1002, "User already exists");
        private final int code;
        private final String message;

        ErrorCode(int code, String message) {
            this.code = code;
            this.message = message;
        }
    }

    @Getter
    public enum SuccessCode {
        USER_CREATED(201, "User Created"),
        INACTIVE_USER_REACTIVATED(200, "Inactive user Reactivated, Please complete email verification at the earliest."),
        DELETED_USER_REACTIVATED(200, "Deleted user Reactivated, Please complete email verification at the earliest.");
        private final int code;
        private final String message;

        SuccessCode(int code, String message) {
            this.code = code;
            this.message = message;
        }
    }
}
