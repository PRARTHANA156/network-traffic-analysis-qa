package com.nta.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.apache.logging.log4j.*;
import java.time.Duration;

/**
 * BasePage - Parent Page Object Model class.
 * All page objects extend this class to reuse common WebDriver utilities.
 */
public class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;
    private static final Logger log = LogManager.getLogger(BasePage.class);
    private static final int DEFAULT_TIMEOUT = 15;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
    }

    /** Wait for element to be visible and return it. */
    protected WebElement waitForVisible(By locator) {
        log.debug("Waiting for element: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Wait for element to be clickable. */
    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** Click an element safely with wait. */
    protected void click(By locator) {
        log.debug("Clicking: {}", locator);
        waitForClickable(locator).click();
    }

    /** Type text into an input field. */
    protected void type(By locator, String text) {
        log.debug("Typing '{}' into: {}", text, locator);
        WebElement el = waitForVisible(locator);
        el.clear();
        el.sendKeys(text);
    }

    /** Get trimmed text of an element. */
    protected String getText(By locator) {
        return waitForVisible(locator).getText().trim();
    }

    /** Check if an element is present in the DOM (without waiting). */
    protected boolean isPresent(By locator) {
        try {
            return !driver.findElements(locator).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    /** Scroll element into view using JavaScript. */
    protected void scrollIntoView(By locator) {
        WebElement el = driver.findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", el);
    }

    /** Get current page title. */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /** Get current URL. */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** Wait until page URL contains a fragment. */
    protected void waitForUrlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }
}
