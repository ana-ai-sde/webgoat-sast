package org.owasp.webgoat.ui;

import org.junit.After;
import org.junit.Before;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.concurrent.TimeUnit;

/**
 * Base class for UI tests providing WebDriver setup and teardown
 * Supports both Chrome and Firefox browsers in headless mode
 */
public abstract class BaseUITest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected static final String BASE_URL = System.getProperty("webgoat.url", "http://localhost:8080");
    protected static final int TIMEOUT_SECONDS = 10;

    @Before
    public void setUp() {
        driver = createWebDriver();
        driver.manage().timeouts().implicitlyWait(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, TIMEOUT_SECONDS);
    }

    @After
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Creates a WebDriver instance based on system property
     * Defaults to Chrome if not specified
     * @return WebDriver instance
     */
    private WebDriver createWebDriver() {
        String browser = System.getProperty("browser", "chrome").toLowerCase();

        switch (browser) {
            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                firefoxOptions.setHeadless(true);
                return new FirefoxDriver(firefoxOptions);
            case "chrome":
            default:
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--headless");
                chromeOptions.addArguments("--no-sandbox");
                chromeOptions.addArguments("--disable-dev-shm-usage");
                chromeOptions.addArguments("--disable-gpu");
                return new ChromeDriver(chromeOptions);
        }
    }

    /**
     * Navigate to a specific path relative to BASE_URL
     * @param path the path to navigate to
     */
    protected void navigateTo(String path) {
        driver.get(BASE_URL + path);
    }

    /**
     * Get the current page title
     * @return current page title
     */
    protected String getPageTitle() {
        return driver.getTitle();
    }

    /**
     * Get the current URL
     * @return current URL
     */
    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
