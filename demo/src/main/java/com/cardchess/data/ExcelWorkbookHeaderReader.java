package com.cardchess.data;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

final class ExcelWorkbookHeaderReader {
    Map<String, Set<String>> readHeaders(Path workbookPath) throws IOException, InvalidFormatException {
        DataFormatter formatter = new DataFormatter();
        Map<String, Set<String>> headersBySheet = new HashMap<>();
        try (InputStream input = Files.newInputStream(workbookPath);
                Workbook workbook = WorkbookFactory.create(input)) {
            for (Sheet sheet : workbook) {
                Set<String> headers = new HashSet<>();
                Row headerRow = sheet.getRow(GameDataSchema.HEADER_ROW_INDEX);
                if (headerRow != null) {
                    for (Cell cell : headerRow) {
                        String header = formatter.formatCellValue(cell);
                        if (!header.isBlank()) {
                            headers.add(header);
                        }
                    }
                }
                headersBySheet.put(sheet.getSheetName(), Set.copyOf(headers));
            }
        }
        return Map.copyOf(headersBySheet);
    }
}
