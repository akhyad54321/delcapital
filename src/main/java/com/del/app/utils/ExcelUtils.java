package com.del.app.utils;

import com.del.app.enums.TemplateType;
import com.del.app.properties.DocumentPath;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import static com.del.app.constants.ValidationConstants.DATE_FORMAT;
import static com.del.app.constants.ValidationConstants.ISO_DATE_FORMAT;
import static com.del.app.utils.ConstantsUtils.*;

@Component
public class ExcelUtils {
    private static DocumentPath documentPath;

    @Autowired
    public ExcelUtils(DocumentPath documentPath) {
        ExcelUtils.documentPath = documentPath;
    }

    public static int countRowsWithData(Sheet sheet) {

        int lastRowNum = sheet.getLastRowNum();
        int count = 0;

        for (int rowNum = 1; rowNum <= lastRowNum; rowNum++) {
            Row row = sheet.getRow(rowNum);
            if (row != null) {
                boolean hasData = false;
                int lastCellNum = row.getLastCellNum();
                for (int cellNum = 0; cellNum < lastCellNum; cellNum++) {
                    Cell cell = row.getCell(cellNum);
                    if (cell != null && cell.getCellType() != CellType.BLANK) {
                        hasData = true;
                        break;
                    }
                }
                if (hasData) {
                    count++;
                }
            }
        }
        return count;
    }

    public static String savePaymentFile(MultipartFile file, String fileName, String filePath) throws IOException {
        Path path = Paths.get(filePath + fileName);
        Files.write(path, file.getBytes());
        return path.toString();
    }

    public static boolean emptyOrNullStringCell(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return true;
        } else if (cell.getCellType() == CellType.STRING) {
            String cellValue = cell.getStringCellValue();
            return cellValue == null || cellValue.trim().isEmpty();
        }
        return false;
    }

    public static boolean stringCellType(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell != null && cell.getCellType() == CellType.NUMERIC) {
            return true;
        }
        return false;
    }
    public static boolean emptyOrNullNumericCell(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return true;
        } else if (cell.getCellType() == CellType.STRING && cell.getStringCellValue().isEmpty()) {
            return true;
        }
        return false;
    }

    public static boolean numericCellType(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell != null && cell.getCellType() == CellType.NUMERIC) {
            if (DateUtil.isCellDateFormatted(cell)) {
                return true;
            }
        } else if (cell.getCellType() == CellType.STRING) {
            return true;
        }
        return false;
    }
    public static List<String> getHeadersList(Sheet sheet,Long templateId){
        List<String> headers = new ArrayList<>();
        Row headerRow = sheet.getRow(0);
        int headerCount = 0;
        if (templateId== TemplateType.PAYMENT_ACCOUNT_STATEMENT.value())
            headerCount=NO_OF_PAYMENT_ACCOUNT_STATEMENT_EXCEL_COLUMNS;
        if (templateId== TemplateType.PAYMENT_GATEWAY.value())
            headerCount=NO_OF_PAYMENT_GATEWAY_EXCEL_COLUMNS;
        if (templateId== TemplateType.PAYMENT_DIRECT_TRANSFER.value())
            headerCount=NO_OF_PAYMENT_DIRECT_TRANSFER_EXCEL_COLUMNS;
        if (templateId== TemplateType.PAYMENT_ORIGINAL_LENDER_SETTLEMENT.value())
            headerCount=NO_OF_PAYMENT_ORIGINAL_LENDER_EXCEL_COLUMNS;
        if (headerRow != null) {
            for (int i = 0; i < headerCount; i++) {
                Cell cell = headerRow.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                if (cell != null) {
                    headers.add(cell.getStringCellValue().trim());
                }
            }
        }
        return headers;
    }
    public static boolean validateFields(String fieldValue, String regexValue){
        return fieldValue.matches(regexValue);
    }

    public static String formatDateField(Cell cell) throws ParseException {
        return new SimpleDateFormat(ISO_DATE_FORMAT).format(
                new SimpleDateFormat(DATE_FORMAT).parse(cell.toString()));
    }
    public static String convertIntoString(Row row, Integer columnIndex) {
        Cell cell = row.getCell(columnIndex);
        String cellValue = null;

        if (cell != null) {
            CellType cellType = cell.getCellType();
            switch (cellType) {
                case STRING:
                    cellValue = cell.getStringCellValue();
                    break;
                case NUMERIC:
                    if (DateUtil.isCellDateFormatted(cell)) {
                        cellValue = new SimpleDateFormat(ISO_DATE_FORMAT).format(cell.getDateCellValue());
                    } else {
                        double numericValue = cell.getNumericCellValue();
                        cellValue = new DecimalFormat("#.##").format(numericValue);
                    }
                    break;
                default:
                    break;
            }
        }
        return cellValue;
    }

}
