package io.github.anazalu.qa.buyer.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * An order. Its status goes from "new" (the cart) to "booked", "confirmed" and "delivered".
 * The cart (GET /orders/) comes without slot and items: they are null there.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Order(long id, String status, Slot slot, List<Item> items) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(@JsonProperty("product_id") long productId, String name, int quantity) {
    }
}
