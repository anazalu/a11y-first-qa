package io.github.anazalu.qa.buyer.web.pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.github.anazalu.qa.web.pages.BasePage;

public class HomePage extends BasePage {

    public HomePage(Page page) {
        super(page);
    }

    /**
     * Paths are relative to base.url. OrderFlow is a single-page app that renders after the page has
     * loaded, so wait for the first heading; otherwise an accessibility scan could see an empty page.
     */
    public HomePage open() {
        page.navigate("/");
        page.getByRole(AriaRole.HEADING).first().waitFor();
        return this;
    }
}
