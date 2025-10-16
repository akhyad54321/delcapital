package com.del.app.dto;

import com.del.app.enums.AssignedStatus;
import com.del.app.enums.LoanStatus;
import com.del.app.enums.LoanSubStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortLoanDetailsHistoryDTO {
    Long id;
    Long userId;
    Long portfolioDetailsId;
    String delLoanId;
    String lenderCode; //AA
    String intermediaryCode; //BB
    String eSeqNo; //EEEEE
    @Enumerated(EnumType.STRING)
    AssignedStatus assignedStatus;
    @Enumerated(EnumType.STRING)
    LoanStatus loanStatus;
    @Enumerated(EnumType.STRING)
    LoanSubStatus loanSubStatus;
    BigDecimal portfolioVersion;
    String portfolioName;
    String portfolioNumber;
    Long loanVersion;
    Long portJobDetailsId;
    //excel records
    Long delId;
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
    Boolean isActive;
    Boolean nocSent;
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
    Boolean bureauReporting;
    String reason;
    String comments;
    Boolean isSuppressed;
    BigDecimal amountCollected;
}
