package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PortLoanErrorDTO;
import com.del.app.enums.UploadErrorType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortLoanError extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long portfolioDetailsId;
    @Column(columnDefinition = "TEXT")
    String portfolioName;
    @Column(columnDefinition = "TEXT")
    String portfolioNumber;
    BigDecimal portfolioVersion;
    @Enumerated(EnumType.STRING)
    UploadErrorType uploadErrorType;
    //excel records
    @Column(columnDefinition = "TEXT")
    String delId;
    @Column(columnDefinition = "TEXT")
    String lenderId;
    @Column(columnDefinition = "TEXT")
    String gender;
    @Column(columnDefinition = "TEXT")
    String dateOfLoanDisbursal;
    @Column(columnDefinition = "TEXT")
    String initialLoanAmount;
    @Column(columnDefinition = "TEXT")
    String principalOutstanding;
    @Column(columnDefinition = "TEXT")
    String amountOutstandingOnDate;
    @Column(columnDefinition = "TEXT")
    String dateOfLastPayment;
    @Column(columnDefinition = "TEXT")
    String zipcode;
    @Column(columnDefinition = "TEXT")
    String loanSanctionDate;
    @Column(columnDefinition = "TEXT")
    String borrowersName;
    @Column(columnDefinition = "TEXT")
    String addressKycDocument;
    @Column(columnDefinition = "TEXT")
    String emailId;
    @Column(columnDefinition = "TEXT")
    String phoneNumberAtTimeOfDisbursal;
    @Column(columnDefinition = "TEXT")
    String loanTenure;
    @Column(columnDefinition = "TEXT")
    String loanInterest;
    @Column(columnDefinition = "TEXT")
    String bankAccountDetailsOfLoan;
    @Column(columnDefinition = "TEXT")
    String amountDisbursedToLoanAccount;
    @Column(columnDefinition = "TEXT")
    String utrNumberForPayment;
    @Column(columnDefinition = "TEXT")
    String interestValue;
    @Column(columnDefinition = "TEXT")
    String penalInterestValue;
    @Column(columnDefinition = "TEXT")
    String dpd;
    @Column(columnDefinition = "TEXT")
    String noOfPayments;
    @Column(columnDefinition = "TEXT")
    String amount;
    @Column(columnDefinition = "TEXT")
    String modeOfPayment;
    @Column(columnDefinition = "TEXT")
    String neftOrUpiDetails;
    @Column(columnDefinition = "TEXT")
    String currentPostalAddress;
    @Column(columnDefinition = "TEXT")
    String currentPhoneNumber;
    @Column(columnDefinition = "TEXT")
    String numberOfEmiPaid;
    @Column(columnDefinition = "TEXT")
    String loanDocument;
    @Column(columnDefinition = "TEXT")
    String loanDocumentMail;
    @Column(columnDefinition = "TEXT")
    String bureauReportingByOriginalLender;
    @Column(columnDefinition = "TEXT")
    String purposeOfLoan;
    @Column(columnDefinition = "TEXT")
    String familyIncome;
    @Column(columnDefinition = "TEXT")
    String restructured; //DD
    @Column(columnDefinition = "TEXT")
    String ifRestructuredOriginalLoanDetails;
    @Column(columnDefinition = "TEXT")
    String anyLegalAction;
    @Column(columnDefinition = "TEXT")
    String dateOfBirth;
    @Column(columnDefinition = "TEXT")
    String aadhaarNumber;
    @Column(columnDefinition = "TEXT")
    String panCardNumber;
    @Column(columnDefinition = "TEXT")
    String drivingLicenceNumber;
    @Column(columnDefinition = "TEXT")
    String passportNumber;
    @Column(columnDefinition = "TEXT")
    String votersIdNumber;
    @Column(columnDefinition = "TEXT")
    String lastPaymentAmount;
    @Column(columnDefinition = "TEXT")
    String borrowerKycNumber;
    @Column(columnDefinition = "TEXT")
    String bankAccountNumber;
    @Column(columnDefinition = "TEXT")
    String bankIfsc;
    @Column(columnDefinition = "TEXT")
    String branchAddress;
    @Column(columnDefinition = "TEXT")
    String nocSent;
    @Column(columnDefinition = "TEXT")
    String nocSentDate;
    @Column(columnDefinition = "TEXT")
    String loanStatus;
    @Column(columnDefinition = "TEXT")
    String amountRecoveredByLender;
    @Type(type = "json")
    @Column(columnDefinition = "TEXT")
    List<ErrorReasons> errorReasons;
    Long portJobDetailsId;
    /*New Columns*/
    @Column(columnDefinition = "TEXT")
    String emailId2;
    @Column(columnDefinition = "TEXT")
    String officePhoneNumber;
    @Column(columnDefinition = "TEXT")
    String otherNumber;
    @Column(columnDefinition = "TEXT")
    String zipcode2;
    @Column(columnDefinition = "TEXT")
    String kycDocs;
    @Column(columnDefinition = "TEXT")
    String drivingLicenseIssueDate;
    @Column(columnDefinition = "TEXT")
    String drivingLicenseExpiryDate;
    @Column(columnDefinition = "TEXT")
    String passportIssueDate;
    @Column(columnDefinition = "TEXT")
    String passportExpiryDate;
    @Column(columnDefinition = "TEXT")
    String rationCardNumber;
    @Column(columnDefinition = "TEXT")
    String otherOvd;
    @Column(columnDefinition = "TEXT")
    String loanPurchasedIntimationToBorrower;
    @Column(columnDefinition = "TEXT")
    String principalOutstandingOnTakeoverDate;
    @Column(columnDefinition = "TEXT")
    String totalOutstandingOnTakeoverDate;
    @Column(columnDefinition = "TEXT")
    String dateOfLastPaymentOnTakeoverDate;
    @Column(columnDefinition = "TEXT")
    String interestAmountOnTakeoverDate;
    @Column(columnDefinition = "TEXT")
    String penalInterestAmountOnTakeoverDate;
    @Column(columnDefinition = "TEXT")
    String emiAmount;
    @Column(columnDefinition = "TEXT")
    String paymentFrequency;
    @Column(columnDefinition = "TEXT")
    String dpdOnTakeoverDate;
    @Column(columnDefinition = "TEXT")
    String occupationTypeOfBorrower;
    @Column(columnDefinition = "TEXT")
    String incomeFreq;
    @Column(columnDefinition = "TEXT")
    String ownershipIndicator;
    @Column(columnDefinition = "TEXT")
    String noOfPaymentsDone;
    @Column(columnDefinition = "TEXT")
    String accountClosedSettledDate;
    @Column(columnDefinition = "TEXT")
    String bureauScore;
    @Column(columnDefinition = "TEXT")
    String internalScore;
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
    @Column(columnDefinition = "TEXT")
    String excessPayment;

    public PortLoanError(String delId, String lenderId, Long portfolioDetailsId, String portfolioName, String portfolioNumber, BigDecimal portfolioVersion, UploadErrorType uploadErrorType,
                         String errorName, String errorReason,String createdBy, String lastModifiedBy, Long portJobDetailsId) {
        this.delId = delId;
        this.lenderId = lenderId;
        this.portfolioDetailsId = portfolioDetailsId;
        this.portfolioName = portfolioName;
        this.portfolioNumber = portfolioNumber;
        this.portfolioVersion = portfolioVersion;
        this.uploadErrorType = uploadErrorType;
        List<ErrorReasons> errorReasonsList = new ArrayList();
        errorReasonsList.add(new ErrorReasons(errorName, errorReason));
        this.errorReasons = errorReasonsList;
        this.createdBy = createdBy;
        this.lastModifiedBy = lastModifiedBy;
        this.portJobDetailsId = portJobDetailsId;
    }

    public PortLoanError(Long portfolioDetailsId, String portfolioName, String portfolioNumber, BigDecimal portfolioVersion, UploadErrorType uploadErrorType, String errorName, String errorReason, String createdBy,
                         String lastModifiedBy, Long portJobDetailsId) {
        this.portfolioDetailsId = portfolioDetailsId;
        this.portfolioName = portfolioName;
        this.portfolioNumber = portfolioNumber;
        this.portfolioVersion = portfolioVersion;
        this.uploadErrorType = uploadErrorType;
        List<ErrorReasons> errorReasonsList = new ArrayList();
        errorReasonsList.add(new ErrorReasons(errorName, errorReason));
        this.errorReasons = errorReasonsList;
        this.createdBy = createdBy;
        this.lastModifiedBy = lastModifiedBy;
        this.portJobDetailsId = portJobDetailsId;
    }

    public PortLoanErrorDTO getPortLoanErrorDTO() {
        return new PortLoanErrorDTO(id, portfolioDetailsId, portfolioName, portfolioNumber, delId, lenderId, gender, dateOfLoanDisbursal, initialLoanAmount, principalOutstanding, amountOutstandingOnDate,
                dateOfLastPayment, zipcode, loanSanctionDate, borrowersName, addressKycDocument, emailId, phoneNumberAtTimeOfDisbursal, loanTenure, loanInterest, bankAccountDetailsOfLoan,
                amountDisbursedToLoanAccount, utrNumberForPayment, interestValue, penalInterestValue, dpd, noOfPayments, amount, modeOfPayment, neftOrUpiDetails, currentPostalAddress, currentPhoneNumber,
                numberOfEmiPaid, loanDocument, loanDocumentMail, bureauReportingByOriginalLender, purposeOfLoan, familyIncome, restructured, ifRestructuredOriginalLoanDetails, anyLegalAction, dateOfBirth, aadhaarNumber,
                panCardNumber, drivingLicenceNumber, passportNumber, votersIdNumber, lastPaymentAmount, borrowerKycNumber, bankAccountNumber, bankIfsc, branchAddress, nocSent, nocSentDate,
                loanStatus, amountRecoveredByLender, errorReasons, portJobDetailsId, emailId2, officePhoneNumber, otherNumber, zipcode2, kycDocs, drivingLicenseIssueDate, drivingLicenseExpiryDate, passportIssueDate, passportExpiryDate,
                rationCardNumber, otherOvd, loanPurchasedIntimationToBorrower, principalOutstandingOnTakeoverDate, totalOutstandingOnTakeoverDate, dateOfLastPaymentOnTakeoverDate, interestAmountOnTakeoverDate, penalInterestAmountOnTakeoverDate,
                emiAmount, paymentFrequency, dpdOnTakeoverDate, occupationTypeOfBorrower, incomeFreq, ownershipIndicator, noOfPaymentsDone, accountClosedSettledDate, bureauScore, internalScore, dateOfEachPayment, amountOfEachPayment,
                statementOfAccount, processNote, loanTaken, excessPayment);
    }
}