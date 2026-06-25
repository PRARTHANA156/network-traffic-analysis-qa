package com.nta.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestBase {

    protected static WebDriver driver;
    private static final Logger log = LogManager.getLogger(TestBase.class);

    // Change this URL to the application you are testing
    private static final String BASE_URL =
            System.getProperty("app.url", "https://www.saucedemo.com");

    private static final String BROWSER =
            System.getProperty("browser", "chrome");

    private static final boolean HEADLESS =
            Boolean.parseBoolean(System.getProperty("headless", "false"));

    private static final String SCREENSHOT_DIR =
            "test-output/screenshots";

    @BeforeEach
    public void setUp(TestInfo testInfo) {

        log.info("========== Starting Test : {} ==========",
                testInfo.getDisplayName());

        driver = createDriver();

        driver.manage().window().maximize();

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));

        try {

            driver.get(BASE_URL);

        } catch (Exception e) {

            log.error("Unable to open application : {}", BASE_URL);
            throw e;
        }
    }

    @AfterEach
    public void tearDown(TestInfo testInfo) {

        log.info("========== Finished Test : {} ==========",
                testInfo.getDisplayName());

        if (driver != null) {

            driver.quit();
            driver = null;
        }
    }

    private static WebDriver createDriver() {

        switch (BROWSER.toLowerCase()) {

            case "firefox":

                WebDriverManager.firefoxdriver().setup();

                FirefoxOptions firefoxOptions = new FirefoxOptions();

                if (HEADLESS) {
                    firefoxOptions.addArguments("-headless");
                }

                return new FirefoxDriver(firefoxOptions);

            case "chrome":

            default:

                WebDriverManager.chromedriver()
                        .clearDriverCache()
                        .setup();

                ChromeOptions chromeOptions = new ChromeOptions();

                if (HEADLESS) {

                    chromeOptions.addArguments("--headless=new");
                }

                chromeOptions.addArguments("--remote-allow-origins=*");
                chromeOptions.addArguments("--disable-gpu");
                chromeOptions.addArguments("--window-size=1920,1080");
                chromeOptions.addArguments("--disable-dev-shm-usage");
                chromeOptions.addArguments("--no-sandbox");

                return new ChromeDriver(chromeOptions);
        }
    }

    public static String captureScreenshot(String testName) {

        if (driver == null) {
            return null;
        }

        try {

            Files.createDirectories(Paths.get(SCREENSHOT_DIR));

            String timestamp =
                    LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

            String fileName =
                    testName.replaceAll("[^a-zA-Z0-9_-]", "_")
                            + "_"
                            + timestamp
                            + ".png";

            File screenshot =
                    ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

            File destination =
                    Paths.get(SCREENSHOT_DIR, fileName).toFile();

            FileUtils.copyFile(screenshot, destination);

            log.info("Screenshot saved : {}",
                    destination.getAbsolutePath());

            return destination.getAbsolutePath();

        } catch (IOException | WebDriverException e) {

            log.error("Screenshot capture failed : {}", e.getMessage());

            return null;
        }
    }

    protected void navigateTo(String path) {

        driver.get(BASE_URL + path);
    }

    protected void sleep(long milliseconds) {

        try {

            Thread.sleep(milliseconds);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }
    }

    public static WebDriver getDriver() {

        return driver;
    }

    public static String getBaseUrl() {

        return BASE_URL;
    }
}