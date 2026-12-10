package com.maria.qaframework.infrastructure.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.maria.qaframework.config.FrameworkConfig;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * The only class that talks to REST Assured. It serializes/deserializes with an explicit Jackson
 * mapper (so we know exactly which JSON travels) and attaches request/response to the Allure report.
 */
public class HttpClient {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String baseUri;

    public HttpClient(String baseUri) {
        this.baseUri = baseUri;
    }

    public static HttpClient atDefaultUrl() {
        return new HttpClient(FrameworkConfig.apiBaseUrl());
    }

    public Response post(String path, Object body) {
        return spec().body(toJson(body)).when().post(path);
    }

    public Response get(String path, String tokenCookie) {
        RequestSpecification spec = spec();
        if (tokenCookie != null) {
            spec = spec.cookie("token", tokenCookie);
        }
        return spec.when().get(path);
    }

    public <T> T parse(Response response, Class<T> type) {
        try {
            return MAPPER.readValue(response.asString(), type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not read the response as " + type.getSimpleName()
                    + ". Status=" + response.statusCode() + " Body=" + response.asString(), e);
        }
    }

    private RequestSpecification spec() {
        return RestAssured.given()
                .baseUri(baseUri)
                .filter(new AllureRestAssured())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    private static String toJson(Object body) {
        try {
            return MAPPER.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize " + body.getClass().getSimpleName(), e);
        }
    }
}
