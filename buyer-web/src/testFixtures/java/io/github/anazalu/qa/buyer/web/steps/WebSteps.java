package io.github.anazalu.qa.buyer.web.steps;

import com.google.inject.Inject;
import io.cucumber.java.en.Given;
import io.github.anazalu.qa.buyer.web.driver.DeviceProfile;
import io.github.anazalu.qa.buyer.web.pages.HomePage;
import io.github.anazalu.qa.core.config.Config;

public class WebSteps {

    private final WebWorld web;

    @Inject
    public WebSteps(WebWorld web) {
        this.web = web;
    }

    /** Uses the default device from config (device=pixel-7). */
    @Given("I open the home page")
    public void iOpenTheHomePage() {
        iOpenTheHomePageOn(Config.get(Config.DEVICE, "pixel-7"));
    }

    @Given("I open the home page on {string}")
    public void iOpenTheHomePageOn(String device) {
        new HomePage(web.start(DeviceProfile.fromName(device)).page()).open();
    }
}
