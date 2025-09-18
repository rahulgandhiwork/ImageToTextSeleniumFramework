package framework.utility.globalConst;

import java.io.File;

public class FilePath {
    public final static String basePath = new File("").getAbsolutePath();

    // directory
    public final static String dirTestData = basePath + "\\src\\main\\resources\\TestData\\";
    public final static String dirReports = basePath + "\\reports\\";

    // Status log files
    public final static String dirFailSuitesPath = basePath + "/src/main/resources/Suites/_02_Fail/";
    public final static String dirFailTestRecord = basePath + "/src/main/resources/FailTestRecords/";
    public final static String dirDailyExecStatusLog = dirFailTestRecord + "DailyLog/";
    public final static String fileCurrentExecutionLog = basePath + "/src/main/resources/FailTestRecords/CCLog.csv";

    // files
    public final static String fileAppData = dirTestData + "AppData.xlsx";

    // data files
	//public static String configFileName = dirTestData + System.getProperty("fileName");
    public final static String configFileName = dirTestData + "config.json";
    //public final static String sqlTestData = basePath + "/src/main/resources/TestData/SqlScripts/";


}
