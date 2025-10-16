package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.enums.*;
import com.del.app.request.*;
import com.del.app.response.TemplateDownloadResponse;
import com.del.app.service.IReportsService;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.HttpUtils;
import com.del.app.utils.ResponseEntityUtils;
import io.swagger.annotations.ApiOperation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import static com.del.app.constants.ReportsMsgConstants.*;
import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;

@RestController
@RequestMapping("/v1/reports")
public class ReportsController {
    private static final Logger logger = LogManager.getLogger(ReportsController.class);
    @Autowired
    private IReportsService reportsService;

    @GetMapping
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchMyReports(final Pageable pageable,
                                                    @RequestParam(required = false,name="lenderId") String lenderId,
                                                    @RequestParam(required = false,name="delUniqueId") String delUniqueId,
                                                    @RequestParam(required = false,name="mobileNumber") String mobileNumber,
                                                    @RequestParam(required = false, name = "panCard") String panCard,
                                                    @RequestParam(required = false, name = "aadhaarCard") Long aadhaarCard,
                                                    @RequestParam(required = false,name="portfolioName") String portfolioName,
                                                    @RequestParam(required = false,name="paymentDate") Date paymentDate,
                                                    @RequestParam(required = false,name="receivedDate") Date receivedDate,
                                                    @RequestParam(required = false,name="referenceNumber") String referenceNumber,
                                                    @RequestParam(required = false, name = "name") String name,
                                                    @RequestParam(required = false, name = "requestNumber") Long requestNumber,
                                                    HttpServletRequest request){
        logger.info("ReportsController - Inside fetchMyReports method");
        return ResponseEntityUtils.get(reportsService.fetchMyReports(new FetchMyReportsRequest(pageable,lenderId,delUniqueId,mobileNumber,panCard,aadhaarCard,portfolioName,paymentDate,receivedDate,referenceNumber,name,requestNumber),CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))),REPORTS_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/request")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> getRequestReports(final Pageable pageable, @RequestParam(required = false, name = "requestType") List<RequestType> requestTypes, @RequestParam(required = false, name = "severityType") List<SeverityType> severityTypes,
                                                         @RequestParam(required = false, name = "requestStatusType") List<RequestStatusType> requestStatusTypes, @RequestParam(required = false, name = "assignedTo") Long assignedTo) {
        logger.info("ReportsController - inside getRequestReports method");
        return ResponseEntityUtils.get(reportsService.getRequestReports(pageable, requestTypes, severityTypes, requestStatusTypes, assignedTo), REQUEST_REPORT_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/advanced-reports")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchReports(final Pageable pageable,
                                                    @RequestBody @Nullable @Valid AdvancedReportsRequest advancedReportsRequest,
                                                            HttpServletRequest request){
        logger.info("ReportsController - Inside fetchReports method");
        return ResponseEntityUtils.get(reportsService.fetchReports(advancedReportsRequest,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)),pageable),REPORTS_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/daily-reports")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchDailyReports(final Pageable pageable,
                                                         @RequestParam(required = false, name = "portfolioName") List<String> portfolioName,
                                                         @RequestParam(required = false, name = "portfolioNumber") List<String> portfolioNumber,
                                                         @RequestParam(required = false, name = "loanStatus") List<LoanStatus> loanStatuses,
                                                         @RequestParam(required = false, name = "loanSubStatus") List<LoanSubStatus> loanSubStatuses,
                                                         HttpServletRequest request) {
        logger.info("ReportsController - Inside fetchDailyReports method");
        return ResponseEntityUtils.get(reportsService.fetchDailyReports(portfolioName, portfolioNumber, loanStatuses, loanSubStatuses, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)), pageable), REPORTS_FETCHED_SUCCESSFULLY);

    }

    @PostMapping("/principal-recovered-reports")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchPrincipalRecoveredReports(final Pageable pageable,
                                                                      @RequestBody @Nullable PrincipalRecoveredRequest principalRecoveredRequest,
                                                                      HttpServletRequest request) {
        logger.info("ReportsController - Inside fetchPrincipalRecoveredReports method");
        return ResponseEntityUtils.get(reportsService.fetchPrincipalRecoveredReports(principalRecoveredRequest,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)),pageable), REPORTS_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/send-cibil-report")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> sendCibilReport(@RequestBody @Valid CibilReportRequest cibilReportRequest) {
        logger.info("ReportsController - Inside sendCibilReport method");
        return ResponseEntityUtils.get(reportsService.sendCibilReport(cibilReportRequest), CIBIL_REPORT_SENT_SUCCESSFULLY);
    }

    @PostMapping("/generate-cibil-report")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> generateCibilReport() throws IOException {
        logger.info("ReportsController - Inside generateCibilReport method");
        reportsService.generateCibilReport();
        return ResponseEntityUtils.get(null, CIBIL_REPORT_GENERATED_SUCCESSFULLY);
    }
}
