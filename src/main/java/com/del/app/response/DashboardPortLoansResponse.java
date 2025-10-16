package com.del.app.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DashboardPortLoansResponse {

    List<TotalNoOfLoanAccountResponse> totalNoOfLoanAccountResponseList;
    List<InitialLoanAmountResponse> initialLoanAmountResponseList;
    List<TotalCollectionResponse> totalCollectionResponseList;
    List<TotalOutstandingResponse> totalOutstandingResponseList;
    Long totalCountOfPortfolio;
    BigDecimal totalInitialLoanAmountGiven;
    BigDecimal totalAmountCollected;
    BigDecimal totalAmountOutstanding;
}
