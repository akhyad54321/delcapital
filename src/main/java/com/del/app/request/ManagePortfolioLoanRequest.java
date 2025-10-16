package com.del.app.request;

import com.del.app.enums.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ManagePortfolioLoanRequest {
    Pageable pageable;
    Long assignTo;
    LoanStatus loanStatus;
    String portfolioName;
    String portfolioNumber;
    Long zipcodeFrom;
    Long zipcodeTo;
    String borrowersName;
    String delLoanId;
    AssignedStatus assignedStatus;
    List<String> escalationList;
    Boolean escalation;
    String sortBy;
    OrderByEnum sortOrder;
    String restructured;
    String lenderId;
    Boolean isSuppressed;
    AmountType amountType;
    BigDecimal amountFrom;
    BigDecimal amountTo;
    LoanSubStatus loanSubStatus;
    OwnershipIndicator ownershipIndicator;
    Long lastUpdatedBy;

    public ManagePortfolioLoanRequest(Long assignTo, LoanStatus loanStatus, String portfolioName, String portfolioNumber, Long zipcodeFrom, Long zipcodeTo, String borrowersName, String delLoanId, AssignedStatus assignedStatus, Boolean escalation, List<String> escalationList, String restructured, String lenderId, Boolean isSuppressed, AmountType amountType, BigDecimal amountFrom, BigDecimal amountTo, LoanSubStatus loanSubStatus) {
        this.assignTo = assignTo;
        this.loanStatus = loanStatus;
        this.portfolioName = portfolioName;
        this.portfolioNumber = portfolioNumber;
        this.zipcodeFrom = zipcodeFrom;
        this.zipcodeTo = zipcodeTo;
        this.borrowersName = borrowersName;
        this.delLoanId = delLoanId;
        this.assignedStatus = assignedStatus;
        this.escalation = escalation;
        this.escalationList = escalationList;
        this.restructured = restructured;
        this.lenderId = lenderId;
        this.isSuppressed = isSuppressed;
        this.amountType = amountType;
        this.amountFrom = amountFrom;
        this.amountTo = amountTo;
        this.loanSubStatus = loanSubStatus;
    }

    public ManagePortfolioLoanRequest(Long assignTo, LoanStatus loanStatus, String portfolioName, String portfolioNumber, Long zipcodeFrom, Long zipcodeTo, String borrowersName, String delLoanId, AssignedStatus assignedStatus, String restructured, Boolean escalation, List escalationList, String lenderId, LoanSubStatus loanSubStatus, Boolean isSuppressed, AmountType amountType, BigDecimal amountFrom, BigDecimal amountTo) {
        this.assignTo = assignTo;
        this.loanStatus = loanStatus;
        this.portfolioName = portfolioName;
        this.portfolioNumber = portfolioNumber;
        this.zipcodeFrom = zipcodeFrom;
        this.zipcodeTo = zipcodeTo;
        this.borrowersName = borrowersName;
        this.delLoanId = delLoanId;
        this.assignedStatus = assignedStatus;
        this.restructured = restructured;
        this.escalation = escalation;
        this.escalationList = escalationList;
        this.lenderId = lenderId;
        this.loanSubStatus = loanSubStatus;
        this.isSuppressed = isSuppressed;
        this.amountType = amountType;
        this.amountFrom = amountFrom;
        this.amountTo = amountTo;
    }

}
