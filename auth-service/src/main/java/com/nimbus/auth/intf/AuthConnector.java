package com.nimbus.auth.intf;

import com.nimbus.auth.dto.RegisterUserDto;
import com.nimbus.common.response.ApiResponse;
import org.springframework.web.bind.annotation.PostMapping;

public interface AuthConnector {
    @PostMapping("/v1/register")
    ApiResponse registerUser(RegisterUserDto registerUserDto);
}
