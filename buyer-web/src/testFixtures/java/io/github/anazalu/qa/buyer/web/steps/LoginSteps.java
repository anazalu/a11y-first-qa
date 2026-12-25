package io.github.anazalu.qa.e2e.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.google.inject.Inject;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.anazalu.qa.buyer.api.model.NewUser;
import io.github.anazalu.qa.buyer.api.steps.UserWorld;
import io.github.anazalu.qa.buyer.web.driver.DeviceProfile;
import io.github.anazalu.qa.buyer.web.driver.WebSession;
import io.github.anazalu.qa.buyer.web.pages.AccountPage;
import io.github.anazalu.qa.buyer.web.pages.LoginPage;
import io.github.anazalu.qa.buyer.web.steps.WebWorld;

/**
 * Journey steps that need more than one module: the user comes from the API,
 * the login happens in the browser. Single-module steps live in that module's steps package.
 */
public class LoginSteps {

    private final WebWorld web;
    private final UserWorld users;

    @Inject
    public LoginSteps(WebWorld web, UserWorld users) {
        this.web = web;
        this.users = users;
    }

    @When("the user logs in on {string}")
    public void theUserLogsInOn(String device) {
        WebSession session = web.start(DeviceProfile.fromName(device));
        NewUser user = users.current();
        new LoginPage(session.page()).open().logIn(user.username(), user.password());
    }

    /** Waits for the product list too, so a following accessibility scan sees the whole page. */
    @Then("the personal account page is shown")
    public void thePersonalAccountPageIsShown() {
        AccountPage account = new AccountPage(web.session().page());
        assertThat(account.signOutButton()).isVisible();
        assertThat(account.firstProductImage()).isVisible();
    }
}
