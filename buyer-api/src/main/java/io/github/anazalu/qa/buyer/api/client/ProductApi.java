package io.github.anazalu.qa.buyer.api.client;

import io.restassured.response.Response;

public class ProductApi extends ApiClient {

    public Response list(String accessToken) {
        return request(accessToken).get("/products/");
    }
}
