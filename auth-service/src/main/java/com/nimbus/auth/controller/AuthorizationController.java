package com.nimbus.auth.controller;

import com.nimbus.auth.dto.RegisterUserDto;
import com.nimbus.auth.dto.UserDto;
import com.nimbus.auth.intf.AuthConnector;
import com.nimbus.common.ApiError;
import com.nimbus.common.response.ApiResponse;
import com.nimbus.common.enums.ResponseCodes;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/auth")
@Slf4j
public class AuthorizationController implements AuthConnector {

    private final AuthConnector authorizationService;

    public AuthorizationController(@Qualifier("authorizationService") AuthConnector authorizationService) {
        this.authorizationService = authorizationService;
    }

    @PostMapping("/v1/register")
    @Override
    public ResponseEntity<ApiResponse> registerUser(@RequestBody RegisterUserDto registerUserDto, HttpServletRequest request){
        if(!validateParams(registerUserDto).isEmpty()) {
           return new ResponseEntity<>(ApiResponse.builder()
                   .errors(validateParams(registerUserDto)).build(), HttpStatus.BAD_REQUEST);
        }
        return authorizationService.registerUser(registerUserDto,request);
    }

    private List<ApiError> validateParams(UserDto registerUserDto) {
        List<ApiError> errors=new ArrayList<>();
        for(Field field : registerUserDto.getClass().getDeclaredFields()){
            field.setAccessible(true);
            try {
                if(field.get(registerUserDto) == null){
                    errors.add(ApiError.of(ResponseCodes.ErrorCode.INVALID_FIELD_VALUE,field.getName()));
                }
            } catch (IllegalAccessException ignored) {

            }
        }
        return errors;
    }
}
