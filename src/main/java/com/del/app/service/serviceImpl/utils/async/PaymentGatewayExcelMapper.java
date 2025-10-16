package com.del.app.service.serviceImpl.utils.async;

import com.del.app.utils.CommonUtils;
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
import static com.del.app.constants.ValidationConstants.ISO_TIMESTAMP_FORMAT;
import static com.del.app.utils.CommonUtils.formatDateField;
import static com.del.app.utils.CommonUtils.validateFields;

@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class PaymentGatewayExcelMapper {

    Map<String, String> exceptions = new LinkedHashMap<>();
    String platformBillId;
    String billerBillId;
    String billerId;
    String billerMcc;
    String platformBillStatus;
    BigDecimal amountTotal;
    String campaignId;
    String transactionNote;
    BigDecimal amountPaid;
    String paymentInstrument;
    Date paymentDate;
    String paymentReferenceId;
    String paymentReceipt;
    String paymentNetwork;
    String payerVpa;
    BigDecimal bpcTotal;
    BigDecimal bpcPercentage;
    BigDecimal bpcFlat;
    Float gstTotal;
    BigDecimal gstPercentage;
    BigDecimal gstFlat;
    Date settlementDate;
    String settlementUtr;
    String primaryAccountNumber;
    String primaryAccountIfsc;
    String primaryAccountName;
    BigDecimal primaryAccountSettlementAmount;
    BigDecimal totalSettlementAmount;
    String split;
    Date settlementSplit1Date;
    String settlementSplit1Utr;
    String settlementSplit1Name;
    String settlementSplit1Id;
    String settlementSplit1Ifsc;
    BigDecimal settlementSplit1Amount;
    Date settlementSplit2Date;
    String settlementSplit2Utr;
    String settlementSplit2Name;
    String settlementSplit2Id;
    String settlementSplit2Ifsc;
    BigDecimal settlementSplit2Amount;
    Date settlementSplit3Date;
    String settlementSplit3Utr;
    String settlementSplit3Name;
    String settlementSplit3Id;
    String settlementSplit3Ifsc;
    BigDecimal settlementSplit3Amount;




    public void setPlatformBillId(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.platformBillId = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(PLATFORM_BILL_ID, INVALID_PLATFORM_BILL_ID);
            else
                this.platformBillId = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PLATFORM_BILL_ID, INVALID_PLATFORM_BILL_ID);
        }
    }

    public void setBillerId(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.billerId = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(BILLER_ID, INVALID_BILLER_ID);
            else
                this.billerId = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(BILLER_ID, INVALID_BILLER_ID);
        }
    }


    public void setBillerMcc(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.billerMcc = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(BILLER_MCC, INVALID_BILLER_MCC);
            else
                this.billerMcc = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(BILLER_MCC, INVALID_BILLER_MCC);
        }
    }

    public void setPlatformBillStatus(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.platformBillStatus = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(PLATFORM_BILL_STATUS, INVALID_PLATFORM_BILL_STATUS);
            else
                this.platformBillStatus = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PLATFORM_BILL_STATUS, INVALID_PLATFORM_BILL_STATUS);
        }

    }

    public void setAmountTotal(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.amountTotal = null;
            else if (numericCellType(cell))
                exceptions.put(AMOUNT_TOTAL, INVALID_AMOUNT_TOTAL);
            else if (!CommonUtils.validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(AMOUNT_TOTAL, INVALID_AMOUNT_TOTAL_TYPE);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA)
                try {
                if (Objects.equals(convertIntoString(cell), "-")){
                    this.amountTotal = BigDecimal.ZERO;
                }else
                    this.amountTotal = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(AMOUNT_TOTAL, INVALID_AMOUNT_TOTAL);
                }
            else
                this.amountTotal = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(AMOUNT_TOTAL, INVALID_AMOUNT_TOTAL);
        }
    }

    public void setCampaignId(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.campaignId = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(CAMPAIGN_ID, INVALID_CAMPAIGN_ID);
            else
                this.campaignId = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(CAMPAIGN_ID, INVALID_CAMPAIGN_ID);
        }
    }

    public void setTransactionNote(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.transactionNote = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(TRANSACTION_NOTE, INVALID_TRANSACTION_NOTE);
            else
                this.transactionNote = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(TRANSACTION_NOTE, INVALID_TRANSACTION_NOTE);
        }

    }



    public void setPaymentInstrument(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.paymentInstrument = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(PAYMENT_INSTRUMENT, INVALID_PAYMENT_INSTRUMENT);
            else
                this.paymentInstrument = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PAYMENT_INSTRUMENT, INVALID_PAYMENT_INSTRUMENT);
        }

    }

    public void setPaymentReferenceId(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals("")){
                this.paymentReferenceId = null;
                return;
            }

             if (!CommonUtils.validateFields(convertIntoString(cell), UTR_REGEX))
                exceptions.put(PAYMENT_REFERENCE_ID, INVALID_PAYMENT_REFERENCE_ID);
            else
                this.paymentReferenceId = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PAYMENT_REFERENCE_ID, INVALID_PAYMENT_REFERENCE_ID);
        }

    }

    public void setPaymentReceipt(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.paymentReceipt = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(PAYMENT_RECEIPT, INVALID_PAYMENT_RECEIPT);
            else
                this.paymentReceipt = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PAYMENT_RECEIPT, INVALID_PAYMENT_RECEIPT);
        }

    }
    public void setPaymentNetwork(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.paymentNetwork = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(PAYMENT_NETWORK, INVALID_PAYMENT_NETWORK);
            else
                this.paymentNetwork = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PAYMENT_NETWORK, INVALID_PAYMENT_NETWORK);
        }

    }
    public void setPayerVpa(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.payerVpa = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(PAYER_VPA, INVALID_PAYER_VPA);
            else
                this.payerVpa = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PAYER_VPA, INVALID_PAYER_VPA);
        }
    }

    public void setBpcTotal(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.bpcTotal = null;
            else if (numericCellType(cell))
                exceptions.put(BPC_TOTAL, INVALID_BPC_TOTAL);
            else if (!CommonUtils.validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(BPC_TOTAL, INVALID_BPC_TOTAL);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA) {
                try {
                    if (Objects.equals(convertIntoString(cell), "-")) {
                        this.bpcTotal = BigDecimal.ZERO;
                    } else
                        this.bpcTotal = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(BPC_TOTAL, INVALID_BPC_TOTAL);
                }
            }
            else
                this.bpcTotal = BigDecimal.valueOf((cell.getNumericCellValue()));
        } catch (Exception ex) {
            exceptions.put(BPC_TOTAL, INVALID_BPC_TOTAL);
        }
    }


    public void setBpcPercentage(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.bpcPercentage = null;
            else if (numericCellType(cell))
                exceptions.put(BPC_PERCENTAGE, INVALID_BPC_PERCENTAGE);
            else if (!CommonUtils.validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(BPC_PERCENTAGE, INVALID_BPC_PERCENTAGE);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA) {
                try {
                    if (Objects.equals(convertIntoString(cell), "-")) {
                        this.bpcPercentage = BigDecimal.ZERO;
                    } else
                        this.bpcPercentage = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(BPC_PERCENTAGE, INVALID_BPC_PERCENTAGE);
                }
            }
            else
                this.bpcPercentage = BigDecimal.valueOf((cell.getNumericCellValue()));
        } catch (Exception ex) {
            exceptions.put(BPC_PERCENTAGE, INVALID_BPC_PERCENTAGE);
        }
    }

    public void setBpcFlat(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.bpcFlat = null;
            else if (numericCellType(cell))
                exceptions.put(BPC_FLAT, INVALID_BPC_FLAT);
            else if (!CommonUtils.validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(BPC_FLAT, INVALID_BPC_FLAT);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA) {
                try {
                    if (Objects.equals(convertIntoString(cell), "-")) {
                        this.bpcFlat = BigDecimal.ZERO;
                    } else
                        this.bpcFlat = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(BPC_FLAT, INVALID_BPC_FLAT);
                }
            }
            else
                this.bpcFlat = BigDecimal.valueOf((cell.getNumericCellValue()));
        } catch (Exception ex) {
            exceptions.put(BPC_FLAT, INVALID_BPC_FLAT);
        }
    }

    public void  setGstTotal(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.gstTotal = null;
            else if (numericCellType(cell))
                exceptions.put(GST_TOTAL, INVALID_GST_TOTAL);
            else if (!CommonUtils.validateFields(convertIntoString(cell), FLOAT_REGEX))
                exceptions.put(GST_TOTAL, INVALID_GST_TOTAL);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA) {
                try {
                    if (Objects.equals(convertIntoString(cell), "-")) {
                        this.gstTotal = 0.0f;
                    } else
                        this.gstTotal = Float.parseFloat(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(GST_TOTAL, INVALID_GST_TOTAL);
                }
            }
            else
                this.gstTotal = (float)(cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(GST_TOTAL, INVALID_GST_TOTAL);
        }
    }


    public void setGstPercentage(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.gstPercentage = null;
            else if (numericCellType(cell))
                exceptions.put(GST_PERCENTAGE, INVALID_GST_PERCENTAGE);
            else if (!CommonUtils.validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(GST_PERCENTAGE, INVALID_GST_PERCENTAGE);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA) {
                try {
                    if (Objects.equals(convertIntoString(cell), "-")) {
                        this.gstPercentage = BigDecimal.ZERO;
                    } else
                        this.gstPercentage = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(GST_PERCENTAGE, INVALID_GST_PERCENTAGE);
                }
            }
            else
                this.gstPercentage = BigDecimal.valueOf((cell.getNumericCellValue()));
        } catch (Exception ex) {
            exceptions.put(GST_PERCENTAGE, INVALID_GST_PERCENTAGE);
        }
    }

    public void setGstFlat(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.gstFlat = null;
            else if (numericCellType(cell))
                exceptions.put(GST_FLAT, INVALID_GST_FLAT);
            else if (!CommonUtils.validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(GST_FLAT, INVALID_GST_FLAT);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA) {
                try {
                    if (Objects.equals(convertIntoString(cell), "-")) {
                        this.gstFlat = BigDecimal.ZERO;
                    } else
                        this.gstFlat = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(GST_FLAT, INVALID_GST_FLAT);
                }
            }
            else
                this.gstFlat = BigDecimal.valueOf((cell.getNumericCellValue()));
        } catch (Exception ex) {
            exceptions.put(GST_FLAT, INVALID_GST_FLAT);
        }
    }

    public void setSettlementUtr(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals("")){
                exceptions.put(SETTLEMENT_UTR, EMPTY_SETTLEMENT_UTR);
                return;
            }
            if (!CommonUtils.validateFields(convertIntoString(cell), UTR_REGEX))
                exceptions.put(SETTLEMENT_UTR, INVALID_SETTLEMENT_UTR);
            else
                this.settlementUtr = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SETTLEMENT_UTR, INVALID_SETTLEMENT_UTR);
        }
    }
    public void setPrimaryAccountNumber(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.primaryAccountNumber = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(PRIMARY_ACCOUNT_NUMBER, INVALID_PRIMARY_ACCOUNT_NUMBER);
            else
                this.primaryAccountNumber = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PRIMARY_ACCOUNT_NUMBER, INVALID_PRIMARY_ACCOUNT_NUMBER);
        }
    }
    public void setPrimaryAccountIfsc(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.primaryAccountIfsc = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(PRIMARY_ACCOUNT_IFSC, INVALID_PRIMARY_ACCOUNT_IFSC);
            else
                this.primaryAccountIfsc = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PRIMARY_ACCOUNT_IFSC, INVALID_PRIMARY_ACCOUNT_IFSC);
        }
    }
    public void setPrimaryAccountName(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.primaryAccountName = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(PRIMARY_ACCOUNT_NAME, INVALID_PRIMARY_ACCOUNT_NAME);
            else
                this.primaryAccountName = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PRIMARY_ACCOUNT_NAME, INVALID_PRIMARY_ACCOUNT_NAME);
        }
    }

    public void setPrimaryAccountSettlementAmount(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.primaryAccountSettlementAmount = null;
            else if (numericCellType(cell))
                exceptions.put(PRIMARY_ACCOUNT_SETTLEMENT_AMOUNT, INVALID_PRIMARY_ACCOUNT_SETTLEMENT_AMOUNT);
            else if (!CommonUtils.validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(PRIMARY_ACCOUNT_SETTLEMENT_AMOUNT, INVALID_PRIMARY_ACCOUNT_SETTLEMENT_AMOUNT);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA)
                try {
                    if (Objects.equals(convertIntoString(cell), "-")) {
                        this.primaryAccountSettlementAmount = BigDecimal.ZERO;
                    } else
                        this.primaryAccountSettlementAmount = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(PRIMARY_ACCOUNT_SETTLEMENT_AMOUNT, INVALID_PRIMARY_ACCOUNT_SETTLEMENT_AMOUNT);
                }
            else
                this.primaryAccountSettlementAmount = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(PRIMARY_ACCOUNT_SETTLEMENT_AMOUNT, INVALID_PRIMARY_ACCOUNT_SETTLEMENT_AMOUNT);
        }
    }

    public void setTotalSettlementAmount(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.totalSettlementAmount = BigDecimal.ZERO;
            else if (numericCellType(cell))
                exceptions.put(TOTAL_SETTLEMENT_AMOUNT, INVALID_TOTAL_SETTLEMENT_AMOUNT);
            else if (!CommonUtils.validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(TOTAL_SETTLEMENT_AMOUNT, INVALID_TOTAL_SETTLEMENT_AMOUNT);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA) {
                try {
                    if (Objects.equals(convertIntoString(cell), "-")) {
                        this.totalSettlementAmount = BigDecimal.ZERO;
                    } else
                        this.totalSettlementAmount = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(TOTAL_SETTLEMENT_AMOUNT, INVALID_TOTAL_SETTLEMENT_AMOUNT);
                }
            }
            else
                this.totalSettlementAmount = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(TOTAL_SETTLEMENT_AMOUNT, INVALID_TOTAL_SETTLEMENT_AMOUNT);
        }
    }


    public void setSplit(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.split = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(SPLIT, INVALID_SPLIT);
            else
                this.split = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SPLIT, INVALID_SPLIT);
        }
    }

    public void setSettlementSplit1Date(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.settlementSplit1Date =null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), DATE_TIME_STAMP_FORMAT_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_1_DATE, INVALID_SETTLEMENT_SPLIT_1_DATE);
            else
                try {
                    this.settlementSplit1Date = new SimpleDateFormat(ISO_TIMESTAMP_FORMAT).parse(convertIntoString(cell));
                } catch (Exception e) {
                    exceptions.put(SETTLEMENT_SPLIT_1_DATE, INVALID_SETTLEMENT_SPLIT_1_DATE);
                }
        } catch (Exception ex) {
            exceptions.put(SETTLEMENT_SPLIT_1_DATE, INVALID_SETTLEMENT_SPLIT_1_DATE);
        }
    }


    public void setSettlementSplit1Utr(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals("")){
                this.settlementSplit1Utr = null;
                return;
            }
//            String originalContent = cell.getStringCellValue();
//            String modifiedContent = originalContent.replaceAll("^\"|\"$", "");
          if (!CommonUtils.validateFields(convertIntoString(cell), UTR_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_1_UTR, INVALID_SETTLEMENT_SPLIT_1_UTR);
            else
                this.settlementSplit1Utr = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SETTLEMENT_SPLIT_1_UTR, INVALID_SETTLEMENT_SPLIT_1_UTR);
        }
    }
    public void setSettlementSplit1Name(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.settlementSplit1Name = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_1_NAME, INVALID_SETTLEMENT_SPLIT_1_NAME);
            else
                this.settlementSplit1Name = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SETTLEMENT_SPLIT_1_NAME, INVALID_SETTLEMENT_SPLIT_1_NAME);
        }
    }
    public void setSettlementSplit1Id(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.settlementSplit1Id = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_1_ID, INVALID_SETTLEMENT_SPLIT_1_ID);
            else
                this.settlementSplit1Id = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SETTLEMENT_SPLIT_1_ID, INVALID_SETTLEMENT_SPLIT_1_ID);
        }
    }
    public void setSettlementSplit1Ifsc(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.settlementSplit1Ifsc = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_1_IFSC, INVALID_SETTLEMENT_SPLIT_1_IFSC);
            else
                this.settlementSplit1Ifsc = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SETTLEMENT_SPLIT_1_IFSC, INVALID_SETTLEMENT_SPLIT_1_IFSC);
        }
    }

    public void setSettlementSplit1Amount(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.settlementSplit1Amount = null;
            else if (numericCellType(cell))
                exceptions.put(SETTLEMENT_SPLIT_1_AMOUNT, INVALID_SETTLEMENT_SPLIT_1_AMOUNT);
            else if (!CommonUtils.validateFields(convertIntoString(cell), "^\\d*\\.?\\d+$"))
                exceptions.put(SETTLEMENT_SPLIT_1_AMOUNT, INVALID_SETTLEMENT_SPLIT_1_AMOUNT);
            else if (cell.getCellType() == CellType.STRING  || cell.getCellType() == CellType.FORMULA) {
                try {
                    if (Objects.equals(convertIntoString(cell), "-")) {
                        this.settlementSplit1Amount = BigDecimal.ZERO;
                    } else
                        this.settlementSplit1Amount = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(SETTLEMENT_SPLIT_1_AMOUNT, INVALID_SETTLEMENT_SPLIT_1_AMOUNT);
                }
            }
            else
                this.settlementSplit1Amount = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(SETTLEMENT_SPLIT_1_AMOUNT, INVALID_SETTLEMENT_SPLIT_1_AMOUNT);
        }
    }
    public void setSettlementSplit2Date(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.settlementSplit2Date =null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), DATE_TIME_STAMP_FORMAT_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_2_DATE, INVALID_SETTLEMENT_SPLIT_2_DATE);
            else
                try {
                    this.settlementSplit2Date = new SimpleDateFormat(ISO_TIMESTAMP_FORMAT).parse(convertIntoString(cell));
                } catch (Exception e) {
                    exceptions.put(SETTLEMENT_SPLIT_2_DATE, INVALID_SETTLEMENT_SPLIT_2_DATE);
                }
        } catch (Exception ex) {
            exceptions.put(SETTLEMENT_SPLIT_2_DATE, INVALID_SETTLEMENT_SPLIT_2_DATE);
        }
    }


    public void setSettlementSplit2Utr(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals("")){
                this.settlementSplit2Utr = null;
                return;
            }
            if (!CommonUtils.validateFields(convertIntoString(cell), UTR_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_2_UTR, INVALID_SETTLEMENT_SPLIT_2_UTR);
            else
                this.settlementSplit2Utr = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SETTLEMENT_SPLIT_2_UTR, INVALID_SETTLEMENT_SPLIT_2_UTR);
        }
    }
    public void setSettlementSplit2Name(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.settlementSplit2Name = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_2_NAME, INVALID_SETTLEMENT_SPLIT_2_NAME);
            else
                this.settlementSplit2Name = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SETTLEMENT_SPLIT_2_NAME, INVALID_SETTLEMENT_SPLIT_2_NAME);
        }
    }
    public void setSettlementSplit2Id(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.settlementSplit2Id = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_1_ID, INVALID_SETTLEMENT_SPLIT_2_ID);
            else
                this.settlementSplit2Id = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SETTLEMENT_SPLIT_2_ID, INVALID_SETTLEMENT_SPLIT_2_ID);
        }
    }
    public void setSettlementSplit2Ifsc(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.settlementSplit2Ifsc = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_2_IFSC, INVALID_SETTLEMENT_SPLIT_2_IFSC);
            else
                this.settlementSplit2Ifsc = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SETTLEMENT_SPLIT_2_IFSC, INVALID_SETTLEMENT_SPLIT_2_IFSC);
        }
    }

    public void setSettlementSplit2Amount(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.settlementSplit2Amount = null;
            else if (numericCellType(cell))
                exceptions.put(SETTLEMENT_SPLIT_1_AMOUNT, INVALID_SETTLEMENT_SPLIT_2_AMOUNT);
            else if (!CommonUtils.validateFields(convertIntoString(cell), "^\\d*\\.?\\d+$"))
                exceptions.put(SETTLEMENT_SPLIT_1_AMOUNT, INVALID_SETTLEMENT_SPLIT_2_AMOUNT);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA) {
                try {
                    if (Objects.equals(convertIntoString(cell), "-")) {
                        this.settlementSplit2Amount = BigDecimal.ZERO;
                    } else
                        this.settlementSplit2Amount = BigDecimal.valueOf(Long.valueOf(convertIntoString(cell)));
                } catch (Exception ex) {
                    exceptions.put(SETTLEMENT_SPLIT_1_AMOUNT, INVALID_SETTLEMENT_SPLIT_2_AMOUNT);
                }
            }
            else
                this.settlementSplit2Amount = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(SETTLEMENT_SPLIT_1_AMOUNT, INVALID_SETTLEMENT_SPLIT_2_AMOUNT);
        }
    }

    public void setSettlementSplit3Date(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.settlementSplit3Date =null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), DATE_TIME_STAMP_FORMAT_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_3_DATE, INVALID_SETTLEMENT_SPLIT_3_DATE);
            else
                try {
                    this.settlementSplit3Date = new SimpleDateFormat(ISO_TIMESTAMP_FORMAT).parse(convertIntoString(cell));
                } catch (Exception e) {
                    exceptions.put(SETTLEMENT_SPLIT_3_DATE, INVALID_SETTLEMENT_SPLIT_3_DATE);
                }
        } catch (Exception ex) {
            exceptions.put(SETTLEMENT_SPLIT_3_DATE, INVALID_SETTLEMENT_SPLIT_3_DATE);
        }
    }


    public void setSettlementSplit3Utr(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals("")){
                this.settlementSplit3Utr = null;
                return;
            }
           if (!CommonUtils.validateFields(convertIntoString(cell), UTR_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_3_UTR, INVALID_SETTLEMENT_SPLIT_3_UTR);
            else
                this.settlementSplit3Utr = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SETTLEMENT_SPLIT_3_UTR, INVALID_SETTLEMENT_SPLIT_3_UTR);
        }
    }
    public void setSettlementSplit3Name(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.settlementSplit3Name = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_3_NAME, INVALID_SETTLEMENT_SPLIT_3_NAME);
            else
                this.settlementSplit3Name = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SETTLEMENT_SPLIT_3_NAME, INVALID_SETTLEMENT_SPLIT_3_NAME);
        }
    }
    public void setSettlementSplit3Id(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.settlementSplit3Id = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_3_ID, INVALID_SETTLEMENT_SPLIT_3_ID);
            else
                this.settlementSplit3Id = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SETTLEMENT_SPLIT_3_ID, INVALID_SETTLEMENT_SPLIT_2_ID);
        }
    }
    public void setSettlementSplit3Ifsc(Cell cell){
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(""))
                this.settlementSplit3Ifsc = null;
            else if (!CommonUtils.validateFields(convertIntoString(cell), ASCII_CHAR_REGEX))
                exceptions.put(SETTLEMENT_SPLIT_3_IFSC, INVALID_SETTLEMENT_SPLIT_3_IFSC);
            else
                this.settlementSplit3Ifsc = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(SETTLEMENT_SPLIT_3_IFSC, INVALID_SETTLEMENT_SPLIT_3_IFSC);
        }
    }

    public void setSettlementSplit3Amount(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                this.settlementSplit3Amount = null;
            else if (numericCellType(cell))
                exceptions.put(SETTLEMENT_SPLIT_3_AMOUNT, INVALID_SETTLEMENT_SPLIT_3_AMOUNT);
            else if (!CommonUtils.validateFields(convertIntoString(cell), "^\\d*\\.?\\d+$"))
                exceptions.put(SETTLEMENT_SPLIT_3_AMOUNT, INVALID_SETTLEMENT_SPLIT_3_AMOUNT);
            else if (cell.getCellType() == CellType.STRING || cell.getCellType() == CellType.FORMULA) {
                try {
                    if (Objects.equals(convertIntoString(cell), "-")) {
                        this.settlementSplit3Amount = BigDecimal.ZERO;
                    } else
                        this.settlementSplit3Amount = BigDecimal.valueOf(Long.valueOf(convertIntoString(cell)));
                } catch (Exception ex) {
                    exceptions.put(SETTLEMENT_SPLIT_3_AMOUNT, INVALID_SETTLEMENT_SPLIT_3_AMOUNT);
                }
            }
            else
                this.settlementSplit3Amount = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(SETTLEMENT_SPLIT_3_AMOUNT, INVALID_SETTLEMENT_SPLIT_3_AMOUNT);
        }
    }

//Mandatory
    public void setPaymentDate(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(PAYMENT_DATE, EMPTY_PAYMENT_DATE);
            else if (!CommonUtils.validateFields(convertIntoString(cell), DATE_TIME_STAMP_FORMAT_REGEX))
                exceptions.put(PAYMENT_DATE, INVALID_DATE_FORMAT);
            else{
                try {
                    this.paymentDate = new SimpleDateFormat(ISO_TIMESTAMP_FORMAT).parse(convertIntoString(cell));
                } catch (Exception e) {
                    exceptions.put(PAYMENT_DATE, INVALID_DATE_FORMAT);
                }
            }
        } catch (Exception ex) {
            exceptions.put(PAYMENT_DATE, INVALID_DATE_FORMAT);
        }
    }

    public void setBillerBillId(Cell cell) {
        try {
            if (emptyOrNullStringCell(cell))
                exceptions.put(BILLER_BILL_ID, EMPTY_BILLER_BILL_ID);
            else if (stringCellType(cell))
                exceptions.put(BILLER_BILL_ID, INVALID_BILLER_BILL_ID_TYPE);
            else if (!validateFields(convertIntoString(cell), "^([a-zA-Z0-9\\s]*-\\s*[a-zA-Z0-9\\s]*-\\s*[a-zA-Z0-9\\s]*)$"))
                exceptions.put(BILLER_BILL_ID, BILLER_BILL_ID_MUST_BE_AS_PER_REGEX);
            else
                this.billerBillId = convertIntoString(cell);
        } catch (Exception ex) {
            exceptions.put(BILLER_BILL_ID, INVALID_BILLER_BILL_ID_TYPE);
        }
    }

    public void setSettlementDate(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(SETTLEMENT_DATE, EMPTY_SETTLEMENT_DATE);
            else if (!CommonUtils.validateFields(convertIntoString(cell), DATE_TIME_STAMP_FORMAT_REGEX))
                exceptions.put(SETTLEMENT_DATE, INVALID_SETTLEMENT_DATE_FORMAT);
            else
                try {
                    this.settlementDate = new SimpleDateFormat(ISO_TIMESTAMP_FORMAT).parse(convertIntoString(cell));
                } catch (Exception e) {
                    exceptions.put(SETTLEMENT_DATE, INVALID_SETTLEMENT_DATE_FORMAT);
                }
        } catch (Exception ex) {
            exceptions.put(SETTLEMENT_DATE, INVALID_SETTLEMENT_DATE_FORMAT);
        }
    }

    public void setAmountPaid(Cell cell){
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(AMOUNT_PAID, EMPTY_AMOUNT_PAID);
            else if (numericCellType(cell))
                exceptions.put(AMOUNT_PAID, INVALID_AMOUNT_PAID_TYPE);
            else if (!CommonUtils.validateFields(convertIntoString(cell), DECIMAL_REGEX))
                exceptions.put(AMOUNT_PAID, INVALID_AMOUNT_PAID_TYPE);
            else if (cell.getCellType() == CellType.STRING|| cell.getCellType() == CellType.FORMULA)
                try {

                    if (new BigDecimal(convertIntoString(cell)).compareTo(BigDecimal.ZERO) <= 0) {
                        exceptions.put(AMOUNT_PAID, AMOUNT_PAID_LESS_THAN_0);
                    }else {
                        this.amountPaid =  new BigDecimal(convertIntoString(cell));
                    }
                } catch (Exception ex) {
                    exceptions.put(AMOUNT_PAID, INVALID_AMOUNT_PAID_TYPE);
                }
            else{
                if (BigDecimal.valueOf(cell.getNumericCellValue()).compareTo(BigDecimal.ZERO) <= 0) {
                    exceptions.put(AMOUNT_PAID, AMOUNT_PAID_LESS_THAN_0);
                }else {
                    this.amountPaid =  BigDecimal.valueOf(cell.getNumericCellValue());
                }
            }
        } catch (Exception ex) {
            exceptions.put(AMOUNT_PAID, INVALID_AMOUNT_PAID_TYPE);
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
}
