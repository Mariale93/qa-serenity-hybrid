package com.maria.qaframework.infrastructure.api;

import com.maria.qaframework.application.port.MessageApi;
import com.maria.qaframework.domain.AdminSession;
import io.restassured.response.Response;

public class RestMessageApi implements MessageApi {

    private final HttpClient http;

    public RestMessageApi(HttpClient http) {
        this.http = http;
    }

    /**
     * Looks for the name and the subject in the body of GET /api/message. The comparison is done on the
     * raw text on purpose: no schema has been fixed for this response and the text is all we care about.
     */
    @Override
    public boolean existsMessageFrom(AdminSession session, String guestName, String subject) {
        Response response = http.get(ApiEndpoints.MESSAGE, session.token());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("GET " + ApiEndpoints.MESSAGE + " answered " + response.statusCode()
                    + ". Body: " + response.asString());
        }
        String body = response.asString();
        return body.contains(guestName) && body.contains(subject);
    }
}
