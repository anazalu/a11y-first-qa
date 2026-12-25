package io.github.anazalu.qa.buyer.api.client;

import io.restassured.response.Response;

public class SlotApi extends ApiClient {

    /** All future delivery slots, the earliest first, including full ones. */
    public Response list(String accessToken) {
        return request(accessToken).get("/slots/");
    }
}
