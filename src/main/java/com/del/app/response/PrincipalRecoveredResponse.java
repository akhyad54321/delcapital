package com.del.app.response;

import com.del.app.enums.LoanStatus;
import com.del.app.enums.LoanSubStatus;
import lombok.AccessLevel;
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
public class PrincipalRecoveredResponse {
    String  originalLenderName;
    String portfolioNo;
    String fullName;
    String delUniqueId;
    String lenderId;
    String mobileNumber;
    BigDecimal initialLoanAmount;
    BigDecimal principalOutstanding;
    BigDecimal amountOutstandingOnDate;
    BigDecimal amountRecovered;
    BigDecimal delRecovery;
    Date portfolioExecutionDate;
    Date portfolioUploadDate;
    Long zipcode;
    LoanStatus loanStatus;
    LoanSubStatus loanSubStatus;
    Boolean nocSent;

}
