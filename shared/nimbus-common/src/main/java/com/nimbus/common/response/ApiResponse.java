package com.nimbus.common.response;

import com.nimbus.common.ApiError;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Builder
@Setter
@Getter
@ToString
public class ApiResponse{
    private boolean success;
    private String message;
    private Object data;
    private List<ApiError> errors;
}
