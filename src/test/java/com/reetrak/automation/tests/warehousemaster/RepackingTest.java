package com.reetrak.automation.tests.warehousemaster;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.reetrak.automation.base.BaseTest;
import com.reetrak.automation.pages.LoginLogoutPage;
import com.reetrak.automation.pages.warehousemaster.RepackingPage;

public class RepackingTest extends BaseTest {

    private static final String LOGIN_SHEET = "testdata.login.sheet";
    private static final String REPACKING_SHEET = "testdata.repacking.sheet";

    @Test(priority = 1, description = "Navigate to Warehouse Master -> Repacking and verify page title.")
    public void verifyRepackingPageOpens() throws Exception {
        Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
        Map<String, String> repackingData = pageData(REPACKING_SHEET, "Repacking_TC_01");

        LoginLogoutPage loginPage = new LoginLogoutPage(driver);
        loginPage.open(baseUrl);
        loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

        RepackingPage repackingPage = new RepackingPage(driver);
        repackingPage.openRepacking();
        Assert.assertEquals(repackingPage.getRepackingPageName(),
                value(repackingData, "Expected Message or Title"));
    }

    @Test(priority = 2, description = "Verify De-Aggregation functionality by selecting Line, Batch, Level and parent code from DB.")
    public void verifyDeaggregationFunctionality() throws Exception {
        Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
        Map<String, String> repackingData = pageData(REPACKING_SHEET, "Repacking_TC_02");

        RepackingPage repackingPage = new RepackingPage(driver);
        String batchName = value(repackingData, "Batch Name");
        String level = value(repackingData, "Batch Level");
        String validationError = repackingPage.validateBatchForRepacking(batchName);
        Assert.assertNull(validationError, validationError);
        String parentCode = repackingPage.getRepackingParentCode(batchName, level);

        LoginLogoutPage loginPage = new LoginLogoutPage(driver);
        loginPage.open(baseUrl);
        loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

        repackingPage.openRepacking();
        repackingPage.clickDeaggregationTab();
        repackingPage.performDeaggregation(
                value(repackingData, "Line"),
                batchName,
                level,
                parentCode,
                value(repackingData, "Remarks", "Test : Deaggregation Completed"));

        String actualMsg = repackingPage.getNotificationAndCloseSuccessDialog();
        String expectedMsg = value(repackingData, "Expected Message or Title");
        Assert.assertTrue(repackingPage.isRepackingSuccessMessage(actualMsg, expectedMsg),
                "Deaggregation failed! Expected success message matching '" + expectedMsg
                        + "', but received: " + actualMsg);
    }

    @Test(priority = 3, description = "Verify Re-Aggregation functionality by selecting Line, Batch, Level, single child code, existing parent code from DB and Save.")
    public void verifyReaggregationFunctionality() throws Exception {
        Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
        Map<String, String> repackingData = pageData(REPACKING_SHEET, "Repacking_TC_03");

        RepackingPage repackingPage = new RepackingPage(driver);
        String batchName = value(repackingData, "Batch Name");
        String parentLevel = value(repackingData, "Parent Level");
        String validationError = repackingPage.validateBatchForRepacking(batchName);
        Assert.assertNull(validationError, validationError);
        String parentCode = repackingPage.getRepackingParentCode(batchName, parentLevel);

        LoginLogoutPage loginPage = new LoginLogoutPage(driver);
        loginPage.open(baseUrl);
        loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

        repackingPage.openRepacking();
        repackingPage.clickReaggregationTab();
        repackingPage.performReaggregation(
                value(repackingData, "Line"),
                batchName,
                value(repackingData, "Batch Level"),
                value(repackingData, "Parent Type", "Existing Parent Code"),
                parentCode,
                value(repackingData, "Remarks", "Test : Reaggregation Completed"));

        String actualMsg = repackingPage.getNotificationAndCloseSuccessDialog();
        String expectedMsg = value(repackingData, "Expected Message or Title");
        Assert.assertTrue(repackingPage.isRepackingSuccessMessage(actualMsg, expectedMsg),
                "Reaggregation failed! Expected success message matching '" + expectedMsg
                        + "', but received: " + actualMsg);
    }
}

