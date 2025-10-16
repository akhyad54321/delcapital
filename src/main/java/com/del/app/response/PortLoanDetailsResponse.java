package com.del.app.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortLoanDetailsResponse {
    BigDecimal totalOutstandingAsOnDate;
    BigDecimal totalAmountCollectedAsOnDate;
    Page<ManagePortfolioLoansResponse> managePortfolioLoansResponses;
}
