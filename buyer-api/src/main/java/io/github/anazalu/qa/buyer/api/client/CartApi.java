package io.github.anazalu.qa.buyer.api.client;

import io.restassured.response.Response;
import java.util.Map;

/** The buyer's cart. Adding the first item creates a new order with the status "new". */
public class CartApi extends ApiClient {

    public Response addItem(String accessToken, long productId, int quantity) {
        return request(accessToken)
                .body(Map.of("product_id", productId, "quantity", quantity))
                .post("/cart/items/");
    }
}
