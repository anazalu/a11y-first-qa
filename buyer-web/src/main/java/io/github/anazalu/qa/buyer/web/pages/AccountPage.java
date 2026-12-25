package io.github.anazalu.qa.buyer.web.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.github.anazalu.qa.web.pages.BasePage;

/**
 * What a logged-in OrderFlow user sees: the shop (products and cart) on the home page, with
 * "Welcome, <username>" and a "Sign Out" button in the header. There is no separate account page.
 */
public class AccountPage extends BasePage {

    public AccountPage(Page page) {
        super(page);
    }

    public Locator signOutButton() {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign Out"));
    }

    /** Product images are named after the product; they appear once the product list has loaded. */
    public Locator firstProductImage() {
        return page.getByRole(AriaRole.IMG).first();
    }
}
