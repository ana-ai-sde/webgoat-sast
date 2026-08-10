# WebGoat UI Automated Tests

This directory contains automated UI tests for WebGoat's user registration and login flows using Selenium WebDriver.

## Test Classes

### BaseUITest
Base class providing:
- WebDriver setup and teardown
- Support for Chrome and Firefox browsers
- Headless browser configuration
- Common utility methods for navigation and page interaction

### UserRegistrationUITest
Tests for user registration flow including:
- Successful user registration
- Registration with mismatched passwords
- Registration without agreeing to terms
- Registration with empty fields
- Verification of registration form elements

### UserLoginUITest
Tests for user login flow including:
- Login page elements verification
- Login with invalid credentials
- Login with empty credentials
- Navigation to registration page
- Logout functionality
- Form validation
- Login form submission

## Prerequisites

1. WebGoat application must be running (default: http://localhost:8080)
2. Chrome/Firefox browser installed
3. ChromeDriver/GeckoDriver in system PATH or configured

## Running the Tests

### Run all UI tests
```bash
mvn test -Dtest=org.owasp.webgoat.ui.*
```

### Run specific test class
```bash
# Registration tests
mvn test -Dtest=UserRegistrationUITest

# Login tests
mvn test -Dtest=UserLoginUITest
```

### Configure browser (default: Chrome)
```bash
# Use Firefox
mvn test -Dtest=org.owasp.webgoat.ui.* -Dbrowser=firefox

# Use Chrome
mvn test -Dtest=org.owasp.webgoat.ui.* -Dbrowser=chrome
```

### Configure WebGoat URL
```bash
mvn test -Dtest=org.owasp.webgoat.ui.* -Dwebgoat.url=http://localhost:9090
```

## Test Configuration

### System Properties
- `browser`: Browser to use (chrome, firefox) - Default: chrome
- `webgoat.url`: WebGoat application URL - Default: http://localhost:8080

### Browser Options
All tests run in headless mode by default with the following options:
- Chrome: --headless, --no-sandbox, --disable-dev-shm-usage, --disable-gpu
- Firefox: headless mode enabled

## Troubleshooting

### WebDriver not found
Ensure ChromeDriver/GeckoDriver is:
1. Downloaded from official sources
2. Added to system PATH
3. Executable permissions set (Linux/Mac)

### Connection refused
Ensure WebGoat is running on the configured URL before running tests

### Tests timing out
Increase timeout in BaseUITest.TIMEOUT_SECONDS if needed

## Notes

- Tests create unique usernames using UUID to avoid conflicts
- All tests are independent and can run in any order
- Tests clean up WebDriver resources in @After methods
- Suitable for CI/CD pipeline integration
