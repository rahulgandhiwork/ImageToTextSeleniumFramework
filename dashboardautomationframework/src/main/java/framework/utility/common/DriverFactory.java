package framework.utility.common;

import com.aventstack.extentreports.ExtentTest;
import framework.utility.logs.LogFile;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.edgehtml.EdgeHtmlDriver;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class DriverFactory {

    public static final String IE = "ie";
    public static final String CHROME = "chrome";
    public static final String EDGE = "edge";
    public static WebDriver driver;
    private static ExtentTest pNode;
    private static Logger logger = LoggerFactory.getLogger(DriverFactory.class);

    public static DriverFactory init(ExtentTest t1) {
        pNode = t1;
        return new DriverFactory();
    }
    public static WebDriver createDriver(String url, String browser) throws IOException {
        if (driver != null) {
            return driver;
        }
        try {
            //Chrome Browser
            if (browser.equalsIgnoreCase(CHROME)) {

                System.setProperty("webdriver.chrome.driver", "drivers/chromedriver.exe");

                // options
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--kiosk");
                driver = new ChromeDriver(options);
                pNode.info("Opening URL : " + url);
                driver.get(url);
                Thread.sleep(5000);
            }
            else if (browser.equalsIgnoreCase(EDGE)){

                System.setProperty("webdriver.edge.driver","drivers/msedgedriver.exe");

                pNode.info("Opening URL : " + url);

                driver = new EdgeDriver();
                Dimension edgeSize = new Dimension(Integer.parseInt(jsonUtils.windowSize[0]),Integer.parseInt(jsonUtils.windowSize[1]));
                driver.manage().window().setSize(edgeSize);
                driver.get(url);
                Thread.sleep(5000);
            }
        } catch (Exception e) {
            pNode.info(e.getMessage());
            LogFile.writeLogFile(e.getMessage());
            Assertion.raiseExceptionAndContinue(e, pNode);
        }
        return driver;
    }

    public static String getCurrentTitle() {
        return driver.getTitle();
    }

    public static void closeDriver() {
        if (driver == null)
            return;

        driver.close();
        driver = null;
    }

    public static void quitDriver() {
        if (driver == null)
            return;

        driver.quit();
        driver = null;
    }

}
