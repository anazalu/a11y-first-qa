package io.github.anazalu.qa.buyer.api.client;

import io.restassured.response.Response;
import java.util.Map;

/** The buyer's orders. */
public class OrderApi extends ApiClient {

    /** The cart: the order that isn't booked yet. OrderFlow creates an empty one if there is none. */
    public Response cart(String accessToken) {
        return request(accessToken).get("/orders/");
    }

    /** Orders that are booked, confirmed or delivered, the newest first. */
    public Response placed(String accessToken) {
        return request(accessToken).get("/orders/placed/");
    }

    public Response book(String accessToken, long orderId, long slotId) {
        return request(accessToken)
                .body(Map.of("slot_id", slotId))
                .post("/orders/{id}/book/", orderId);
    }
}
