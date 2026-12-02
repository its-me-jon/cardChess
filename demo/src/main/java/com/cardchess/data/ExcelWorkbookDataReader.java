package com.cardchess.data;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

final class ExcelWorkbookDataReader {
    Map<String, List<WorkbookRow>> readRows(Path workbookPath) throws IOException, InvalidFormatException {
        DataFormatter formatter = new DataFormatter();
        Map<String, List<WorkbookRow>> rowsBySheet = new HashMap<>();
        try (InputStream input = Files.newInputStream(workbookPath);
                Workbook workbook = WorkbookFactory.create(input)) {
            for (Sheet sheet : workbook) {
                Map<Integer, String> headersByColumn = new LinkedHashMap<>();
                Row headerRow = sheet.getRow(GameDataSchema.HEADER_ROW_INDEX);
                if (headerRow != null) {
                    for (Cell cell : headerRow) {
                        String header = formatter.formatCellValue(cell);
                        if (!header.isBlank()) {
                            headersByColumn.putIfAbsent(cell.getColumnIndex(), header);
                        }
                    }
                }

                List<WorkbookRow> rows = new ArrayList<>();
                for (int rowIndex = GameDataSchema.HEADER_ROW_INDEX + 1;
                        rowIndex <= sheet.getLastRowNum();
                        rowIndex++) {
                    Row row = sheet.getRow(rowIndex);
                    if (row == null) {
                        continue;
                    }

                    Map<String, CellValue> values = new LinkedHashMap<>();
                    boolean populated = false;
                    for (Map.Entry<Integer, String> header : headersByColumn.entrySet()) {
                        Cell cell = row.getCell(header.getKey());
                        if (cell == null || cell.getCellType() == CellType.BLANK) {
                            continue;
                        }

                        CellValue value = CellValue.from(cell, formatter);
                        values.put(header.getValue(), value);
                        if (value.type() != CellType.STRING || !value.text().isBlank()) {
                            populated = true;
                        }
                    }
                    if (populated) {
                        rows.add(new WorkbookRow(rowIndex + 1, Map.copyOf(values)));
                    }
                }
                rowsBySheet.put(sheet.getSheetName(), List.copyOf(rows));
            }
        }
        return Map.copyOf(rowsBySheet);
    }

    record WorkbookRow(int physicalRow, Map<String, CellValue> cells) {
    }

    record CellValue(CellType type, String text, double number, boolean booleanValue) {
        private static CellValue from(Cell cell, DataFormatter formatter) {
            CellType type = cell.getCellType();
            double number = type == CellType.NUMERIC ? cell.getNumericCellValue() : Double.NaN;
            boolean booleanValue = type == CellType.BOOLEAN && cell.getBooleanCellValue();
            return new CellValue(type, formatter.formatCellValue(cell), number, booleanValue);
        }
    }
}
