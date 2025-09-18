package framework.features.exportManagement;

import com.aventstack.extentreports.ExtentTest;
import framework.utility.common.Assertion;
import framework.utility.common.jsonUtils;
import framework.utility.globalConst.FilePath;
import framework.utility.logs.LogFile;
import org.apache.commons.io.FileUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.simple.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class ExportEngine {
    private static ExtentTest pNode;
    // private RepositoryParser parser;

    public static ExportEngine init(ExtentTest t1) {
        pNode = t1;
        return new ExportEngine();
    }

    public static String processExportDataSet(String exportFileName, String columnType, String exportColumnToVerify, JSONObject exportActionObject) throws Exception {
        StringBuilder extractedOutput = new StringBuilder();
        ArrayList<Integer> columnIndex = new ArrayList<>();
        int columnToVerifyIndex = -1;
        DataFormatter formatter = new DataFormatter();

        XSSFSheet exportSheet;
        XSSFWorkbook exportWorkbook;
        String[] exportFilter, keyColumnName, keyColumnData;

        try {
            File downloadedFile = new File(System.getProperty("user.home") + "\\Downloads\\" + exportFileName);
            File testDirectory = new File(FilePath.dirTestData + jsonUtils.productName + "\\" + jsonUtils.brandName
                    + "\\" + jsonUtils.userType + "\\" + "ExportFiles");
            File testFile = new File(testDirectory + "\\" + exportFileName);

            // Verify export file present in downloads folder
            if (downloadedFile.exists()) {
                pNode.info("Export File : " + exportFileName + "found in Downloads Folder");
                // Verify export file present in ExportFiles folder then delete
                if (testFile.exists()) {
                    pNode.info("Deleting file with same name in ExportFiles folder");
                    testFile.delete();
                }
                pNode.info("Moving file from Downloads to ExportFiles");
                FileUtils.moveFileToDirectory(downloadedFile, testDirectory, true);
            } else {
                pNode.info("Export File : " + exportFileName + " not found in Downloads Folder");
                if (!testFile.exists()) {
                    pNode.info("Export File : " + exportFileName + " not found in Downloads and ExportFiles Folder");
                    LogFile.writeLogFile("Export File : " + exportFileName + " not found in Downloads and ExportFiles Folder");
                    throw new Exception("Export File : " + exportFileName + " not found in Downloads and ExportFiles Folder");
                }
            }

            //Reading exported file
            FileInputStream inputStream = new FileInputStream(testFile);
            exportWorkbook = new XSSFWorkbook(inputStream);
            exportSheet = exportWorkbook.getSheetAt(0);

            if (!exportActionObject.containsKey("skipRows")) {
                pNode.info("Skip rows parameter missing in the Action column");
                LogFile.writeLogFile("SkipRows parameter missing in the Action column");
                throw new Exception("SkipRows parameter missing in the Action column");
            }
            int skipRows = Integer.parseInt((String) exportActionObject.get("skipRows")) + 1;

            Row headerRow = exportSheet.getRow(skipRows - 1);

            HashMap<String, Integer> HeaderIndexData = new HashMap<>();

            if (columnType.equalsIgnoreCase("index"))
                columnToVerifyIndex = Integer.parseInt(exportColumnToVerify) - 1;
            else if (columnType.equalsIgnoreCase("name")) {
                for (Cell cellData : headerRow) {
                    if (cellData.toString().equalsIgnoreCase(exportColumnToVerify)) {
                        columnToVerifyIndex = cellData.getColumnIndex();
                        break;
                    }
                }
            } else
                throw new Exception("Column to verify type is not specified");

            int index = 0;
            for (Cell headerCellData : headerRow) {
                HeaderIndexData.put(headerCellData.toString(), index);
                index++;
            }
            //Verifying if column to verify present in Export file
            if (columnToVerifyIndex == -1 || columnToVerifyIndex >= headerRow.getLastCellNum()) {
                throw new Exception("Column to Verify not present in Export file");
            }

            //Reading filterData from Action
            if (exportActionObject.containsKey("filterData")) {

                exportFilter = ((String) exportActionObject.get("filterData")).split(",");

                keyColumnName = new String[exportFilter.length];
                keyColumnData = new String[exportFilter.length];

                for (int i = 0; i < exportFilter.length; i++) {
                    keyColumnName[i] = exportFilter[i].split(":")[0];
                    keyColumnData[i] = exportFilter[i].split(":")[1];
                }

                ArrayList<ArrayList<String>> FilterData = new ArrayList<>();
                for (String keyColumnDatum : keyColumnData) {
                    String[] data = keyColumnDatum.split("\\|");
                    ArrayList<String> temp = new ArrayList<>();
                    Collections.addAll(temp, data);
                    FilterData.add(temp);
                }

                // Verify Filter column present in Export files header
                for (String columnName : keyColumnName) {
                    if (HeaderIndexData.containsKey(columnName)) {
                        columnIndex.add(HeaderIndexData.get(columnName));
                    } else {
                        throw new Exception(columnName + " not present in Header row");
                    }
                }

                pNode.info("Extracting Data with Filters Applied in Export File");
                // Moving pointer in each row to filter data on basis of Filters provided

                for (Row r : exportSheet) {
                    boolean filterFound = true;
                    for (int i = 0; i < columnIndex.size(); i++) {
                        try {
                            if (!(FilterData.get(i).contains(formatter.formatCellValue(r.getCell(columnIndex.get(i)))))) {

                                if (r.getRowNum() >= skipRows) {
                                    filterFound = false;
                                }
                            }
                        } catch (NullPointerException ignored) {
                        }
                    }
                    if (filterFound) {
                        assert r != null;
                        if (r.getRowNum() >= skipRows) {
                            extractedOutput.append((formatter.formatCellValue(r.getCell(columnToVerifyIndex)).replace("'-","-"))).append(" ");
                        }
                    }
                }
            } else {
                // Returning the complete Column Data as filter not provided
                pNode.info("Extracting Data without any Filters Applied in Export File");
                for (Row r : exportSheet) {
                    if (r.getRowNum() >= skipRows) {
                        extractedOutput.append((formatter.formatCellValue(r.getCell(columnToVerifyIndex)).replace("'-","-"))).append(" ");
                    }
                }
            }
        } catch (Exception e) {
            LogFile.writeLogFile("Error Occurred" + e.getMessage());
            pNode.fail(e.getMessage());
            Assertion.raiseExceptionAndContinue(e, pNode);
        }
        return extractedOutput.substring(0, extractedOutput.length() - 1);
    }
}
