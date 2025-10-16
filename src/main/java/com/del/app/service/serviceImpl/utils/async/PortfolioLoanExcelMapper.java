package com.del.app.service.serviceImpl.utils.async;

import com.del.app.entity.BureauAccountType;
import com.del.app.enums.BureauReporting;
import com.del.app.enums.LoanStatus;
import com.del.app.enums.OwnershipIndicator;
import com.del.app.repository.BureauAccountTypeRepository;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.ValidationConstants.ISO_DATE_FORMAT;
import static com.del.app.utils.CommonUtils.*;
import static com.del.app.utils.ConstantsUtils.*;

@Component
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
@Scope(value ="prototype")
public class PortfolioLoanExcelMapper {

    @Autowired
    BureauAccountTypeRepository bureauAccountTypeRepository;

    Map<String, String> exceptions = new LinkedHashMap<>();
    Long userId;
    Long portLoanDetailsId;
    Long portLoanDetailsInfoId;
    Long portfolioDetailsId;
    String delLoanId;
    String lenderCode; //AA
    String intermediaryCode; //BB
    String portfolioNumber; //CC
    String eSeqNo; //EEEEE
    BigDecimal portfolioVersion;
    String portfolioName;
    Long portJobDetailsId;
    @Enumerated(EnumType.STRING)
    LoanStatus loanStatus;
    BigDecimal amountRecoveredByLender;
    //excel records
    Long delId; //FFFF
    String lenderId;
    String gender;
    Date dateOfLoanDisbursal;
    BigDecimal initialLoanAmount;
    BigDecimal principalOutstanding;
    BigDecimal amountOutstandingOnDate;
    Date dateOfLastPayment;
    Long zipcode;
    Date loanSanctionDate;
    String borrowersName;
    String addressKycDocument;
    String emailId;
    String phoneNumberAtTimeOfDisbursal;
    Long loanTenure;
    BigDecimal loanInterest;
    String bankAccountDetailsOfLoan;
    BigDecimal amountDisbursedToLoanAccount;
    String utrNumberForPayment;
    BigDecimal interestValue;
    BigDecimal penalInterestValue;
    Long dpd;
    Long noOfPayments;
    BigDecimal amount;
    String modeOfPayment;
    String neftOrUpiDetails;
    String currentPostalAddress;
    String currentPhoneNumber;
    Long numberOfEmiPaid;
    @Column(columnDefinition = "TEXT")
    String loanDocument;
    String loanDocumentMail;
    String bureauReportingByOriginalLender;
    String purposeOfLoan;
    BigDecimal familyIncome;
    String restructured; //DD
    String ifRestructuredOriginalLoanDetails;
    String anyLegalAction;
    Date dateOfBirth;
    Long aadhaarNumber;
    String panCardNumber;
    String drivingLicenceNumber;
    String passportNumber;
    String votersIdNumber;
    BigDecimal lastPaymentAmount;
//    String rentAgreement;
//    String insuranceReceipt;
    Boolean nocSent;
    String borrowerKycNumber;
    String bankAccountNumber;
    String bankIfsc;
    String branchAddress;
    Date nocSentDate;
    /*New Columns*/
    String emailId2;
    String officePhoneNumber;
    String otherNumber;
    Long zipcode2;
    String kycDocs;
    Date drivingLicenseIssueDate;
    Date drivingLicenseExpiryDate;
    Date passportIssueDate;
    Date passportExpiryDate;
    String rationCardNumber;
    String otherOvd;
    @Column(columnDefinition = "TEXT")
    String loanPurchasedIntimationToBorrower;
    BigDecimal principalOutstandingOnTakeoverDate;
    BigDecimal totalOutstandingOnTakeoverDate;
    Date dateOfLastPaymentOnTakeoverDate;
    BigDecimal interestAmountOnTakeoverDate;
    BigDecimal penalInterestAmountOnTakeoverDate;
    BigDecimal emiAmount;
    String paymentFrequency;
    Long dpdOnTakeoverDate;
    String occupationTypeOfBorrower;
    String incomeFreq;
    String ownershipIndicator;
    Long noOfPaymentsDone;
    Date accountClosedSettledDate;
    BigDecimal bureauScore;
    BigDecimal internalScore;
    @Column(columnDefinition = "TEXT")
    String dateOfEachPayment;
    @Column(columnDefinition = "TEXT")
    String amountOfEachPayment;
    @Column(columnDefinition = "TEXT")
    String statementOfAccount;
    @Column(columnDefinition = "TEXT")
    String processNote;
    @Column(columnDefinition = "TEXT")
    String loanTaken;
    BigDecimal excessPayment;

    public void setDelId(Cell cell) {
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(DEL_ID, EMPTY_DEL_ID);
            else if (numericCellType(cell))
                exceptions.put(DEL_ID, INVALID_DEL_ID_TYPE);
            else if (!validateFields(convertIntoString(cell), FOUR_DIGITS_REGEX))
                exceptions.put(DEL_ID, DEL_ID_MUST_BE_OF_4_DIGITS);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                try {
                    this.delId = Long.valueOf(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(DEL_ID, INVALID_DEL_ID_TYPE);
                }
            else
                this.delId = Long.valueOf((long) cell.getNumericCellValue()); //TODO TEST THIS
        } catch (Exception ex) {
            exceptions.put(DEL_ID, INVALID_DEL_ID);
        }
    }

    public void setLenderId(Cell cell) {
        try {
            if (emptyOrNullStringCell(cell))
                exceptions.put(LENDER_ID, EMPTY_LENDER_ID);
            else if (stringCellType(cell))
                exceptions.put(LENDER_ID, INVALID_LENDER_ID_TYPE);
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(LENDER_ID, LENDER_ID_MUST_BE_OF_ASCII_CHAR);
            else
                this.lenderId = convertIntoString(cell);
        } catch (Exception ex) {
            exceptions.put(LENDER_ID, INVALID_LENDER_ID);
        }
    }

    public void setGender(Cell cell) {
        try {
            if (emptyOrNullStringCell(cell))
                exceptions.put(GENDER, EMPTY_GENDER);
            else if (stringCellType(cell))
                exceptions.put(GENDER, INVALID_GENDER_TYPE);
            else if (!validateFields(convertIntoString(cell).toLowerCase(), GENDER_REGEX))
                exceptions.put(GENDER, GENDER_VALIDATION);
            else
                this.gender = convertIntoString(cell);
        } catch (Exception ex) {
            exceptions.put(GENDER, INVALID_GENDER);
        }
    }

    public void setDateOfLoanDisbursal(Cell cell) {
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(DATE_OF_LOAN_DISBURSAL, EMPTY_DATE_OF_LOAN_DISBURSAL);
            else if (!validateFields(formatDateField(cell), DATE_REGEX))
                exceptions.put(DATE_OF_LOAN_DISBURSAL, INVALID_DATE_OF_LOAN_DISBURSAL);
            else
                try {
                    this.dateOfLoanDisbursal = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
                } catch (Exception e) {
                    exceptions.put(DATE_OF_LOAN_DISBURSAL, INVALID_DATE_OF_LOAN_DISBURSAL_FORMAT);
                }
        } catch (Exception ex) {
            exceptions.put(DATE_OF_LOAN_DISBURSAL, INVALID_DATE_OF_LOAN_DISBURSAL);
        }
    }

    public void setInitialLoanAmount(Cell cell) {
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(INITIAL_LOAN_AMOUNT, EMPTY_INITIAL_LOAN_AMOUNT);
            else if (numericCellType(cell))
                exceptions.put(INITIAL_LOAN_AMOUNT, INVALID_INITIAL_LOAN_AMOUNT_TYPE);
            else if (!validateFields(convertIntoString(cell), DECIMAL_WITHOUT_ZEROS_REGEX))
                exceptions.put(INITIAL_LOAN_AMOUNT, INITIAL_LOAN_AMOUNT_LESS_THAN_6_DIGITS);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                try {
                    this.initialLoanAmount = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(INITIAL_LOAN_AMOUNT, INVALID_INITIAL_LOAN_AMOUNT_TYPE);
                }
            else
                this.initialLoanAmount = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(INITIAL_LOAN_AMOUNT, INVALID_INITIAL_LOAN_AMOUNT);
        }
    }

    public void setPrincipalOutstanding(Cell cell) {
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(PRINCIPAL_OUTSTANDING, EMPTY_PRINCIPAL_OUTSTANDING);
            else if (numericCellType(cell))
                exceptions.put(PRINCIPAL_OUTSTANDING, INVALID_PRINCIPAL_OUTSTANDING_TYPE);
            else if (!validateFields(convertIntoString(cell), DECIMAL_WITH_ZEROS_REGEX))
                exceptions.put(PRINCIPAL_OUTSTANDING, INVALID_PRINCIPAL_OUTSTANDING_LESS_THAN_6_DIGITS);
            else if (new BigDecimal(convertIntoString(cell)).compareTo(new BigDecimal(String.valueOf(this.initialLoanAmount))) > 0)
                exceptions.put(PRINCIPAL_OUTSTANDING, INVALID_PRINCIPAL_OUTSTANDING_LESS_THAN_INITIAL_LOAN_AMOUNT);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                try {
                    this.principalOutstanding = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(PRINCIPAL_OUTSTANDING, INVALID_PRINCIPAL_OUTSTANDING_TYPE);
                }
            else
                this.principalOutstanding = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(PRINCIPAL_OUTSTANDING, INVALID_PRINCIPAL_OUTSTANDING);
        }
    }

    public void setAmountOutstandingOnDate(Cell cell) {
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(AMOUNT_OUTSTANDING, EMPTY_AMOUNT_OUTSTANDING);
            else if (numericCellType(cell))
                exceptions.put(AMOUNT_OUTSTANDING, INVALID_AMOUNT_OUTSTANDING_TYPE);
            else if (!validateFields(convertIntoString(cell), DECIMAL_WITH_ZEROS_REGEX))
                exceptions.put(AMOUNT_OUTSTANDING, AMOUNT_OUTSTANDING_LESS_THAN_6_DIGITS);
            else if (new BigDecimal(convertIntoString(cell)).compareTo(new BigDecimal(String.valueOf(this.principalOutstanding))) < 0)
                exceptions.put(AMOUNT_OUTSTANDING, AMOUNT_OUTSTANDING_GREATER_THAN_PRINCIPAL_OUTSTANDING);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                try {
                    this.amountOutstandingOnDate = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(AMOUNT_OUTSTANDING, INVALID_AMOUNT_OUTSTANDING_TYPE);
                }
            else
                this.amountOutstandingOnDate = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(AMOUNT_OUTSTANDING, INVALID_AMOUNT_OUTSTANDING);
        }
    }

    public void setDateOfLastPayment(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                exceptions.put(DATE_OF_LAST_PAYMENT, INVALID_DATE_OF_LAST_PAYMENT);
            else if (!validateFields(formatDateField(cell), DATE_REGEX))
                exceptions.put(DATE_OF_LAST_PAYMENT, INVALID_DATE_OF_LAST_PAYMENT);
            else
                this.dateOfLastPayment = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
        } catch (Exception ex) {
            exceptions.put(DATE_OF_LAST_PAYMENT, INVALID_DATE_OF_LAST_PAYMENT);
        }
    }

    public void setZipcode(Cell cell) {
        try {
            if (emptyOrNullNumericCell(cell))
                exceptions.put(ZIPCODE, EMPTY_ZIPCODE);
            else if (numericCellType(cell))
                exceptions.put(ZIPCODE, INVALID_ZIPCODE_TYPE);
            else if (!validateFields(convertIntoString(cell), ZIPCODE_REGEX))
                exceptions.put(ZIPCODE, ZIPCODE_DIGITS_MUST_BE_6);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                try {
                    this.zipcode = Long.valueOf(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(ZIPCODE, INVALID_ZIPCODE_TYPE);
                }
            else
                this.zipcode = Long.valueOf((long) cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(ZIPCODE, INVALID_ZIPCODE);
        }
    }

    public void setLoanSanctionDate(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.loanSanctionDate = null;
            else if (!validateFields(formatDateField(cell), DATE_REGEX))
                exceptions.put(LOAN_SANCTION_DATE, INVALID_LOAN_SANCTION_DATE);
            else
                this.loanSanctionDate = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
        } catch (Exception e) {
            exceptions.put(LOAN_SANCTION_DATE, INVALID_LOAN_SANCTION_DATE);
        }
    }

    public void setBorrowersName(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.borrowersName = null;
            else if (!validateFields(convertIntoString(cell), CUSTOM_NAME_REGEX))
                exceptions.put(BORROWERS_NAME, INVALID_BORROWERS_NAME);
            else
                this.borrowersName = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(BORROWERS_NAME, INVALID_BORROWERS_NAME);
        }
    }

    public void setAddressKycDocument(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.addressKycDocument = null;
            else if (!validateFields(convertIntoString(cell), CUSTOM_ADDRESS_REGEX))
                exceptions.put(ADDRESS_AS_PER_KYC_DOCUMENT, INVALID_ADDRESS_AS_PER_KYC_DOCUMENT);
            else
                this.addressKycDocument = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(ADDRESS_AS_PER_KYC_DOCUMENT, INVALID_ADDRESS_AS_PER_KYC_DOCUMENT);
        }
    }

    public void setEmailId(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.emailId = null;
            else if (!validateFields(convertIntoString(cell), MAIL_ID_REGEX))
                exceptions.put(EMAIL_ID, INVALID_EMAIL_ID);
            else
                this.emailId = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(EMAIL_ID, INVALID_EMAIL_ID);
        }
    }

    public void setPhoneNumberAtTimeOfDisbursal(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.phoneNumberAtTimeOfDisbursal = null;
            else if (!validateFields(convertIntoString(cell), PHONE_NUMBER_REGEX))
                exceptions.put(PHONE_AT_TIME_OF_DISBURSAL, INVALID_PHONE_AT_TIME_OF_DISBURSAL);
            else
                this.phoneNumberAtTimeOfDisbursal = cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA) ? convertIntoString(cell) : new DataFormatter().formatCellValue(cell);
        } catch (Exception e) {
            exceptions.put(PHONE_AT_TIME_OF_DISBURSAL, INVALID_PHONE_AT_TIME_OF_DISBURSAL);
        }
    }

    public void setLoanTenure(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.loanTenure = null;
            else if (!validateFields(convertIntoString(cell), LOAN_TENURE_REGEX))
                exceptions.put(LOAN_TENURE, INVALID_LOAN_TENURE);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.loanTenure = Long.valueOf(convertIntoString(cell));
            else
                this.loanTenure = Long.valueOf((long) cell.getNumericCellValue());
        } catch (Exception ex) {
            exceptions.put(LOAN_TENURE, INVALID_LOAN_TENURE);
        }
    }

    public void setLoanInterest(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.loanInterest = null;
            else if (!validateFields(convertIntoString(cell), LOAN_INTEREST_REGEX))
                exceptions.put(LOAN_INTEREST, INVALID_LOAN_INTEREST);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.loanInterest = new BigDecimal(convertIntoString(cell));
            else
                this.loanInterest = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(LOAN_INTEREST, INVALID_LOAN_INTEREST);
        }
    }

    public void setBankAccountDetailsOfLoan(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.bankAccountDetailsOfLoan = null;
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(BANK_ACCOUNT_DETAILS_OF_LOAN, INVALID_BANK_ACCOUNT_DETAILS_OF_LOAN);
            else
                this.bankAccountDetailsOfLoan = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(BANK_ACCOUNT_DETAILS_OF_LOAN, INVALID_BANK_ACCOUNT_DETAILS_OF_LOAN);
        }
    }

    public void setAmountDisbursedToLoanAccount(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.amountDisbursedToLoanAccount = null;
            else if (!validateFields(convertIntoString(cell), DECIMAL_WITHOUT_ZEROS_REGEX))
                exceptions.put(AMOUNT_DISBURSED_TO_LOAN_ACCOUNT, INVALID_AMOUNT_DISBURSED_TO_LOAN_ACCOUNT);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.amountDisbursedToLoanAccount = new BigDecimal(convertIntoString(cell));
            else
                this.amountDisbursedToLoanAccount = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(AMOUNT_DISBURSED_TO_LOAN_ACCOUNT, INVALID_AMOUNT_DISBURSED_TO_LOAN_ACCOUNT);
        }
    }

    public void setUtrNumberForPayment(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.utrNumberForPayment = null;
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(UTR_NUMBER_FOR_PAYMENT, INVALID_UTR_NUMBER_FOR_PAYMENT);
            else
                this.utrNumberForPayment = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(UTR_NUMBER_FOR_PAYMENT, INVALID_UTR_NUMBER_FOR_PAYMENT);
        }
    }

    public void setInterestValue(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.interestValue = null;
            else if (!validateFields(convertIntoString(cell), DECIMAL_WITH_ZEROS_REGEX))
                exceptions.put(INTEREST_VALUE, INVALID_INTEREST_VALUE);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.interestValue = new BigDecimal(convertIntoString(cell));
            else
                this.interestValue = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(INTEREST_VALUE, INVALID_INTEREST_VALUE);
        }
    }

    public void setPenalInterestValue(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.penalInterestValue = null;
            else if (!validateFields(convertIntoString(cell), DECIMAL_WITH_ZEROS_REGEX))
                exceptions.put(PENAL_INTEREST_VALUE, INVALID_PENAL_INTEREST_VALUE);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.penalInterestValue = new BigDecimal(convertIntoString(cell));
            else
                this.penalInterestValue = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(PENAL_INTEREST_VALUE, INVALID_PENAL_INTEREST_VALUE);
        }
    }

    public void setDpd(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.dpd = null;
            else if (!validateFields(convertIntoString(cell), NUMERIC_REGEX) && Long.valueOf(convertIntoString(cell)) >= 0)
                exceptions.put(DPD, INVALID_DPD);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.dpd = Long.valueOf(convertIntoString(cell));
            else
                this.dpd = Long.valueOf((long) cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(DPD, INVALID_DPD);
        }
    }

    public void setNoOfPayments(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.noOfPayments = null;
            else if (!validateFields(convertIntoString(cell), NUMERIC_REGEX))
                exceptions.put(NUMBER_OF_PAYMENTS, INVALID_NUMBER_OF_PAYMENTS);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.noOfPayments = Long.valueOf(convertIntoString(cell));
            else
                this.noOfPayments = Long.valueOf((long) cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(NUMBER_OF_PAYMENTS, INVALID_NUMBER_OF_PAYMENTS);
        }
    }

    public void setAmount(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.amount = null;
            else if (!validateFields(convertIntoString(cell), DECIMAL_WITH_ZEROS_REGEX))
                exceptions.put(AMOUNT_RECEIVED, INVALID_AMOUNT_RECEIVED);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.amount = new BigDecimal(convertIntoString(cell));
            else
                this.amount = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(AMOUNT_RECEIVED, INVALID_AMOUNT_RECEIVED);
        }
    }

    public void setModeOfPayment(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.modeOfPayment = null;
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(MODE_OF_PAYMENT, INVALID_MODE_OF_PAYMENT);
            else
                this.modeOfPayment = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(MODE_OF_PAYMENT, INVALID_MODE_OF_PAYMENT);
        }
    }

    public void setNeftOrUpiDetails(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.neftOrUpiDetails = null;
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(NEFT_OR_UPI_DETAILS, INVALID_NEFT_OR_UPI_DETAILS);
            else
                this.neftOrUpiDetails = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(NEFT_OR_UPI_DETAILS, INVALID_NEFT_OR_UPI_DETAILS);
        }
    }

    public void setCurrentPostalAddress(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.currentPostalAddress = null;
            else if (!validateFields(convertIntoString(cell), CUSTOM_ADDRESS_REGEX))
                exceptions.put(CURRENT_POSTAL_ADDRESS, INVALID_CURRENT_POSTAL_ADDRESS);
            else
                this.currentPostalAddress = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(CURRENT_POSTAL_ADDRESS, INVALID_CURRENT_POSTAL_ADDRESS);
        }
    }

    public void setCurrentPhoneNumber(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.currentPhoneNumber = null;
            else if (!validateFields(convertIntoString(cell), PHONE_NUMBER_REGEX))
                exceptions.put(CURRENT_PHONE_NUMBER, INVALID_CURRENT_PHONE_NUMBER);
            else
                this.currentPhoneNumber = cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA) ? convertIntoString(cell) : new DataFormatter().formatCellValue(cell);
        } catch (Exception e) {
            exceptions.put(CURRENT_PHONE_NUMBER, INVALID_CURRENT_PHONE_NUMBER);
        }
    }

    public void setNumberOfEmiPaid(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.numberOfEmiPaid = null;
            else if (!validateFields(convertIntoString(cell), NUMERIC_REGEX))
                exceptions.put(NUMBER_OF_EMI_PAID, INVALID_NUMBER_OF_EMI_PAID);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.numberOfEmiPaid = Long.valueOf(convertIntoString(cell));
            else
                this.numberOfEmiPaid = Long.valueOf((long) cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(NUMBER_OF_EMI_PAID, INVALID_NUMBER_OF_EMI_PAID);
        }
    }

    public void setLoanDocument(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.loanDocument = null;
            else if (!validateFields(convertIntoString(cell), ASCII_OR_YES_NO_OR_LINK_REGEX))
                exceptions.put(LOAN_DOCUMENT, INVALID_LOAN_DOCUMENT);
            else
                this.loanDocument = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(LOAN_DOCUMENT, INVALID_LOAN_DOCUMENT);
        }
    }

    public void setLoanDocumentMail(Cell cell
    ) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.loanDocumentMail = null;
            else if (!validateFields(convertIntoString(cell), ASCII_OR_YES_NO_OR_LINK_REGEX))
                exceptions.put(LOAN_DOCUMENT_MAIL, INVALID_LOAN_DOCUMENT_MAIL);
            else
                this.loanDocumentMail = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(LOAN_DOCUMENT_MAIL, INVALID_LOAN_DOCUMENT_MAIL);
        }
    }

    public void setBureauReportingByOriginalLender(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.bureauReportingByOriginalLender = BureauReporting.OPEN.name();
            else if (!validateFields(convertIntoString(cell), BUREAU_REPORT_REGEX))
                exceptions.put(BUREAU_REPORTING_BY_ORIGINAL_LENDER, INVALID_BUREAU_REPORTING_BY_ORIGINAL_LENDER);
            else
                this.bureauReportingByOriginalLender = getBureauReportingStatus(convertIntoString(cell)).name();
        } catch (Exception e) {
            exceptions.put(BUREAU_REPORTING_BY_ORIGINAL_LENDER, INVALID_BUREAU_REPORTING_BY_ORIGINAL_LENDER);
        }
    }

    public void setPurposeOfLoan(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.purposeOfLoan = null;
            else if (bureauAccountTypeRepository.existsByCode(convertIntoString(cell).replaceAll("\\s", "")))
                this.purposeOfLoan = convertIntoString(cell).replaceAll("\\s", "");
            else {
                List<BureauAccountType> bureauAccountTypeList = bureauAccountTypeRepository.findAll();

                Map<String, String> accountTypeCodeMap = bureauAccountTypeList.stream()
                        .collect(Collectors.toMap(
                                type -> type.getAccountType().replaceAll("\\s", "").toLowerCase(),
                                BureauAccountType::getCode
                        ));

                String code = accountTypeCodeMap.get(convertIntoString(cell).replaceAll("\\s", "").toLowerCase());

                if (code != null)
                    this.purposeOfLoan = code;
                else
                    exceptions.put(PURPOSE_LOAN, INVALID_PURPOSE_LOAN);
            }
        } catch (Exception e) {
            exceptions.put(PURPOSE_LOAN, INVALID_PURPOSE_LOAN);
        }
    }

    public void setFamilyIncome(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.familyIncome = null;
            else if (!validateFields(convertIntoString(cell), DECIMAL_NUMBER_REGEX))
                exceptions.put(FAMILY_INCOME, INVALID_FAMILY_INCOME);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.familyIncome = new BigDecimal(convertIntoString(cell));
            else
                this.familyIncome = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(FAMILY_INCOME, INVALID_FAMILY_INCOME);
        }
    }

    public void setRestructured(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.restructured = NO;
            else if (!validateFields(convertIntoString(cell), YES_NO_REGEX))
                exceptions.put(RESTRUCTURED, INVALID_RESTRUCTURED);
            else
                this.restructured = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(RESTRUCTURED, INVALID_RESTRUCTURED);
        }
    }

    public void setIfRestructuredOriginalLoanDetails(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.ifRestructuredOriginalLoanDetails = null;
            else if (!validateFields(convertIntoString(cell), ASCII_OR_YES_NO_OR_LINK_REGEX))
                exceptions.put(IF_RESTRUCTURED_ORIGINAL_LOAN_DETAILS, INVALID_IF_RESTRUCTURED_ORIGINAL_LOAN_DETAILS);
            else
                this.ifRestructuredOriginalLoanDetails = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(IF_RESTRUCTURED_ORIGINAL_LOAN_DETAILS, INVALID_IF_RESTRUCTURED_ORIGINAL_LOAN_DETAILS);
        }
    }

    public void setAnyLegalAction(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.anyLegalAction = NO;
            else if (!validateFields(convertIntoString(cell), YES_NO_REGEX))
                exceptions.put(ANY_LEGAL_ACTION, INVALID_ANY_LEGAL_ACTION);
            else
                this.anyLegalAction = convertIntoString(cell).toUpperCase();
        } catch (Exception e) {
            exceptions.put(ANY_LEGAL_ACTION, INVALID_ANY_LEGAL_ACTION);
        }
    }

    public void setDateOfBirth(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.dateOfBirth = null;
            else if (!validateFields(formatDateField(cell), DATE_REGEX))
                exceptions.put(DATE_OF_BIRTH, INVALID_DATE_OF_BIRTH);
            else
                this.dateOfBirth = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
        } catch (Exception e) {
            exceptions.put(DATE_OF_BIRTH, INVALID_DATE_OF_BIRTH);
        }
    }

    public void setAadhaarNumber(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.aadhaarNumber = null;
            else if (!validateFields(convertIntoString(cell).replaceAll(CHARS_REGEX, EMPTY_STRING), AADHAR_CARD_NUMBER_REGEX))
                exceptions.put(AADHAAR_NUMBER, INVALID_AADHAAR_NUMBER);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.aadhaarNumber = Long.valueOf(convertIntoString(cell).replaceAll(CHARS_REGEX, EMPTY_STRING));
            else
                this.aadhaarNumber = Long.parseLong(new DecimalFormat("0").format(cell.getNumericCellValue()));
        } catch (Exception e) {
            exceptions.put(AADHAAR_NUMBER, INVALID_AADHAAR_NUMBER);
        }
    }

    public void setPanCardNumber(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.panCardNumber = null;
            else if (!validateFields(convertIntoString(cell).replaceAll(SPECIAL_CHARS1_REGEX, EMPTY_STRING), PAN_CARD_REGEX))
                exceptions.put(PAN_CARD_NUMBER, INVALID_PAN_CARD_NUMBER);
            else
                this.panCardNumber = convertIntoString(cell).replaceAll(SPECIAL_CHARS1_REGEX, EMPTY_STRING);
        } catch (Exception e) {
            exceptions.put(PAN_CARD_NUMBER, INVALID_PAN_CARD_NUMBER);
        }
    }

    public void setDrivingLicenceNumber(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.drivingLicenceNumber = null;
            else if (!validateFields(convertIntoString(cell).replaceAll(SPECIAL_CHARS2_REGEX, EMPTY_STRING), DRIVING_LICENSE_REGEX))
                exceptions.put(DRIVING_LICENSE, INVALID_DRIVING_LICENSE);
            else
                this.drivingLicenceNumber = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(DRIVING_LICENSE, INVALID_DRIVING_LICENSE);
        }
    }

    public void setPassportNumber(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.passportNumber = null;
            else if (!validateFields(convertIntoString(cell), PASSPORT_NUMBER_REGEX))
                exceptions.put(PASSPORT_NUMBER, INVALID_PASSPORT_NUMBER);
            else
                this.passportNumber = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PASSPORT_NUMBER, INVALID_PASSPORT_NUMBER);
        }
    }

    public void setVotersIdNumber(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.votersIdNumber = null;
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(VOTERS_ID_NUMBER, INVALID_VOTERS_ID_NUMBER);
            else
                this.votersIdNumber = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(VOTERS_ID_NUMBER, INVALID_VOTERS_ID_NUMBER);
        }
    }

    public void setLastPaymentAmount(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.lastPaymentAmount = null;
            else if (!validateFields(convertIntoString(cell), DECIMAL_WITHOUT_ZEROS_REGEX))
                exceptions.put(AMOUNT_DISBURSED_TO_LOAN_ACCOUNT, INVALID_AMOUNT_DISBURSED_TO_LOAN_ACCOUNT);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.lastPaymentAmount = new BigDecimal(convertIntoString(cell));
            else
                this.lastPaymentAmount = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(AMOUNT_DISBURSED_TO_LOAN_ACCOUNT, INVALID_AMOUNT_DISBURSED_TO_LOAN_ACCOUNT);
        }
    }

    public void setNocSentDate(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING)) {}
            else if (!validateFields(formatDateField(cell), DATE_REGEX))
                exceptions.put(NOC_SENT_DATE, INVALID_NOC_SENT_DATE);
            else
                this.nocSentDate = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
        } catch (Exception e) {
            exceptions.put(NOC_SENT_DATE, INVALID_NOC_SENT_DATE);
        }
        this.nocSent = this.nocSentDate != null;
    }

    public void setBorrowerKycNumber(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.borrowerKycNumber = null;
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(BORROWERS_KYC_NUMBER, INVALID_BORROWERS_KYC_NUMBER);
            else
                this.borrowerKycNumber = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(BORROWERS_KYC_NUMBER, INVALID_BORROWERS_KYC_NUMBER);
        }
    }

    public void setBankAccountNumber(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.bankAccountNumber = null;
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(BANK_ACCOUNT_NUMBER, INVALID_BANK_ACCOUNT_NUMBER);
            else
                this.bankAccountNumber = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(BANK_ACCOUNT_NUMBER, INVALID_BANK_ACCOUNT_NUMBER);
        }
    }

    public void setBankIfsc(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.bankIfsc = null;
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(BANK_IFSC, INVALID_BANK_IFSC);
            else
                this.bankIfsc = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(BANK_IFSC, INVALID_BANK_IFSC);
        }
    }

    public void setBranchAddress(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.branchAddress = null;
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(BRANCH_ADDRESS, INVALID_BRANCH_ADDRESS);
            else
                this.branchAddress = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(BRANCH_ADDRESS, INVALID_BRANCH_ADDRESS);
        }
    }

    public void setLoanStatus(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.loanStatus = LoanStatus.OPEN;
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(LOAN_STATUS, INVALID_LOAN_STATUS);
            else
                this.loanStatus = LoanStatus.valueOf(convertIntoString(cell));
        } catch (Exception e) {
            exceptions.put(LOAN_STATUS, INVALID_LOAN_STATUS);
        }
    }

    public void setAmountRecoveredByLender(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.amountRecoveredByLender = BigDecimal.ZERO;
            else if (!validateFields(convertIntoString(cell), DECIMAL_WITH_ZEROS_REGEX))
                exceptions.put(COLLECTED_AMOUNT_BY_DEL, INVALID_AMOUNT_COLLECTED);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.amountRecoveredByLender = new BigDecimal(convertIntoString(cell));
            else
                this.amountRecoveredByLender = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(COLLECTED_AMOUNT_BY_DEL, INVALID_AMOUNT_COLLECTED);
        }
    }

    public void setEmailId2(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.emailId2 = null;
            else if (!validateFields(convertIntoString(cell), MAIL_ID_REGEX))
                exceptions.put(EMAIL_ID_2, INVALID_EMAIL_ID_2);
            else
                this.emailId2 = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(EMAIL_ID_2, INVALID_EMAIL_ID_2);
        }
    }

    public void setOfficePhoneNumber(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.officePhoneNumber = null;
            else if (!validateFields(convertIntoString(cell), PHONE_NUMBER_REGEX))
                exceptions.put(OFFICE_PHONE_NUMBER, INVALID_OFFICE_PHONE_NUMBER);
            else
                this.officePhoneNumber = cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA) ? convertIntoString(cell) : new DataFormatter().formatCellValue(cell);
        } catch (Exception e) {
            exceptions.put(OFFICE_PHONE_NUMBER, INVALID_OFFICE_PHONE_NUMBER);
        }
    }

    public void setOtherNumber(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.otherNumber = null;
            else if (!validateFields(convertIntoString(cell), PHONE_NUMBER_REGEX))
                exceptions.put(OTHER_NUMBER, INVALID_OTHER_NUMBER);
            else
                this.otherNumber = cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA) ? convertIntoString(cell) : new DataFormatter().formatCellValue(cell);
        } catch (Exception e) {
            exceptions.put(OTHER_NUMBER, INVALID_OTHER_NUMBER);
        }
    }

    public void setZipcode2(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.zipcode2 = null;
            else if (!validateFields(convertIntoString(cell), ZIPCODE_REGEX))
                exceptions.put(ZIP_CODE_2, INVALID_ZIP_CODE_2);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                try {
                    this.zipcode2 = Long.valueOf(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(ZIP_CODE_2, INVALID_ZIP_CODE_2);
                }
            else
                this.zipcode2 = Long.valueOf((long) cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(ZIP_CODE_2, INVALID_ZIP_CODE_2);
        }
    }

    public void setKycDocs(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.kycDocs = null;
            else
                this.kycDocs = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(KYC_DOCS, INVALID_KYC_DOCS);
        }
    }

    public void setDrivingLicenseIssueDate(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.drivingLicenseIssueDate = null;
            else if (!validateFields(formatDateField(cell), DATE_REGEX))
                exceptions.put(DRIVING_LICENSE_ISSUE_DATE, INVALID_DRIVING_LICENSE_ISSUE_DATE);
            else
                this.drivingLicenseIssueDate = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
        } catch (Exception e) {
            exceptions.put(DRIVING_LICENSE_ISSUE_DATE, INVALID_DRIVING_LICENSE_ISSUE_DATE);
        }
    }

    public void setDrivingLicenseExpiryDate(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.drivingLicenseExpiryDate = null;
            else if (!validateFields(formatDateField(cell), DATE_REGEX))
                exceptions.put(DRIVING_LICENSE_EXPIRY_DATE, INVALID_DRIVING_LICENSE_EXPIRY_DATE);
            else
                this.drivingLicenseExpiryDate = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
        } catch (Exception e) {
            exceptions.put(DRIVING_LICENSE_EXPIRY_DATE, INVALID_DRIVING_LICENSE_EXPIRY_DATE);
        }
    }

    public void setPassportIssueDate(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.passportIssueDate = null;
            else if (!validateFields(formatDateField(cell), DATE_REGEX))
                exceptions.put(PASSPORT_ISSUE_DATE, INVALID_PASSPORT_ISSUE_DATE);
            else
                this.passportIssueDate = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
        } catch (Exception e) {
            exceptions.put(PASSPORT_ISSUE_DATE, INVALID_PASSPORT_ISSUE_DATE);
        }
    }

    public void setPassportExpiryDate(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.passportExpiryDate = null;
            else if (!validateFields(formatDateField(cell), DATE_REGEX))
                exceptions.put(PASSPORT_EXPIRY_DATE, INVALID_PASSPORT_EXPIRY_DATE);
            else
                this.passportExpiryDate = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
        } catch (Exception e) {
            exceptions.put(PASSPORT_EXPIRY_DATE, INVALID_PASSPORT_EXPIRY_DATE);
        }
    }

    public void setRationCardNumber(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.rationCardNumber = null;
            else
                this.rationCardNumber = cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA) ? convertIntoString(cell) : new DataFormatter().formatCellValue(cell);
        } catch (Exception e) {
            exceptions.put(RATION_CARD_NUMBER, INVALID_RATION_CARD_NUMBER);
        }
    }

    public void setOtherOvd(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.otherOvd = null;
            else
                this.otherOvd = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(OTHER_OVD, INVALID_OTHER_OVD);
        }
    }

    public void setLoanPurchasedIntimationToBorrower(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.loanPurchasedIntimationToBorrower = null;
            else
                this.loanPurchasedIntimationToBorrower = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(LOAN_PURCHASED_INTIMATION_TO_BORROWER, INVALID_LOAN_PURCHASED_INTIMATION_TO_BORROWER);
        }
    }

    public void setPrincipalOutstandingOnTakeoverDate(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.principalOutstandingOnTakeoverDate = null;
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                try {
                    this.principalOutstandingOnTakeoverDate = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(PRINCIPAL_OUTSTANDING_ON_TAKEOVER_DATE, INVALID_PRINCIPAL_OUTSTANDING_ON_TAKEOVER_DATE);
                }
            else
                this.principalOutstandingOnTakeoverDate = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(PRINCIPAL_OUTSTANDING_ON_TAKEOVER_DATE, INVALID_PRINCIPAL_OUTSTANDING_ON_TAKEOVER_DATE);
        }
    }

    public void setTotalOutstandingOnTakeoverDate(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.totalOutstandingOnTakeoverDate = null;
            else if (!validateFields(convertIntoString(cell), DECIMAL_WITH_ZEROS_REGEX))
                exceptions.put(TOTAL_OUTSTANDING_ON_TAKEOVER_DATE, INVALID_TOTAL_OUTSTANDING_ON_TAKEOVER_DATE);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                try {
                    this.totalOutstandingOnTakeoverDate = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(TOTAL_OUTSTANDING_ON_TAKEOVER_DATE, INVALID_TOTAL_OUTSTANDING_ON_TAKEOVER_DATE);
                }
            else
                this.totalOutstandingOnTakeoverDate = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(TOTAL_OUTSTANDING_ON_TAKEOVER_DATE, INVALID_TOTAL_OUTSTANDING_ON_TAKEOVER_DATE);
        }
    }

    public void setDateOfLastPaymentOnTakeoverDate(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.dateOfLastPaymentOnTakeoverDate = null;
            else if (!validateFields(formatDateField(cell), DATE_REGEX))
                exceptions.put(DATE_OF_LAST_PAYMENT_ON_TAKEOVER_DATE, INVALID_DATE_OF_LAST_PAYMENT_ON_TAKEOVER_DATE);
            else
                this.dateOfLastPaymentOnTakeoverDate = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));
        } catch (Exception e) {
            exceptions.put(DATE_OF_LAST_PAYMENT_ON_TAKEOVER_DATE, INVALID_DATE_OF_LAST_PAYMENT_ON_TAKEOVER_DATE);
        }
    }

    public void setInterestAmountOnTakeoverDate(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.interestAmountOnTakeoverDate = null;
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.interestAmountOnTakeoverDate = new BigDecimal(convertIntoString(cell));
            else
                this.interestAmountOnTakeoverDate = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(INTEREST_AMOUNT_ON_TAKEOVER_DATE, INVALID_INTEREST_AMOUNT_ON_TAKEOVER_DATE);
        }
    }

    public void setPenalInterestAmountOnTakeoverDate(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.penalInterestAmountOnTakeoverDate = null;
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.penalInterestAmountOnTakeoverDate = new BigDecimal(convertIntoString(cell));
            else
                this.penalInterestAmountOnTakeoverDate = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(PENAL_INTEREST_AMOUNT_ON_TAKEOVER_DATE, INVALID_PENAL_INTEREST_AMOUNT_ON_TAKEOVER_DATE);
        }
    }

    public void setEmiAmount(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.emiAmount = null;
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.emiAmount = new BigDecimal(convertIntoString(cell));
            else
                this.emiAmount = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(EMI_AMOUNT, INVALID_EMI_AMOUNT);
        }
    }

    public void setPaymentFrequency(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.paymentFrequency = null;
            else if (!validateFields(convertIntoString(cell), ALL_ASCII_CHARS_REGEX))
                exceptions.put(PAYMENT_FREQUENCY, INVALID_PAYMENT_FREQUENCY);
            else
                this.paymentFrequency = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PAYMENT_FREQUENCY, INVALID_PAYMENT_FREQUENCY);
        }
    }

    public void setDpdOnTakeoverDate(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.dpdOnTakeoverDate = null;
            else if (!validateFields(convertIntoString(cell), NUMERIC_REGEX) && Long.parseLong(convertIntoString(cell)) >= 0)
                exceptions.put(DPD_ON_TAKEOVER_DATE, INVALID_DPD_ON_TAKEOVER_DATE);
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.dpdOnTakeoverDate = Long.valueOf(convertIntoString(cell));
            else
                this.dpdOnTakeoverDate = Long.valueOf((long) cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(DPD_ON_TAKEOVER_DATE, INVALID_DPD_ON_TAKEOVER_DATE);
        }
    }

    public void setOccupationTypeOfBorrower(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.occupationTypeOfBorrower = null;
            else
                this.occupationTypeOfBorrower = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(OCCUPATION_TYPE_OF_BORROWER, INVALID_OCCUPATION_TYPE_OF_BORROWER);
        }
    }

    public void setIncomeFreq(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.incomeFreq = null;
            else
                this.incomeFreq = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(INCOME_FREQ, INVALID_INCOME_FREQ);
        }
    }

    public void setOwnershipIndicator(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING)) {
                this.ownershipIndicator = null;
            } else {
                String cellValue = convertIntoString(cell);

                switch (cellValue.toUpperCase().replaceAll("[\\s_]+","")) {
                    case "INDIVIDUAL":
                    case "1":
                        this.ownershipIndicator = OwnershipIndicator.INDIVIDUAL.value();
                        break;
                    case "AUTHORISEDUSER":
                    case "2":
                        this.ownershipIndicator = OwnershipIndicator.AUTHORISED_USER.value();
                        break;
                    case "GUARANTOR":
                    case "3":
                        this.ownershipIndicator = OwnershipIndicator.GUARANTOR.value();
                        break;
                    case "JOINT":
                    case "4":
                        this.ownershipIndicator = OwnershipIndicator.JOINT.value();
                        break;
                    case "DECEASED":
                    case "5":
                        this.ownershipIndicator = OwnershipIndicator.DECEASED.value();
                        break;
                    default:
                        exceptions.put(OWNERSHIP_INDICATOR, INVALID_OWNERSHIP_INDICATOR);
                        break;
                }
            }
        } catch (Exception e) {
            exceptions.put(OWNERSHIP_INDICATOR, INVALID_OWNERSHIP_INDICATOR);
        }
    }

    public void setNoOfPaymentsDone(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.noOfPaymentsDone = null;
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.noOfPaymentsDone = Long.valueOf(convertIntoString(cell));
            else
                this.noOfPaymentsDone = Long.valueOf((long) cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(NO_OF_PAYMENTS_DONE, INVALID_NO_OF_PAYMENTS_DONE);
        }
    }

    public void setAccountClosedSettledDate(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.accountClosedSettledDate = null;
            else if (!validateFields(formatDateField(cell), DATE_REGEX))
                exceptions.put(ACCOUNT_CLOSED_OR_SETTLED_DATE, INVALID_ACCOUNT_CLOSED_OR_SETTLED_DATE);
            else
                this.accountClosedSettledDate = new SimpleDateFormat(ISO_DATE_FORMAT).parse(formatDateField(cell));;
        } catch (Exception e) {
            exceptions.put(ACCOUNT_CLOSED_OR_SETTLED_DATE, INVALID_ACCOUNT_CLOSED_OR_SETTLED_DATE);
        }
    }

    public void setBureauScore(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.bureauScore = null;
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                try {
                    this.bureauScore = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(BUREAU_SCORE, INVALID_BUREAU_SCORE);
                }
            else
                this.bureauScore = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(BUREAU_SCORE, INVALID_BUREAU_SCORE);
        }
    }

    public void setInternalScore(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.internalScore = null;
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                try {
                    this.internalScore = new BigDecimal(convertIntoString(cell));
                } catch (Exception ex) {
                    exceptions.put(INTERNAL_SCORE, INVALID_INTERNAL_SCORE);
                }
            else
                this.internalScore = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(INTERNAL_SCORE, INVALID_INTERNAL_SCORE);
        }
    }

    public void setDateOfEachPayment(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.dateOfEachPayment = null;
            else
                this.dateOfEachPayment = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(DATE_OF_EACH_PAYMENT, INVALID_DATE_OF_EACH_PAYMENT);
        }
    }

    public void setAmountOfEachPayment(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.amountOfEachPayment = null;
            else
                this.amountOfEachPayment = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(AMOUNT_OF_EACH_PAYMENT, INVALID_AMOUNT_OF_EACH_PAYMENT);
        }
    }

    public void setStatementOfAccount(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.statementOfAccount = null;
            else
                this.statementOfAccount = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(STATEMENT_OF_ACCOUNT, INVALID_STATEMENT_OF_ACCOUNT);
        }
    }

    public void setProcessNote(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.processNote = null;
            else
                this.processNote = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(PROCESS_NOTE_ON_HOW_LOAN_IS_GIVEN_KYC_AND_BANK_DETAILS_ARE_VERIFIED, INVALID_PROCESS_NOTE_ON_HOW_LOAN_IS_GIVEN_KYC_AND_BANK_DETAILS_ARE_VERIFIED);
        }
    }

    public void setLoanTaken(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.loanTaken = null;
            else
                this.loanTaken = convertIntoString(cell);
        } catch (Exception e) {
            exceptions.put(LOAN_TAKEN_FROM_WHICH_MERCHANT, INVALID_LOAN_TAKEN_FROM_WHICH_MERCHANT);
        }
    }

    public void setExcessPayment(Cell cell) {
        try {
            if (cell == null || cell.getCellType() == CellType.BLANK || cell.toString().trim().equals(EMPTY_STRING))
                this.excessPayment = null;
            else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA))
                this.excessPayment = new BigDecimal(convertIntoString(cell));
            else
                this.excessPayment = BigDecimal.valueOf(cell.getNumericCellValue());
        } catch (Exception e) {
            exceptions.put(EXCESS_PAYMENT, INVALID_EXCESS_PAYMENT);
        }
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getPortLoanDetailsId() {
        return portLoanDetailsId;
    }

    public void setPortLoanDetailsId(Long portLoanDetailsId) {
        this.portLoanDetailsId = portLoanDetailsId;
    }

    public Long getPortLoanDetailsInfoId() {
        return portLoanDetailsInfoId;
    }

    public void setPortLoanDetailsInfoId(Long portLoanDetailsInfoId) {
        this.portLoanDetailsInfoId = portLoanDetailsInfoId;
    }

    public Long getPortfolioDetailsId() {
        return portfolioDetailsId;
    }

    public void setPortfolioDetailsId(Long portfolioDetailsId) {
        this.portfolioDetailsId = portfolioDetailsId;
    }

    public String getDelLoanId() {
        return delLoanId;
    }

    public void setDelLoanId(String delLoanId) {
        this.delLoanId = delLoanId;
    }

    public String getLenderCode() {
        return lenderCode;
    }

    public void setLenderCode(String lenderCode) {
        this.lenderCode = lenderCode;
    }

    public String getIntermediaryCode() {
        return intermediaryCode;
    }

    public void setIntermediaryCode(String intermediaryCode) {
        this.intermediaryCode = intermediaryCode;
    }

    public String getPortfolioNumber() {
        return portfolioNumber;
    }

    public void setPortfolioNumber(String portfolioNumber) {
        this.portfolioNumber = portfolioNumber;
    }

    public String getRestructured() {
        return restructured;
    }


    public String geteSeqNo() {
        return eSeqNo;
    }

    public void seteSeqNo(String eSeqNo) {
        this.eSeqNo = eSeqNo;
    }

    public BigDecimal getPortfolioVersion() {
        return portfolioVersion;
    }

    public void setPortfolioVersion(BigDecimal portfolioVersion) {
        this.portfolioVersion = portfolioVersion;
    }

    public String getPortfolioName() {
        return portfolioName;
    }

    public void setPortfolioName(String portfolioName) {
        this.portfolioName = portfolioName;
    }

    public Long getPortJobDetailsId() {
        return portJobDetailsId;
    }

    public void setPortJobDetailsId(Long portJobDetailsId) {
        this.portJobDetailsId = portJobDetailsId;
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

    private boolean emptyOrNullNumericCell(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return true;
        } else if ((cell.getCellType() == CellType.STRING && cell.getStringCellValue().isEmpty()) || (cell.getCellType() == CellType.FORMULA && cell.getStringCellValue().isEmpty())) {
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
        } else if (cell.getCellType().equals(CellType.STRING) || cell.getCellType().equals(CellType.FORMULA)) {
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
