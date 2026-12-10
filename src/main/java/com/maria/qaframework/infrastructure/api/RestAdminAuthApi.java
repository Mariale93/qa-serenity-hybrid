package com.maria.qaframework.infrastructure.api;

import com.maria.qaframework.application.port.AdminAuthApi;
import com.maria.qaframework.domain.AdminSession;
import com.maria.qaframework.infrastructure.api.dto.LoginRequestDto;
import com.maria.qaframework.infrastructure.api.dto.LoginResponseDto;
import io.restassured.response.Response;

public class RestAdminAuthApi implements AdminAuthApi {

    private final HttpClient http;

    public RestAdminAuthApi(HttpClient http) {
        this.http = http;
    }

    @Override
    public AdminSession login(String username, String password) {
        Response response = http.post(ApiEndpoints.LOGIN, new LoginRequestDto(username, password));
        if (response.statusCode() != 200) {
            throw new IllegalStateException("POST " + ApiEndpoints.LOGIN + " answered " + response.statusCode()
                    + " (200 expected). Body: " + response.asString());
        }
        String token = http.parse(response, LoginResponseDto.class).token;
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Login answered 200 but there is no 'token' in the body. Body: " + response.asString());
        }
        return new AdminSession(token);
    }
}
