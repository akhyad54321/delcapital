package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.constants.ExcelMsgConstants;
import com.del.app.dto.PortLoanDetailsInfoDTO;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

import static com.del.app.utils.CommonUtils.mask;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortLoanDetailsInfo extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long portfolioDetailsId;
    BigDecimal portfolioVersion;
    String portfolioName;
    String portfolioNumber;
    Long portLoanDetailsId;

    //excel records
    String lenderId;
    Date loanSanctionDate;
    @Column(length = 255)
    String borrowersName;
    String addressKycDocument;//Address 2
    String emailId;
    String phoneNumberAtTimeOfDisbursal;//Landline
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
    String currentPostalAddress;//Address 1
    String currentPhoneNumber;//Primary Contact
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
    Boolean nocSent;
    Date nocSentDate;
    String borrowerKycNumber;
    String bankAccountNumber;
    String bankIfsc;
    String branchAddress;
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
    String oldOwnershipIndicator;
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
    //New Columns(Del Loans)
    String city;
    String state;
    String country;
    String reason;
    @Column(columnDefinition = "TEXT")
    String comments;
    @Column(columnDefinition = "TEXT")
    String nocFilePath;
    @Column(columnDefinition = "TEXT")
    String loanSettlementFilePath;
    Boolean isSuppressed = Boolean.FALSE;


    public PortLoanDetailsInfoDTO getPortLoanDetailsInfoDTO() {
        return new PortLoanDetailsInfoDTO(id, portfolioVersion, portfolioName, portfolioNumber, portLoanDetailsId, lenderId, loanSanctionDate,
                borrowersName, addressKycDocument, emailId, phoneNumberAtTimeOfDisbursal, loanTenure, loanInterest, bankAccountDetailsOfLoan,
                amountDisbursedToLoanAccount, utrNumberForPayment, interestValue, penalInterestValue, dpd, noOfPayments, amount, modeOfPayment,
                neftOrUpiDetails, currentPostalAddress, currentPhoneNumber, numberOfEmiPaid, loanDocument, loanDocumentMail,
                bureauReportingByOriginalLender == null ? null : bureauReportingByOriginalLender.toUpperCase(), purposeOfLoan, familyIncome,
                restructured == null ? null : restructured.toUpperCase(), ifRestructuredOriginalLoanDetails, anyLegalAction == null ? ExcelMsgConstants.NO : anyLegalAction.toUpperCase(),
                dateOfBirth, String.valueOf(aadhaarNumber), panCardNumber, drivingLicenceNumber, passportNumber, votersIdNumber, lastPaymentAmount,
                borrowerKycNumber, mask(bankAccountNumber), mask(bankIfsc), branchAddress, nocSent, nocSentDate, emailId2, officePhoneNumber, otherNumber,
                zipcode2, mask(kycDocs), drivingLicenseIssueDate, drivingLicenseExpiryDate, passportIssueDate, passportExpiryDate, rationCardNumber, otherOvd,
                loanPurchasedIntimationToBorrower, principalOutstandingOnTakeoverDate, totalOutstandingOnTakeoverDate, dateOfLastPaymentOnTakeoverDate,
                interestAmountOnTakeoverDate, penalInterestAmountOnTakeoverDate, emiAmount, paymentFrequency, dpdOnTakeoverDate, occupationTypeOfBorrower,
                incomeFreq, ownershipIndicator, oldOwnershipIndicator, noOfPaymentsDone, accountClosedSettledDate, bureauScore, internalScore, dateOfEachPayment, amountOfEachPayment,
                statementOfAccount, processNote, loanTaken, excessPayment, city, state, country, reason, comments, isSuppressed);
    }

    public PortLoanDetailsInfoDTO getMaskedPortLoanDetailsInfoDTO() {
        return new PortLoanDetailsInfoDTO(id, portfolioVersion, portfolioName, portfolioNumber, portLoanDetailsId, lenderId, loanSanctionDate,
                borrowersName, addressKycDocument, emailId, phoneNumberAtTimeOfDisbursal, loanTenure, loanInterest, bankAccountDetailsOfLoan,
                amountDisbursedToLoanAccount, utrNumberForPayment, interestValue, penalInterestValue, dpd, noOfPayments, amount, modeOfPayment,
                neftOrUpiDetails, currentPostalAddress, currentPhoneNumber, numberOfEmiPaid, loanDocument, loanDocumentMail,
                bureauReportingByOriginalLender == null ? null : bureauReportingByOriginalLender.toUpperCase(), purposeOfLoan, familyIncome,
                restructured == null ? null : restructured.toUpperCase(), ifRestructuredOriginalLoanDetails, anyLegalAction == null ? ExcelMsgConstants.NO : anyLegalAction.toUpperCase(),
                dateOfBirth, mask(String.valueOf(aadhaarNumber)), mask(panCardNumber), drivingLicenceNumber, passportNumber, votersIdNumber, lastPaymentAmount,
                borrowerKycNumber, mask(bankAccountNumber), mask(bankIfsc), branchAddress, nocSent, nocSentDate, emailId2, officePhoneNumber, otherNumber,
                zipcode2, mask(kycDocs), drivingLicenseIssueDate, drivingLicenseExpiryDate, passportIssueDate, passportExpiryDate, rationCardNumber, otherOvd,
                loanPurchasedIntimationToBorrower, principalOutstandingOnTakeoverDate, totalOutstandingOnTakeoverDate, dateOfLastPaymentOnTakeoverDate,
                interestAmountOnTakeoverDate, penalInterestAmountOnTakeoverDate, emiAmount, paymentFrequency, dpdOnTakeoverDate, occupationTypeOfBorrower,
                incomeFreq, ownershipIndicator, oldOwnershipIndicator, noOfPaymentsDone, accountClosedSettledDate, bureauScore, internalScore, dateOfEachPayment, amountOfEachPayment,
                statementOfAccount, processNote, loanTaken, excessPayment, city, state, country, reason, comments, isSuppressed);
    }

}
