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
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DashboardPortStatisticsResponse {

    List<PortfolioStatisticsResponse> portfolioStatisticsResponseList;
    Long totalCountOfAccounts;
    List<LoanStatisticsResponse> loanStatisticsResponseList;
    List<TotalAmountCollectedResponse> totalAmountCollectedResponseList;
    BigDecimal totalAmountCollected;

    public DashboardPortStatisticsResponse(Long totalCountOfAccounts, List<LoanStatisticsResponse> loanStatisticsResponseList, List<TotalAmountCollectedResponse> totalAmountCollectedResponseList, BigDecimal totalAmountCollected) {
        this.totalCountOfAccounts = totalCountOfAccounts;
        this.loanStatisticsResponseList = loanStatisticsResponseList;
        this.totalAmountCollectedResponseList = totalAmountCollectedResponseList;
        this.totalAmountCollected = totalAmountCollected;
    }
}
