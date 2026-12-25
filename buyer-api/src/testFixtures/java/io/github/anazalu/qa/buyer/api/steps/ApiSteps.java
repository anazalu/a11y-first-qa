package io.github.anazalu.qa.buyer.api.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.inject.Inject;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.anazalu.qa.buyer.api.client.AuthApi;
import io.github.anazalu.qa.buyer.api.client.ProductApi;

/**
 * API steps. They live in testFixtures, so e2e journeys can use them too.
 * Keep step texts unique across modules, or Cucumber reports duplicate step definitions.
 */
public class ApiSteps {

    private final ApiWorld api;
    private final UserWorld users;

    @Inject
    public ApiSteps(ApiWorld api, UserWorld users) {
        this.api = api;
        this.users = users;
    }

    @Given("a registered user created through the API")
    public void aRegisteredUserCreatedThroughTheApi() {
        users.registerNewUser();
    }

    @When("the user requests the product list through the API")
    public void theUserRequestsTheProductListThroughTheApi() {
        String token = new AuthApi().accessToken(users.current());
        api.remember(new ProductApi().list(token));
    }

    @Then("the API responds with status {int}")
    public void theApiRespondsWithStatus(int status) {
        assertThat(api.lastResponse().statusCode())
                .as("API status. Body: %s", api.lastResponse().asString())
                .isEqualTo(status);
    }
}
