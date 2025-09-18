package framework.features.loginManagement;


import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.Markup;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import framework.utility.common.Assertion;
import framework.utility.common.jsonUtils;
import framework.utility.logs.LogFile;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;

public class Login {
    private static ExtentTest pNode;

    public static Login init(ExtentTest t1) throws Exception {
        pNode = t1;
        return new Login();
    }

    public static void setText(WebElement elem, String text, String elementName, WebDriverWait tWait) throws IOException {
        try {
            tWait.until(ExpectedConditions.elementToBeClickable(elem)).clear();
            elem.sendKeys(text);
            LogFile.writeLogFile("Set " + elementName + ":" + text);
        } catch (Exception e) {
            pNode.fail(e.getMessage());
            Assertion.raiseExceptionAndContinue(e, pNode);
        }
    }

    public static void clickOnElement(WebElement elem, String elementName, WebDriverWait tWait) throws IOException {
        try {
            tWait.until(ExpectedConditions.elementToBeClickable(elem));
            elem.click();
            LogFile.writeLogFile("Click on " + elementName);
        } catch (Exception e) {
            pNode.fail(e.getMessage());
            Assertion.raiseExceptionAndContinue(e, pNode);
        }
    }

    public void login(String userName, String passWord, WebDriver driver) throws IOException {
        Markup m = MarkupHelper.createLabel("Login as : " + userName, ExtentColor.BLUE);
        pNode.info(m);
        try {
            WebDriverWait wait = new WebDriverWait(driver, 12);
            //Set username
            LogFile.writeLogFile("Login as: " + userName);
            WebElement txtUserName = driver.findElement(By.id("Uid"));
            pNode.info("Entering Username");
            setText(txtUserName, userName, "UserName", wait);
            // Set password
            WebElement txtPassWord = driver.findElement(By.id("Pwd"));
            pNode.info("Entering Password");
            setText(txtPassWord, passWord, "Password", wait);
            // Click on submit
            WebElement btnSignIn = driver.findElement(By.cssSelector("[value='Login'][type='submit']"));
            pNode.info("Clicked Submit");
            clickOnElement(btnSignIn, "Sign In", wait);
            Thread.sleep(5000);
        } catch (Exception e) {
            pNode.fail(e.getMessage());
            Assertion.raiseExceptionAndContinue(e, pNode);
        }

    }

    public void navigation(String[] elementName, WebDriver driver) throws IOException {
        try {
            WebDriverWait wait = new WebDriverWait(driver, 12);
            WebElement elem;

            switch (jsonUtils.productName.toLowerCase()) {
                case "prism":
                    for (String navigate : elementName) {
                        if (navigate.equals("Shared Reports")) {
                            elem = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[contains(text(), '" + navigate + "')]/ancestor::a[1]")));
                        } else {
                            elem = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div//a[(./text()='" + navigate + "')]/ancestor::td/a[1]")));
                        }
                        clickOnElement(elem, navigate, wait);
                        Thread.sleep(1000);
                    }
                    break;

                case "apex":
                    for (String navigate : elementName) {
                        if (navigate.equals("Continue")) {
                            elem = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[value='Continue'][type='submit']")));
                        } else {
                            elem = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//img[contains(@src,'" + navigate + "')]")));
                        }
                        clickOnElement(elem, navigate, wait);
                        Thread.sleep(5000);
                    }
                    break;
            }

            Thread.sleep(30000);
            wait = new WebDriverWait(driver, 40);
            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(@style , 'display: none;')][@id = 'pageLoadingWaitBox']")));
        } catch (Exception e) {
            LogFile.writeLogFile(e.getMessage());
            Assertion.raiseExceptionAndStop(e, pNode);
        }
    }


}




