package com.del.app.service;

import com.del.app.dto.MasterDTO;
import com.del.app.enums.MasterType;
import com.del.app.enums.RoleType;
import com.del.app.enums.TimeLineType;
import com.del.app.request.DashboardPortfolioRequest;
import com.del.app.request.DashboardTeamPerformanceRequest;
import com.del.app.request.LoanInfoRequest;
import com.del.app.request.RequestStatisticsRequest;
import com.del.app.response.*;

import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface IDashboardService {
    RequestStatisticsResponse fetchRequestStatistics(RequestStatisticsRequest requestStatisticsRequest, TokenResponse tokenResponse) throws ParseException;

    List<MasterDTO> fetchAllMasters(TokenResponse tokenResponse, MasterType masterType, RoleType roleType);

    UserStatisticsResponse getUserStatistics(List<RoleType> roleType, TokenResponse tokenResponse);

    DashboardPortfolioResponse fetchDashboardPortfolioResponse(Date startDate, Date endDate, TokenResponse tokenResponse) throws ParseException;

    DashboardPortStatisticsResponse fetchPortfolioStatistics(TokenResponse tokenResponse);

    DashboardPortLoansResponse fetchDashboardPortfolioLoans(DashboardPortfolioRequest dashboardPortfolioRequest, TokenResponse tokenResponse) throws ParseException;

    DashboardTeamPerformanceResponse fetchTeamPerformance(DashboardTeamPerformanceRequest dashboardTeamPerformanceRequest, TokenResponse tokenResponse);

    LoanInfoResponse fetchLoanInfo(LoanInfoRequest loanInfoRequest, TokenResponse tokenResponse) throws ParseException;

    List<RecentlyUpdatedAccountsResponse> fetchRecentlyUpdatedAccounts(TokenResponse tokenResponse);

    FinanceDashBoardResponse fetchPaymentInfo(TokenResponse tokenResponse);

    Map<String, AmountStatisticsResponse> fetchPortfolioWiseAmountStatistics(TimeLineType timeLineType);

    YearWiseAmountStatistics fetchYearWiseAmountStatistics(String portfolioName, Integer year,TokenResponse tokenResponse);
}
