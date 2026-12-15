package com.reetrak.automation.tests.report;

import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.reetrak.automation.base.BaseTest;
import com.reetrak.automation.pages.LoginLogoutPage;
import com.reetrak.automation.pages.report.RelationshipReportPage;

public class RelationshipReportTest extends BaseTest {

    private static final String LOGIN_SHEET = "testdata.login.sheet";
    private static final String RELATIONSHIP_REPORT_SHEET = "testdata.relationshipreport.sheet";

    @Test(priority = 1, description = "TC-1: Open Relationship Report screen and verify page title.")
    public void verifyRelationshipReportPageOpens() throws Exception {
        Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
        Map<String, String> testData = pageData(RELATIONSHIP_REPORT_SHEET, "RelationshipReport_TC_01");

        LoginLogoutPage loginPage = new LoginLogoutPage(driver);
        loginPage.open(baseUrl);
        loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

        RelationshipReportPage page = new RelationshipReportPage(driver);
        page.openRelationshipReport();

        Assert.assertEquals(page.getRelationshipReportPageName(), "Relationship Report");
    }

    @Test(priority = 2, description = "TC-2: Select the values as per attached image and click on generate button.")
    public void verifyReportGeneration() throws Exception {
        Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
        Map<String, String> poData = pageData("testdata.po.sheet", "POMaster_TC_04");
        Map<String, String> testData = pageData(RELATIONSHIP_REPORT_SHEET, "RelationshipReport_TC_02");

        String line = getAndSyncLineName(RELATIONSHIP_REPORT_SHEET, "RelationshipReport_TC_02");
        String batchLevel = value(testData, "Batch Level");
        String code = value(testData, "Code", "");
        String createdBatch = value(poData, "Batch Number");

        LoginLogoutPage loginPage = new LoginLogoutPage(driver);
        loginPage.open(baseUrl);
        loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

        RelationshipReportPage page = new RelationshipReportPage(driver);
        page.openRelationshipReport();

        page.selectLine(line);
        page.clickFilter();

        page.selectBatch(createdBatch);
        page.selectBatchLevel(batchLevel);
        page.setCode(code);

        page.clickGenerate();

        // Verify page still contains the Report master details
        Assert.assertEquals(page.getRelationshipReportPageName(), "Relationship Report");
    }

    @Test(priority = 3, description = "TC-3: Click on CSV button and select With Salable in Salable selection dropdown.")
    public void verifyCSVExportWithSalable() throws Exception {
        Map<String, String> loginData = pageData(LOGIN_SHEET, "Login-Logout_TC_04");
        Map<String, String> poData = pageData("testdata.po.sheet", "POMaster_TC_04");
        Map<String, String> testData = pageData(RELATIONSHIP_REPORT_SHEET, "RelationshipReport_TC_03");

        String line = getAndSyncLineName(RELATIONSHIP_REPORT_SHEET, "RelationshipReport_TC_03");
        String batchLevel = value(testData, "Batch Level");
        String code = value(testData, "Code", "");
        String salableSelection = value(testData, "Salable Selection");
        String createdBatch = value(poData, "Batch Number");

        LoginLogoutPage loginPage = new LoginLogoutPage(driver);
        loginPage.open(baseUrl);
        loginPage.loginAs(value(loginData, "username"), value(loginData, "password"));

        RelationshipReportPage page = new RelationshipReportPage(driver);
        page.openRelationshipReport();

        page.selectLine(line);
        page.clickFilter();

        page.selectBatch(createdBatch);
        page.selectBatchLevel(batchLevel);
        page.setCode(code);

        page.clickGenerate();

        page.clickCSV();
        page.selectSalableSelection(salableSelection);
        page.submitSalableSelection();
        page.handleSaveAsPopup();

        java.io.File reportFile = page.waitForDownloadAndMove(createdBatch);
        Assert.assertNotNull(reportFile,
                "Downloaded report file for batch '" + createdBatch
                        + "' was not found in workspace or home Downloads folder!");

        Assert.assertEquals(page.getRelationshipReportPageName(), "Relationship Report");
    }
}