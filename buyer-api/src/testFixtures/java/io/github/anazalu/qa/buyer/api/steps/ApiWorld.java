package io.github.anazalu.qa.buyer.api.steps;

import io.cucumber.guice.ScenarioScoped;
import io.restassured.response.Response;

/** The last API response in the current scenario, so "When" and "Then" steps can share it. */
@ScenarioScoped
public class ApiWorld {

    private Response lastResponse;

    public void remember(Response response) {
        this.lastResponse = response;
    }

    public Response lastResponse() {
        if (lastResponse == null) {
            throw new IllegalStateException("No API call made in this scenario");
        }
        return lastResponse;
    }
}
