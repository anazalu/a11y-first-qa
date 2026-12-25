package io.github.anazalu.qa.buyer.api.steps;

import com.google.inject.Inject;
import io.cucumber.java.After;

public class ApiHooks {

    private final UserWorld users;

    @Inject
    public ApiHooks(UserWorld users) {
        this.users = users;
    }

    /** Runs after the browser and device hooks (order 100), before the final core hook (order 0). */
    @After(order = 10)
    public void deleteTestData() {
        users.deleteAll();
    }
}
