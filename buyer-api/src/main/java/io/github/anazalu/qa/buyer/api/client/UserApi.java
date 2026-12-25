package io.github.anazalu.qa.buyer.api.client;

import io.restassured.response.Response;
import io.github.anazalu.qa.buyer.api.model.CreatedUser;
import io.github.anazalu.qa.buyer.api.model.NewUser;

/**
 * User accounts. End-to-end tests use it to create users instead of going through the UI.
 * OrderFlow has no endpoint to delete users.
 */
public class UserApi extends ApiClient {

    public Response createUser(NewUser user) {
        return request().body(user).post("/register/");
    }

    public CreatedUser register(NewUser user) {
        return createUser(user)
                .then()
                .statusCode(201)
                .extract()
                .as(CreatedUser.class);
    }
}
