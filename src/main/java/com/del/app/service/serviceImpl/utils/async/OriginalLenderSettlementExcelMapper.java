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
public class OriginalLenderSettlementExcelMapper {

    Map<String, String> exceptions = new LinkedHashMap<>();
    String lenderId; //mandatory
    String customerName;
    Date debitDate; //mandatory
    BigDecimal totalEmi; //mandatory
    BigDecimal principalPaid;
    BigDecimal interestPaid;
    BigDecimal processingFee;
    BigDecimal insuranceFee;
    BigDecimal lateFee;
    String repaymentTag;
    String paymentMode;
    String customerUtr;
    Date lenderSettlementDate; //mandatory
    String lenderSettlementUtr;
    String lenderLoanId;
    String lenderName;

    public void setLenderId(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                exceptions.put(LENDER_ID, EMPTY_LENDER_ID);
            else if (!validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(LENDER_ID, LENDER_ID_MUST_BE_OF_ASCII_CHAR);
            else
                this.lenderId = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(LENDER_ID, INVALID_LENDER_ID);
        }
    }

    public void setCustomerName(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.customerName = null;
            else if (!validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(CUSTOMER_NAME, INVALID_CUSTOMER_NAME);
            else
                this.customerName = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(CUSTOMER_NAME, INVALID_CUSTOMER_NAME);
        }

    }

    public void setDebitDate(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.debitDate = null;
            else if (!validateFields(formatDateField(cell), DATE_FORMAT_REGEX))
                exceptions.put(DEBIT_DATE, INVALID_DEBIT_DATE_FORMAT);
            else {
                try {
                    this.debitDate = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
                } catch (Exception e) {
                    exceptions.put(DEBIT_DATE, INVALID_DEBIT_DATE_FORMAT);
                }
            }
        } catch (Exception ex) {
            exceptions.put(DEBIT_DATE, INVALID_DEBIT_DATE);
        }
    }

    public void setTotalEmi(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(TOTAL_EMI, EMPTY_TOTAL_EMI);
            else if (numericCellType(cell))
                exceptions.put(TOTAL_EMI, INVALID_TOTAL_EMI_TYPE);
            else if (!validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(TOTAL_EMI, INVALID_TOTAL_EMI_TYPE);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA)
                try {
                    if (BigDecimal.valueOf(Long.valueOf(convertIntoString(cell))).compareTo(BigDecimal.ZERO) <=0 ){
                        exceptions.put(TOTAL_EMI, INVALID_TOTAL_EMI);
                    } else
                        this.totalEmi = BigDecimal.valueOf(Long.valueOf(convertIntoString(cell)));
                } catch (Exception ex) {
                    exceptions.put(TOTAL_EMI, INVALID_TOTAL_EMI_TYPE);
                }else{
                if (BigDecimal.valueOf(cell.getNumericCellValue()).compareTo(BigDecimal.ZERO) <=0 ){
                    exceptions.put(TOTAL_EMI, INVALID_TOTAL_EMI);
                } else
                    this.totalEmi = BigDecimal.valueOf(cell.getNumericCellValue());
            }
        } catch (Exception ex) {
            exceptions.put(TOTAL_EMI, INVALID_TOTAL_EMI);
        }
    }

    public void setPrincipalPaid(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.principalPaid = null;
            else if (!validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(PRINCIPAL_PAID, INVALID_PRINCIPAL_PAID);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA){
                if (Objects.equals(convertIntoString(cell), "-")){
                    this.principalPaid = BigDecimal.ZERO;
                }else
                    this.principalPaid = BigDecimal.valueOf(Double.parseDouble(convertIntoString(cell)));
            }else
                this.principalPaid = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(PRINCIPAL_PAID, INVALID_PRINCIPAL_PAID);
        }
    }

    public void setInterestPaid(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.interestPaid = null;
            else if (!validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(INTEREST_PAID, INVALID_INTEREST_PAID);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA) {
                if (Objects.equals(convertIntoString(cell), "-")){
                    this.interestPaid = BigDecimal.ZERO;
                }else
                    this.interestPaid = BigDecimal.valueOf(Double.parseDouble(convertIntoString(cell)));
            }else
                this.interestPaid = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(INTEREST_PAID, INVALID_INTEREST_PAID);
        }

    }

    public void setProcessingFee(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.processingFee = null;
            else if (!validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(PROCESSING_FEE, INVALID_PROCESSING_FEE);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA){
                if (Objects.equals(convertIntoString(cell), "-")){
                    this.processingFee = BigDecimal.ZERO;
                }else
                    this.processingFee = BigDecimal.valueOf(Double.parseDouble(convertIntoString(cell)));
            }else
                this.processingFee = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(PROCESSING_FEE, INVALID_PROCESSING_FEE);
        }
    }

    public void setInsuranceFee(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.insuranceFee = null;
            else if (!validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(INSURANCE_FEE, INVALID_INSURANCE_FEE);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA){
                if (Objects.equals(convertIntoString(cell), "-")){
                    this.insuranceFee = BigDecimal.ZERO;
                }else
                    this.insuranceFee = BigDecimal.valueOf(Double.parseDouble(convertIntoString(cell)));
            }else
                this.insuranceFee = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(INSURANCE_FEE, INVALID_INSURANCE_FEE);
        }

    }

    public void setLateFee(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.lateFee = null;
            else if (!validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(LATE_FEE, INVALID_LATE_FEE);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA) {
                if (Objects.equals(convertIntoString(cell), "-")){
                    this.lateFee = BigDecimal.ZERO;
                }else
                    this.lateFee = BigDecimal.valueOf(Double.parseDouble(convertIntoString(cell)));
            } else
                this.lateFee = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(LATE_FEE, INVALID_LATE_FEE);
        }

    }
    public void setRepaymentTag(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.repaymentTag = null;
            else if (!validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(REPAYMENT_TAG, INVALID_REPAYMENT_TAG);
            else
                this.repaymentTag = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(REPAYMENT_TAG, INVALID_REPAYMENT_TAG);
        }
    }
    public void setPaymentMode(Cell cell){

        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.paymentMode = null;
            else if (!validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(PAYMENT_MODE, INVALID_PAYMENT_MODE);
            else
                this.paymentMode = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PAYMENT_MODE, INVALID_PAYMENT_MODE);
        }
    }
    public void setCustomerUtr(Cell cell){
        try {

            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals("")){
                this.customerUtr = null;
              return;
            }
           if (!validateFields(convertIntoString(cell),UTR_REGEX))
                exceptions.put(CUSTOMER_UTR, INVALID_CUSTOMER_UTR);
            else
                this.customerUtr = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(CUSTOMER_UTR, INVALID_CUSTOMER_UTR);
        }


    }
    public void setLenderSettlementUtr(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals("")){
                exceptions.put(LENDER_SETTLEMENT_UTR,EMPTY_LENDER_SETTLEMENT_UTR );
                return;
            }
//            String originalContent = cell.getStringCellValue();
//            String modifiedContent = originalContent.replaceAll("^\"|\"$", "");
            if (!validateFields(convertIntoString(cell), UTR_REGEX))
                exceptions.put(LENDER_SETTLEMENT_UTR, INVALID_LENDER_SETTLEMENT_UTR);
            else
                this.lenderSettlementUtr = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(LENDER_SETTLEMENT_UTR, INVALID_LENDER_SETTLEMENT_UTR);
        }
    }
    public void setLenderLoanId(Cell cell){

        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.lenderLoanId = null;
            else if (!validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(LENDER_LOAN_ID, INVALID_LENDER_LOAN_ID);
            else
                this.lenderLoanId = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(LENDER_LOAN_ID, INVALID_LENDER_LOAN_ID);
        }
    }
    public void setLenderName(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.lenderName = null;
            else if (!validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(LENDER_NAME, INVALID_LENDER_NAME);
            else
                this.lenderName = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(LENDER_NAME, INVALID_LENDER_NAME);
        }
    }

    public void setLenderSettlementDate(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(LENDER_SETTLEMENT_DATE,EMPTY_LENDER_SETTLEMENT_DATE );
            else if (!validateFields(formatDateField(cell), DATE_FORMAT_REGEX))
                exceptions.put(LENDER_SETTLEMENT_DATE, INVALID_LENDER_SETTLEMENT_DATE_FORMAT);
            else
                try {
                    this.lenderSettlementDate = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
                } catch (Exception e) {
                    exceptions.put(LENDER_SETTLEMENT_DATE, INVALID_LENDER_SETTLEMENT_DATE_FORMAT);
                }
        } catch (Exception ex) {
            exceptions.put(LENDER_SETTLEMENT_DATE, INVALID_LENDER_SETTLEMENT_DATE_FORMAT);
        }
    }




    private boolean emptyOrNullNumericCell(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return true;
        }else if ((cell.getCellType() == CellType.STRING && cell.getStringCellValue().isEmpty()) || (cell.getCellType() == CellType.FORMULA && cell.getStringCellValue().isEmpty())) {
            return true;
        }else if ((cell.getCellType() == CellType.STRING && Objects.equals(convertIntoString(cell), "-")) ||(cell.getCellType() == CellType.FORMULA && Objects.equals(convertIntoString(cell), "-")))
            return true;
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

}
