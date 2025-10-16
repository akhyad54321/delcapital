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
public class PortfolioWiseAmountStatisticsResponse {
    String portfolioName;
    BigDecimal totalAmountCollected;
    BigDecimal totalOutstandingAmount;
    BigDecimal totalPrincipalOutstandingAmount;
}
