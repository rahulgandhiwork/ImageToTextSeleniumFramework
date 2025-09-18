package framework.utility.common;


import com.aventstack.extentreports.ExtentTest;
import framework.utility.globalConst.FilePath;
import framework.utility.globalVars.GlobalData;
import framework.utility.logs.LogFile;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;


public class jsonUtils {
    public static String[] testCaseToRun,
            navigation,
            sheets,
            windowSize;
    public static ArrayList<Integer> testCases;
    public static String captureImageOnly = "",
            testFile = "",
            testFileDir = "",
            userName = "",
            passWord = "",
            baseUrl = "",
            filter = "",
            dbServerURL = "",
            dbServerUid = "",
            dbServerPwd = "",
            productName = "",
            brandName = "",
            userType = "",
            workBookSheet = "",
            browser = "",
            displacement = "",
            aws_access_key_id = "",
            aws_secret_access_key = "",
            region_name = "",
            sqlTestData = "";
    public static File finalResultDir;
    private static ExtentTest pNode;

    public static jsonUtils init(ExtentTest t1) throws Exception {
        pNode = t1;
        return new jsonUtils();
    }

    public static void brandNameReader(String jsonFileName) throws Exception {
        try {
            Object parsingObject = new JSONParser().parse(new FileReader(jsonFileName));
            JSONObject configList = (JSONObject) parsingObject;
            productName = (String) configList.get("productName");
            brandName = (String) configList.get("brandName");
            userType = (String) configList.get("userType");
        }catch (Exception e) {
            Assertion.raiseExceptionAndStop(e, pNode);
        }
    }
    public static void mainJsonReader(String jsonFileName) throws IOException {
        try {
            //LogFile Creation
            LogFile.createLogFile();
            pNode.info("Verifying Pre-Requisites");
            Object parsingObject = new JSONParser().parse(new FileReader(jsonFileName));

            JSONObject configList = (JSONObject) parsingObject;

            pNode.info("Processing Config File" + jsonFileName);
            testCases = new ArrayList<Integer>();
            // testcases to execute from,to
            testCaseToRun = ((String) configList.get("testCaseToRun")).split(",");
            if (!testCaseToRun[0].equalsIgnoreCase("All")) {
                testCases.add(0, Integer.parseInt(testCaseToRun[0]));
                if (testCaseToRun.length > 1)
                    testCases.add(1, Integer.parseInt(testCaseToRun[1]));
                else
                    testCases.add(1, -1);
            } else {
                testCases.add(0, 1);
                testCases.add(1, -1);
            }

            captureImageOnly = ((String) configList.get("captureImageOnly")).toUpperCase();
            testFile = (String) configList.get("testCaseFile");
            pNode.info("Processing TestCase File" + testFile);

            finalResultDir = new File(GlobalData.reportDir + '/' + testFile.substring(0, testFile.lastIndexOf(".")));



            testFileDir = FilePath.dirTestData + productName + "\\" + brandName + "\\" + userType +"\\" + testFile;
            sqlTestData = FilePath.dirTestData + productName + "\\" + brandName + "\\" + userType + "\\SqlScripts";

            workBookSheet = (String) configList.get("workBookSheet");
            pNode.info("Sheet to verify in TestCase File" + workBookSheet);

            browser = (String) configList.get("browser");
            userName = (String) configList.get("userName");
            passWord = (String) configList.get("passWord");
            baseUrl = (String) configList.get("baseUrl");
            pNode.info("URL to login" + baseUrl);
            navigation = ((String) configList.get("navigation")).split(",");
            filter = (String) configList.get("filter");

            windowSize = ((String) configList.get("windowSize")).split(",");
            displacement = (String) configList.get("displacement");

            dbServerURL = (String) configList.get("serverURL");
            dbServerUid = (String) configList.get("serverUserName");
            dbServerPwd = (String) configList.get("serverPassword");

            aws_access_key_id = (String) configList.get("aws_access_key_id");
            aws_secret_access_key = (String) configList.get("aws_secret_access_key");
            region_name = (String) configList.get("region_name");


            if (!workBookSheet.equals("All"))
                sheets = ((String) configList.get("workBookSheet")).split(",");
            else
                sheets = null;


            if (!finalResultDir.exists()) {
                finalResultDir.mkdir();
            }
            pNode.info("Result Directory" + finalResultDir);

            LogFile.writeLogFile("Test Suite Path: " + testFileDir);

        } catch (Exception e) {
            pNode.fail("Config file does not exist or is not in required format");
            Assertion.raiseExceptionAndStop(e, pNode);
            LogFile.writeLogFile("Config file does not exist or is not in required format" + e.getMessage());
        }

    }
}

