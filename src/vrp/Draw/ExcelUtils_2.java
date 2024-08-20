package vrp.Draw;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;

public class ExcelUtils_2 {

    public static void saveResultsToExcel(String fileName, double[] fitnessOptimize, double[][] avgFitness) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Optimization Results");

        // Create headers
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Iteration");
        headerRow.createCell(1).setCellValue("Avg Fitness");

        // Fill average fitness data
        for (int i = 0; i < avgFitness.length; i++) {
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(i + 1);
            row.createCell(1).setCellValue(avgFitness[i][0]);
        }

        // Create another sheet for fitness optimize results
        Sheet sheet2 = workbook.createSheet("Fitness Optimize");

        // Create headers
        Row headerRow2 = sheet2.createRow(0);
        headerRow2.createCell(0).setCellValue("Run");
        headerRow2.createCell(1).setCellValue("Fitness");

        // Fill fitness optimize data
        for (int i = 0; i < fitnessOptimize.length; i++) {
            Row row = sheet2.createRow(i + 1);
            row.createCell(0).setCellValue(i + 1);
            row.createCell(1).setCellValue(fitnessOptimize[i]);
        }

        // Resize columns to fit the content
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
        sheet2.autoSizeColumn(0);
        sheet2.autoSizeColumn(1);

        // Write to file
        try (FileOutputStream fileOut = new FileOutputStream(fileName)) {
            workbook.write(fileOut);
        }

        workbook.close();
        System.out.println("Results saved to " + fileName);
    }

    public static void captureConsoleOutputToExcel(String fileName) throws IOException {
        // Capture console output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream old = System.out;
        System.setOut(ps);

        // Your console output generating code goes here.
        // Example: System.out.println("This will be captured.");

        // Reset to the original console output
        System.out.flush();
        System.setOut(old);

        // Write the captured output to an Excel file
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Console Output");

        String consoleOutput = baos.toString();
        String[] lines = consoleOutput.split("\n");
        for (int i = 0; i < lines.length; i++) {
            Row row = sheet.createRow(i);
            row.createCell(0).setCellValue(lines[i]);
        }

        // Write the output to an Excel file
        try (FileOutputStream fileOut = new FileOutputStream(fileName)) {
            workbook.write(fileOut);
        }

        workbook.close();
        System.out.println("Console output saved to " + fileName);
    }
}
