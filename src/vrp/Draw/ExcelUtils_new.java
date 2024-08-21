package vrp.Draw;import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;

public class ExcelUtils_new {

    public static void saveConsoleOutputToExcel(StringBuilder consoleOutput, String fileName) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Algorithm Results");

        // Chia chuỗi consoleOutput thành các dòng riêng biệt
        String[] lines = consoleOutput.toString().split(System.lineSeparator());

        int rowCount = 0;
        for (String line : lines) {
            Row row = sheet.createRow(rowCount++);
            Cell cell = row.createCell(0);
            cell.setCellValue(line);
        }

        // Auto-size the column to fit the content
        sheet.autoSizeColumn(0);

        try (FileOutputStream outputStream = new FileOutputStream(fileName)) {
            workbook.write(outputStream);
        }
        workbook.close();
        System.out.println("Results saved to " + fileName);
    }
}
