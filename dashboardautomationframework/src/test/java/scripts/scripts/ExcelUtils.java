package scripts.scripts;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import framework.features.AWSRekognition.ImageToTextEngine;
import framework.features.actionManagement.ActionEngine;
import framework.features.dbManagement.DataBaseEngine;
import framework.features.loginManagement.Login;
import framework.utility.common.Assertion;
import framework.utility.common.DriverFactory;
import framework.utility.common.jsonUtils;
import framework.utility.globalConst.FilePath;
import framework.utility.logs.LogFile;
import framework.utility.reportManager.ScreenShot;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.NumberToTextConverter;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import scripts.TestInit;

import java.io.*;

public class ExcelUtils extends TestInit {

    public static XSSFSheet ExcelWSheet;
    public static XSSFWorkbook ExcelWBook;
    public static XSSFCell Cell;
    public static WebDriver myDriver;
    // private RepositoryParser parser;


    public static Object[][] getData(String FilePath, String SheetName) throws Exception {
        String[][] tabArray = null;

        try {
            FileInputStream ExcelFile = new FileInputStream(FilePath);

            // Access the required test data sheet

            ExcelWBook = new XSSFWorkbook(ExcelFile);
            ExcelWSheet = ExcelWBook.getSheet(SheetName);

            int startRow = 1;
            int startCol = 0;
            int ci, cj;
            int totalRows = ExcelWSheet.getLastRowNum();

            //can write a function as well to get Column count
            Row r = ExcelWSheet.getRow(1);

            int totalCols = r.getLastCellNum();
            tabArray = new String[totalRows][totalCols];
            ci = 0;

            for (int i = startRow; i <= totalRows; i++, ci++) {
                cj = 0;

                for (int j = startCol; j < totalCols; j++, cj++) {
                    tabArray[ci][cj] = getCellData(i, j);
                    //System.out.println(tabArray[ci][cj]);
                }
            }
        } catch (FileNotFoundException e) {
            LogFile.writeLogFile("Could not FIND the Excel: " + FilePath);
            //e.printStackTrace();

        } catch (NullPointerException e) {
            LogFile.writeLogFile("Sheet: " + SheetName + " could not be found in Excel");
        }
        return (tabArray);
    }

    public static String getCellData(int RowNum, int ColNum) throws Exception {
        try {
            Cell = ExcelWSheet.getRow(RowNum).getCell(ColNum);
            //int dataType = Cell.getCellType();
            if (Cell.getCellType() == Cell.CELL_TYPE_STRING) {
                String CellData = Cell.getStringCellValue();
                return CellData;
                //return "";
            } else {
                String CellData = NumberToTextConverter.toText(Cell.getNumericCellValue());
                return CellData;
            }
        } catch (Exception e) {
            System.out.println(" " + e.getMessage());
            throw (e);
        }
    }


    public static void readTestScenarios(ExtentTest dbNode) throws Exception {
        String imgText = "", queryText = "";
        //WebDriver driver = null;
        int rowMin = 0, rowMax = 0;
        Workbook workbook = null;
        File sheetOutDir;
        try {
            FileInputStream inputStream = new FileInputStream(jsonUtils.testFileDir);
            workbook = new XSSFWorkbook(inputStream);
            dbNode.info("Test Case file loaded successfully");
            if (jsonUtils.sheets == null) {
                jsonUtils.sheets = new String[workbook.getNumberOfSheets()];
                for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                    jsonUtils.sheets[i] = workbook.getSheetName(i);
                }
            }
            LogFile.writeLogFile("Number of sheets in Workbook to Process : " + jsonUtils.sheets.length);
            dbNode.info("Number of sheets in Workbook to Process : " + jsonUtils.sheets.length);
            dbNode.info("Let's start Automation Suite");
            if (jsonUtils.sheets.length != 0) {
                for (String sheet : jsonUtils.sheets) {
                    DashBoardTest.parentNode = extent.createTest(sheet);
                    LogFile.writeLogFile("Processing sheet : " + sheet);
                    DashBoardTest.parentNode.info("Processing sheet : " + sheet);
                    System.out.println("Processing sheet : " + sheet);
                    sheetOutDir = new File(jsonUtils.finalResultDir + "/" + sheet);
                    DashBoardTest.parentNode.info("Dashboard output directory is  :  " + sheetOutDir);
                    LogFile.writeLogFile("Dashboard output directory is  :  " + sheetOutDir);

                    if (!sheetOutDir.exists()) {
                        sheetOutDir.mkdir();
                    }
                    //Read Excel
                    Sheet sheetName = workbook.getSheet(sheet);
                    if (sheetName != null) {
                        try {
                            rowMin = jsonUtils.testCases.get(0);
                            if (jsonUtils.testCases.get(1).equals(-1)) {
                                rowMax = sheetName.getLastRowNum();
                            } else
                                rowMax = jsonUtils.testCases.get(1);

                            Row r = sheetName.getRow(1);
                            if (r == null) {
                                DashBoardTest.parentNode.info("The TestCase Sheet " + sheet + "is Empty");
                                LogFile.writeLogFile("The TestCase Sheet " + sheet + "is Empty");
                                throw new Exception("The TestCase Sheet " + sheet + "is Empty");
                            }

                        } catch (Exception e) {
                            LogFile.writeLogFile(e.getMessage());
                            Assertion.raiseExceptionAndContinue(e, DashBoardTest.parentNode);
                            break;
                        }

                        for (int i = rowMin; i <= rowMax; i++) {
                            DataFormatter formatter = new DataFormatter();
                            Row row = sheetName.getRow(i);
                            String pageLoadElement = formatter.formatCellValue(row.getCell(2));
                            String actions = formatter.formatCellValue(row.getCell(3));
                            String coordinates = formatter.formatCellValue(row.getCell(4));
                            String query = formatter.formatCellValue(row.getCell(5));
                            String columnToVerify = formatter.formatCellValue(row.getCell(6));
                            String active = formatter.formatCellValue(row.getCell(7));

                            try {

                                if (active.equalsIgnoreCase("Yes")) {

                                    DashBoardTest.childNode = DashBoardTest.parentNode.createNode(formatter.formatCellValue(row.getCell(0)), formatter.formatCellValue(row.getCell(1)));

                                    if (!pageLoadElement.equals("") || DriverFactory.driver == null) {
                                        DriverFactory.init(DashBoardTest.childNode);
                                        myDriver = DriverFactory.createDriver(jsonUtils.baseUrl, jsonUtils.browser);
                                        // Login Application
                                        Login.init(DashBoardTest.childNode).login(jsonUtils.userName, jsonUtils.passWord, myDriver);
                                        //Navigation
                                        if (!jsonUtils.navigation[0].equals("")) {
                                            Login.init(DashBoardTest.childNode).navigation(jsonUtils.navigation, myDriver);
                                        }
                                    }
                                    LogFile.writeLogFile("Processing TestCase : " + row.getCell(0).toString());
                                    System.out.println("Running Test Case No. " + i + "  Test Case Name : " + row.getCell(0).toString());

                                    if (actions.equals("")) {
                                        DashBoardTest.childNode.info("Capturing Working image");
                                        String workingImagePath = ScreenShot.captureScreen(myDriver, sheetOutDir, i);
                                        DashBoardTest.childNode.info("Working Image : ", MediaEntityBuilder.createScreenCaptureFromPath(workingImagePath).build());
                                    } else {
                                        DashBoardTest.childNode.info("Performing Action");
                                        try {
                                            imgText = ActionEngine.init(DashBoardTest.childNode).dashBoardAction(myDriver, actions, jsonUtils.displacement, i, sheetOutDir);
                                        } catch (Exception e) {
                                            LogFile.writeLogFile(e.getMessage());
                                            Assertion.raiseExceptionAndContinue(e, DashBoardTest.childNode);
                                        }
                                    }
                                    if (!coordinates.equals("Table")) {
                                        DashBoardTest.childNode.info("Cropping image according to provided coordinates");
                                        String cropped = ScreenShot.cropScreen(coordinates, i, sheetOutDir, jsonUtils.displacement);
                                        DashBoardTest.childNode.info("Cropped Image File path : " + cropped);
                                        DashBoardTest.childNode.info("Cropped Image : ", MediaEntityBuilder.createScreenCaptureFromPath(cropped).build());
                                        if (jsonUtils.captureImageOnly.equalsIgnoreCase("NO")) {
                                            DashBoardTest.childNode.info("Extracting Data from Cropped image" + cropped);
                                            //imgText = TextConversionEngine.googleAPIText(cropped);
                                            ImageToTextEngine.init(DashBoardTest.childNode);
                                            imgText = ImageToTextEngine.awsRekognitionText(cropped);
                                        }
                                    }
                                    DashBoardTest.childNode.info("Result from DashBoard is : " + imgText);
                                    LogFile.writeLogFile("Actual Result :" + imgText);

                                    if (jsonUtils.captureImageOnly.equals("NO")) {
                                        if (query.contains(".sql") || (query.equals("") && !columnToVerify.equals(""))) {
                                            DashBoardTest.childNode.info("Running Database query");
                                            DataBaseEngine.init(DashBoardTest.childNode);
                                            if (coordinates.equalsIgnoreCase("Export")) {
                                                queryText = DataBaseEngine.processRedshiftDatabase(query, columnToVerify, DashBoardTest.connect);
                                            } else {
                                                queryText = DataBaseEngine.processRedshiftDatabase(query, columnToVerify, DashBoardTest.connect);
                                            }
                                            if (coordinates.equalsIgnoreCase("Table")) {
                                                queryText = queryText.replace("|", " ");
                                            }
                                        } else {
                                            DashBoardTest.childNode.info("No Database query to run");
                                            queryText = query;
                                        }
                                        DashBoardTest.childNode.info("Result to verify with : " + queryText);
                                        LogFile.writeLogFile("Expected Result :" + queryText);
                                    }

                                    Assertion.verifyEqual(imgText, queryText,
                                            "Comparing Value", DashBoardTest.childNode);
                                }
                            } catch (Exception e) {
                                LogFile.writeLogFile(e.getMessage());
                                Assertion.raiseExceptionAndContinue(e, DashBoardTest.childNode);
                            }
                        }
                    } else {
                        LogFile.writeLogFile("Sheet name provided not present in TestCase File");
                        DashBoardTest.parentNode.info("Sheet name provided not present in TestCase File");
                        DashBoardTest.parentNode.fail("Sheet name provided not present in TestCase File");
                    }
                    if (DriverFactory.driver != null) {
                        DashBoardTest.parentNode.info("Closing browser");
                        LogFile.writeLogFile("Closing Browser");
                        DriverFactory.driver.close();
                        DriverFactory.driver.quit();
                        DriverFactory.driver = null;
                    }
                }
            } else {
                LogFile.writeLogFile("WorkBook has no sheets to test");
                DashBoardTest.parentNode.info("WorkBook has no sheets to test");
                Assertion.failAndStopTest("WorkBook has no sheets to test");
            }
        } catch (Exception e) {
            LogFile.writeLogFile(e.getMessage());
            Assertion.raiseExceptionAndContinue(e, DashBoardTest.childNode);
        }
    }

    private static Logger logger = LoggerFactory.getLogger(ExcelUtils.class);

    private static final String[] scenarioFileHeader = {
            "ScenarioName",
            "ScenarioType",
            "AlignmentType",
            "CreationType",
            "TeamName",
            "Status",
            "WSName",
            "DescriptionTag",
            "TeamInstanceId"
    };

    /**
     * Get Table as Array - use this method for creating a Data Provider
     *
     * @param FilePath  - TestData file path
     * @param sheetName - 0 for Sheet 1
     * @return
     * @throws Exception
     */
    public static Object[][] getTableArray(String FilePath, int sheetName) throws Exception {
        DataFormatter formatter = new DataFormatter();
        String[][] tabArray = null;

        try {

            FileInputStream inp = new FileInputStream(FilePath);
            Workbook wb = WorkbookFactory.create(inp);
            Sheet sheet = wb.getSheetAt(sheetName);
            int startRow = 1;
            int startCol = 0;
            int ci, cj;

            // get total roles
            int totalRows = sheet.getLastRowNum();
            Row r = sheet.getRow(1);

            if (r == null) {
                logger.info("The target Excel Sheet is Empty");
                return null;
            }

            // get total number of columns
            int totalCols = r.getLastCellNum();

            tabArray = new String[totalRows][totalCols];
            ci = 0;
            for (int i = startRow; i <= totalRows; i++, ci++) {
                cj = 0;
                for (int j = startCol; j < totalCols; j++, cj++) {
                    Cell cell = sheet.getRow(i).getCell(j);
                    if (cell == null) {
                        tabArray[ci][cj] = "";
                    } else {
                        tabArray[ci][cj] = formatter.formatCellValue(cell);
                    }
                }
            }

        } catch (Exception e) {
            logger.error("Could not read the Excel sheet");
            e.printStackTrace();
        }

        return (tabArray);
    }

    public static void writeDataToExcel(Sheet sheet, int iRow, int iColumn, String text) {
        Row row = sheet.getRow(iRow);
        if (row == null) {
            sheet.createRow(iRow);
        }

        Cell cell = sheet.getRow(iRow).getCell(iColumn);
        if (cell == null) {
            sheet.getRow(iRow).createCell(iColumn);
            cell = sheet.getRow(iRow).getCell(iColumn);
        }

        cell.setCellValue("" + text);
    }

    /**
     * Delete a Excel FIle
     *
     * @param filePath
     */
    public static void deleteExcel(String filePath) {

        File file = new File(filePath);
        if (file.delete()) {
            logger.info(file.getName() + " is deleted!");
        } else {
            logger.info("Delete operation is failed.");
        }

    }

    public static void writeScenarioFileHeader(boolean isTempScenario) throws IOException {
        int index = isTempScenario ? 2 : 1;
        writeHeader(FilePath.fileAppData, scenarioFileHeader, index);
    }

    public static void writeLiveScenarioFileHeader() throws IOException {
        writeHeader(FilePath.fileAppData, scenarioFileHeader, 2);
    }

    public static void clearSheet(String fileName, int sheetIndex, String newSheetName) throws Exception {
        FileInputStream inp = new FileInputStream(new File(fileName));
        Workbook wb = WorkbookFactory.create(inp);
        wb.removeSheetAt(sheetIndex);
        wb.createSheet(newSheetName);
        wb.setSheetOrder(newSheetName, sheetIndex);
        FileOutputStream output = new FileOutputStream(new File(fileName));
        wb.write(output);
        output.close();
    }

    /**
     * Write Header
     *
     * @param filePath   : Path to the file
     * @param headerList List of the header of the File
     */
    private static void writeHeader(String filePath, String[] headerList, int sheetIndex) throws IOException {
        FileOutputStream fileOut = null;
        InputStream inp = null;

        try {
            inp = new FileInputStream(new File(filePath));
            Workbook wb = WorkbookFactory.create(inp);
            Sheet sheet = wb.getSheetAt(sheetIndex);

            for (int i = 0; i < headerList.length; i++) {
                writeDataToExcel(sheet, 0, i, headerList[i].toString().trim());
            }

            fileOut = new FileOutputStream(new File(filePath));
            wb.write(fileOut);
        } catch (Exception e) {
            e.printStackTrace();
            Assertion.markAsFailure("Failed to Write the Workspace to Excel");
        } finally {
            if (fileOut != null)
                fileOut.close();
        }
    }

}