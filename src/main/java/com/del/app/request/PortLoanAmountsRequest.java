package com.del.app.request;

import com.del.app.enums.AmountType;
import com.del.app.enums.AssignedStatus;
import com.del.app.enums.LoanStatus;
import com.del.app.enums.LoanSubStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortLoanAmountsRequest {
    Long assignTo;
    LoanStatus loanStatus;
    String portfolioName;
    String portfolioNumber;
    Long zipcodeFrom;
    Long zipcodeTo;
    String borrowersName;
    String delLoanId;
    AssignedStatus assignedStatus;
    Boolean escalation = Boolean.FALSE;
    List<String> escalationList;
    String restructured;
    String lenderId;
    Boolean isSuppressed = Boolean.FALSE;
    AmountType amountType;
    BigDecimal amountFrom;
    BigDecimal amountTo;
    LoanSubStatus loanSubStatus;
}