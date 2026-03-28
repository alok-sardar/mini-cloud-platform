package com.nimbus.auth.controller;

import com.nimbus.auth.dto.RegisterUserDto;
import com.nimbus.auth.dto.UserDto;
import com.nimbus.auth.intf.AuthConnector;
import com.nimbus.common.ApiError;
import com.nimbus.common.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/auth")
@Slf4j
public class AuthController implements AuthConnector {
    @PostMapping("/v1/register")
    @Override
    public ApiResponse registerUser(RegisterUserDto registerUserDto){
        if(!validateParams(registerUserDto).isEmpty()) {

        }
        return null;
    }

    private List<ApiError> validateParams(UserDto registerUserDto) {
        List<ApiError> errors=new ArrayList<>();
        for(Field field : registerUserDto.getClass().getDeclaredFields()){
            field.setAccessible(true);
            try {
                if(field.get(registerUserDto) == null){
                    errors.add(ApiError.of(ApiError.ErrorCode.INVALID_FIELD_VALUE));
                }
            } catch (IllegalAccessException ignored) {

            }
        }
        return errors;
    }
}
