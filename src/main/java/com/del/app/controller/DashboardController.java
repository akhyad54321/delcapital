package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.enums.MasterType;
import com.del.app.enums.RoleType;
import com.del.app.enums.TimeLineType;
import com.del.app.request.DashboardPortfolioRequest;
import com.del.app.request.DashboardTeamPerformanceRequest;
import com.del.app.request.LoanInfoRequest;
import com.del.app.request.RequestStatisticsRequest;
import com.del.app.service.IDashboardService;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.ResponseEntityUtils;
import io.swagger.annotations.ApiOperation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.text.ParseException;
import java.util.Date;
import java.util.List;

import static com.del.app.constants.GeneralMsgConstants.*;
import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;

@RestController
@RequestMapping("/v1/dashboard")
public class DashboardController {

    private static final Logger logger = LogManager.getLogger(DashboardController.class);

    @Autowired
    private IDashboardService dashboardService;

    @PostMapping("/fetch-request-statistics")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance') or hasRole('AdminOps') or hasRole('TeamLeadOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance, AdminOps and TeamLeadOps ONLY")
    public ResponseEntity<ResponseDTO> fetchRequestStatistics(@RequestBody @Valid RequestStatisticsRequest requestStatisticsRequest, HttpServletRequest request) throws ParseException {
        logger.info("DashboardController - Inside fetchRequestStatistics method");
        return ResponseEntityUtils.get(dashboardService.fetchRequestStatistics(requestStatisticsRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_REQUEST_STATISTICS_FETCH_SUCCESSFULLY);
    }

    @GetMapping("/fetch-all-masters/{masterType}")
    @ApiOperation(value = "Auth - Access to all Users")
    public ResponseEntity<ResponseDTO> fetchAllMasters(HttpServletRequest request, @PathVariable MasterType masterType, @RequestParam(name = "roleType", required = false) RoleType roleType) {
        logger.info("DashboardController - Inside fetchAllMasters method");
        return ResponseEntityUtils.get(dashboardService.fetchAllMasters(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)),masterType, roleType), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/user-statistics")
    @PreAuthorize("hasRole('AdminTech')")
    @ApiOperation(value = "Auth - AdminTech ONLY")
    public ResponseEntity<ResponseDTO> getUserStatistics(HttpServletRequest request,
                                                         @RequestParam List<RoleType> roleType) {
        logger.info("DashboardController - Inside getUserStatistics method");
        return ResponseEntityUtils.get(dashboardService.getUserStatistics(roleType, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_USER_STATISTICS_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/fetch-portfolio-response")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') ")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData ONLY")
    public ResponseEntity<ResponseDTO> fetchDashboardPortfolioResponse(@RequestParam(required = false)
                                                                       @DateTimeFormat(pattern = "yyyy-MM-dd") Date fromDate,
                                                                       @RequestParam(required = false)
                                                                       @DateTimeFormat(pattern = "yyyy-MM-dd") Date toDate,
                                                                       HttpServletRequest request) throws ParseException {
        logger.info("DashboardController - Inside fetchDashboardPortfolioResponse method");
        return ResponseEntityUtils.get(dashboardService.fetchDashboardPortfolioResponse(fromDate, toDate, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_DASHBOARD_PORTFOLIO_FETCH_SUCCESSFULLY);
    }

    @PostMapping("/fetch-portfolio-loans-response")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') " +
            "or hasRole('TeamLeadOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps ONLY")
    public ResponseEntity<ResponseDTO> fetchDashboardPortfolioLoans(@RequestBody DashboardPortfolioRequest dashboardPortfolioRequest,
                                                                       HttpServletRequest request) throws ParseException {
        logger.info("DashboardController - Inside fetchDashboardPortfolioLoans method");
        return ResponseEntityUtils.get(dashboardService.fetchDashboardPortfolioLoans(dashboardPortfolioRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_DASHBOARD_PORTFOLIO_LOANS_FETCH_SUCCESSFULLY);
    }


    @GetMapping("/fetch-portfolio-statistics")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')  or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps')" +
            "  or hasRole('TeamLeadOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps ONLY")
    public ResponseEntity<ResponseDTO> fetchPortfolioStatistics(HttpServletRequest request) {
        logger.info("DashboardController - Inside fetchPortfolioStatistics method");
        return ResponseEntityUtils.get(dashboardService.fetchPortfolioStatistics(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_DASHBOARD_PORTFOLIO_STATISTICS_FETCH_SUCCESSFULLY);
    }

    @PostMapping("/fetch-team-performance")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminOps') or hasRole('TeamLeadOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminOps, TeamLeadOps ONLY")
    public ResponseEntity<ResponseDTO> fetchTeamPerformance(@RequestBody DashboardTeamPerformanceRequest dashboardTeamPerformanceRequest, HttpServletRequest request){
        logger.info("DashboardController - Inside fetchTeamPerformance method");
        return ResponseEntityUtils.get(dashboardService.fetchTeamPerformance(dashboardTeamPerformanceRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_TEAM_PERFORMANCE_FETCH_SUCCESSFULLY);
    }

    @PostMapping("/fetch-loan-info")
    @PreAuthorize("hasRole('AgentOps')")
    @ApiOperation(value = "Auth - AgentOps ONLY")
    public ResponseEntity<ResponseDTO> fetchLoanInfo(@RequestBody LoanInfoRequest loanInfoRequest, HttpServletRequest request) throws ParseException {
        logger.info("DashboardController - Inside fetchLoanInfo method");
        return ResponseEntityUtils.get(dashboardService.fetchLoanInfo(loanInfoRequest,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_LOAN_INFO_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-recently-updated-accounts")
    @PreAuthorize("hasRole('AgentOps')")
    @ApiOperation(value = "Auth - AgentOps ONLY")
    public ResponseEntity<ResponseDTO> fetchRecentlyUpdatedAccounts(HttpServletRequest request) {
        logger.info("DashboardController - Inside fetchRecentlyUpdatedAccounts method");
        return ResponseEntityUtils.get(dashboardService.fetchRecentlyUpdatedAccounts(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_LOAN_INFO_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/fetch-payment-info")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')  or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchPaymentInfo(HttpServletRequest request){
        logger.info("DashboardController - Inside fetchPaymentInfo method");
        return ResponseEntityUtils.get(dashboardService.fetchPaymentInfo(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), FINANCE_DASHBOARD_FETCH_SUCCESSFULLY);
    }

    @GetMapping("/fetch-portfolio-wise-amount-statistics")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')  or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps')" +
            "  or hasRole('TeamLeadOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps ONLY")
    public ResponseEntity<ResponseDTO> fetchPortfolioWiseAmountStatistics(@RequestParam("timeLineType") TimeLineType timeLineType) {
        logger.info("DashboardController - Inside fetchPortfolioWiseAmountStatistics method");
        return ResponseEntityUtils.get(dashboardService.fetchPortfolioWiseAmountStatistics(timeLineType),MSG_PORTFOLIO_WISE_AMOUNT_STATISTICS_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-year-wise-amount-statistics")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')  or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps')" +
            "  or hasRole('TeamLeadOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps ONLY")
    public ResponseEntity<ResponseDTO> fetchYearWiseAmountStatistics(@RequestParam("portfolioName") String portfolioName, @RequestParam("year") Integer year,HttpServletRequest request){
        logger.info("DashboardController - Inside fetchYearWiseAmountStatistics method");
        return ResponseEntityUtils.get(dashboardService.fetchYearWiseAmountStatistics(portfolioName,year,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))),MSG_YEAR_WISE_AMOUNT_STATISTICS_FETCHED_SUCCESSFULLY );
    }

}