package io.github.anazalu.qa.buyer.web.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.github.anazalu.qa.web.pages.BasePage;

/**
 * OrderFlow's login form. It is on the home page, next to the registration form, which has the same
 * "Username" and "Password" labels. The forms have no accessible name, so the login form is the one
 * with the "Login" button.
 */
public class LoginPage extends BasePage {

    public LoginPage(Page page) {
        super(page);
    }

    public LoginPage open() {
        page.navigate("/");
        return this;
    }

    public AccountPage logIn(String username, String password) {
        Locator form = page.locator("form").filter(new Locator.FilterOptions().setHas(loginButton()));
        form.getByLabel("Username").fill(username);
        form.getByLabel("Password").fill(password);
        form.locator(loginButton()).click();
        return new AccountPage(page);
    }

    private Locator loginButton() {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login").setExact(true));
    }
}
