package com.reetrak.automation.pages.warehousemaster;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.reetrak.automation.pages.BasePage;
import com.reetrak.automation.utilities.DatabaseUtils;

public class RepackingPage extends BasePage {

    private static final By FIRST_CHILD_CODE_CHECKBOX = By.xpath(
            "(//*[normalize-space()='Click to view code(s)']/following::mat-checkbox[not(contains(.,'Select/Select All'))])[1]");

    private static String lastDeaggregationBatchName;
    private static String lastDeaggregationParentCode;

    @FindBy(xpath = "//*[@id='title-RTK_WAREHOUSE_MASTER']/p | //span[normalize-space()='Warehouse Master']")
    private WebElement warehouseMasterMenu;

    @FindBy(xpath = "//span[@class='sidebar-normal' and normalize-space()='Repacking'] | //span[normalize-space()='Repacking']")
    private WebElement repackingMenu;

    @FindBy(xpath = "//span[@style='text-transform: capitalize;' and normalize-space()='Repacking'] | //span[normalize-space()='Repacking']")
    private WebElement repackingPageName;

    @FindBy(xpath = "//div[contains(@class,'mat-tab-label') or contains(@class,'nav-link')]//div[normalize-space()='Deaggregation'] | //span[normalize-space()='Deaggregation']")
    private WebElement deaggregationTab;

    @FindBy(xpath = "//div[contains(@class,'mat-tab-label') or contains(@class,'nav-link')]//div[normalize-space()='Reaggregation'] | //span[normalize-space()='Reaggregation']")
    private WebElement reaggregationTab;

    @FindBy(xpath = "//mat-select[@id='LineId']")
    private WebElement selectLineSelect;

    @FindBy(xpath = "//button[normalize-space()='BATCH' or normalize-space()='Batch' or contains(., 'BATCH') or contains(., 'Batch')]")
    private WebElement batchButton;

    @FindBy(xpath = "//mat-select[@id='batchId']")
    private WebElement selectBatchSelect;

    @FindBy(xpath = "//mat-select[@id='selectLevel']")
    private WebElement selectLevelSelect;

    @FindBy(xpath = "//input[@id='parentCode']")
    private WebElement scanCodeInput;

    @FindBy(xpath = "//button[@id='codeList']")
    private WebElement confirmButton;

    @FindBy(xpath = "//mat-select[@id='parentCodeType']")
    private WebElement selectParentTypeSelect;

    @FindBy(xpath = "//input[@id='oldParentCode']")
    private WebElement parentCodeInput;

    @FindBy(xpath = "//button[normalize-space()='SAVE' or normalize-space()='Save' or contains(., 'SAVE') or contains(., 'Save')]")
    private WebElement saveButton;

    public RepackingPage(WebDriver driver) {
        super(driver);
    }

    public void openRepacking() {
        boolean isExpanded = false;
        try {
            isExpanded = repackingMenu.isDisplayed();
        } catch (Exception ignored) {
            isExpanded = false;
        }
        if (!isExpanded) {
            waitUtils.waitForVisibility(warehouseMasterMenu);
            scrollToElement(warehouseMasterMenu);
            click(warehouseMasterMenu);
        }
        waitUtils.waitForVisibility(repackingMenu);
        scrollToElement(repackingMenu);
        click(repackingMenu);
        waitUtils.waitForVisibility(repackingPageName);
    }

    public String getRepackingPageName() {
        return getText(repackingPageName);
    }

    public void clickDeaggregationTab() {
        waitUtils.waitForElementToBeClickable(deaggregationTab);
        scrollToElement(deaggregationTab);
        click(deaggregationTab);
        waitForSeconds(1);
    }

    public void clickReaggregationTab() {
        waitUtils.waitForElementToBeClickable(reaggregationTab);
        scrollToElement(reaggregationTab);
        click(reaggregationTab);
        waitForSeconds(1);
    }

    public void selectLine(String value) {
        if (value != null && !value.isBlank()) {
            selectFromDropDown(selectLineSelect, value);
        }
    }

    public void clickBatch() {
        waitUtils.waitForElementToBeClickable(batchButton);
        scrollToElement(batchButton);
        click(batchButton);
        waitForSeconds(2);
    }

    public void selectBatch(String batchNumber) {
        if (batchNumber != null && !batchNumber.isBlank()) {
            openDropdown(selectBatchSelect);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            try {
                WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath(
                                "//div[contains(@class,'cdk-overlay-pane')]//input[@aria-label='dropdown search' or @placeholder='Find Batch...' or contains(@placeholder,'Batch')] | //input[@placeholder='Find Batch...'] | (//div[contains(@class,'cdk-overlay-pane')]//input)[last()]")));
                click(searchInput);
                searchInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
                searchInput.sendKeys(batchNumber);
                waitForSeconds(1);
            } catch (Exception e) {
                System.out.println("Could not use search filter: " + e.getMessage());
            }
            WebElement option;
            try {
                option = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//mat-option//span[contains(normalize-space(), '" + batchNumber
                                + "')] | //mat-option[contains(normalize-space(), '" + batchNumber + "')]")));
            } catch (Exception e) {
                option = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//mat-option")));
            }
            click(option);
            waitForSeconds(1);
        }
    }

    public void selectLevel(String value) {
        if (value != null && !value.isBlank()) {
            selectFromDropDown(selectLevelSelect, value);
        }
    }

    public void enterScanCode(String code) {
        if (code != null && !code.isBlank()) {
            scrollToElement(scanCodeInput);
            type(scanCodeInput, code);
        }
    }

    public void selectParentType(String value) {
        if (value != null && !value.isBlank()) {
            selectFromDropDown(selectParentTypeSelect, value);
        }
    }

    public void enterParentCode(String code) {
        if (code != null && !code.isBlank()) {
            scrollToElement(parentCodeInput);
            type(parentCodeInput, code);
        }
    }

    public void clickConfirm() {
        waitUtils.waitForElementToBeClickable(confirmButton);
        scrollToElement(confirmButton);
        click(confirmButton);
        waitForSeconds(2);
    }

    public void clickSave() throws InterruptedException {
        waitUtils.waitForElementToBeClickable(saveButton);
        scrollToElement(saveButton);
        click(saveButton);
        waitForSeconds(1);
    }

    public void handleSaveConfirmation(String remarks) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            try {
                WebElement confirmOkBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath(
                                "//mat-dialog-container[.//*[contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'verify code detail')]]//button[normalize-space()='OK' or normalize-space()='Ok' or @id='ok']"
                                        + " | //*[@id='ok'] | //button[@id='ok']"
                                        + " | //button[contains(normalize-space(),'OK') and not(@id='submitRemark')]")));
                click(confirmOkBtn);
                waitForSeconds(1);
            } catch (Exception e) {
                System.out.println("No confirmation OK button found/needed, proceeding: " + e.getMessage());
            }

            By remarksLocator = By.xpath(
                    "//textarea[@id='remarks' or @formcontrolname='remarks' or contains(@placeholder,'Remark')]"
                            + " | //input[@id='remarks' or @formcontrolname='remarks' or contains(@placeholder,'Remark')]"
                            + " | //mat-dialog-container//textarea"
                            + " | //textarea | //input[contains(@placeholder,'Remark')]");
            By notificationLocator = By.xpath("//span[@data-notify='message']");

            try {
                new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.or(
                        ExpectedConditions.visibilityOfElementLocated(remarksLocator),
                        ExpectedConditions.visibilityOfElementLocated(notificationLocator)));
            } catch (Exception ignored) {
                // Proceed to inspect remarks visibility directly
            }

            java.util.List<WebElement> remarksFields = driver.findElements(remarksLocator);
            if (!remarksFields.isEmpty() && remarksFields.get(0).isDisplayed()) {
                WebElement remarksField = remarksFields.get(0);
                remarksField.clear();
                remarksField.sendKeys(remarks);
                waitForSeconds(1);

                WebElement okBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[@id='submitRemark'] | "
                                + "//mat-dialog-container//button[contains(normalize-space(),'OK') or contains(normalize-space(),'Ok')] | "
                                + "//button[normalize-space()='OK' or normalize-space()='Ok' or contains(.,'OK') or contains(.,'Ok')]")));
                click(okBtn);
                waitForSeconds(1);
            }
        } catch (Exception e) {
            System.out.println("Could not handle save confirmation / remark: " + e.getMessage());
        }
    }

    public void clickClickToViewCodes() {
        if (!driver.findElements(FIRST_CHILD_CODE_CHECKBOX).isEmpty()) {
            return;
        }
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath(
                        "//span[normalize-space()='Click to view code(s)'] | //a[contains(text(),'Click to view code')] | //*[normalize-space()='Click to view code(s)']")));
        scrollToElement(link);
        click(link);
        waitForSeconds(1);
    }

    /**
     * Selects the first displayed child code checkbox in the Code List section
     * (excluding Select/Select All).
     */
    public void selectFirstChildCode() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement checkboxElement = wait
                .until(ExpectedConditions.visibilityOfElementLocated(FIRST_CHILD_CODE_CHECKBOX));
        scrollToElement(checkboxElement);
        wait.until(ExpectedConditions.elementToBeClickable(checkboxElement));

        String className = checkboxElement.getAttribute("class");
        String ariaChecked = checkboxElement.getAttribute("aria-checked");
        boolean isChecked = (className != null && className.contains("mat-checkbox-checked"))
                || "true".equalsIgnoreCase(ariaChecked);
        if (!isChecked) {
            click(checkboxElement);
        }
        waitForSeconds(1);
    }

    /**
     * Executes the complete De-Aggregation workflow: selects line, batch, level,
     * enters the parent code, confirms, scrolls to SAVE, selects a single child
     * code, and saves.
     */
    public void performDeaggregation(String line, String batchName, String level, String parentCode, String remarks)
            throws InterruptedException {
        lastDeaggregationBatchName = batchName;
        lastDeaggregationParentCode = parentCode;
        selectBatchContext(line, batchName, level);
        enterScanCode(parentCode);
        confirmScrollAndSelectFirstChildCode();
        clickSave();
        handleSaveConfirmation(remarks);
    }

    /**
     * Executes the complete Re-Aggregation workflow: selects line, batch, child
     * level,
     * confirms, scrolls to SAVE, selects a single child code, chooses parent type
     * (entering parent code only for Existing Parent Code), saves, and confirms
     * Verify Code Details.
     */
    public void performReaggregation(String line, String batchName, String level, String parentType,
            String parentCode, String remarks) throws InterruptedException {
        selectBatchContext(line, batchName, level);
        confirmScrollAndSelectFirstChildCode();
        selectParentType(parentType);
        if (parentType != null && parentType.trim().equalsIgnoreCase("Existing Parent Code")) {
            enterParentCode(parentCode);
        }
        clickSave();
        handleSaveConfirmation(remarks);
    }

    private void selectBatchContext(String line, String batchName, String level) {
        selectLine(line);
        clickBatch();
        selectBatch(batchName);
        selectLevel(level);
    }

    private void confirmScrollAndSelectFirstChildCode() {
        clickConfirm();
        By codeListHeader = By.xpath("//*[normalize-space()='Code List']");
        By popupDialog = By.xpath("//mat-dialog-container | //*[@id='ok']");
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(codeListHeader),
                    ExpectedConditions.visibilityOfElementLocated(popupDialog)));
        } catch (Exception ignored) {
            // Fall through to Code List check
        }
        if (driver.findElements(codeListHeader).isEmpty()) {
            clickDialogOk();
        }
        scrollToElement(saveButton);
        clickClickToViewCodes();
        selectFirstChildCode();
    }

    public void clickDialogOk() {
        String[] xpaths = {
                "//mat-dialog-container//*[normalize-space()='OK' or normalize-space()='Ok']",
                "//*[contains(@class,'dialog') or contains(@class,'modal')]//*[normalize-space()='OK' or normalize-space()='Ok']",
                "//button[normalize-space()='OK' or normalize-space()='Ok']",
                "//a[normalize-space()='OK' or normalize-space()='Ok']",
                "//*[normalize-space()='OK' or normalize-space()='Ok']"
        };
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        for (String xpath : xpaths) {
            try {
                WebElement okBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));
                click(okBtn);
                waitForSeconds(2);
                return;
            } catch (Exception ignored) {
                // Try next locator
            }
        }
    }

    public void clickLastButton() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement lastBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath(
                            "//button[normalize-space()='OK' or normalize-space()='Ok'] | //mat-dialog-container//button[normalize-space()='OK' or normalize-space()='Ok'] | //div[contains(@class,'dialog')]//button[normalize-space()='OK' or normalize-space()='Ok']")));
            click(lastBtn);
            waitForSeconds(1);
        } catch (Exception e) {
            System.out.println("No final success dialog OK button found to click.");
        }
    }

    private void openDropdown(WebElement dropdown) {
        scrollToElement(dropdown);
        waitUtils.waitForVisibility(dropdown);
        try {
            waitUtils.waitForElementToBeClickable(dropdown).click();
        } catch (Exception clickException) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dropdown);
        }
    }

    public void waitForSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Validates that the batch's associated product is Serialization with
     * Aggregation
     * (packagingtype = 1). Returns null when valid, or prints and returns the
     * validation error.
     */
    public String validateBatchForRepacking(String batchName) {
        String validationError = DatabaseUtils.validateSerializationWithAggregationBatch(batchName);
        if (validationError != null) {
            System.out.println(validationError);
        }
        return validationError;
    }

    /**
     * Resolves the De-Aggregation level name dynamically from batchlevel + leveldetail
     * when Excel leaves Batch Level blank.
     */
    public String resolveDeaggregationLevel(String batchName, String excelLevel) {
        if (excelLevel != null && !excelLevel.isBlank()) {
            return excelLevel.trim();
        }
        return DatabaseUtils.getDefaultDeaggregationLevelName(batchName);
    }

    /**
     * Resolves the Re-Aggregation child level name dynamically from batchlevel + leveldetail
     * when Excel leaves Batch Level blank.
     */
    public String resolveReaggregationChildLevel(String batchName, String excelLevel) {
        if (excelLevel != null && !excelLevel.isBlank()) {
            return excelLevel.trim();
        }
        return DatabaseUtils.getDefaultReaggregationChildLevelName(batchName);
    }

    /**
     * Resolves the Re-Aggregation parent level name dynamically from batchlevel + leveldetail
     * when Excel leaves Parent Level blank.
     */
    public String resolveReaggregationParentLevel(String batchName, String excelParentLevel) {
        if (excelParentLevel != null && !excelParentLevel.isBlank()) {
            return excelParentLevel.trim();
        }
        return DatabaseUtils.getDefaultReaggregationParentLevelName(batchName);
    }

    /**
     * Fetches the Repacking parent code from the database for the given batch and
     * level.
     */
    public String getRepackingParentCode(String batchName, String level) {
        String parentCode = DatabaseUtils.getRepackingParentCode(batchName, level);
        lastDeaggregationBatchName = batchName;
        lastDeaggregationParentCode = parentCode;
        return parentCode;
    }

    /**
     * Resolves the parent code for Re-Aggregation when Parent Type is "Existing
     * Parent Code",
     * reusing the parent code fetched during De-Aggregation for the same batch (or
     * querying DB
     * if run standalone). Returns null when Parent Type is "New Parent Code".
     */
    public String getReaggregationParentCode(String batchName, String parentLevel, String parentType) {
        if (parentType == null || !parentType.trim().equalsIgnoreCase("Existing Parent Code")) {
            return null;
        }
        if (batchName != null && batchName.equalsIgnoreCase(lastDeaggregationBatchName)
                && lastDeaggregationParentCode != null && !lastDeaggregationParentCode.isBlank()) {
            return lastDeaggregationParentCode;
        }
        return DatabaseUtils.getRepackingParentCode(batchName, parentLevel);
    }

    /**
     * Fetches a full parent code (already containing >= inter_val children) for pack-size
     * negative validation in Re-Aggregation.
     */
    public String getFullParentCodeForReaggregation(String batchName, String childLevel, String parentLevel) {
        return DatabaseUtils.getFullParentCodeForBatch(batchName, childLevel, parentLevel);
    }

    /**
     * Builds the expected pack-size validation message from DB parent qty, selected
     * child count, and batchlevel inter_val.
     */
    public String getExpectedPackSizeValidationMessage(String batchName, String childLevel, String parentLevel,
            String parentCode, int requestedChildCount) {
        return DatabaseUtils.buildPackSizeValidationMessage(
                batchName, childLevel, parentLevel, parentCode, requestedChildCount);
    }

    /**
     * Reads the notification toast message and closes any final confirmation
     * dialog.
     */
    public String getNotificationAndCloseSuccessDialog() {
        String actualMsg = getNotificationMessage();
        clickLastButton();
        return actualMsg;
    }

    /**
     * Checks whether the notification message matches the expected text or standard
     * success keywords.
     */
    public boolean isRepackingSuccessMessage(String actualMsg, String expectedMsg) {
        if (actualMsg == null) {
            return false;
        }
        String msgLower = actualMsg.toLowerCase();
        String expectedLower = expectedMsg == null ? "" : expectedMsg.toLowerCase();
        return (!expectedLower.isEmpty() && msgLower.contains(expectedLower))
                || msgLower.contains("successfully")
                || msgLower.contains("success")
                || msgLower.contains("completed")
                || msgLower.contains("done");
    }

    /**
     * Verifies that Re-Aggregation returned the exact pack-size validation message
     * (normalizing line breaks and extra whitespace).
     */
    public boolean isRepackingPackSizeValidationMessage(String actualMsg, String expectedMsg) {
        if (actualMsg == null || actualMsg.isBlank() || expectedMsg == null || expectedMsg.isBlank()) {
            return false;
        }
        String normalizedActual = actualMsg.replaceAll("\\s+", " ").trim();
        String normalizedExpected = expectedMsg.replaceAll("\\s+", " ").trim();
        return normalizedActual.equalsIgnoreCase(normalizedExpected);
    }
}
