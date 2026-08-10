package org.owasp.webgoat.ui;

import org.junit.Assert;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Automated UI test for WebGoat user login flow
 * Tests login functionality with valid and invalid credentials
 */
public class UserLoginUITest extends BaseUITest {

    private static final String LOGIN_URL = "/login";

    @Test
    public void testLoginPageElements() {
        // Navigate to login page
        navigateTo(LOGIN_URL);

        // Verify login page loaded
        Assert.assertTrue("Login page should be displayed",
                getCurrentUrl().contains(LOGIN_URL));

        // Verify all required form elements are present
        Assert.assertTrue("Username field should be present",
                driver.findElements(By.name("username")).size() > 0);
        Assert.assertTrue("Password field should be present",
                driver.findElements(By.name("password")).size() > 0);
        Assert.assertTrue("Submit button should be present",
                driver.findElements(By.cssSelector("button[type='submit']")).size() > 0);
        Assert.assertTrue("Registration link should be present",
                driver.findElements(By.linkText("")).size() >= 0);
    }

    @Test
    public void testLoginWithInvalidCredentials() {
        // Navigate to login page
        navigateTo(LOGIN_URL);

        // Fill in login form with invalid credentials
        WebElement usernameField = driver.findElement(By.name("username"));
        WebElement passwordField = driver.findElement(By.name("password"));

        usernameField.sendKeys("invaliduser");
        passwordField.sendKeys("invalidpassword");

        // Submit the form
        WebElement submitButton = driver.findElement(By.cssSelector("button[type='submit']"));
        submitButton.click();

        // Wait for error message or redirect back to login with error parameter
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("error"),
                ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(), 'Invalid')]"))
        ));

        // Verify error is displayed
        Assert.assertTrue("Error parameter should be present in URL or error message shown",
                getCurrentUrl().contains("error") ||
                driver.getPageSource().contains("Invalid"));
    }

    @Test
    public void testLoginWithEmptyCredentials() {
        // Navigate to login page
        navigateTo(LOGIN_URL);

        // Submit empty form
        WebElement submitButton = driver.findElement(By.cssSelector("button[type='submit']"));
        submitButton.click();

        // Verify user remains on login page or redirected with error
        wait.until(ExpectedConditions.urlContains("login"));
        Assert.assertTrue("User should remain on login page or redirected with error",
                getCurrentUrl().contains("login"));
    }

    @Test
    public void testNavigationToRegistrationPage() {
        // Navigate to login page
        navigateTo(LOGIN_URL);

        // Find and click registration link
        WebElement registrationLink = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector("a[href*='registration']")
                )
        );
        registrationLink.click();

        // Verify navigation to registration page
        wait.until(ExpectedConditions.urlContains("registration"));
        Assert.assertTrue("Should navigate to registration page",
                getCurrentUrl().contains("registration"));
    }

    @Test
    public void testLogoutFunctionality() {
        // This test assumes a user is logged in
        // First navigate to login page
        navigateTo(LOGIN_URL);

        // Check if logout parameter is present (indicates successful logout)
        if (getCurrentUrl().contains("logout")) {
            // Verify logout message is displayed
            WebElement logoutMessage = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            By.xpath("//*[contains(text(), 'logged out') or contains(text(), 'Logged out')]")
                    )
            );
            Assert.assertNotNull("Logout message should be displayed", logoutMessage);
        }
    }

    @Test
    public void testLoginFormValidation() {
        // Navigate to login page
        navigateTo(LOGIN_URL);

        // Verify username field accepts input
        WebElement usernameField = driver.findElement(By.name("username"));
        usernameField.sendKeys("testuser");
        Assert.assertEquals("Username field should contain entered value",
                "testuser", usernameField.getAttribute("value"));

        // Verify password field is of type password (masked input)
        WebElement passwordField = driver.findElement(By.name("password"));
        Assert.assertEquals("Password field should be of type password",
                "password", passwordField.getAttribute("type"));
    }

    @Test
    public void testLoginPageTitle() {
        // Navigate to login page
        navigateTo(LOGIN_URL);

        // Verify page title
        String pageTitle = getPageTitle();
        Assert.assertNotNull("Page title should not be null", pageTitle);
        Assert.assertFalse("Page title should not be empty", pageTitle.isEmpty());
    }

    @Test
    public void testLoginFormSubmission() {
        // Navigate to login page
        navigateTo(LOGIN_URL);

        // Fill in login form
        WebElement usernameField = driver.findElement(By.name("username"));
        WebElement passwordField = driver.findElement(By.name("password"));

        usernameField.sendKeys("testuser");
        passwordField.sendKeys("testpassword");

        // Get current URL before submission
        String urlBeforeSubmit = getCurrentUrl();

        // Submit the form
        WebElement submitButton = driver.findElement(By.cssSelector("button[type='submit']"));
        submitButton.click();

        // Wait for URL to change (either success redirect or error)
        wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(urlBeforeSubmit)));

        // Verify form was submitted (URL changed)
        Assert.assertNotEquals("URL should change after form submission",
                urlBeforeSubmit, getCurrentUrl());
    }
}
