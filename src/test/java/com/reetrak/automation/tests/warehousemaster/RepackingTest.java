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

        @Test(priority = 2, description = "Verify De-Aggregation functionality.")
        public void verifyDeaggregationFunctionality() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> repackingData = pageData(REPACKING_SHEET, "Repacking_TC_02");

                RepackingPage repackingPage = new RepackingPage(driver);
                String batchName = value(repackingData, "Batch Name");
                String validationError = repackingPage.validateBatchForRepacking(batchName);
                Assert.assertNull(validationError, validationError);
                String level = repackingPage.resolveDeaggregationLevel(
                                batchName, value(repackingData, "Batch Level", ""));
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

        @Test(priority = 3, description = "Verify validation when Re-Aggregating a child code into a parent code that already reached pack-size (inter_val).")
        public void verifyReaggregationExceedingPackSizeValidation() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> repackingData = pageData(REPACKING_SHEET, "Repacking_TC_03");

                RepackingPage repackingPage = new RepackingPage(driver);
                String batchName = value(repackingData, "Batch Name");
                String parentType = value(repackingData, "Parent Type", "Existing Parent Code");
                String validationError = repackingPage.validateBatchForRepacking(batchName);
                Assert.assertNull(validationError, validationError);
                String childLevel = repackingPage.resolveReaggregationChildLevel(
                                batchName, value(repackingData, "Batch Level", ""));
                String parentLevel = repackingPage.resolveReaggregationParentLevel(
                                batchName, value(repackingData, "Parent Level", ""));
                String fullParentCode = repackingPage.getFullParentCodeForReaggregation(
                                batchName, childLevel, parentLevel);

                LoginLogoutPage loginPage = new LoginLogoutPage(driver);
                loginPage.open(baseUrl);
                loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

                repackingPage.openRepacking();
                repackingPage.clickReaggregationTab();
                repackingPage.performReaggregation(
                                value(repackingData, "Line"),
                                batchName,
                                childLevel,
                                parentType,
                                fullParentCode,
                                value(repackingData, "Remarks", "Test : Reaggregation Pack Size Validation"));

                String actualMsg = repackingPage.getNotificationAndCloseSuccessDialog();
                String expectedMsg = repackingPage.getExpectedPackSizeValidationMessage(
                                batchName, childLevel, parentLevel, fullParentCode, 1);
                Assert.assertTrue(repackingPage.isRepackingPackSizeValidationMessage(actualMsg, expectedMsg),
                                "Expected pack-size validation message '" + expectedMsg
                                                + "', but received: " + actualMsg);
        }

        @Test(priority = 4, description = "Verify Re-Aggregation functionality with Existing Parent Code.")
        public void verifyReaggregationFunctionality() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> repackingData = pageData(REPACKING_SHEET, "Repacking_TC_04");

                RepackingPage repackingPage = new RepackingPage(driver);
                String batchName = value(repackingData, "Batch Name");
                String parentType = value(repackingData, "Parent Type");
                String validationError = repackingPage.validateBatchForRepacking(batchName);
                Assert.assertNull(validationError, validationError);
                String childLevel = repackingPage.resolveReaggregationChildLevel(
                                batchName, value(repackingData, "Batch Level", ""));
                String parentLevel = repackingPage.resolveReaggregationParentLevel(
                                batchName, value(repackingData, "Parent Level", ""));
                String parentCode = repackingPage.getReaggregationParentCode(batchName, parentLevel, parentType);

                LoginLogoutPage loginPage = new LoginLogoutPage(driver);
                loginPage.open(baseUrl);
                loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

                repackingPage.openRepacking();
                repackingPage.clickReaggregationTab();
                repackingPage.performReaggregation(
                                value(repackingData, "Line"),
                                batchName,
                                childLevel,
                                parentType,
                                parentCode,
                                value(repackingData, "Remarks", "Test : Reaggregation Completed"));

                String actualMsg = repackingPage.getNotificationAndCloseSuccessDialog();
                String expectedMsg = value(repackingData, "Expected Message or Title");
                Assert.assertTrue(repackingPage.isRepackingSuccessMessage(actualMsg, expectedMsg),
                                "Reaggregation failed! Expected success message matching '" + expectedMsg
                                                + "', but received: " + actualMsg);
        }
}
