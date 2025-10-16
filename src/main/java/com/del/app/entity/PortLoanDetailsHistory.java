package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PortLoanDetailsHistoryDTO;
import com.del.app.enums.AssignedStatus;
import com.del.app.enums.LoanStatus;
import com.del.app.enums.LoanSubStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortLoanDetailsHistory extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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
    BigDecimal amountRecoveredByLender;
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
    @Column(length = 255)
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
    Boolean isActive;
    String borrowerKycNumber;
    String bankAccountNumber;
    String bankIfsc;
    String branchAddress;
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
    Boolean bureauReporting;
    String reason;
    @Column(columnDefinition = "TEXT")
    String comments;
    Boolean isSuppressed;
    BigDecimal amountCollected;

    public PortLoanDetailsHistory(Long userId, Long portfolioDetailsId, String delLoanId, String lenderCode, String intermediaryCode, String eSeqNo, AssignedStatus assignedStatus, LoanStatus loanStatus, LoanSubStatus loanSubStatus, BigDecimal portfolioVersion, String portfolioName, String portfolioNumber, Long loanVersion, Long portJobDetailsId, BigDecimal amountRecoveredByLender, Long delId, String lenderId, String gender, Date dateOfLoanDisbursal, BigDecimal initialLoanAmount, BigDecimal principalOutstanding, BigDecimal amountOutstandingOnDate, Date dateOfLastPayment, Long zipcode, Date loanSanctionDate, String borrowersName, String addressKycDocument, String emailId, String phoneNumberAtTimeOfDisbursal, Long loanTenure, BigDecimal loanInterest, String bankAccountDetailsOfLoan, BigDecimal amountDisbursedToLoanAccount, String utrNumberForPayment, BigDecimal interestValue, BigDecimal penalInterestValue, Long dpd, Long noOfPayments, BigDecimal amount, String modeOfPayment, String neftOrUpiDetails, String currentPostalAddress, String currentPhoneNumber, Long numberOfEmiPaid, String loanDocument, String loanDocumentMail, String bureauReportingByOriginalLender, String purposeOfLoan, BigDecimal familyIncome, String restructured, String ifRestructuredOriginalLoanDetails, String anyLegalAction, Date dateOfBirth, Long aadhaarNumber, String panCardNumber, String drivingLicenceNumber, String passportNumber, String votersIdNumber, BigDecimal lastPaymentAmount, Boolean isActive, String borrowerKycNumber, String bankAccountNumber, String bankIfsc, String branchAddress, Boolean nocSent, Date nocSentDate, String createdBy, String lastModifiedBy, String emailId2, String officePhoneNumber, String otherNumber, Long zipcode2, String kycDocs, Date drivingLicenseIssueDate, Date drivingLicenseExpiryDate, Date passportIssueDate, Date passportExpiryDate, String rationCardNumber, String otherOvd, String loanPurchasedIntimationToBorrower, BigDecimal principalOutstandingOnTakeoverDate, BigDecimal totalOutstandingOnTakeoverDate, Date dateOfLastPaymentOnTakeoverDate, BigDecimal interestAmountOnTakeoverDate, BigDecimal penalInterestAmountOnTakeoverDate, BigDecimal emiAmount, String paymentFrequency, Long dpdOnTakeoverDate, String occupationTypeOfBorrower, String incomeFreq, String ownershipIndicator, String oldOwnershipIndicator, Long noOfPaymentsDone, Date accountClosedSettledDate, BigDecimal bureauScore, BigDecimal internalScore, String dateOfEachPayment, String amountOfEachPayment, String statementOfAccount, String processNote, String loanTaken, Boolean isSuppressed,BigDecimal amountCollected) {
        this.userId = userId;
        this.portfolioDetailsId = portfolioDetailsId;
        this.delLoanId = delLoanId;
        this.lenderCode = lenderCode;
        this.intermediaryCode = intermediaryCode;
        this.eSeqNo = eSeqNo;
        this.assignedStatus = assignedStatus;
        this.loanStatus = loanStatus;
        this.loanSubStatus = loanSubStatus;
        this.portfolioVersion = portfolioVersion;
        this.portfolioName = portfolioName;
        this.portfolioNumber = portfolioNumber;
        this.loanVersion = loanVersion;
        this.portJobDetailsId = portJobDetailsId;
        this.amountRecoveredByLender = amountRecoveredByLender;
        this.delId = delId;
        this.lenderId = lenderId;
        this.gender = gender;
        this.dateOfLoanDisbursal = dateOfLoanDisbursal;
        this.initialLoanAmount = initialLoanAmount;
        this.principalOutstanding = principalOutstanding;
        this.amountOutstandingOnDate = amountOutstandingOnDate;
        this.dateOfLastPayment = dateOfLastPayment;
        this.zipcode = zipcode;
        this.loanSanctionDate = loanSanctionDate;
        this.borrowersName = borrowersName;
        this.addressKycDocument = addressKycDocument;
        this.emailId = emailId;
        this.phoneNumberAtTimeOfDisbursal = phoneNumberAtTimeOfDisbursal;
        this.loanTenure = loanTenure;
        this.loanInterest = loanInterest;
        this.bankAccountDetailsOfLoan = bankAccountDetailsOfLoan;
        this.amountDisbursedToLoanAccount = amountDisbursedToLoanAccount;
        this.utrNumberForPayment = utrNumberForPayment;
        this.interestValue = interestValue;
        this.penalInterestValue = penalInterestValue;
        this.dpd = dpd;
        this.noOfPayments = noOfPayments;
        this.amount = amount;
        this.modeOfPayment = modeOfPayment;
        this.neftOrUpiDetails = neftOrUpiDetails;
        this.currentPostalAddress = currentPostalAddress;
        this.currentPhoneNumber = currentPhoneNumber;
        this.numberOfEmiPaid = numberOfEmiPaid;
        this.loanDocument = loanDocument;
        this.loanDocumentMail = loanDocumentMail;
        this.bureauReportingByOriginalLender = bureauReportingByOriginalLender;
        this.purposeOfLoan = purposeOfLoan;
        this.familyIncome = familyIncome;
        this.restructured = restructured;
        this.ifRestructuredOriginalLoanDetails = ifRestructuredOriginalLoanDetails;
        this.anyLegalAction = anyLegalAction;
        this.dateOfBirth = dateOfBirth;
        this.aadhaarNumber = aadhaarNumber;
        this.panCardNumber = panCardNumber;
        this.drivingLicenceNumber = drivingLicenceNumber;
        this.passportNumber = passportNumber;
        this.votersIdNumber = votersIdNumber;
        this.lastPaymentAmount = lastPaymentAmount;
        this.isActive = isActive;
        this.borrowerKycNumber = borrowerKycNumber;
        this.bankAccountNumber = bankAccountNumber;
        this.bankIfsc = bankIfsc;
        this.branchAddress = branchAddress;
        this.nocSent = nocSent;
        this.nocSentDate = nocSentDate;
        this.createdBy = createdBy;
        this.lastModifiedBy = lastModifiedBy;
        this.emailId2 = emailId2;
        this.officePhoneNumber = officePhoneNumber;
        this.otherNumber = otherNumber;
        this.zipcode2 = zipcode2;
        this.kycDocs = kycDocs;
        this.drivingLicenseIssueDate = drivingLicenseIssueDate;
        this.drivingLicenseExpiryDate = drivingLicenseExpiryDate;
        this.passportIssueDate = passportIssueDate;
        this.passportExpiryDate = passportExpiryDate;
        this.rationCardNumber = rationCardNumber;
        this.otherOvd = otherOvd;
        this.loanPurchasedIntimationToBorrower = loanPurchasedIntimationToBorrower;
        this.principalOutstandingOnTakeoverDate = principalOutstandingOnTakeoverDate;
        this.totalOutstandingOnTakeoverDate = totalOutstandingOnTakeoverDate;
        this.dateOfLastPaymentOnTakeoverDate = dateOfLastPaymentOnTakeoverDate;
        this.interestAmountOnTakeoverDate = interestAmountOnTakeoverDate;
        this.penalInterestAmountOnTakeoverDate = penalInterestAmountOnTakeoverDate;
        this.emiAmount = emiAmount;
        this.paymentFrequency = paymentFrequency;
        this.dpdOnTakeoverDate = dpdOnTakeoverDate;
        this.occupationTypeOfBorrower = occupationTypeOfBorrower;
        this.incomeFreq = incomeFreq;
        this.ownershipIndicator = ownershipIndicator;
        this.oldOwnershipIndicator = oldOwnershipIndicator;
        this.noOfPaymentsDone = noOfPaymentsDone;
        this.accountClosedSettledDate = accountClosedSettledDate;
        this.bureauScore = bureauScore;
        this.internalScore = internalScore;
        this.dateOfEachPayment = dateOfEachPayment;
        this.amountOfEachPayment = amountOfEachPayment;
        this.statementOfAccount = statementOfAccount;
        this.processNote = processNote;
        this.loanTaken = loanTaken;
        this.isSuppressed = isSuppressed;
        this.amountCollected=amountCollected;
    }

    public PortLoanDetailsHistoryDTO getPortLoanDetailsHistoryDTO() {
        return new PortLoanDetailsHistoryDTO(id, userId, portfolioDetailsId, delLoanId, lenderCode, intermediaryCode, eSeqNo, assignedStatus, loanStatus, loanSubStatus, portfolioVersion, portfolioName,
                portfolioNumber, loanVersion, portJobDetailsId, delId, lenderId, gender, dateOfLoanDisbursal, initialLoanAmount, principalOutstanding, amountOutstandingOnDate,
                dateOfLastPayment, zipcode, loanSanctionDate, borrowersName, addressKycDocument, emailId,
                phoneNumberAtTimeOfDisbursal, loanTenure, loanInterest, bankAccountDetailsOfLoan, amountDisbursedToLoanAccount,
                utrNumberForPayment, interestValue, penalInterestValue, dpd, noOfPayments, amount, modeOfPayment, neftOrUpiDetails,
                currentPostalAddress, currentPhoneNumber, numberOfEmiPaid, loanDocument, loanDocumentMail, bureauReportingByOriginalLender,
                purposeOfLoan, familyIncome, restructured, ifRestructuredOriginalLoanDetails, anyLegalAction, dateOfBirth, aadhaarNumber,
                panCardNumber, drivingLicenceNumber, passportNumber, votersIdNumber, lastPaymentAmount, isActive, nocSent, nocSentDate, emailId2, officePhoneNumber, otherNumber,
                zipcode2, kycDocs, drivingLicenseIssueDate, drivingLicenseExpiryDate, passportIssueDate, passportExpiryDate, rationCardNumber, otherOvd,
                loanPurchasedIntimationToBorrower, principalOutstandingOnTakeoverDate, totalOutstandingOnTakeoverDate, dateOfLastPaymentOnTakeoverDate,
                interestAmountOnTakeoverDate, penalInterestAmountOnTakeoverDate, emiAmount, paymentFrequency, dpdOnTakeoverDate, occupationTypeOfBorrower,
                incomeFreq, ownershipIndicator, oldOwnershipIndicator, noOfPaymentsDone, accountClosedSettledDate, bureauScore, internalScore, dateOfEachPayment, amountOfEachPayment,
                statementOfAccount, processNote, loanTaken, excessPayment, city, state, country, bureauReporting, reason, comments,isSuppressed,amountCollected);
    }
}
