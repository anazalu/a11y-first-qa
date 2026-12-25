package io.github.anazalu.qa.buyer.api.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.inject.Inject;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.anazalu.qa.buyer.api.client.CartApi;
import io.github.anazalu.qa.buyer.api.client.OrderApi;
import io.github.anazalu.qa.buyer.api.client.ProductApi;
import io.github.anazalu.qa.buyer.api.client.SlotApi;
import io.github.anazalu.qa.buyer.api.model.Order;
import io.github.anazalu.qa.buyer.api.model.Product;
import io.github.anazalu.qa.buyer.api.model.Slot;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;

/** Cart and booking steps: the buyer's part of the order life cycle. */
public class BookingSteps {

    private final ApiWorld api;
    private final UserWorld users;
    private final OrderWorld orders;

    @Inject
    public BookingSteps(ApiWorld api, UserWorld users, OrderWorld orders) {
        this.api = api;
        this.users = users;
        this.orders = orders;
    }

    @Given("a buyer with a product in the cart")
    public void aBuyerWithAProductInTheCart() {
        users.registerNewUser();
        String token = users.accessToken();
        Product product = new ProductApi().list(token).then().statusCode(200).extract().as(Product[].class)[0];
        new CartApi().addItem(token, product.id(), 1).then().statusCode(201);
        long orderId = new OrderApi().cart(token).then().statusCode(200).extract().as(Order.class).id();
        orders.rememberOrder(orderId, product);
    }

    /** Only sends the request. Whether it should succeed is up to the "Then" steps. */
    @When("the buyer books a free delivery slot")
    public void theBuyerBooksAFreeDeliverySlot() {
        orders.rememberSlot(freeSlot());
        api.remember(new OrderApi().book(users.accessToken(), orders.orderId(), orders.slot().id()));
    }

    /** Asks the API again instead of trusting the booking response, so it proves that the change was saved. */
    @Then("the order has the status {string}")
    public void theOrderHasTheStatus(String status) {
        assertThat(placedOrder().status()).as("Status of order %d", orders.orderId()).isEqualTo(status);
    }

    @Then("the order keeps its product and the chosen delivery slot")
    public void theOrderKeepsItsProductAndTheChosenDeliverySlot() {
        Order order = placedOrder();
        assertThat(order.slot().id()).as("Slot of order %d", order.id()).isEqualTo(orders.slot().id());
        assertThat(order.items()).as("Items of order %d", order.id())
                .containsExactly(new Order.Item(orders.product().id(), orders.product().name(), 1));
    }

    private Order placedOrder() {
        Order[] placed = new OrderApi().placed(users.accessToken()).then().statusCode(200).extract().as(Order[].class);
        return Arrays.stream(placed)
                .filter(order -> order.id() == orders.orderId())
                .findFirst()
                .orElseThrow(() -> new AssertionError("Order " + orders.orderId() + " is not among the placed orders"));
    }

    /** Not a slot that is about to start: it could be in the past by the time it is booked. */
    private Slot freeSlot() {
        Instant soon = Instant.now().plus(Duration.ofMinutes(10));
        Slot[] slots = new SlotApi().list(users.accessToken()).then().statusCode(200).extract().as(Slot[].class);
        return Arrays.stream(slots)
                .filter(slot -> slot.isFree() && slot.startsAfter(soon))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No free delivery slot. Run \"docker compose up -d\" in OrderFlow to add slots for the next days."));
    }
}
