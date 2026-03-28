package com.nimbus.common;

import lombok.*;

@Getter
@Setter
@ToString
@Builder
public class ApiError {

    private String errorMessage;
    private int errorCode;

    public static ApiError of(ErrorCode errorCode) {
        return ApiError.builder()
                .errorMessage(errorCode.message)
                .errorCode(errorCode.code)
                .build();
    }

    @Getter
    public enum ErrorCode {
        INVALID_FIELD_VALUE(1001, "Invalid field value");

        private final int code;
        private final String message;

        ErrorCode(int code, String message) {
            this.code = code;
            this.message = message;
        }
    }
}
