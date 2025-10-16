package com.del.app.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentHistoryByPortfolioLevelResponse {
    String portfolioName;
    String portfolioNumber;
    Long totalNoOfLoans;
    BigDecimal totalInitialLoanAmount;
    BigDecimal totalCollection;
    BigDecimal totalOutstanding;
}
