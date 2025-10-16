package com.del.app.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Column;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortLoanDetailsInfoDTO {
    Long id;
    BigDecimal portfolioVersion;
    String portfolioName;
    String portfolioNumber;
    Long portLoanDetailsId;
    //excel records
    String lenderId;
    Date loanSanctionDate;
    String borrowerName;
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
    String loanDocument;
    String loanDocumentMail;
    String bureauReportingByOriginalLender;
    String purposeOfLoan;
    BigDecimal familyIncome;
    String restructured; //DD
    String ifRestructuredOriginalLoanDetails;
    String anyLegalAction;
    Date dateOfBirth;
    String aadhaarNumber;
    String panCardNumber;
    String drivingLicenceNumber;
    String passportNumber;
    String votersIdNumber;
    BigDecimal lastPaymentAmount;
    String borrowerKycNumber;
    String bankAccountNumber;
    String bankIfsc;
    String branchAddress;
    Boolean nocSent;
    Date nocSentDate;
    /*new column*/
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
    String dateOfEachPayment;
    String amountOfEachPayment;
    String statementOfAccount;
    String processNote;
    String loanTaken;
    BigDecimal excessPayment;
    //New Columns(Del Loans)
    String city;
    String state;
    String country;
    String reason;
    String comments;
    Boolean isSuppressed;
}