package com.reetrak.automation.pages;

import com.reetrak.automation.utilities.WaitUtils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;

public abstract class BasePage {

    protected WebDriver driver;
    protected WaitUtils waitUtils;

    @SuppressWarnings("this-escape")
    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        PageFactory.initElements(driver, this);
    }

    protected void waitForLoaderToDisappear() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath(
                    "//div[contains(@class,'ng-trigger-loaderInOut')] | //div[contains(@class,'loader')] | //*[contains(@class,'spinner')]")));
        } catch (Exception e) {
            // Ignore if loader was not present or already disappeared
        }
    }

    protected void type(WebElement element, String value) {
        waitForLoaderToDisappear();
        waitUtils.waitForVisibility(element).clear();
        element.sendKeys(value);
    }

    protected void typeAndEnter(WebElement element, String value) {
        type(element, value);
        element.sendKeys(Keys.ENTER);
    }

    /**
     * Resolves a file path (relative or absolute) to an absolute system path for
     * Selenium file uploads.
     * Supports relative paths from project root, resources, subfolders, or raw
     * filenames.
     *
     * @param filePath The file path provided from test data / Excel
     * @return Absolute file path on the system
     */
    protected String resolveFilePath(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return filePath;
        }
        String trimmed = filePath.trim();
        File file = new File(trimmed);
        if (file.isAbsolute()) {
            return file.getAbsolutePath();
        }

        // 1. Direct relative path from project root (e.g. src/test/resources/Logo and
        // PRN/...)
        Path projectPath = Paths.get(System.getProperty("user.dir"), trimmed).normalize();
        if (Files.exists(projectPath)) {
            return projectPath.toAbsolutePath().toString();
        }

        // 2. Relative to src/test/resources (e.g. Logo and PRN/...)
        Path resourcePath = Paths.get(System.getProperty("user.dir"), "src", "test", "resources", trimmed).normalize();
        if (Files.exists(resourcePath)) {
            return resourcePath.toAbsolutePath().toString();
        }

        // 3. Check inside Logo and PRN subfolders if only filename was given
        Path prnFolder = Paths
                .get(System.getProperty("user.dir"), "src", "test", "resources", "Logo and PRN", "PRN and PNG", trimmed)
                .normalize();
        if (Files.exists(prnFolder)) {
            return prnFolder.toAbsolutePath().toString();
        }

        Path logoFolder = Paths.get(System.getProperty("user.dir"), "src", "test", "resources", "Logo and PRN", trimmed)
                .normalize();
        if (Files.exists(logoFolder)) {

            return logoFolder.toAbsolutePath().toString();
        }

        return projectPath.toAbsolutePath().toString();
    }

    protected void click(WebElement element) {
        waitForLoaderToDisappear();
        try {
            waitUtils.waitForElementToBeClickable(element).click();
        } catch (org.openqa.selenium.ElementClickInterceptedException e) {
            System.out.println("Standard click intercepted, retrying with JavaScript executor after a brief wait...");
            try {
                Thread.sleep(500);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
            } catch (Exception jsException) {
                throw e;
            }
        }
    }

    protected String getText(WebElement element) {
        return waitUtils.waitForVisibility(element).getText().trim();
    }

    private boolean clickOptionWithRetry(WebDriverWait wait, By optionLocator, String value) {
        for (int attempts = 0; attempts < 3; attempts++) {
            try {
                wait.until(ExpectedConditions.refreshed(
                        ExpectedConditions.elementToBeClickable(optionLocator))).click();
                return true;
            } catch (StaleElementReferenceException e) {
                System.out.println("Retrying click on option '" + value + "' due to stale element (Attempt "
                        + (attempts + 1) + ")");
            }
        }
        return false;
    }

    protected void selectFromDropDown(WebElement element, String value) {
        waitForLoaderToDisappear();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
        waitUtils.waitForElementToBeClickable(element);
        click(element);

        // Wait for at least one mat-option to appear in the DOM before resolving the
        // locator
        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//mat-option")));

        String trimmedValue = value.trim();
        String noSpaceHyphen = trimmedValue.replaceAll("\\s*-\\s*", "-");
        // Only use poolNumberOnly as a fallback when value has spaces around hyphen
        // (e.g. "2 - 8900123")
        // Avoid loose partial matches on values like "2-8900123" where noSpaceHyphen
        // already handles it
        String poolNumberOnly = (trimmedValue.contains(" - "))
                ? trimmedValue.substring(trimmedValue.lastIndexOf("-") + 1).trim()
                : null;

        String exactXpath = "//mat-option[normalize-space()='" + trimmedValue + "']"
                + " | //mat-option[normalize-space()='" + noSpaceHyphen + "']"
                + " | //mat-option//span[normalize-space()='" + trimmedValue + "']"
                + " | //mat-option//span[normalize-space()='" + noSpaceHyphen + "']"
                + " | //mat-option//span[normalize-space()='" + trimmedValue.toUpperCase() + "']";

        String partialXpath = "//mat-option[contains(normalize-space(), '" + trimmedValue + "')]"
                + " | //mat-option[contains(normalize-space(), '" + noSpaceHyphen + "')]"
                + " | //mat-option//span[contains(normalize-space(), '" + trimmedValue + "')]"
                + " | //mat-option//span[contains(normalize-space(), '" + noSpaceHyphen + "')]";

        if (poolNumberOnly != null) {
            partialXpath += " | //mat-option[contains(normalize-space(), '" + poolNumberOnly + "')]"
                    + " | //mat-option//span[contains(normalize-space(), '" + poolNumberOnly + "')]";
        }

        boolean clicked = false;
        try {
            WebDriverWait exactWait = new WebDriverWait(driver, Duration.ofSeconds(2));
            clicked = clickOptionWithRetry(exactWait, By.xpath(exactXpath), trimmedValue);
        } catch (org.openqa.selenium.TimeoutException ignored) {
            // Fall back to partial match when no exact option matches
        }

        if (!clicked) {
            clicked = clickOptionWithRetry(wait, By.xpath(partialXpath), trimmedValue);
        }
        if (!clicked) {
            throw new IllegalStateException(
                    "Failed to click option '" + value + "' after retries due to StaleElementReferenceException.");
        }
        try {
            driver.switchTo().activeElement().sendKeys(Keys.TAB);
        } catch (Exception e) {
            System.out.println("Switching active element failed (likely due to native save dialog): " + e.getMessage());
        }
    }

    /**
     * Opens a mat-select dropdown and checks whether the expected option text is present,
     * using the common dropdown search box ({@code //input[@aria-label='dropdown search']}) when present.
     *
     * @param element        mat-select element to open
     * @param expectedOption option text to match (case-insensitive)
     * @return true if found in the dropdown options, false otherwise
     */
    protected boolean isOptionPresentInDropDown(WebElement element, String expectedOption) {
        return isOptionPresentInDropDown(element, expectedOption, false);
    }

    /**
     * Opens a mat-select dropdown, optionally requires the common dropdown search input
     * ({@code //input[@aria-label='dropdown search']}), enters the expected value, and checks
     * whether a matching option is displayed.
     *
     * @param element          mat-select element to open
     * @param expectedOption   option text to search and match (case-insensitive)
     * @param requireSearchBox true to wait for and require the common dropdown search box
     * @return true if found in the dropdown options, false otherwise
     */
    protected boolean isOptionPresentInDropDown(WebElement element, String expectedOption, boolean requireSearchBox) {
        return isOptionPresentInDropDown(element, expectedOption, requireSearchBox, true);
    }

    /**
     * Opens a mat-select dropdown, optionally requires the common dropdown search input
     * ({@code //input[@aria-label='dropdown search']}), enters the expected value, and checks
     * whether a matching option is displayed.
     *
     * @param element          mat-select element to open
     * @param expectedOption   option text to search and match (case-insensitive)
     * @param requireSearchBox true to wait for and require the common dropdown search box
     * @param closeDropdown    true to close the dropdown overlay after checking, false to leave it open
     * @return true if found in the dropdown options, false otherwise
     */
    protected boolean isOptionPresentInDropDown(WebElement element, String expectedOption, boolean requireSearchBox,
            boolean closeDropdown) {
        waitForLoaderToDisappear();
        waitUtils.waitForElementToBeClickable(element);
        click(element);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class,'mat-select-panel') or contains(@class,'cdk-overlay-pane')]")));
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.presenceOfElementLocated(By.xpath("//mat-option")));
        } catch (Exception ignored) {
            // Dropdown panel opened with no options
        }

        String rawSearchText = expectedOption == null ? "" : expectedOption.trim();
        By searchBoxLocator = By.xpath(
                "//div[contains(@class,'cdk-overlay-pane')]//input[@aria-label='dropdown search']");
        WebElement searchInput = null;
        if (requireSearchBox) {
            searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(searchBoxLocator));
        } else {
            List<WebElement> filters = driver.findElements(searchBoxLocator);
            if (!filters.isEmpty() && filters.get(0).isDisplayed()) {
                searchInput = filters.get(0);
            }
        }

        if (searchInput != null && !rawSearchText.isEmpty()) {
            click(searchInput);
            searchInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
            searchInput.sendKeys(rawSearchText);
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        String target = rawSearchText.replaceAll("\\s*-\\s*", "-");
        boolean isFound = false;
        for (WebElement option : driver.findElements(By.xpath("//mat-option"))) {
            String text = option.getText().trim().replaceAll("\\s*-\\s*", "-");
            if (!text.isEmpty() && text.equalsIgnoreCase(target)) {
                isFound = true;
                break;
            }
        }

        if (closeDropdown) {
            try {
                driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
                try {
                    new WebDriverWait(driver, Duration.ofSeconds(1))
                            .until(ExpectedConditions.invisibilityOfElementLocated(
                                    By.xpath("//div[contains(@class,'mat-select-panel')]")));
                } catch (Exception stillOpen) {
                    driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
                    new WebDriverWait(driver, Duration.ofSeconds(5))
                            .until(ExpectedConditions.invisibilityOfElementLocated(
                                    By.xpath("//div[contains(@class,'mat-select-panel')]")));
                }
            } catch (Exception ignored) {
                // Proceed if overlay closed immediately
            }
        }
        return isFound;
    }

    // --------------- Save As Popo-up Handling : Start ---------------//
    public void handleSaveAsPopup() {
        try {
            Thread.sleep(2000); // Wait for the Save As dialog to appear
            Robot robot = new Robot();
            robot.keyPress(KeyEvent.VK_ENTER);
            robot.keyRelease(KeyEvent.VK_ENTER);
            System.out.println("Save As dialog confirmed using Robot class (pressed ENTER key).");
            Thread.sleep(3000); // Wait for download to complete
        } catch (Exception e) {
            System.out.println("Failed to handle Save As popup using Robot: " + e.getMessage());
        }
    }

    // --------------- Save As Popo-up Handling : Start ---------------//
    // --------------- Read Notifiction : Start ---------------//
    @FindBy(xpath = "//span[@data-notify='message']")
    private WebElement notification;

    public String getNotificationMessage() {
        waitUtils.waitForVisibility(notification);
        return getText(notification);
    }

    public void closeNotification() {
        try {
            WebElement closeBtn = driver
                    .findElement(By.xpath("//button[@data-notify='dismiss' or contains(@class,'close')]"));
            click(closeBtn);
            waitUtils.waitForInvisibility(notification);
        } catch (Exception e) {
            System.out.println("Notification close button error: " + e.getMessage());
        }
    }
    // --------------- Read Notifiction : End ---------------//

    // --------------- Remarks and Authentication : Start ---------------//
    @FindBy(xpath = ("//textarea[@id='remarks']"))
    WebElement Remarks;

    @FindBy(xpath = ("//button[@id='submitRemark']"))
    WebElement OK;

    // ----- Old Reeclient UI-------
    // @FindBy(xpath = ("//h4[@class='card-title']"))
    // WebElement RemarksTitle;

    // ----- New Reeclient UI-------
    @FindBy(xpath = ("//h4[.//span[contains(normalize-space(), 'Remarks')]]"))
    WebElement RemarksTitle;

    protected void RemarkandOK(WebDriver driver, String Remark) throws InterruptedException {
        this.driver = driver;
        waitForLoaderToDisappear();
        Thread.sleep(1000);
        PageFactory.initElements(driver, this);

        for (int i = 0; i < 5; i++) {
            try {
                PageFactory.initElements(driver, this);
                WebElement visibleOk = waitUtils.waitForVisibility(OK);
                if (visibleOk != null && visibleOk.isDisplayed()) {
                    break;
                }
            } catch (Exception e) {
                System.out.println(
                        "RemarkandOK: Waiting for OK button, attempt " + (i + 1) + " failed: " + e.getMessage());
                Thread.sleep(500);
            }
        }

        for (int i = 0; i < 5; i++) {
            try {
                PageFactory.initElements(driver, this);
                WebElement visibleTitle = waitUtils.waitForVisibility(RemarksTitle);
                if (visibleTitle != null && visibleTitle.isDisplayed()) {
                    break;
                }
            } catch (Exception e) {
                System.out.println(
                        "RemarkandOK: Waiting for RemarksTitle, attempt " + (i + 1) + " failed: " +
                                e.getMessage());
                Thread.sleep(500);
            }
        }

        for (int i = 0; i < 5; i++) {
            try {
                PageFactory.initElements(driver, this);
                type(Remarks, Remark);
                break;
            } catch (Exception e) {
                System.out.println("RemarkandOK: Typing remark, attempt " + (i + 1) + " failed: " + e.getMessage());
                Thread.sleep(500);
            }
        }

        Thread.sleep(2000);

        for (int i = 0; i < 5; i++) {
            try {
                PageFactory.initElements(driver, this);
                click(OK);
                break;
            } catch (Exception e) {
                System.out
                        .println("RemarkandOK: Clicking OK button, attempt " + (i + 1) + " failed: " + e.getMessage());
                Thread.sleep(500);
            }
        }

        Thread.sleep(1000);
    }
    // --------------- Remakrs and Authentication : End ---------------//

    // --------------- Scroll Logic : Start ---------------//
    protected void scrollToElement(WebElement element) {
        WebElement visibleElement = waitUtils.waitForVisibilityforscroll(element);
        if (visibleElement != null) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center'});", visibleElement);
        }
    }
    // --------------- Scroll Logic : End ---------------//

    public void clickWithRetry(By locator) throws Exception {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(60));
        for (int i = 0; i < 3; i++) {
            try {
                WebElement element = wait.until(
                        ExpectedConditions.elementToBeClickable(locator));
                element.click();
                return;
            } catch (StaleElementReferenceException e) {
                if (i == 2) {
                    throw e;
                }
                Thread.sleep(500);
            }
        }
    }

    // --------------- Date selection Logic : Start ---------------//

    public void setDateInput(WebElement inputElement, String dateStr) {
        if (dateStr == null || dateStr.isBlank()) {
            return;
        }

        LocalDate targetDate = parseDate(dateStr);
        String formattedDate = targetDate.format(DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH))
                .toUpperCase(Locale.ENGLISH);

        scrollToElement(inputElement);
        waitUtils.waitForVisibility(inputElement);
        setAngularInputValue(inputElement, formattedDate);
    }

    protected void setAngularInputValue(WebElement inputElement, String value) {
        ((JavascriptExecutor) driver).executeScript(
                "const input = arguments[0];"
                        + "const value = arguments[1];"
                        + "input.removeAttribute('readonly');"
                        + "input.focus();"
                        + "const setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;"
                        + "setter.call(input, value);"
                        + "input.dispatchEvent(new InputEvent('input', { bubbles: true, inputType: 'insertText', data: value }));"
                        + "input.dispatchEvent(new Event('change', { bubbles: true }));"
                        + "input.dispatchEvent(new KeyboardEvent('keyup', { bubbles: true, key: 'Enter' }));"
                        + "input.dispatchEvent(new Event('blur', { bubbles: true }));",
                inputElement,
                value);
    }

    private LocalDate parseDate(String dateStr) {
        String[] patterns = { "dd-MM-yyyy", "dd/MM/yyyy", "yyyy-MM-dd", "dd-MMM-yyyy", "d-M-yyyy" };
        for (String pattern : patterns) {
            try {
                return LocalDate.parse(dateStr.trim(), DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH));
            } catch (Exception ignored) {
            }
        }
        throw new IllegalArgumentException("Unable to parse date string: " + dateStr);
    }

    // --------------- Date selection Logic : End ---------------//

    /**
     * Restarts a system service by its name.
     * Supports Windows (using net stop and net start) and Unix-based OS (using
     * systemctl).
     *
     * @param serviceName The name of the service to restart
     */
    public void restartService(String serviceName) {
        String os = System.getProperty("os.name").toLowerCase();
        try {
            if (os.contains("win")) {
                System.out.println("Stopping Windows service: " + serviceName);
                executeCommand(new String[] { "cmd.exe", "/c", "net", "stop", serviceName });

                System.out.println("Starting Windows service: " + serviceName);
                executeCommand(new String[] { "cmd.exe", "/c", "net", "start", serviceName });
            } else if (os.contains("nix") || os.contains("nux") || os.contains("mac")) {
                System.out.println("Restarting Linux service: " + serviceName);
                executeCommand(new String[] { "sudo", "systemctl", "restart", serviceName });
            } else {
                throw new UnsupportedOperationException("Unsupported OS: " + os);
            }
            System.out.println("Successfully restarted service: " + serviceName);
            System.out.println("Waiting 10 seconds for web application startup after service start...");
            Thread.sleep(10000);
            waitForUrlToLoad();
        } catch (Exception e) {
            System.err.println("Failed to restart service: " + serviceName + ". Error: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to restart service: " + serviceName, e);
        }
    }

    private void waitForUrlToLoad() {
        String baseUrl = com.reetrak.automation.utilities.ConfigReader.get("base.url", "https://www.saucedemo.com/");
        if (baseUrl != null) {
            System.out.println("Waiting for application URL to be fully loaded and accessible: " + baseUrl);
            boolean accessible = false;
            long startTime = System.currentTimeMillis();
            long timeoutMillis = 300000; // 5 minutes timeout
            while (System.currentTimeMillis() - startTime < timeoutMillis) {
                try {
                    driver.get(baseUrl);
                    String readyState = (String) ((JavascriptExecutor) driver)
                            .executeScript("return document.readyState");
                    if ("complete".equalsIgnoreCase(readyState)) {
                        String title = driver.getTitle();
                        if (title != null && !title.toLowerCase().contains("error")
                                && !title.toLowerCase().contains("not found")
                                && !title.toLowerCase().contains("reached")) {
                            accessible = true;
                            break;
                        }
                    }
                } catch (Exception e) {
                    System.out.println("URL not accessible yet, retrying... (" + e.getMessage() + ")");
                }
                try {
                    Thread.sleep(3000); // Wait 3 seconds before next retry
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Interrupted while waiting for URL accessibility", ie);
                }
            }
            if (!accessible) {
                throw new RuntimeException("Application URL did not become accessible within timeout: " + baseUrl);
            }
            System.out.println("Application URL is now fully loaded and accessible.");
        }
    }

    private void executeCommand(String[] command) throws Exception {
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        Process process = builder.start();

        // Read command output to prevent hanging and log details
        try (java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("[ServiceManager] " + line);
            }
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new RuntimeException("Command failed with exit code: " + exitCode);
        }
    }

}
