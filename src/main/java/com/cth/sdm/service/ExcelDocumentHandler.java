package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import com.cth.sdm.model.DocumentSection;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.Iterator;

@Component
public class ExcelDocumentHandler implements DocumentHandler {

    @Override
    public boolean supports(String extension) {
        return "xlsx".equalsIgnoreCase(extension);
    }

    @Override
    public void parse(InputStream is, Document document) throws Exception {
        try (Workbook workbook = new XSSFWorkbook(is)) {
            int sheetCount = workbook.getNumberOfSheets();
            int displayOrder = 1;

            for (int s = 0; s < sheetCount; s++) {
                Sheet sheet = workbook.getSheetAt(s);
                String sheetName = sheet.getSheetName();
                StringBuilder sheetContent = new StringBuilder();

                Iterator<Row> rowIterator = sheet.rowIterator();
                while (rowIterator.hasNext()) {
                    Row row = rowIterator.next();
                    StringBuilder rowBuilder = new StringBuilder();
                    Iterator<Cell> cellIterator = row.cellIterator();

                    while (cellIterator.hasNext()) {
                        Cell cell = cellIterator.next();
                        String cellVal = getCellValueAsString(cell);
                        rowBuilder.append(cellVal).append("\t | \t");
                    }
                    if (rowBuilder.length() > 0) {
                        // strip trailing tab separator
                        String rText = rowBuilder.substring(0, rowBuilder.length() - 4).trim();
                        if (!rText.isEmpty()) {
                            sheetContent.append(rText).append("\n");
                        }
                    }
                }

                if (sheetContent.length() == 0) {
                    sheetContent.append("[Empty Sheet]");
                }

                DocumentSection sec = new DocumentSection("Sheet: " + sheetName, sheetContent.toString(), displayOrder++);
                document.addSection(sec);
            }
        }
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getDateCellValue().toString();
                }
                yield String.valueOf((double) cell.getNumericCellValue());
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }
}
