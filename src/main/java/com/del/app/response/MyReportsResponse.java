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

@NoArgsConstructor
@AllArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MyReportsResponse {
    String name;
    String delUniqueId;
    String address;
    String phoneNo;
    BigDecimal initialLoanAmount;
    BigDecimal penalAmount;
    BigDecimal feeAmount;
    BigDecimal totalOutstandingAtTheTimeOfPortfolioUpload;
    BigDecimal totalOutstandingFromTheTimeOfPortfolioUpload;
    BigDecimal netOutstandingAsOnDate;
    Date lastPaymentDate;
    BigDecimal lastPaymentAmount;
    Date paymentDate;
    Date receivedDate;
    LoanStatus loanStatus;
    LoanSubStatus loanSubStatus;
    String nocSent;
}
