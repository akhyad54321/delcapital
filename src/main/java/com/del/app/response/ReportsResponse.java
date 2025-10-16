package com.del.app.response;

import com.del.app.enums.AssignedStatus;
import com.del.app.enums.LoanSubStatus;
import com.del.app.enums.LoanStatus;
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
public class ReportsResponse {

    String portfolioName;
    String portfolioNumber;
    String delLoanId;
    Long delId;
    AssignedStatus assignedStatus;
    LoanStatus loanStatus;
    LoanSubStatus loanSubStatus;
    String currentPhoneNumber;
    String currentPostalAddress;
    Long zipcode;
    Long aadhaarNumber;
    String panCardNumber;
    BigDecimal initialLoanAmount;
    BigDecimal penalInterestValue;
    BigDecimal interestValue;
    BigDecimal principalOutstanding;
    BigDecimal amountOutstandingOnDate;
    Long noOfPayments;
    BigDecimal settlementAmountAgreed;
    BigDecimal waiverAmount;
    Boolean nocSent;
    Date dateOfLastPayment;
}
