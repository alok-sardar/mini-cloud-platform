package com.nimbus.auth.intf;

import com.nimbus.auth.dto.RegisterUserDto;
import com.nimbus.common.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

public interface AuthConnector {
    @PostMapping("/v1/register")
    ResponseEntity<ApiResponse> registerUser(RegisterUserDto registerUserDto, HttpServletRequest request);
}
