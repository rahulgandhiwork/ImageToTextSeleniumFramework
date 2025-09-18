package framework.features.actionManagement;


import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import framework.features.exportManagement.ExportEngine;
import framework.features.loginManagement.Login;
import framework.utility.common.Assertion;
import framework.utility.common.DriverFactory;
import framework.utility.common.jsonUtils;
import framework.utility.logs.LogFile;
import framework.utility.reportManager.ScreenShot;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.util.Dictionary;
import java.util.Hashtable;
import java.util.List;

public class ActionEngine {
    private static ExtentTest pNode;
    // private RepositoryParser parser;

    public static ActionEngine init(ExtentTest t1) {
        pNode = t1;
        return new ActionEngine();
    }

    public String dashBoardAction(WebDriver driver, String action, String displacement, int testCaseIndex, File sheetOutDir) throws Exception {
        StringBuilder imText = new StringBuilder();
        String xPath = "/html/body";
        boolean isToBack = false,
                noReset = false;
        try {
            if (jsonUtils.browser.equalsIgnoreCase(DriverFactory.EDGE)) {
                driver.manage().window().fullscreen();
            }
            Dimension wSize = driver.manage().window().getSize();
            LogFile.writeLogFile(("Window size: " + wSize));

            WebElement ce = driver.findElement(By.xpath(xPath));
            LogFile.writeLogFile(String.format("Element coordinates: %s %s %s", xPath, ce.getLocation(), ce.getSize()));

            Dictionary resetMove = new Hashtable();
            resetMove.put("x", 0);
            resetMove.put("y", -Math.round((wSize.height - 44) / 2) + 20);

            LogFile.writeLogFile("Actions to Perform : " + action);
            JSONParser parser = new JSONParser();
            JSONArray action_data = (JSONArray) parser.parse(action);
            int waitTime = 5000;
            for (Object ac : action_data) {
                if (jsonUtils.browser.equalsIgnoreCase(DriverFactory.EDGE)) {
                    driver.manage().window().fullscreen();
                }
                String offset = "", actionType, description = "";
                JSONObject actionObject = (JSONObject) ac;
                LogFile.writeLogFile("Performing action : " + actionObject.toString());
                actionType = (String) actionObject.get("type");
                if (actionObject.containsKey("Description")) {
                    description = (String) actionObject.get("Description");
                }
                if (actionObject.containsKey("offset")) {
                    offset = (String) actionObject.get("offset");
                }
                if (actionObject.containsKey("wait")) {
                    waitTime = Integer.parseInt((String) actionObject.get("wait")) * 1000;
                }
                try {
                    switch (actionType) {
                        case "Table":
                            /*Sample action [{"id":"1","type":"Table","Xpath":"//table[@class='abcd']/tbody/tr[2]",
                            "wait":"5"}] and also mention "Table" in coordinates column */
                            pNode.info(description);
                            xPath = (String) actionObject.get("Xpath");
                            WebElement te = driver.findElement(By.xpath(xPath));
                            LogFile.writeLogFile(String.format("Element coordinates: %s %s %s", xPath, te.getLocation(), te.getSize()));
                            imText.append(te.getText());
                            LogFile.writeLogFile(description);
                            break;
                        case "sendText":
                            /*Sample action [{"id":"1","type":"sendText","Xpath":"//div[@nm='account search box']",
                            "insertData" : "Hello", "wait":"5"}]*/
                            pNode.info(description);
                            xPath = (String) actionObject.get("Xpath");
                            WebElement se = driver.findElement(By.xpath(xPath));
                            WebDriverWait sendTextWait = new WebDriverWait(driver, 12);
                            Login.setText(se, ((String) actionObject.get("insertData")), "TextBox", sendTextWait);
                            Thread.sleep(waitTime);
                            LogFile.writeLogFile(description);
                            break;
                        case "Hover":
                            /*Sample action [{"id":"1","type":"Location","offset":"[{'x':'123','y':'231'}]","wait":"0"]
                            it moves cursor to offset but do not click*/
                            pNode.info(description);
                            if (!offset.equals("")) {
                                offset = offset.replace("'", "\"");
                                JSONArray offSetJson = (JSONArray) parser.parse(offset);
                                Dictionary newOff = new Hashtable();
                                JSONObject off = (JSONObject) offSetJson.get(0);
                                LogFile.writeLogFile("offset by: " + off.toString());
                                newOff.put("x", Integer.parseInt((String) off.get("x")) + Integer.parseInt(displacement.split(",")[0]));
                                newOff.put("y", Integer.parseInt((String) off.get("y")) + Integer.parseInt(displacement.split(",")[1]));
                                LogFile.writeLogFile("New Offset by" + newOff.toString());
                                int move_x = Math.round((Integer) newOff.get("x") - ce.getLocation().getX() - (ce.getSize().width) / 2);
                                int move_y = Math.round((Integer) newOff.get("y") - ce.getLocation().getY() - (ce.getSize().height) / 2);
                                LogFile.writeLogFile(String.format("Mouse Hover Element %s %s", move_x, move_y));
                                Actions actions = new Actions(driver);
                                actions.moveToElement(ce).moveByOffset(move_x, move_y).perform();
                                LogFile.writeLogFile(description);
                                Thread.sleep(waitTime);
                            }
                            break;
                        case "Location":
                        case "reset":
                            /*Sample action [{"id":"1","type":"Location","offset":"[{'x':'123','y':'231'}]",
                            "wait":"5"] click at
                            offset location and for reset clicks at offset after saving image*/
                            pNode.info(description);
                            if (!offset.equals("")) {
                                offset = offset.replace("'", "\"");
                                JSONArray offSetJson = (JSONArray) parser.parse(offset);
                                Dictionary newOff = new Hashtable();
                                for (Object offSetObject : offSetJson) {
                                    JSONObject off = (JSONObject) offSetObject;
                                    LogFile.writeLogFile("Offset by: " + off.toString());
                                    newOff.put("x", Integer.parseInt((String) off.get("x")) + Integer.parseInt(displacement.split(",")[0]));
                                    newOff.put("y", Integer.parseInt((String) off.get("y")) + Integer.parseInt(displacement.split(",")[1]));
                                    LogFile.writeLogFile("New Offset by" + newOff.toString());
                                    int move_x = Math.round((Integer) newOff.get("x") - ce.getLocation().getX() - (ce.getSize().width) / 2);
                                    int move_y = Math.round((Integer) newOff.get("y") - ce.getLocation().getY() - (ce.getSize().height) / 2);
                                    LogFile.writeLogFile(String.format("Move By : %s %s", move_x, move_y));
                                    if (!actionType.equals("reset")) {
                                        Actions actions = new Actions(driver);
                                        actions.moveToElement(ce).moveByOffset(move_x, move_y).click().perform();
                                        Thread.sleep(waitTime);
                                        LogFile.writeLogFile(description);
                                    } else {
                                        resetMove.put("x", move_x);
                                        resetMove.put("y", move_y);
                                    }
                                }
                            }
                            break;
                        case "back":
                            /*Sample action [{"id":"1","type":"back","wait":"5"] it moves back to original window*/
                            isToBack = true;
                            pNode.info(description);
                            LogFile.writeLogFile(description);
                            break;
                        case "continueToStay":
                            /*Sample action [{"id":"1","type":"continueToStay","wait":"5"]
                            it stays in current state or window*/
                            noReset = true;
                            pNode.info(description);
                            LogFile.writeLogFile(description);
                            break;
                        case "switchWindow":
                            /*Sample action[{"id":"1","type":"switchWindow","wait":"5"] it moves cursor to next window*/
                            pNode.info(description);
                            driver.switchTo().window(driver.getWindowHandles().iterator().next());
                            isToBack = true;
                            LogFile.writeLogFile(description);
                            break;
                        case "newWindow":
                            /*Sample action [{"id":"1","type":"newWindow","wait":"5"] it moves cursor to next window*/
                            Thread.sleep(waitTime);
                            pNode.info(description);
                            xPath = "/html/body";
                            ce = driver.findElement(By.xpath(xPath));
                            LogFile.writeLogFile(String.format("Element coordinates: %s %s %s", xPath, ce.getLocation(), ce.getSize()));
                            resetMove.put("x", 0);
                            resetMove.put("y", -Math.round((wSize.height - 44) / 2) + 20);
                            LogFile.writeLogFile(description);
                            break;
                        case "count":
                            /*Sample action [{"id":"1","type":"count","Xpath":"//table[//@class='abcd']/tbody/,
                            "tagName" : "tr","wait":"5"] it will take the count of tagName provided*/
                            pNode.info(description);
                            xPath = (String) actionObject.get("Xpath");
                            WebElement de = driver.findElement(By.xpath(xPath));
                            List<WebElement> totalCount = de.findElements(By.tagName((String) actionObject.get("tagName")));
                            imText.append(totalCount.size());
                            LogFile.writeLogFile(description);
                            break;
                        case "refresh":
                            pNode.info(description);
                            driver.navigate().refresh();
                            Thread.sleep(waitTime);
                            break;
                        case "export":
                            /*Sample action [{"id":"1","type":"export","exportFileName":"Export.xlsx",
                            "exportColumnToVerify": "Breadth","skipRows": "2",
                            "filterData": "Territories:Manchester|San Francisco","Description":"With Filter"}]
                            it will filter the data in export file and return the data of the column name provided
                            and also mention "Table" in coordinates column */
                            pNode.info(description);
                            String exportFileName = (String) actionObject.get("exportFileName");
                            String columnType =(String) actionObject.get("columnType");
                            String exportColumnToVerify = (String) actionObject.get("exportColumnToVerify");
                            ExportEngine.init(pNode);
                            imText.append(ExportEngine.processExportDataSet(exportFileName, columnType,exportColumnToVerify, actionObject));
                            break;
                        default:
                            /*Sample action [{"id":"1","type":"click","Xpath":"//div[@k='abcd']","wait":"5"]
                            it moves cursor to xpath and click*/
                            pNode.info(description);
                            xPath = (String) actionObject.get("Xpath");
                            WebElement le = driver.findElement(By.xpath(xPath));
                            WebDriverWait eleWait = new WebDriverWait(driver, 12);
                            Login.clickOnElement(le, "Driver Element", eleWait);
                            Thread.sleep(waitTime);
                            LogFile.writeLogFile(description);
                            break;
                    }
                } catch (Exception e) {
                    LogFile.writeLogFile("Error Occurred" + e.getMessage());
                    isToBack = false;
                    pNode.fail(e.getMessage());
                    Assertion.raiseExceptionAndContinue(e, pNode);
                }
            }
            if (jsonUtils.browser.equalsIgnoreCase(DriverFactory.EDGE)) {
                driver.manage().window().fullscreen();
            }
            String workingImagePath = ScreenShot.captureScreen(driver, sheetOutDir, testCaseIndex);
            pNode.info("Working Image : ", MediaEntityBuilder.createScreenCaptureFromPath(workingImagePath).build());
            if (isToBack) {
                driver.navigate().back();
                Thread.sleep(waitTime);
                LogFile.writeLogFile("Back to main page");
                isToBack = false;
            } else if (noReset)
                ;
            else {
                LogFile.writeLogFile("Reset Move" + resetMove.toString());
                Actions actions = new Actions(driver);
                actions.moveToElement(ce).moveByOffset((Integer) resetMove.get("x"), (Integer) resetMove.get("y")).click().perform();
            }
        } catch (Exception e) {
            LogFile.writeLogFile("Error Occurred" + e.getMessage());
            pNode.fail(e.getMessage());
            Assertion.raiseExceptionAndContinue(e, pNode);
        }
        return imText.toString();
    }


}
