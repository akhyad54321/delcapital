package com.del.app.controller;

import com.del.app.enums.*;
import com.del.app.request.*;
import com.del.app.response.TemplateDownloadResponse;
import com.del.app.response.TokenResponse;
import com.del.app.service.IExportService;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.HttpUtils;
import io.swagger.annotations.ApiOperation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.Date;
import java.util.List;

import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;

@RestController
@RequestMapping("/v1/export")
public class ExportController {

    private static final Logger logger = LogManager.getLogger(ExportController.class);

    @Autowired
    IExportService exportService;

    @GetMapping("/users/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminTech ONLY")
    public ResponseEntity<byte[]> exportAllUsers(final Pageable pageable, @RequestParam(required = false,name="username") String username,
                                                 @RequestParam(required = false, name = "userStatus") List<Boolean> userStatusList,
                                                 @RequestParam(required = false, name = "roleType") List<RoleType> roleType ,
                                                 @RequestParam(required = false,name = "assignStatus")List<UserStatus> assignedStatusList,
                                                 HttpServletRequest request,
                                                 @RequestParam(required = false, name = "firstname") String firstname,
                                                 @RequestParam(required = false, name = "lastname") String lastname,
                                                 @RequestParam(required = false, name = "email") String email,
                                                 @RequestParam(required = false, name = "mobileNumber") Long mobileNumber,
                                                 @RequestParam(required = false, name = "parentUsername") String parentUsername) throws IOException {
        logger.info("ExportController - Inside exportAllUsers method");
        TemplateDownloadResponse downloadResponse = exportService.exportAllUsers(new ManageUserRequest(pageable,username,userStatusList,roleType,assignedStatusList,firstname,lastname,email,mobileNumber,parentUsername),CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @PostMapping("/portfolios/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadData, AgentData ONLY")
    public ResponseEntity<byte[]> exportAllPortfolios(final Pageable pageable,
                                                      @RequestBody @Nullable ManagePortfolioRequest managePortfolioRequest,
                                                      HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportAllPortfolios method");
        TemplateDownloadResponse downloadResponse = exportService.exportAllPortfolios(pageable, managePortfolioRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/portfolio-loans/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadData, AgentData ONLY")
    public ResponseEntity<byte[]> exportAllPortfolioLoans(Pageable pageable,
                                                          @RequestParam(required = false, name = "assignTo") Long assignTo,
                                                          @RequestParam(required = false, name = "portfolioName") String portfolioName,
                                                          @RequestParam(required = false, name = "portfolioNumber") String portfolioNumber,
                                                          HttpServletRequest request,
                                                          @RequestParam(required = false, name = "zipcodeFrom") Long zipcodeFrom,
                                                          @RequestParam(required = false, name = "zipcodeTo") Long zipcodeTo,
                                                          @RequestParam(required = false, name = "borrowerName") String borrowerName,
                                                          @RequestParam(required = false, name = "delLoanId") String delLoanId,
                                                          @RequestParam(required = false, name = "assignedStatus") AssignedStatus assignedStatus,
                                                          @RequestParam(required = false, name = "escalationList") List<String> escalationList,
                                                          @RequestParam(required = false, name = "sortBy") String sortBy,
                                                          @RequestParam(required = false, name = "sortOrder") OrderByEnum sortOrder,
                                                          @RequestParam(required = false, name = "restructured") String restructured,
                                                          @RequestParam(required = false, name = "escalation" , defaultValue = "false") Boolean escalation,
                                                          @RequestParam(required = false, name = "loanStatus") LoanStatus loanStatus,
                                                          @RequestParam(required = false, name = "lenderId") String lenderId,
                                                          @RequestParam(required = false, name = "startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
                                                          @RequestParam(required = false, name = "endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate,
                                                          @RequestParam(required = false, name = "isSuppressed", defaultValue = "false") Boolean isSuppressed,
                                                          @RequestParam(required = false, name = "amountType") AmountType amountType,
                                                          @RequestParam(required = false, name = "amountFrom") BigDecimal amountFrom,
                                                          @RequestParam(required = false, name = "amountTo") BigDecimal amountTo,
                                                          @RequestParam(required = false, name = "loanSubStatus")LoanSubStatus loanSubStatus,
                                                          @RequestParam(required = false, name = "ownershipIndicator") OwnershipIndicator ownershipIndicator,
                                                          @RequestParam(required = false, name = "lastModifiedBy") Long lastModifiedBy)
    throws IOException, ParseException {
        logger.info("ExportController - Inside exportAllPortfolioLoans method");
        TemplateDownloadResponse downloadResponse = exportService.exportAllPortfolioLoans(new ManagePortfolioLoanRequest(pageable, assignTo, loanStatus, portfolioName, portfolioNumber, zipcodeFrom, zipcodeTo, borrowerName, delLoanId, assignedStatus, escalationList, escalation, sortBy, sortOrder, restructured, lenderId, isSuppressed, amountType, amountFrom, amountTo, loanSubStatus, ownershipIndicator, lastModifiedBy), CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/portfolio-loan/success-records/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadData, AgentData ONLY")
    public ResponseEntity<byte[]> exportAllPortfolioLoanSuccessRecords(@RequestParam Long portJobDetailsId,
                                                                       HttpServletRequest request,
                                                                       Pageable pageable) throws IOException {
        logger.info("ExportController - Inside exportAllPortfolioLoanSuccessRecords method");
        TemplateDownloadResponse downloadResponse = exportService.exportAllPortfolioLoanSuccessRecords(portJobDetailsId, pageable, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/portfolio-loan/error-records/download/{portfolioDetailsId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadData, AgentData ONLY")
    public ResponseEntity<byte[]> exportAllPortfolioLoanErrorRecords(@PathVariable("portfolioDetailsId") Long portfolioDetailsId,
                                                                     @RequestParam(name = "errorType") UploadErrorType uploadErrorType,
                                                                     HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportAllPortfolioLoanErrorRecords method");
        TemplateDownloadResponse templateDownloadResponse = exportService.exportAllPortfolioLoanErrorRecords(portfolioDetailsId, uploadErrorType, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(templateDownloadResponse.getFileName(), templateDownloadResponse.getData());
    }

    //TODO: Need to work on this: Haresh Sir
    @GetMapping("/daily-reports/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<byte[]> exportDailyReports(final Pageable pageable,
                                                     @RequestParam(required = false, name = "portfolioName") List<String> portfolioName,
                                                     @RequestParam(required = false, name = "portfolioNumber") List<String> portfolioNumber,
                                                     @RequestParam(required = false, name = "loanStatus") List<LoanStatus> loanStatuses,
                                                     @RequestParam(required = false, name = "loanSubStatus") List<LoanSubStatus> loanSubStatuses,
                                                     HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportDailyReports method");
        TemplateDownloadResponse templateDownloadResponse = exportService.exportDailyReports(portfolioName, portfolioNumber, loanStatuses, loanSubStatuses, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)), pageable);
        return HttpUtils.fileDownloadResponseEntity(templateDownloadResponse.getFileName(), templateDownloadResponse.getData());
    }

    //TODO: Need to work on this:Haresh Sir
    @PostMapping("/advanced-reports/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<byte[]> exportAdvancedReports(final Pageable pageable,
                                                        @RequestBody @Nullable @Valid AdvancedReportsRequest advancedReportsRequest,
                                                        HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportAdvancedReports method");
        TemplateDownloadResponse templateDownloadResponse = exportService.exportAdvancedReports(advancedReportsRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)), pageable);
        return HttpUtils.fileDownloadResponseEntity(templateDownloadResponse.getFileName(), templateDownloadResponse.getData());
    }

    //TODO: Need to work on this:Haresh Sir
    @GetMapping("/request-reports/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<byte[]> exportRequestReports(final Pageable pageable,
                                                       @RequestParam(required = false, name = "requestType") List<RequestType> requestTypes,
                                                       @RequestParam(required = false, name = "severityType") List<SeverityType> severityTypes,
                                                       @RequestParam(required = false, name = "requestStatusType") List<RequestStatusType> requestStatusTypes,
                                                       @RequestParam(required = false, name = "assignedTo") Long assignedTo) throws IOException {
        logger.info("ExportController - Inside exportRequestReports method");
        TemplateDownloadResponse templateDownloadResponse = exportService.exportRequestReports(pageable, requestTypes, severityTypes, requestStatusTypes, assignedTo);
        return HttpUtils.fileDownloadResponseEntity(templateDownloadResponse.getFileName(), templateDownloadResponse.getData());
    }

    //TODO: Need to work on this:Haresh Sir
    @PostMapping("/principal-recovered-reports/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<byte[]> exportPrincipalRecoveredReports(final Pageable pageable,
                                                                  @RequestBody @Nullable @Valid PrincipalRecoveredRequest principalRecoveredRequest,
                                                                  HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportPrincipalRecoveredReports method");
        TemplateDownloadResponse templateDownloadResponse = exportService.exportPrincipalRecoveredReports(pageable, principalRecoveredRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(templateDownloadResponse.getFileName(), templateDownloadResponse.getData());
    }

    @GetMapping("/payment/account-statement/success-records/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<byte[]> exportAllPaymentAccountStatementSuccessRecords(@RequestParam(name = "templateId") Long templateId, @RequestParam(name = "paymentDetailsId") Long paymentDetailsId, Pageable pageable, HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportAllPaymentAccountStatementSuccessRecords method");
        TemplateDownloadResponse downloadResponse = exportService.exportAllPaymentAccountStatementSuccessRecords(templateId, paymentDetailsId, pageable, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/payment/account-statement/error-records/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<byte[]> exportAllPaymentAccountStatementErrorRecords(@RequestParam("paymentDetailsId") Long paymentDetailsId, @RequestParam(name = "errorType") UploadErrorType uploadErrorType, HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportAllPaymentAccountStatementErrorRecords method");
        TemplateDownloadResponse downloadResponse = exportService.exportAllPaymentAccountStatementErrorRecords(paymentDetailsId, uploadErrorType, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/payment/gateway/success-records/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<byte[]> exportAllPaymentGatewaySuccessRecords(@RequestParam Long templateId,
                                                                        @RequestParam Long paymentDetailsId,
                                                                        final Pageable pageable,
                                                                        HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportAllPaymentGatewaySuccessRecords method");
        TemplateDownloadResponse downloadResponse = exportService.exportAllPaymentGatewaySuccessRecords(templateId, paymentDetailsId,pageable, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/payment/gateway/error-records/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<byte[]> exportAllPaymentGatewayErrorRecords(@RequestParam Long templateId,
                                                                      @RequestParam Long paymentDetailsId,
                                                                      @RequestParam UploadErrorType uploadErrorType,
                                                                      final Pageable pageable,
                                                                      HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportAllPaymentGatewayErrorRecords method");
        TemplateDownloadResponse downloadResponse = exportService.exportAllPaymentGatewayErrorRecords(templateId,paymentDetailsId, uploadErrorType, pageable, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/payment/original-lender-settlement/success-records/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<byte[]> exportAllOriginalLenderSettlementSuccessRecords(@RequestParam Long templateId,
                                                                                  @RequestParam Long paymentDetailsId,
                                                                                  final Pageable pageable,
                                                                                  HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportAllOriginalLenderSettlementSuccessRecords method");
        TemplateDownloadResponse downloadResponse = exportService.exportAllOriginalLenderSettlementSuccessRecords(templateId, paymentDetailsId,pageable, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/payment/original-lender-settlement/error-records/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<byte[]> exportAllOriginalLenderSettlementErrorRecords(@RequestParam (name = "paymentDetailsId") Long paymentDetailsId, @RequestParam UploadErrorType uploadErrorType, HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportAllOriginalLenderSettlementErrorRecords method");
        TemplateDownloadResponse downloadResponse = exportService.exportAllOriginalLenderSettlementErrorRecords(paymentDetailsId, uploadErrorType, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/payment/payment-history/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<byte[]> exportPaymentHistory(@RequestParam (name = "delLoanId") String delLoanId,
                                                       final Pageable pageable,
                                                       HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportPaymentHistory method");
        TemplateDownloadResponse downloadResponse = exportService.exportPaymentHistory(delLoanId, pageable, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/payment/manage-payment/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<byte[]> exportManagePayment(final Pageable pageable,
                                                      @RequestParam(required = false,name="paymentReferenceId") String paymentReferenceId,
                                                      @RequestParam(required = false,name="amountPaid") String amountPaid,
                                                      @RequestParam(required = false,name="narration") String narration,
                                                      @RequestParam(required = false,name="fromDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date fromDate,
                                                      @RequestParam(required = false,name="toDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date toDate,
                                                      @RequestParam (required = false,name = "paymentStatus") PaymentStatus paymentStatus,
                                                      HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportManagePayment method");
        TemplateDownloadResponse downloadResponse = exportService.exportManagePayment(paymentReferenceId, amountPaid, narration, fromDate, toDate, paymentStatus, pageable, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/portfolio/lender-loan-doc/success-records/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadData, AgentData ONLY")
    public ResponseEntity<byte[]> exportLenderLoanDocSuccessRecords(@RequestParam Long portJobDetailsId,
                                                                       Pageable pageable,HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportAllPortfolioLoanSuccessRecords method");
        TemplateDownloadResponse downloadResponse = exportService.exportAllPortLoanDocDetailsSuccessRecord(portJobDetailsId, pageable,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }



    @GetMapping("/portfolio/lender-loan-doc/error-records/download/{portfolioDetailsId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') or hasRole('TeamLeadData') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, AdminFinance, TeamLeadData, AgentData ONLY")
    public ResponseEntity<byte[]> exportLenderLoanDocErrorRecords(@PathVariable("portfolioDetailsId") Long portfolioDetailsId,
                                                                  @RequestParam(name = "errorType") UploadErrorType uploadErrorType,
                                                                  HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportLenderLoanDocErrorRecords method");
        TemplateDownloadResponse templateDownloadResponse = exportService.exportLenderLoanDocErrorRecords(portfolioDetailsId, uploadErrorType, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(templateDownloadResponse.getFileName(), templateDownloadResponse.getData());
    }

    @GetMapping("/loan/activity/{delLoanId}")
    public ResponseEntity<byte[]> exportLoanActivityRecords(@PathVariable("delLoanId") String delLoanId,
                                                            final Pageable pageable,
                                                            HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportLoanActivityRecords method");
        TemplateDownloadResponse templateDownloadResponse = exportService.exportLoanActivityRecords(delLoanId, pageable,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(templateDownloadResponse.getFileName(), templateDownloadResponse.getData());
    }

    @PostMapping("/master-portfolios/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData")
    public ResponseEntity<byte[]> exportAllMasterPortfolios(final Pageable pageable,
                                                            @RequestBody @Nullable ManageMasterPortRequest manageMasterPortRequest,
                                                            HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportAllMasterPortfolios method");
        TemplateDownloadResponse downloadResponse = exportService.exportAllMasterPortfolios(pageable,manageMasterPortRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @PostMapping("/payment/payment-history-by-portfolio-level/download")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps ONLY")
    public ResponseEntity<byte[]> exportPaymentHistoryByPortfolioLevel(@RequestBody DashboardPortfolioRequest dashboardPortfolioRequest,
                                                                                   HttpServletRequest request) throws IOException, ParseException {
        logger.info("ExportController - Inside exportPaymentHistoryByPortfolioLevel method");
        TemplateDownloadResponse downloadResponse = exportService.exportPaymentHistoryByPortfolioLevel(dashboardPortfolioRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/request/activity/{delRequestNumber}")
    public ResponseEntity<byte[]> exportRequestActivityRecords(@PathVariable("delRequestNumber") String delRequestNumber,
                                                            final Pageable pageable, HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportRequestActivityRecords method");
        TemplateDownloadResponse templateDownloadResponse = exportService.exportRequestActivityRecords(delRequestNumber, pageable,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(templateDownloadResponse.getFileName(), templateDownloadResponse.getData());
    }

    @GetMapping("/my-task/download")
    public ResponseEntity<byte[]> exportAllMyTask(final Pageable pageable,
                                                  @RequestParam(required = false, name = "taskType") TaskType taskType,
                                                  @RequestParam(required = false, name = "taskStatus") TaskStatus taskStatus,
                                                  @RequestParam(required = false, name = "description") String description,
                                                  @RequestParam(required = false, name = "taskNumber") String taskNumber,
                                                  @RequestParam(required = false, name = "assignedTo") Long assignedTo,
                                                  HttpServletRequest request) throws IOException {
        logger.info("ExportController - Inside exportAllMyTask method");
        TemplateDownloadResponse downloadResponse = exportService.exportAllMyTask(new ManageMyTaskRequest(taskType,taskStatus,description,pageable,taskNumber,assignedTo),pageable,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }
}
