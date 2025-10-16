package com.del.app.response;

import com.del.app.enums.LoanStatus;
import com.del.app.enums.LoanSubStatus;
import  lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ManagePortfolioLoansResponse {
    Long portLoanDetailsId;
    String borrowersName;
    String delLoanId;
    String lenderId;
    String assignedTo;
    String assignedBy;
    LoanStatus loanStatus;
    Date assignedDate;
    Long zipcode;
    Boolean isActive;
    String restructured;
    String escalationCode;
    Long escalatedBy;
    String escalatedByUsername;
    Date escalatedDate;
    Boolean isSuppressed;

    LoanSubStatus loanSubStatus;
    BigDecimal amountDisbursedToLoanAccount;
    BigDecimal totalOutstandingOnTakeoverDate;
    BigDecimal principalOutstanding;
    BigDecimal outstandingTillDate;
    BigDecimal interest;
    BigDecimal amountCollected;
    Date lastPaymentDate;
    BigDecimal lastPaymentAmount;
    String portfolioName;
    String portfolioNumber;
    String requestedBy;
    String approvedBy;
    String lastModifiedBy;
    Date lastModifiedDate;

    public ManagePortfolioLoansResponse(Long portLoanDetailsId, String borrowersName, String delLoanId, String lenderId, String assignedTo, String assignedBy, Date assignedDate, Long zipcode, Boolean isActive, String restructured, String escalationCode, Long escalatedBy, Date escalatedDate, LoanStatus loanStatus) {
        this.portLoanDetailsId = portLoanDetailsId;
        this.borrowersName = borrowersName;
        this.delLoanId = delLoanId;
        this.lenderId = lenderId;
        this.assignedTo = assignedTo;
        this.assignedBy = assignedBy;
        this.assignedDate = assignedDate;
        this.zipcode = zipcode;
        this.isActive = isActive;
        this.restructured = restructured;
        this.escalationCode = escalationCode;
        this.escalatedBy = escalatedBy;
        this.escalatedDate = escalatedDate;
        this.loanStatus = loanStatus;
    }

    public ManagePortfolioLoansResponse(Long portLoanDetailsId, String borrowersName, String delLoanId, String lenderId, String assignedTo, String assignedBy, Date assignedDate, Long zipcode, Boolean isActive, String restructured, String escalationCode, String escalatedByUsername, Date escalatedDate, LoanStatus loanStatus) {
        this.portLoanDetailsId = portLoanDetailsId;
        this.borrowersName = borrowersName;
        this.delLoanId = delLoanId;
        this.lenderId = lenderId;
        this.assignedTo = assignedTo;
        this.assignedBy = assignedBy;
        this.assignedDate = assignedDate;
        this.zipcode = zipcode;
        this.isActive = isActive;
        this.restructured = restructured;
        this.escalationCode = escalationCode;
        this.escalatedByUsername = escalatedByUsername;
        this.escalatedDate = escalatedDate;
        this.loanStatus = loanStatus;
    }

    public ManagePortfolioLoansResponse(Long portLoanDetailsId, String borrowersName, String delLoanId, String lenderId, String assignedTo, String assignedBy, Date assignedDate, Long zipcode, Boolean isActive, String restructured, String escalationCode, Long escalatedBy, Date escalatedDate, LoanStatus loanStatus, Boolean isSuppressed) {
        this.portLoanDetailsId = portLoanDetailsId;
        this.borrowersName = borrowersName;
        this.delLoanId = delLoanId;
        this.lenderId = lenderId;
        this.assignedTo = assignedTo;
        this.assignedBy = assignedBy;
        this.assignedDate = assignedDate;
        this.zipcode = zipcode;
        this.isActive = isActive;
        this.restructured = restructured;
        this.escalationCode = escalationCode;
        this.escalatedBy = escalatedBy;
        this.escalatedDate = escalatedDate;
        this.loanStatus = loanStatus;
        this.isSuppressed = isSuppressed;
    }

    public ManagePortfolioLoansResponse(Long portLoanDetailsId, String borrowersName, String delLoanId, String lenderId, String assignedTo, String assignedBy, Date assignedDate, Long zipcode, Boolean isActive, String restructured, String escalationCode, String escalatedByUsername, Date escalatedDate, LoanStatus loanStatus, Boolean isSuppressed, LoanSubStatus loanSubStatus, BigDecimal amountDisbursedToLoanAccount, BigDecimal totalOutstandingOnTakeoverDate, BigDecimal principalOutstanding, BigDecimal outstandingTillDate, BigDecimal interest, BigDecimal amountCollected, Date lastPaymentDate, BigDecimal lastPaymentAmount, String portfolioName, String portfolioNumber) {
        this.portLoanDetailsId = portLoanDetailsId;
        this.borrowersName = borrowersName;
        this.delLoanId = delLoanId;
        this.lenderId = lenderId;
        this.assignedTo = assignedTo;
        this.assignedBy = assignedBy;
        this.assignedDate = assignedDate;
        this.zipcode = zipcode;
        this.isActive = isActive;
        this.restructured = restructured;
        this.escalationCode = escalationCode;
        this.escalatedByUsername = escalatedByUsername;
        this.escalatedDate = escalatedDate;
        this.loanStatus = loanStatus;
        this.isSuppressed = isSuppressed;
        this.loanSubStatus = loanSubStatus;
        this.amountDisbursedToLoanAccount = amountDisbursedToLoanAccount;
        this.totalOutstandingOnTakeoverDate = totalOutstandingOnTakeoverDate;
        this.principalOutstanding = principalOutstanding;
        this.outstandingTillDate = outstandingTillDate;
        this.interest = interest;
        this.amountCollected = amountCollected;
        this.lastPaymentDate = lastPaymentDate;
        this.lastPaymentAmount = lastPaymentAmount;
        this.portfolioName = portfolioName;
        this.portfolioNumber = portfolioNumber;
    }

    public ManagePortfolioLoansResponse(Long portLoanDetailsId, String borrowersName, String delLoanId, String lenderId, String assignedTo, String assignedBy, Date assignedDate, Long zipcode, Boolean isActive, String restructured, String escalationCode, String escalatedByUsername, Date escalatedDate, LoanStatus loanStatus, Boolean isSuppressed, LoanSubStatus loanSubStatus, BigDecimal amountDisbursedToLoanAccount, BigDecimal totalOutstandingOnTakeoverDate, BigDecimal principalOutstanding, BigDecimal outstandingTillDate, BigDecimal interest, BigDecimal amountCollected, Date lastPaymentDate, BigDecimal lastPaymentAmount, String portfolioName, String portfolioNumber, String requestedBy, String approvedBy, String lastModifiedBy, Date lastModifiedDate) {
        this.portLoanDetailsId = portLoanDetailsId;
        this.borrowersName = borrowersName;
        this.delLoanId = delLoanId;
        this.lenderId = lenderId;
        this.assignedTo = assignedTo;
        this.assignedBy = assignedBy;
        this.assignedDate = assignedDate;
        this.zipcode = zipcode;
        this.isActive = isActive;
        this.restructured = restructured;
        this.escalationCode = escalationCode;
        this.escalatedByUsername = escalatedByUsername;
        this.escalatedDate = escalatedDate;
        this.loanStatus = loanStatus;
        this.isSuppressed = isSuppressed;
        this.loanSubStatus = loanSubStatus;
        this.amountDisbursedToLoanAccount = amountDisbursedToLoanAccount;
        this.totalOutstandingOnTakeoverDate = totalOutstandingOnTakeoverDate;
        this.principalOutstanding = principalOutstanding;
        this.outstandingTillDate = outstandingTillDate;
        this.interest = interest;
        this.amountCollected = amountCollected;
        this.lastPaymentDate = lastPaymentDate;
        this.lastPaymentAmount = lastPaymentAmount;
        this.portfolioName = portfolioName;
        this.portfolioNumber = portfolioNumber;
        this.requestedBy = requestedBy;
        this.approvedBy = approvedBy;
        this.lastModifiedBy = lastModifiedBy;
        this.lastModifiedDate = lastModifiedDate;
    }
}
