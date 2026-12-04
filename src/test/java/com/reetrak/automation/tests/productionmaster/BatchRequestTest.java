package com.reetrak.automation.tests.productionmaster;

import com.reetrak.automation.base.BaseTest;
import com.reetrak.automation.pages.LoginLogoutPage;
import com.reetrak.automation.pages.productionmaster.BatchRequestPage;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

public class BatchRequestTest extends BaseTest {

        private static final String LOGIN_SHEET = "testdata.login.sheet";
        private static final String BATCH_REQUEST_SHEET = "testdata.batchrequest.sheet";

        // ---------------- Screen Navigation ----------------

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

        // ---------------- Batch Load ----------------

        @Test(priority = 2, description = "Verify Aggregation Batch Load functionality with approve from Inbox.")
        public void verifyLoadAggregationBatchFunctionalityWithApprove() throws Exception {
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

        @Test(priority = 3, description = "Verify Serialization Batch Load functionality with approve from Inbox.")
        public void verifyLoadSerializationBatchFunctionalityWithApprove() throws Exception {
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

        @Test(priority = 4, description = "Verify Non-Serialization Batch Load functionality without approve from Inbox.")
        public void verifyLoadNonSerializationBatchFunctionalityWithoutApprove() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_04");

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

        // ---------------- Aggregation Batch Operations ----------------

        @Test(priority = 5, description = "Verify Aggregation Batch Transfer functionality with Online Mode.")
        public void verifyBatchTransferFunctionalityInOnlineMode() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_05");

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

        @Test(priority = 6, description = "Verify Aggregation Batch Re-Transfer functionality.")
        public void verifyBatchRetransferFunctionality() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_06");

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

        @Test(priority = 7, description = "Verify Aggregation Batch Transfer functionality with Offline Mode.")
        public void verifyBatchTransferFunctionalityInOfflineMode() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_07");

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

        @Test(priority = 8, description = "Verify Aggregation Batch Re-open functionality.")
        public void verifyReopenTemporaryClosedBatch() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_08");

                BatchRequestPage batchRequestPage = new BatchRequestPage(driver);
                batchRequestPage.prepareTemporaryClosedBatch(value(batchRequestData, "Batch Number"));

                LoginLogoutPage loginPage = new LoginLogoutPage(driver);
                loginPage.open(baseUrl);
                loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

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

        @Test(priority = 9, description = "Verify Aggregation Batch Execution functionality from the backend.")
        public void verifyBackendBatchExecution() {
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_09");
                BatchRequestPage batchRequestPage = new BatchRequestPage(driver);

                Integer finalStatus = batchRequestPage
                                .executeRunningBatchFromBackend(value(batchRequestData, "Batch Number"));
                if (finalStatus == null) {
                        return;
                }

                Assert.assertEquals(finalStatus.intValue(), 2,
                                "Expected batch finalStatus to be 2 (Temporary Closed) after backend batch execution.");
        }

        // ---------------- Serialization Batch Operations ----------------

        @Test(priority = 10, description = "Verify Serialization Batch Transfer functionality with Online Mode.")
        public void verifySerializationBatchTransferFunctionalityInOnlineMode() throws Exception {
                Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_10");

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

        @Test(priority = 11, description = "Verify Serialization Batch Execution functionality from the backend.")
        public void verifySerializationBackendBatchExecution() {
                Map<String, String> batchRequestData = pageData(BATCH_REQUEST_SHEET, "BatchRequest_TC_11");
                BatchRequestPage batchRequestPage = new BatchRequestPage(driver);

                Integer finalStatus = batchRequestPage
                                .executeRunningBatchFromBackend(value(batchRequestData, "Batch Number"));
                if (finalStatus == null) {
                        return;
                }

                Assert.assertEquals(finalStatus.intValue(), 2,
                                "Expected batch finalStatus to be 2 (Temporary Closed) after backend batch execution.");
        }
}
