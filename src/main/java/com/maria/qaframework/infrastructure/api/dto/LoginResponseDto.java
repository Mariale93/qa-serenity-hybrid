package com.maria.qaframework.infrastructure.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Response of POST /api/auth/login: {"token":"..."} in the body (verified: there is no Set-Cookie). */
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginResponseDto {

    public String token;
}
