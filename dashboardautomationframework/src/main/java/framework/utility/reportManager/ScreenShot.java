package framework.utility.reportManager;

import framework.utility.common.DriverFactory;
import framework.utility.common.jsonUtils;
import framework.utility.globalVars.GlobalData;
import framework.utility.logs.LogFile;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class ScreenShot {

    public static String captureScreen() {
        String fileName = System.currentTimeMillis() + ".png";
        try {
            File src = ((TakesScreenshot) DriverFactory.createDriver(jsonUtils.baseUrl, jsonUtils.browser)).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(src, new File(GlobalData.screenshotDir + "/" + fileName));
        } catch (Exception ex) {
            System.err.println(ex);
        }
        return GlobalData.screenshotPath + "/" + fileName;
    }

    public static String captureScreen(WebDriver driver) {
        String fileName = System.currentTimeMillis() + ".png";
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(src, new File(GlobalData.screenshotDir + "/" + fileName));
        } catch (Exception ex) {
            System.err.println(ex);
        }
        return GlobalData.screenshotPath + "/" + fileName;
    }

    public static String captureScreen(WebDriver driver, File outPutPath, int index) {
        String fileName = "TestCase_" + index + "_" + System.currentTimeMillis() + ".png";
        String workingFileName = "Working.png";
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(src, new File(outPutPath + "/" + fileName));
            FileUtils.copyFile(src, new File(outPutPath + "/" + workingFileName));
        } catch (Exception e) {
            LogFile.writeLogFile(e.getMessage());
        }
        return outPutPath + "/" + fileName;
    }

    public static String cropScreen(String coordinates, int index, File sheetOutDir, String displacement) {
        File outputFile = null;
        try {
            String fileName = "CropTestCase_" + index + "_" + System.currentTimeMillis() + ".png";
            BufferedImage originalImage = ImageIO.read(new File(sheetOutDir + "/Working.png"));

            String[] cropCoordinate = coordinates.split(",");
            String[] disp = displacement.split(",");

            BufferedImage cropImage = originalImage.getSubimage(Integer.parseInt(cropCoordinate[0]) + Integer.parseInt(disp[0]), Integer.parseInt(cropCoordinate[1]) + Integer.parseInt(disp[1]),
                    Integer.parseInt(cropCoordinate[2]) - (Integer.parseInt(cropCoordinate[0])) , Integer.parseInt(cropCoordinate[3]) -(Integer.parseInt(cropCoordinate[1]) ));
            LogFile.writeLogFile("Cropped Image Dimension: " + cropImage.getWidth() + "x" + cropImage.getHeight());

            outputFile = new File(sheetOutDir + "/" + fileName);
            ImageIO.write(cropImage, "png", outputFile);

            LogFile.writeLogFile("Image cropped successfully: " + outputFile.getPath());
        } catch (Exception e) {
            LogFile.writeLogFile(e.getMessage());
        }
        return outputFile.getPath();
    }

}
