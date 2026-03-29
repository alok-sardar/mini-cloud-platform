package com.nimbus.auth.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
@Getter
@Setter
@ToString
public class UserDto {
    public String email;

    public UserDto(String email) {
        this.email=email;
    }
}
