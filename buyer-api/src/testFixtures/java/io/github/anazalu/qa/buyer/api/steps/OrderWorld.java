package io.github.anazalu.qa.buyer.api.steps;

import io.cucumber.guice.ScenarioScoped;
import io.github.anazalu.qa.buyer.api.model.Product;
import io.github.anazalu.qa.buyer.api.model.Slot;

/**
 * What the current scenario knows about its order. Other modules read it too: staff must find exactly
 * this order by its id, never "the first one in the list", because other scenarios have orders there as well.
 */
@ScenarioScoped
public class OrderWorld {

    private Long orderId;
    private Product product;
    private Slot slot;

    void rememberOrder(long orderId, Product product) {
        this.orderId = orderId;
        this.product = product;
    }

    void rememberSlot(Slot slot) {
        this.slot = slot;
    }

    public long orderId() {
        return known(orderId, "order");
    }

    public Product product() {
        return known(product, "product");
    }

    /** The slot the buyer chose, as it was before the booking. */
    public Slot slot() {
        return known(slot, "delivery slot");
    }

    private static <T> T known(T value, String name) {
        if (value == null) {
            throw new IllegalStateException("No " + name + " in this scenario yet");
        }
        return value;
    }
}
