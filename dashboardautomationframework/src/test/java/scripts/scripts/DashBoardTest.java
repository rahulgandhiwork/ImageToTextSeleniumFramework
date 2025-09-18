package scripts.scripts;

import com.aventstack.extentreports.ExtentTest;
import framework.features.dbManagement.DataBaseEngine;
import framework.utility.common.Assertion;
import framework.utility.common.jsonUtils;
import framework.utility.globalConst.FilePath;
import framework.utility.logs.LogFile;
import org.testng.annotations.*;
import scripts.TestInit;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

public class DashBoardTest extends TestInit {
    public static Connection connect = null;
    public static ExtentTest dbNode = null;
    public static ExtentTest parentNode = null;
    public static ExtentTest childNode = null;

    @BeforeClass(alwaysRun = true)
    public static void verifyConnection() throws Exception {


        dbNode = extent.createTest("Pre-Requisites", "Verify and Log Pre Requisites");
        //Load pre-Requisites from config file
        jsonUtils.init(dbNode);
        jsonUtils.mainJsonReader(FilePath.configFileName);
        dbNode.info("Config file processed successfully");
        if (jsonUtils.captureImageOnly.equalsIgnoreCase("No"))
            //Try connecting to Database
            connect = DataBaseEngine.init(dbNode).dataBaseConnection();

    }

    @AfterClass(alwaysRun = true)
    public static void closeConnection() throws SQLException {
        // close connection
        if (connect != null)
            connect.close();
        dbNode.info("Connection closed");
    }

    @AfterMethod(alwaysRun = true)
    public static void closeResultSet() {
        //close SQL statement and file
        DataBaseEngine.closeVariables();
    }

    @Test(priority = 1)
    public void DashBoardTest() throws IOException {
        try {
            ExcelUtils.readTestScenarios(dbNode);

            LogFile.writeLogFile("Automation Testing Completed");
        } catch (Exception e) {
            LogFile.writeLogFile("Automation Failed");
            Assertion.raiseExceptionAndStop(e,dbNode);
        }
        Assertion.finalizeSoftAsserts();
    }
}
