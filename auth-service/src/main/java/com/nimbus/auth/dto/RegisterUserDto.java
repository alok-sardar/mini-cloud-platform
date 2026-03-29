package com.nimbus.auth.dto;

import lombok.*;

@Getter
@Setter
@ToString
@Builder
public class RegisterUserDto extends UserDto {
    private String username;
    private String password;
    private String role;

    public RegisterUserDto(String username, String password,String role) {
        super(username);
        this.username = username;
        this.password = password;
        this.role=role;
    }
}
