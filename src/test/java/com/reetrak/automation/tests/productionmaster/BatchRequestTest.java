package com.reetrak.automation.tests.productionmaster;

import com.reetrak.automation.base.BaseTest;
import com.reetrak.automation.pages.LoginLogoutPage;
import com.reetrak.automation.pages.productionmaster.BatchRequestPage;
import com.reetrak.automation.utilities.BatchRequestDatabaseUtils;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

public class BatchRequestTest extends BaseTest {

        private static final String LOGIN_SHEET = "testdata.login.sheet";
        private static final String BATCH_REQUEST_SHEET = "testdata.batchrequest.sheet";

        @Test(priority = 1, description = "Verify that the Batch Request screen opens successfully.")
        public void verifyBatchRequestMenuOpens() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_01");

                LoginLogoutPage loginPage = new LoginLogoutPage(driver);
                loginPage.open(baseUrl);
                loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

                BatchRequestPage batchRequestPage = new BatchRequestPage(driver);
                batchRequestPage.openBatchRequest();
                Assert.assertEquals(batchRequestPage.getBatchRequestPageName(),
                                value(batchRequestData, "Expected Message or Title"));
        }

        @Test(priority = 2, description = "Verify Batch Load functionality with approve from Inbox.")
        public void verifyLoadBatchFunctionalityWithApprove() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_02");

                LoginLogoutPage loginPage = new LoginLogoutPage(driver);
                loginPage.open(baseUrl);
                loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

                BatchRequestPage batchRequestPage = new BatchRequestPage(driver);
                batchRequestPage.openBatchRequest();

                batchRequestPage.loadBatchAndSave(
                                value(batchRequestData, "PO Number"),
                                value(batchRequestData, "Hierarchy Name", ""),
                                value(batchRequestData, "Remarks", "ok"),
                                batchRequestData);

                Assert.assertEquals(batchRequestPage.getNotificationMessage(),
                                batchRequestPage.expectedMessage(batchRequestData));
        }

        @Test(priority = 3, description = "Verify Batch Load functionality without approve from Inbox.")
        public void verifyLoadBatchFunctionalityWithoutApprove() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_03");

                LoginLogoutPage loginPage = new LoginLogoutPage(driver);
                loginPage.open(baseUrl);
                loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

                BatchRequestPage batchRequestPage = new BatchRequestPage(driver);
                batchRequestPage.openBatchRequest();

                batchRequestPage.loadBatchAndSave(
                                value(batchRequestData, "PO Number"),
                                value(batchRequestData, "Hierarchy Name", ""),
                                value(batchRequestData, "Remarks", "ok"),
                                batchRequestData);

                Assert.assertEquals(batchRequestPage.getNotificationMessage(),
                                batchRequestPage.expectedMessage(batchRequestData));
        }

        @Test(priority = 4, description = "Verify Batch Transfer functionality with Online Mode.")
        public void verifyBatchTransferFunctionalityInOnlineMode() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_04");

                LoginLogoutPage loginPage = new LoginLogoutPage(driver);
                loginPage.open(baseUrl);
                loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

                BatchRequestPage batchRequestPage = new BatchRequestPage(driver);
                batchRequestPage.openBatchRequest();

                batchRequestPage.transferBatch(
                                value(batchRequestData, "PO Number"),
                                value(batchRequestData, "Mode", ""),
                                value(batchRequestData, "Line", ""),
                                value(batchRequestData, "Confirmation Message 1", "Transfer batch"),
                                value(batchRequestData, "Remarks", "ok"));

                Assert.assertEquals(batchRequestPage.getNotificationMessage(),
                                value(batchRequestData, "Expected Message or Title"));
        }

        @Test(priority = 5, description = "Verify Batch Re-Transfer Functionality.")
        public void verifyBatchRetransferFunctionality() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_05");

                LoginLogoutPage loginPage = new LoginLogoutPage(driver);
                loginPage.open(baseUrl);
                loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

                BatchRequestPage batchRequestPage = new BatchRequestPage(driver);
                batchRequestPage.openBatchRequest();

                batchRequestPage.retransferRunningBatch(
                                value(batchRequestData, "PO Number"),
                                value(batchRequestData, "Batch Status", "Running"),
                                value(batchRequestData, "Line", ""),
                                value(batchRequestData, "Mode", ""),
                                value(batchRequestData, "Confirmation Message 1",
                                                "Are you sure want to re-transfer Lot Number"),
                                "Are you sure want to re-transfer batch :",
                                value(batchRequestData, "Remarks", "ok"));

                Assert.assertEquals(batchRequestPage.getNotificationMessage(),
                                value(batchRequestData, "Expected Message or Title"));
        }

        @Test(priority = 6, description = "Verify Batch Transfer functionality with Offline Mode.")
        public void verifyBatchTransferFunctionalityInOfflineMode() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_06");

                LoginLogoutPage loginPage = new LoginLogoutPage(driver);
                loginPage.open(baseUrl);
                loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

                BatchRequestPage batchRequestPage = new BatchRequestPage(driver);
                batchRequestPage.openBatchRequest();

                batchRequestPage.transferBatch(
                                value(batchRequestData, "PO Number"),
                                value(batchRequestData, "Mode", ""),
                                value(batchRequestData, "Line", ""),
                                value(batchRequestData, "Confirmation Message 1", "Transfer batch"),
                                value(batchRequestData, "Remarks", "ok"));

                Assert.assertEquals(batchRequestPage.getNotificationMessage(),
                                value(batchRequestData, "Expected Message or Title"));
        }

        @Test(priority = 7, description = "Verify Batch Re-open functionality.")
        public void verifyReopenTemporaryClosedBatch() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_07");

                BatchRequestDatabaseUtils.temporaryCloseBatchByName(value(batchRequestData, "Batch Number"));

                LoginLogoutPage loginPage = new LoginLogoutPage(driver);
                loginPage.open(baseUrl);
                loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

                BatchRequestPage batchRequestPage = new BatchRequestPage(driver);
                batchRequestPage.openBatchRequest();

                batchRequestPage.reopenTemporaryClosedBatch(
                                value(batchRequestData, "PO Number"),
                                value(batchRequestData, "Batch Status", "Temporary Closed"),
                                value(batchRequestData, "Mode", ""),
                                value(batchRequestData, "Line", ""),
                                value(batchRequestData, "Remarks", "Reopen batch"));

                Assert.assertEquals(batchRequestPage.getNotificationMessage(),
                                value(batchRequestData, "Expected Message or Title"));
        }
}
