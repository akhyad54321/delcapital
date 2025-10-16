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

import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.ValidationConstants.ISO_DATE_FORMAT;
import static com.del.app.utils.CommonUtils.formatDateField;
import static com.del.app.utils.CommonUtils.validateFields;

@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class PaymentDirectTransferExcelMapper {
    Map<String, String> exceptions = new LinkedHashMap<>();
    String narration;
    String chequeOrReferenceNumber;
    Date valueDate;
    BigDecimal depositAmount;
    String lenderId;
    String originalLender;


    public void setNarration(Cell cell) {
        try {
            if (emptyOrNullStringCell(cell))
                exceptions.put(NARRATION, EMPTY_NARRATION);
            else if (stringCellType(cell))
                exceptions.put(NARRATION, INVALID_NARRATION_TYPE);
            else if (!validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(NARRATION, NARRATION_MUST_BE_OF_ASCII_CHAR);
            else
                this.narration = cell.getStringCellValue();
        } catch (Exception ex) {
            exceptions.put(NARRATION, INVALID_NARRATION);
        }
    }

    public void setChequeOrReferenceNumber(Cell cell){
        try {
            if (emptyOrNullStringCell(cell))
                exceptions.put(CHEQUE_OR_REFERENCE_NUMBER, EMPTY_CHEQUE_OR_REFERENCE_NUMBER);
            else if (stringCellType(cell))
                exceptions.put(CHEQUE_OR_REFERENCE_NUMBER, INVALID_CHEQUE_OR_REFERENCE_NUMBER_TYPE);
            else if (!validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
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
            else if (cell.getCellType() == CellType.STRING)
                try {
                    this.depositAmount = BigDecimal.valueOf(Long.valueOf(cell.getStringCellValue()));
                } catch (Exception ex) {
                    exceptions.put(DEPOSIT_AMOUNT, INVALID_DEPOSIT_AMOUNT_TYPE);
                }
            else
                this.depositAmount = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(DEPOSIT_AMOUNT, INVALID_DEPOSIT_AMOUNT);
        }
    }

    public void setOriginalLender(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.originalLender = null;
            else if (!validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(ORIGINAL_LENDER, ORIGINAL_LENDER_MUST_BE_OF_ASCII_CHAR);
            else
                this.originalLender = cell.getStringCellValue();
        } catch (Exception e) {
            exceptions.put(ORIGINAL_LENDER, INVALID_ORIGINAL_LENDER);
        }
    }
    public void setLenderId(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.lenderId = null;
            else if (!validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(LENDER_ID, LENDER_ID_MUST_BE_OF_ASCII_CHAR);
            else
                this.lenderId = cell.getStringCellValue();
        } catch (Exception e) {
            exceptions.put(LENDER_ID, INVALID_LENDER_ID);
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


}
