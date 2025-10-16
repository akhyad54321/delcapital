package com.del.app.service;

import com.del.app.enums.*;
import com.del.app.request.*;
import com.del.app.response.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.util.List;

public interface IReportsService {

    Page<MyReportsResponse> fetchMyReports(FetchMyReportsRequest fetchMyReportsRequest, TokenResponse tokenResponse);
    Page<ReportsResponse> fetchReports(AdvancedReportsRequest advancedReportsRequest, TokenResponse tokenResponse, final Pageable pageable);
    Page<RequestReportResponse> getRequestReports(Pageable pageable, List<RequestType> requestTypes, List<SeverityType> severityTypes, List<RequestStatusType> requestStatusTypes, Long assignedTo);
    Page<ReportsResponse>fetchDailyReports(List<String> portfolioName, List<String> portfolioNumber, List<LoanStatus> loanStatuses, List<LoanSubStatus> loanSubStatuses, TokenResponse tokenResponse, Pageable pageable);
    Page<PrincipalRecoveredResponse> fetchPrincipalRecoveredReports(PrincipalRecoveredRequest principalRecoveredRequest, TokenResponse tokenResponse, final Pageable pageable);
    CreditBureauReportResponse sendCibilReport(CibilReportRequest cibilReportRequest);
    void generateCibilReport() throws IOException;
}
