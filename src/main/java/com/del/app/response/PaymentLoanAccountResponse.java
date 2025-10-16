package com.del.app.response;

import com.del.app.enums.LoanStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentLoanAccountResponse {
    String borrowersName;
    BigDecimal totalOutstanding;
    BigDecimal principalOutstanding;
    BigDecimal initialLoanAmount;
    LoanStatus loanStatus;
    BigDecimal amountCollected;
}
