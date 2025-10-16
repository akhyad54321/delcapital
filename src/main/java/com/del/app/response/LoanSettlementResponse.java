package com.del.app.response;

import com.del.app.dto.LoanSettlementDTO;
import com.del.app.enums.LoanStatus;
import com.del.app.enums.LoanSubStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanSettlementResponse {
    LoanStatus loanStatus;
    LoanSubStatus loanSubStatus;
    String delLoanId;
    String lenderId;
    String portfolioName;
    String portfolioNumber;
    String emailId;
    String borrowersName;
    BigDecimal initialLoanAmount;
    BigDecimal amountOutstandingOnDate;
    BigDecimal loanInterest;
    String currentPhoneNumber;
    LoanSettlementDTO loanSettlementDTO;
    BigDecimal principalOutstanding;
    String intermediaryCode;
}
