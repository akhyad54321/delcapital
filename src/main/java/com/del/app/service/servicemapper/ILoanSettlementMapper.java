package com.del.app.service.servicemapper;

import com.del.app.enums.LoanStatus;
import com.del.app.enums.LoanSubStatus;

import java.math.BigDecimal;
import java.util.Date;

public interface ILoanSettlementMapper {
    LoanStatus getLoanStatus();
    LoanSubStatus getLoanSubStatus();
    String getDelLoanId();
    String getLenderId();
    String getPortfolioName();
    String getPortfolioNumber();
    String getEmailId();
    String getBorrowersName();
    BigDecimal getInitialLoanAmount();
    BigDecimal getAmountOutstandingOnDate();
    BigDecimal getPrincipalOutstanding();
    String getCurrentPhoneNumber();
    BigDecimal getLoanInterest();
    Date getDateOfLoanDisbursal();
    Long getLoanTenure();
    BigDecimal getInterestValue();
    String getIntermediaryCode();
}
