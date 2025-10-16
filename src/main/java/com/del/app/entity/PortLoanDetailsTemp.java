package com.del.app.entity;

import com.del.app.audit.Auditable;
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
public class PortLoanDetailsTemp extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long userId;
    Long portfolioDetailsId;
    String delLoanId;
    String lenderCode; //AA
    String intermediaryCode; //BB
    String portfolioNumber; //CC
    String eSeqNo; //EEEEE
    @Enumerated(EnumType.STRING)
    AssignedStatus assignedStatus = AssignedStatus.UNASSIGNED;
    @Enumerated(EnumType.STRING)
    LoanStatus loanStatus;
    @Enumerated(EnumType.STRING)
    LoanSubStatus loanSubStatus;
    BigDecimal portfolioVersion;
    String portfolioName;
    /*excel records*/
    Long delId; //FFFF
    String lenderId;
    String gender;
    Date dateOfLoanDisbursal;
    BigDecimal initialLoanAmount;
    BigDecimal principalOutstanding;
    BigDecimal amountOutstandingOnDate;
    Date dateOfLastPayment;
    Long zipcode;
    Long portJobDetailsId;
    Boolean isActive = Boolean.FALSE;
    BigDecimal amountRecoveredByLender;
    /*portloandetailsinfo records*/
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
    Boolean loanDetailSaved = Boolean.FALSE;
}
