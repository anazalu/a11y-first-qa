package io.github.anazalu.qa.e2e.steps;

import com.google.inject.Inject;
import io.cucumber.java.en.When;
import io.github.anazalu.qa.buyer.api.model.NewUser;
import io.github.anazalu.qa.buyer.api.steps.UserWorld;
import io.github.anazalu.qa.buyer.mobile.pages.MobileHomePage;
import io.github.anazalu.qa.buyer.mobile.steps.MobileWorld;

/**
 * Joins the buyer-api and buyer-mobile modules: the user comes from the API (UserWorld), the login happens in the
 * device's own browser (MobileWorld). The other steps of the journey are reused from those modules.
 */
public class RealDeviceLoginSteps {

    private final UserWorld users;
    private final MobileWorld mobile;

    @Inject
    public RealDeviceLoginSteps(UserWorld users, MobileWorld mobile) {
        this.users = users;
        this.mobile = mobile;
    }

    @When("the API user logs in in the real mobile browser")
    public void theApiUserLogsInInTheRealMobileBrowser() {
        NewUser user = users.current();
        new MobileHomePage(mobile.driver()).logIn(user.username(), user.password());
    }
}
