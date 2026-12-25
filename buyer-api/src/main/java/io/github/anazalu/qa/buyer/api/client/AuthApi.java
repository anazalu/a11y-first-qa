package io.github.anazalu.qa.buyer.api.client;

import io.restassured.response.Response;
import io.github.anazalu.qa.buyer.api.model.NewUser;
import io.github.anazalu.qa.buyer.api.model.Tokens;
import java.util.Map;

/** JWT login. All OrderFlow endpoints except register and token need the access token. */
public class AuthApi extends ApiClient {

    public Response requestToken(String username, String password) {
        return request()
                .body(Map.of("username", username, "password", password))
                .post("/token/");
    }

    /** The access token is valid for 5 minutes. */
    public String accessToken(NewUser user) {
        return requestToken(user.username(), user.password())
                .then()
                .statusCode(200)
                .extract()
                .as(Tokens.class)
                .access();
    }
}
