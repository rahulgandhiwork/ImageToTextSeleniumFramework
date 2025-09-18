package framework.utility.logs;

import framework.utility.globalConst.FilePath;
import framework.utility.globalVars.GlobalData;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class LogFile {

    private static String filePath;
    private static FileWriter fw;

    public static void createLogFile() {
        String tDate = java.time.LocalDate.now().toString();
        GlobalData.reportDir = FilePath.dirReports + tDate;
        File reportDir = new File(GlobalData.reportDir);

        if (!reportDir.exists()) {
            reportDir.mkdir();
        }
        filePath = GlobalData.reportDir + "/" + "logs.log";
        File logs = new File(filePath);
        Boolean exists = logs.exists();
        if (exists.equals(true)) {
            try {
                fw = new FileWriter(filePath, false);
            } catch (IOException e) {
                e.printStackTrace();
            }
            try {
                fw.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void writeLogFile(String text) {
        try {
            fw = new FileWriter(filePath, true);
            fw.write(text + "\n");
            fw.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
