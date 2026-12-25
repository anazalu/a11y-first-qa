package io.github.anazalu.qa.buyer.web.pages;

import com.microsoft.playwright.Page;

/**
 * Base for page objects. Prefer accessible locators (getByRole, getByLabel, getByText):
 * if a test can't find an element by its role and name, a screen-reader user probably can't either.
 */
public abstract class BasePage {

    protected final Page page;

    protected BasePage(Page page) {
        this.page = page;
    }
}
