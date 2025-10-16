package com.del.app.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortfolioErrorRecordsResponse {
    Long id;
    String borrowersName;
    String lenderId;
    String currentPostalAddress;
    String currentPhoneNumber;
    String initialLoanAmount;
    String penalInterestValue;
    String loanInterest;
    String amount;
    String amountOutstandingOnDate;

}
