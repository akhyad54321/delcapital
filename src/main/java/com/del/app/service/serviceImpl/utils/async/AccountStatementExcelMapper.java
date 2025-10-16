package com.del.app.service.serviceImpl.utils.async;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.ValidationConstants.ISO_DATE_FORMAT;
import static com.del.app.utils.CommonUtils.formatDateField;
import static com.del.app.utils.CommonUtils.validateFields;


@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class AccountStatementExcelMapper {
    Map<String, String> exceptions = new LinkedHashMap<>();
    Date date;
    String narration;
    String chequeOrReferenceNumber;
    Date valueDate;
    BigDecimal depositAmount;

    public void setDate(Cell cell) {
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(DATE, EMPTY_DATE);
            else if (!validateFields(formatDateField(cell), DATE_FORMAT_REGEX))
                exceptions.put(DATE, INVALID_DATE_FORMAT);
            else
                try {
                    this.date = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
                } catch (Exception e) {
                    exceptions.put(DATE, INVALID_DATE_FORMAT);
                }
        } catch (Exception ex) {
            exceptions.put(DATE, INVALID_DATE);
        }
    }
    public void setNarration(Cell cell) {
        try {
            if (emptyOrNullStringCell(cell))
                exceptions.put(NARRATION, EMPTY_NARRATION);
            else if (stringCellType(cell))
                exceptions.put(NARRATION, INVALID_NARRATION_TYPE);
            else if (!validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(NARRATION, NARRATION_MUST_BE_OF_ASCII_CHAR);
            else
                this.narration = convertIntoString(cell);
        } catch (Exception ex) {
            exceptions.put(NARRATION, INVALID_NARRATION);
        }
    }
    public void setChequeOrReferenceNumber(Cell cell){
        try {
            if (emptyOrNullStringCell(cell)){
                exceptions.put(CHEQUE_OR_REFERENCE_NUMBER, EMPTY_CHEQUE_OR_REFERENCE_NUMBER);
                return;
            }
             if (!validateFields(convertIntoString(cell), UTR_REGEX))
                exceptions.put(CHEQUE_OR_REFERENCE_NUMBER, CHEQUE_OR_REFERENCE_NUMBER_MUST_BE_OF_ASCII_CHAR);
            else
                this.chequeOrReferenceNumber = convertIntoString(cell);
        } catch (Exception ex) {
            exceptions.put(CHEQUE_OR_REFERENCE_NUMBER, INVALID_CHEQUE_OR_REFERENCE_NUMBER);
        }
    }
    public void setValueDate(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(VALUE_DATE, EMPTY_VALUE_DATE);
            else if (!validateFields(formatDateField(cell), DATE_FORMAT_REGEX))
                exceptions.put(VALUE_DATE, INVALID_VALUE_DATE_TYPE);
            else
                try {
                    this.valueDate = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
                } catch (Exception e) {
                    exceptions.put(VALUE_DATE, INVALID_VALUE_DATE_FORMAT);
                }
        } catch (Exception ex) {
            exceptions.put(VALUE_DATE, INVALID_VALUE_DATE);
        }
    }
    public void setDepositAmount(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(DEPOSIT_AMOUNT, EMPTY_DEPOSIT_AMOUNT);
            else if (numericCellType(cell))
                exceptions.put(DEPOSIT_AMOUNT, INVALID_DEPOSIT_AMOUNT_TYPE);
            else if (!validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(DEPOSIT_AMOUNT, INVALID_DEPOSIT_AMOUNT_TYPE);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA)
                try {
                    this.depositAmount = BigDecimal.valueOf(Long.valueOf(convertIntoString(cell)));
                } catch (Exception ex) {
                    exceptions.put(DEPOSIT_AMOUNT, INVALID_DEPOSIT_AMOUNT_TYPE);
                }
            else
                this.depositAmount = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(DEPOSIT_AMOUNT, INVALID_DEPOSIT_AMOUNT);
        }
    }
    private boolean emptyOrNullNumericCell(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return true;
        } else if ((cell.getCellType() == CellType.STRING && cell.getStringCellValue().isEmpty()) || (cell.getCellType() == CellType.FORMULA && cell.getStringCellValue().isEmpty())) {
            return true;
        }else if ((cell.getCellType() == CellType.STRING && Objects.equals(convertIntoString(cell), "-")) ||(cell.getCellType() == CellType.FORMULA && Objects.equals(convertIntoString(cell), "-")))
            return true;
        return false;
    }
    private boolean emptyOrNullStringCell(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return true;
        } else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA) {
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
    private String convertIntoString(Cell cell) {
        String cellValue = null;

        if (cell != null) {
            CellType cellType = cell.getCellType();
            switch (cellType) {
                case FORMULA:
                    cellValue = cell.getStringCellValue();
                    cellValue = cellValue.replaceAll("^\"|\"$", "");
                    break;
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
    private boolean numericCellType(Cell cell) {
        if (cell != null && cell.getCellType() == CellType.NUMERIC) {
            if (DateUtil.isCellDateFormatted(cell)) {
                return true;
            }
        }
        return false;
    }

}
