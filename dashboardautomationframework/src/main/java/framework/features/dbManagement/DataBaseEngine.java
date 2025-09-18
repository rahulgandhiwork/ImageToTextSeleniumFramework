package framework.features.dbManagement;


import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.Markup;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import framework.utility.common.Assertion;
import framework.utility.common.jsonUtils;
import framework.utility.globalConst.FilePath;
import framework.utility.logs.LogFile;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.sql.*;
import java.util.*;

public class DataBaseEngine {
    public static String sqlFilePath = null;
    static File file = null;
    static boolean isFilePresent = false;
    static BufferedReader reader = null;
    static StringBuffer sqlQuery = null;
    static Statement statement = null;
    static ResultSet result;
    static List<Map<String, String>> data;

    private static ExtentTest pNode;
    // private RepositoryParser parser;

    public static DataBaseEngine init(ExtentTest t1) throws Exception {
        pNode = t1;
        return new DataBaseEngine();
    }

    public static boolean verifyFilePresent(String fileName) throws IOException {
        try {
            isFilePresent = false;
            if (fileName.contains(".sql")) {
                sqlFilePath = jsonUtils.sqlTestData + "/" + fileName;
                file = new File(sqlFilePath);
                isFilePresent = file.exists();
            } else {
                pNode.fail("Required file extension format not found");
            }
        } catch (Exception e) {
            isFilePresent = false;
            Assertion.raiseExceptionAndContinue(e, pNode);
        }
        return isFilePresent;
    }

    public static ResultSet sqlFileOutput(Connection conn, String sqlFileName) throws IOException {
        ResultSet queryResult = null;
        try {
            if (verifyFilePresent(sqlFileName)) {
                pNode.info("SQL file present in directory");
                // create statement object
                statement = conn.createStatement();
                // initialize file reader
                reader = new BufferedReader(new FileReader(sqlFilePath));
                String line = null;
                sqlQuery = new StringBuffer();
                // read script line by line
                pNode.info("Running Database query");
                line = reader.readLine();
                if (line != null) {
                    do {
                        // create query
                        sqlQuery.append(line).append(" ");
                    } while ((line = reader.readLine()) != null);

                    queryResult = statement.executeQuery(sqlQuery.toString());
                } else {
                    pNode.fail("Query file is empty");
                }
            } else {
                pNode.fail("Query file provided is not present in directory");
            }
        } catch (Exception e) {
            pNode.fail(e.getMessage());
            Assertion.raiseExceptionAndContinue(e, pNode);
        }
        return queryResult;
    }

    public static String processRedshiftDatabase(String SQLScript, String SQLColumnToVerify, Connection connect) throws IOException {
        StringBuilder dataBaseOutput = new StringBuilder();

        try {
            //RedShift Database output
            if (!SQLScript.equals("")) {
                result = null;
                result = sqlFileOutput(connect, SQLScript);
                //if(!result. = null)
                ResultSetMetaData rsmd = result.getMetaData();
                List<String> columns = new ArrayList<>(rsmd.getColumnCount());
                for (int i = 1; i <= rsmd.getColumnCount(); i++) {
                    columns.add(rsmd.getColumnName(i));
                }
                data = new ArrayList<>();
                while (result.next()) {
                    Map<String, String> row = new HashMap<>(columns.size());

                    for (String col : columns) {
                        String addData = "";
                        if (result.getString(col) == null || result.getString(col).equals("") )
                            addData = " ";
                        else
                            addData = result.getString(col);
                        row.put(col, addData);
                    }
                    data.add(row);
                }
            }
            String[] allColumns = SQLColumnToVerify.split(",");

            for (String column : allColumns) {
                for (Map<String, String> row : data) {

                    if (row.containsKey(column.toLowerCase())) {
                        dataBaseOutput.append((row.get(column.toLowerCase()))).append("|");
                    } else {
                        pNode.info("Column Name not found in Database Result");
                        throw new Exception("Column Name not found in Database Result");
                    }
                }
            }

        } catch (Exception e) {
            Assertion.raiseExceptionAndContinue(e, pNode);
            LogFile.writeLogFile(e.getMessage());
        }
        if (dataBaseOutput.toString().equals("")) {
            return dataBaseOutput.toString();
        } else
            return dataBaseOutput.substring(0, dataBaseOutput.length() - 1);
    }

    public static void closeVariables() {
        try {
            // empty the query string
            if (sqlQuery != null)
                sqlQuery = null;
            // close file reader
            if (reader != null)
                reader.close();
            // close file resultSet
            if (result != null)
                result.close();
            //close statement
            if (statement != null)
                statement.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            LogFile.writeLogFile(ex.getMessage());
        }
    }

    public Connection dataBaseConnection() throws IOException {
        Markup m = MarkupHelper.createLabel("Verifying Database Connection", ExtentColor.BLUE);
        pNode.info(m);
        Connection conn = null;
        try {
            //Dynamically load driver at runtime.
            Class.forName("com.amazon.redshift.jdbc42.Driver");

            //Open a connection and define properties.
            pNode.info("Connecting to database...");
            Properties props = new Properties();
            props.setProperty("user", jsonUtils.dbServerUid);
            props.setProperty("password", jsonUtils.dbServerPwd);
            conn = DriverManager.getConnection(jsonUtils.dbServerURL, props);
            pNode.info("Connection Successful : " + conn);
            LogFile.writeLogFile("Connection to database established");
        } catch (Exception e) {
            Assertion.raiseExceptionAndStop(e, pNode);
            LogFile.writeLogFile(e.getMessage());
        }
        return conn;
    }
}
