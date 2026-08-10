package org.owasp.webgoat.ui;

import org.junit.Assert;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.UUID;

/**
 * Automated UI test for WebGoat user registration flow
 * Tests the complete registration process including form validation
 */
public class UserRegistrationUITest extends BaseUITest {

    private static final String REGISTRATION_URL = "/registration";
    private static final String REGISTER_ENDPOINT = "/register.mvc";

    @Test
    public void testSuccessfulUserRegistration() {
        // Navigate to registration page
        navigateTo(REGISTRATION_URL);

        // Verify registration page loaded
        Assert.assertTrue("Registration page should be displayed",
                getCurrentUrl().contains(REGISTRATION_URL));

        // Generate unique username for test
        String username = "testuser_" + UUID.randomUUID().toString().substring(0, 8);
        String password = "TestPassword123!";

        // Fill in registration form
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement matchingPasswordField = driver.findElement(By.id("matchingPassword"));
        WebElement agreeCheckbox = driver.findElement(By.name("agree"));

        usernameField.sendKeys(username);
        passwordField.sendKeys(password);
        matchingPasswordField.sendKeys(password);
        agreeCheckbox.click();

        // Submit the form
        WebElement submitButton = driver.findElement(By.cssSelector("button[type='submit']"));
        submitButton.click();

        // Wait for redirect after successful registration
        wait.until(ExpectedConditions.urlContains("/attack"));

        // Verify successful registration and redirect
        Assert.assertTrue("User should be redirected to attack page after registration",
                getCurrentUrl().contains("/attack"));
    }

    @Test
    public void testRegistrationWithMismatchedPasswords() {
        // Navigate to registration page
        navigateTo(REGISTRATION_URL);

        String username = "testuser_" + UUID.randomUUID().toString().substring(0, 8);
        String password = "TestPassword123!";
        String mismatchedPassword = "DifferentPassword456!";

        // Fill in registration form with mismatched passwords
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement matchingPasswordField = driver.findElement(By.id("matchingPassword"));
        WebElement agreeCheckbox = driver.findElement(By.name("agree"));

        usernameField.sendKeys(username);
        passwordField.sendKeys(password);
        matchingPasswordField.sendKeys(mismatchedPassword);
        agreeCheckbox.click();

        // Submit the form
        WebElement submitButton = driver.findElement(By.cssSelector("button[type='submit']"));
        submitButton.click();

        // Verify error is displayed and user remains on registration page
        wait.until(ExpectedConditions.presenceOfElementLocated(By.className("has-error")));
        Assert.assertTrue("User should remain on registration page with error",
                getCurrentUrl().contains(REGISTRATION_URL));
    }

    @Test
    public void testRegistrationWithoutAgreement() {
        // Navigate to registration page
        navigateTo(REGISTRATION_URL);

        String username = "testuser_" + UUID.randomUUID().toString().substring(0, 8);
        String password = "TestPassword123!";

        // Fill in registration form without checking agreement
        WebElement usernameField = driver.findElement(By.id("username"));
        WebElement passwordField = driver.findElement(By.id("password"));
        WebElement matchingPasswordField = driver.findElement(By.id("matchingPassword"));

        usernameField.sendKeys(username);
        passwordField.sendKeys(password);
        matchingPasswordField.sendKeys(password);
        // Do not check the agreement checkbox

        // Submit the form
        WebElement submitButton = driver.findElement(By.cssSelector("button[type='submit']"));
        submitButton.click();

        // Verify error is displayed and user remains on registration page
        wait.until(ExpectedConditions.presenceOfElementLocated(By.className("has-error")));
        Assert.assertTrue("User should remain on registration page with error",
                getCurrentUrl().contains(REGISTRATION_URL));
    }

    @Test
    public void testRegistrationWithEmptyFields() {
        // Navigate to registration page
        navigateTo(REGISTRATION_URL);

        // Submit empty form
        WebElement submitButton = driver.findElement(By.cssSelector("button[type='submit']"));
        submitButton.click();

        // Verify error is displayed and user remains on registration page
        wait.until(ExpectedConditions.presenceOfElementLocated(By.className("has-error")));
        Assert.assertTrue("User should remain on registration page with error",
                getCurrentUrl().contains(REGISTRATION_URL));
    }

    @Test
    public void testRegistrationFormElements() {
        // Navigate to registration page
        navigateTo(REGISTRATION_URL);

        // Verify all required form elements are present
        Assert.assertTrue("Username field should be present",
                driver.findElements(By.id("username")).size() > 0);
        Assert.assertTrue("Password field should be present",
                driver.findElements(By.id("password")).size() > 0);
        Assert.assertTrue("Matching password field should be present",
                driver.findElements(By.id("matchingPassword")).size() > 0);
        Assert.assertTrue("Agreement checkbox should be present",
                driver.findElements(By.name("agree")).size() > 0);
        Assert.assertTrue("Submit button should be present",
                driver.findElements(By.cssSelector("button[type='submit']")).size() > 0);
    }
}
