package com.del.app.service;

import com.del.app.enums.*;
import com.del.app.request.*;
import com.del.app.response.TemplateDownloadResponse;
import com.del.app.response.TokenResponse;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.text.ParseException;
import java.util.Date;
import java.util.List;

public interface IExportService {

    TemplateDownloadResponse exportAllUsers(ManageUserRequest manageUserRequest, TokenResponse tokenResponse);

    TemplateDownloadResponse exportAllPortfolios(final Pageable pageable, ManagePortfolioRequest managePortfolioRequest, TokenResponse tokenResponse);

    TemplateDownloadResponse exportAllPortfolioLoans(ManagePortfolioLoanRequest managePortfolioLoanRequest, TokenResponse tokenResponse) throws ParseException;

    TemplateDownloadResponse exportAllPortfolioLoanSuccessRecords(Long portJobDetailsId, Pageable pageable, TokenResponse tokenResponse);

    TemplateDownloadResponse exportAllPaymentAccountStatementSuccessRecords(Long templateId, Long paymentDetailsId, Pageable pageable, TokenResponse tokenResponse) throws IOException;

    TemplateDownloadResponse exportAllPaymentAccountStatementErrorRecords(Long paymentDetailsId, UploadErrorType uploadErrorType, TokenResponse tokenResponse) throws IOException;

    TemplateDownloadResponse exportAllPortfolioLoanErrorRecords(Long portfolioDetailsId, UploadErrorType uploadErrorType, TokenResponse tokenResponse) throws IOException;

    TemplateDownloadResponse exportAllPaymentGatewaySuccessRecords(Long templateId, Long paymentDetailsId, Pageable pageable, TokenResponse tokenResponse);

    TemplateDownloadResponse exportAllPaymentGatewayErrorRecords(Long templateId, Long paymentDetailsId, UploadErrorType uploadErrorType, Pageable pageable, TokenResponse tokenResponse);

    TemplateDownloadResponse exportDailyReports(List<String> portfolioName, List<String> portfolioNumber, List<LoanStatus> loanStatuses, List<LoanSubStatus> loanSubStatuses, TokenResponse tokenResponse, Pageable pageable);

    TemplateDownloadResponse exportAdvancedReports(AdvancedReportsRequest advancedReportsRequest, TokenResponse tokenResponse, final Pageable pageable);

    TemplateDownloadResponse exportRequestReports(Pageable pageable, List<RequestType> requestTypes, List<SeverityType> severityTypes, List<RequestStatusType> requestStatusTypes, Long assignedTo);

    TemplateDownloadResponse exportPrincipalRecoveredReports(Pageable pageable, PrincipalRecoveredRequest principalRecoveredRequest, TokenResponse tokenResponse);

    TemplateDownloadResponse exportAllOriginalLenderSettlementSuccessRecords(Long templateId, Long paymentDetailsId, Pageable pageable, TokenResponse tokenResponse);

    TemplateDownloadResponse exportPaymentHistory(String delLoanId, Pageable pageable, TokenResponse tokenResponse);

    TemplateDownloadResponse exportManagePayment(String paymentReferenceId, String amountPaid, String narration, Date fromDate, Date toDate, PaymentStatus paymentStatus, Pageable pageable, TokenResponse tokenResponse);

    TemplateDownloadResponse exportAllOriginalLenderSettlementErrorRecords(Long paymentDetailsId, UploadErrorType uploadErrorType, TokenResponse tokenResponse);

    TemplateDownloadResponse exportAllPortLoanDocDetailsSuccessRecord(Long portJobDetailsId, final Pageable pageable,TokenResponse tokenResponse);

    TemplateDownloadResponse exportLenderLoanDocErrorRecords(Long portfolioDetailsId, UploadErrorType uploadErrorType, TokenResponse tokenResponse) throws IOException;

    TemplateDownloadResponse exportLoanActivityRecords(String delLoanId,Pageable pageable, TokenResponse tokenResponse);
    TemplateDownloadResponse exportAllMasterPortfolios(final Pageable pageable,ManageMasterPortRequest manageMasterPortRequest, TokenResponse tokenResponse);

    TemplateDownloadResponse exportPaymentHistoryByPortfolioLevel(DashboardPortfolioRequest dashboardPortfolioRequest, TokenResponse tokenResponse) throws ParseException;
    TemplateDownloadResponse exportRequestActivityRecords(String delRequestNumber,Pageable pageable, TokenResponse tokenResponse);

    TemplateDownloadResponse exportAllMyTask(ManageMyTaskRequest manageMyTaskRequest,Pageable pageable, TokenResponse tokenResponse);
}
