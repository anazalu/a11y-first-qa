package io.github.anazalu.qa.buyer.mobile.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.inject.Inject;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.anazalu.qa.buyer.mobile.pages.MobileHomePage;
import io.github.anazalu.qa.core.data.TestData;

/**
 * Real-device steps. The buyer-mobile module doesn't use buyer-api, so users are registered through the
 * site's own form here; they stay in OrderFlow's database (it has no way to delete users).
 * Step classes get a new instance for every step, so per-scenario state lives in MobileWorld.
 */
public class MobileSteps {

    private final MobileWorld mobile;

    @Inject
    public MobileSteps(MobileWorld mobile) {
        this.mobile = mobile;
    }

    @Given("I open the home page in the real mobile browser")
    public void iOpenTheHomePageInTheRealMobileBrowser() {
        new MobileHomePage(mobile.start()).open();
    }

    @Then("the mobile page has a title")
    public void theMobilePageHasATitle() {
        assertThat(new MobileHomePage(mobile.driver()).title()).isNotBlank();
    }

    @When("a new user registers in the real mobile browser")
    public void aNewUserRegistersInTheRealMobileBrowser() {
        MobileWorld.SiteUser user = new MobileWorld.SiteUser(
                "qa_" + TestData.uniqueId(), TestData.uniqueEmail(), TestData.password());
        mobile.rememberUser(user);
        new MobileHomePage(mobile.driver()).register(user.username(), user.email(), user.password());
    }

    @When("the new user logs in in the real mobile browser")
    public void theNewUserLogsInInTheRealMobileBrowser() {
        MobileWorld.SiteUser user = mobile.user();
        new MobileHomePage(mobile.driver()).logIn(user.username(), user.password());
    }

    @Then("the shop is shown in the real mobile browser")
    public void theShopIsShownInTheRealMobileBrowser() {
        new MobileHomePage(mobile.driver()).waitUntilShopIsShown();
    }
}
