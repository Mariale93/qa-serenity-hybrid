package com.maria.qaframework.infrastructure.api.dto;

public class LoginRequestDto {

    public String username;
    public String password;

    public LoginRequestDto() {
    }

    public LoginRequestDto(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
