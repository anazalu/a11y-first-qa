package io.github.anazalu.qa.buyer.api.steps;

import io.cucumber.guice.ScenarioScoped;
import java.util.ArrayList;
import java.util.List;
import io.github.anazalu.qa.buyer.api.client.AuthApi;
import io.github.anazalu.qa.buyer.api.client.UserApi;
import io.github.anazalu.qa.buyer.api.model.CreatedUser;
import io.github.anazalu.qa.buyer.api.model.NewUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Test users for the current scenario. Users are created through the API (fast, not flaky).
 * ApiHooks calls deleteAll after the scenario, even if it failed.
 */
@ScenarioScoped
public class UserWorld {

    private static final Logger LOG = LoggerFactory.getLogger(UserWorld.class);

    private final UserApi userApi = new UserApi();
    private final List<CreatedUser> created = new ArrayList<>();
    private NewUser current;
    private String accessToken;

    public NewUser registerNewUser() {
        NewUser user = NewUser.random();
        created.add(userApi.register(user));
        current = user;
        accessToken = null;
        return user;
    }

    public NewUser current() {
        if (current == null) {
            throw new IllegalStateException("No user created in this scenario");
        }
        return current;
    }

    /** The current user's token. The user logs in once per scenario; the token is valid for 5 minutes. */
    public String accessToken() {
        if (accessToken == null) {
            accessToken = new AuthApi().accessToken(current());
        }
        return accessToken;
    }

    /**
     * OrderFlow has no endpoint to delete users, so test users stay in its database. Their names are
     * unique, so they never clash; reset the local OrderFlow database to remove them.
     */
    void deleteAll() {
        for (CreatedUser user : created) {
            LOG.debug("Test user {} ({}) stays in the database: the API can't delete users", user.id(), user.username());
        }
        created.clear();
    }
}
