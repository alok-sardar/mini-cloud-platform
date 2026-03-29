package com.nimbus.common;

import com.nimbus.common.enums.ResponseCodes;
import lombok.*;

@Getter
@Setter
@ToString
@Builder
public class ApiError {

    private String errorMessage;
    private int errorCode;

    public static ApiError of(ResponseCodes.ErrorCode errorCode) {
        return ApiError.builder()
                .errorMessage(errorCode.getMessage())
                .errorCode(errorCode.getCode())
                .build();
    }
    public static ApiError of(ResponseCodes.ErrorCode errorCode,String field) {
        return ApiError.builder()
                .errorMessage(String.format("%s for field: %s",errorCode.getMessage(),field))
                .errorCode(errorCode.getCode())
                .build();
    }
}
