package com.del.app.service.serviceImpl.utils.async;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.ValidationConstants.ISO_DATE_FORMAT;
import static com.del.app.utils.CommonUtils.validateFields;
import static com.del.app.utils.ConstantsUtils.ALL_ASCII_CHARS_REGEX;

@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class PortLoanDocsDetailsMapper {

    Map<String, String> exceptions = new LinkedHashMap<>();
    Long portfolioDetailsId;
    String delLoanId;
    String lenderId;
    List<String> fileLink;


    public void setLenderId(Cell cell) {
        try {
            if (emptyOrNullStringCell(cell))
                exceptions.put(LENDER_ID, EMPTY_LENDER_ID);
            else if (stringCellType(cell))
                exceptions.put(LENDER_ID, INVALID_LENDER_ID_TYPE);
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(LENDER_ID, LENDER_ID_MUST_BE_OF_ASCII_CHAR);
            else
                this.lenderId = cell.getStringCellValue();
        } catch (Exception ex) {
            exceptions.put(LENDER_ID, INVALID_LENDER_ID);
        }
    }

    public void setDelLoanId(Cell cell){
        try {
            if (emptyOrNullStringCell(cell))
                exceptions.put(DEL_LOAN_ID, EMPTY_DEL_LOAN_ID);
            else if (stringCellType(cell))
                exceptions.put(DEL_LOAN_ID, INVALID_DEL_LOAN_ID_TYPE);
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(DEL_LOAN_ID, DEL_LOAN_ID_MUST_BE_OF_ASCII_CHAR);
            else
                this.delLoanId = cell.getStringCellValue();
        } catch (Exception ex) {
            exceptions.put(DEL_LOAN_ID, INVALID_DEL_LOAN_ID_TYPE);
        }
    }

    public void setFileLink(Cell cell){
        try {
            if (emptyOrNullStringCell(cell))
                exceptions.put(FILE_LINK, EMPTY_FILE_LINK);
            else if (stringCellType(cell))
                exceptions.put(FILE_LINK, INVALID_FILE_LINK_TYPE);
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(FILE_LINK, FILE_LINK_MUST_BE_OF_ASCII_CHAR);
            else
                this.fileLink =  new ArrayList<>(Arrays.asList(cell.getStringCellValue().split(",")));cell.getStringCellValue();
        } catch (Exception ex) {
            exceptions.put(FILE_LINK, INVALID_FILE_LINK_TYPE);
        }
    }



    private boolean emptyOrNullNumericCell(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return true;
        } else if (cell.getCellType() == CellType.STRING && cell.getStringCellValue().isEmpty()) {
            return true;
        }
        return false;
    }

    private boolean numericCellType(Cell cell) {
        if (cell != null && cell.getCellType() == CellType.NUMERIC) {
            if (DateUtil.isCellDateFormatted(cell)) {
                return true;
            }
        }
        return false;
    }

    private String convertIntoString(Cell cell) {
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

    private boolean emptyOrNullStringCell(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return true;
        } else if (cell.getCellType() == CellType.STRING) {
            String cellValue = cell.getStringCellValue();
            return cellValue == null || cellValue.trim().isEmpty();
        }
        return false;
    }

    private boolean stringCellType(Cell cell) {
        if (cell != null && cell.getCellType() == CellType.NUMERIC) {
            return true;
        }
        return false;
    }
}
