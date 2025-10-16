package com.del.app.request;

import com.del.app.enums.AmountType;
import com.del.app.enums.AssignedStatus;
import com.del.app.enums.LoanStatus;
import com.del.app.enums.LoanSubStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AssignPortLoanToUserRequest {

    List<Long> portLoanDetailsIdList;
    @NotNull
    Long userId;
    @NotEmpty
    String comment;
    /*field for assign all*/
    Long assignTo;
    LoanStatus loanStatus;
    String portfolioName;
    String portfolioNumber;
    Long zipcodeFrom;
    Long zipcodeTo;
    String borrowersName;
    String delLoanId;
    AssignedStatus assignedStatus;
    Boolean assignAll = Boolean.FALSE;
    Long totalRowsSelected;
    String restructured;
    String lenderId;
    Long masterPortfolioId;
    LoanSubStatus loanSubStatus;
    BigDecimal amountDisbursedToLoanAccount;
    BigDecimal totalOutstandingOnTakeoverDate;
    BigDecimal principalOutstanding;
    BigDecimal outstandingTillDate;
    BigDecimal interest;
    BigDecimal amountCollected;
    Date lastPaymentDate;
    BigDecimal lastPaymentAmount;
    AmountType amountType;
    BigDecimal amountFrom;
    BigDecimal amountTo;
}
