package io.github.anazalu.qa.buyer.api.client;

import io.restassured.RestAssured;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.github.anazalu.qa.core.config.Config;

/**
 * Base class for API clients. Requests and responses are logged only when a validation fails,
 * and authentication headers are masked so they never end up in CI logs or reports.
 */
public abstract class ApiClient {

    private static final RestAssuredConfig REST_CONFIG = RestAssuredConfig.config()
            .logConfig(LogConfig.logConfig()
                    .blacklistHeader("Authorization", "Cookie", "Set-Cookie")
                    .enableLoggingOfRequestAndResponseIfValidationFails(LogDetail.ALL));

    protected RequestSpecification request() {
        return RestAssured.given()
                .config(REST_CONFIG)
                .baseUri(Config.get(Config.API_BASE_URL))
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    /** A request with "Authorization: Bearer <token>". */
    protected RequestSpecification request(String accessToken) {
        return request().auth().oauth2(accessToken);
    }
}
