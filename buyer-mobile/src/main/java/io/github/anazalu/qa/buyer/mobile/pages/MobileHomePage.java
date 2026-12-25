package io.github.anazalu.qa.buyer.mobile.pages;

import io.github.anazalu.qa.core.config.Config;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * OrderFlow's home page in the real mobile browser: the registration and login forms side by side,
 * and after login the shop. Keep Appium pages for what emulation can't prove: real rendering, touch,
 * OS keyboards, autofill, permissions and screen-reader checks.
 *
 * Fields are found through their visible label (label "for" -> input "id"), the way a screen reader
 * names them. Both forms have "Username" and "Password" fields, so each form is found by its button.
 */
public class MobileHomePage {

    private static final By LOGIN_HEADING = heading("Login");
    private static final By REGISTRATION_FORM = formWithButton("Register");
    private static final By LOGIN_FORM = formWithButton("Login");
    private static final By REGISTRATION_SUCCESS = By.xpath("//*[normalize-space()='Registration successful!']");
    private static final By SIGN_OUT_BUTTON = button("Sign Out");
    private static final By PRODUCT_IMAGE = By.xpath("//img[@alt]");
    /** The keyboard shrinks the visual viewport; closed again when it is as high as the window. */
    private static final String KEYBOARD_CLOSED =
            "return !window.visualViewport || window.visualViewport.height >= window.innerHeight - 1;";

    private final WebDriver driver;
    private final WebDriverWait wait;

    public MobileHomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofMillis(Config.getInt(Config.TIMEOUT_MS, 10000)));
    }

    /** OrderFlow renders after the page has loaded, so wait for the login form's heading. */
    public MobileHomePage open() {
        driver.get(Config.get(Config.BASE_URL));
        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_HEADING));
        return this;
    }

    public String title() {
        return driver.getTitle();
    }

    public MobileHomePage register(String username, String email, String password) {
        WebElement form = driver.findElement(REGISTRATION_FORM);
        type(form, "Username", username);
        type(form, "Email", email);
        type(form, "Password", password);
        tap(form.findElement(button("Register")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(REGISTRATION_SUCCESS));
        return this;
    }

    public MobileHomePage logIn(String username, String password) {
        WebElement form = driver.findElement(LOGIN_FORM);
        type(form, "Username", username);
        type(form, "Password", password);
        tap(form.findElement(button("Login")));
        return this;
    }

    /**
     * Logged in: the header has a "Sign Out" button and the product list has loaded.
     * Throws a TimeoutException (which fails the step) if that doesn't happen within timeout.ms.
     */
    public void waitUntilShopIsShown() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(SIGN_OUT_BUTTON));
        wait.until(ExpectedConditions.visibilityOfElementLocated(PRODUCT_IMAGE));
    }

    /**
     * Closes the on-screen keyboard first, as a user would by tapping outside the field: while it is open it
     * covers the lower part of the page, and a tap on a button under it lands on the page instead.
     * Taking the focus away from the field makes the browser hide the keyboard (Android and iOS); the tap
     * waits until the visible area of the page is full height again. Appium's "mobile: hideKeyboard" is
     * not used: on a slow emulator it gives up too early, and its fallback presses Back, which can make
     * the browser go back a page.
     */
    private void tap(WebElement button) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("if (document.activeElement) { document.activeElement.blur(); }");
        wait.until(d -> Boolean.TRUE.equals(js.executeScript(KEYBOARD_CLOSED)));
        button.click();
    }

    private void type(WebElement form, String label, String text) {
        WebElement labelElement = form.findElement(By.xpath(".//label[starts-with(normalize-space(), '" + label + "')]"));
        WebElement field = form.findElement(By.id(labelElement.getDomAttribute("for")));
        field.clear();
        field.sendKeys(text);
    }

    private static By heading(String name) {
        return By.xpath("//*[self::h1 or self::h2 or self::h3 or self::h4 or self::h5 or self::h6][normalize-space()='"
                + name + "']");
    }

    private static By button(String name) {
        return By.xpath(".//button[normalize-space()='" + name + "']");
    }

    private static By formWithButton(String name) {
        return By.xpath("//form[.//button[normalize-space()='" + name + "']]");
    }
}
