package com.nimbus.auth.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class RegisterUserDto extends UserDto {
    private String username;
    private String password;
}
