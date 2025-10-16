package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.enums.LoanStatus;
import com.del.app.enums.RequestType;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.request.AccountSuppressionRequest;
import com.del.app.request.ChangeLoanStatusRequest;
import com.del.app.service.ILoanService;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.ResponseEntityUtils;
import io.swagger.annotations.ApiOperation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import java.util.List;

import static com.del.app.constants.ErrorMsgConstants.ERROR_MISSING_FILE;
import static com.del.app.constants.GeneralMsgConstants.MSG_ACTIVITY_FETCHED;
import static com.del.app.constants.GeneralMsgConstants.MSG_LOAN_STATUS_UPDATED;
import static com.del.app.constants.LoanMsgConstants.*;
import static com.del.app.constants.ReportsMsgConstants.DPD_FETCHED_SUCCESSFULLY;
import static com.del.app.constants.ReportsMsgConstants.PAYMENT_HISTORY_FETCHED_SUCCESSFULLY;
import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;

@RestController
@RequestMapping("/v1/loan")
public class LoanController {
    private static final Logger logger = LogManager.getLogger(LoanController.class);
    @Autowired
    private ILoanService loanService;

    @GetMapping()
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance')or hasRole('TeamLeadFinance')or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AdminOps, TeamLeadOps, AgentOps, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchLoanByDelLoanId(@RequestParam("delLoanId")
                                                            @NotEmpty(message = "Enter valid delLoanId")
                                                            @Pattern(regexp = "^(\\d{2}-){4}A\\d{4,9}-\\d{4}$", message = "Id must be in format i.e. AA-BB-CC-DD-EEEEE-FFFF, For e.g. 01-02-03-00-A0034-0001")
                                                            String delLoanId, HttpServletRequest request) {
        logger.info("LoanController - Inside fetchLoanByDelLoanId method");
        return ResponseEntityUtils.get(loanService.fetchLoanByDelLoanId(delLoanId, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), LOAN_FETCH_SUCCESSFULLY);
    }

    @GetMapping("/fetch-loans-by-port-name-number")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, TeamLeadOps, AgentOps, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchLoanByPortNameAndNumber(@RequestParam String portName, @RequestParam String portNum) {
        logger.info("LoanController - Inside fetchLoanByPortNameAndNum method");
        return ResponseEntityUtils.get(loanService.fetchLoanByPortNameAndNumber(portName, portNum), LOAN_FETCH_SUCCESSFULLY);
    }

    @GetMapping("/fetch-activity-by/{delLoanId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, TeamLeadOps, AgentOps, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchActivityByLoanId(@PathVariable(name = "delLoanId", required = true) String delLoanId) {
        logger.info("LoanController -Inside fetchActivityByLoanId method");
        return ResponseEntityUtils.get(loanService.fetchActivityByLoanId(delLoanId), MSG_ACTIVITY_FETCHED);
    }

    @GetMapping("/fetch-history-by/{delLoanId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminData') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminOps, TeamLeadOps, AgentOps, AdminData, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchLoanHistory(@PathVariable(name = "delLoanId", required = true) String delLoanId) {
        logger.info("LoanController -Inside fetchLoanHistory method");
        return ResponseEntityUtils.get(loanService.fetchLoanHistory(delLoanId), LOAN_HISTORY_FETCH_SUCCESSFULLY);
    }

    @GetMapping("/settlement")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, AdminOps, TeamLeadOps, AgentOps, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> getLoanSettlement(@RequestParam("delRequestNumber") String delRequestNumber,
                                                         @RequestParam("applicationNo") String applicationNo){
        logger.info("LoanController - Inside getLoanSettlement method");
        return ResponseEntityUtils.get(loanService.getLoanSettlement(delRequestNumber,applicationNo), DETAILS_FETCH_SUCCESSFULLY);
    }

    @PostMapping("/change-loan-status")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('TeamLeadOps') or hasRole('AgentOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<ResponseDTO> changeLoanStatus(@RequestPart(name = "comments") String comments,
                                                        @RequestPart(name = "delLoanId") String delLoanId,
                                                        @RequestPart(name = "requestedLoanStatus") String requestedLoanStatus,
                                                        @RequestPart(name = "requestedLoanSubStatus") String requestedLoanSubStatus,
                                                        HttpServletRequest request,
                                                        @RequestPart(name = "files", required = false) MultipartFile[] files) {
        logger.info("LoanController - Inside changeLoanStatus method");

        LoanStatus loanStatusAlias = CommonUtils.getLoanStatus(requestedLoanStatus);
        if(loanStatusAlias == null)
            throw new InvalidException("Invalid loan status");
        if(comments.length() < 10)
            throw new InvalidException("Comments size should be more than 10 characters");
        return ResponseEntityUtils.get(loanService.changeLoanStatus(comments, delLoanId, requestedLoanStatus, requestedLoanSubStatus, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)), files), MSG_LOAN_STATUS_UPDATED);
    }

    @PostMapping("/payment-history")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance') or hasRole('AgentFinance') or hasRole('TeamLeadFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData,AdminOps, TeamLeadOps, AgentOps, AdminFinance, AgentFinance, TeamLeadFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchPaymentHistoryByDelLoanId(final Pageable pageable,
                                                                      @RequestParam("delLoanId")
                                                                      @NotEmpty(message = "Enter valid delLoanId")
                                                                      @Pattern(regexp = "^(\\d{2}-){4}A\\d{4,9}-\\d{4}$", message = "Id must be in format i.e. AA-BB-CC-DD-EEEEE-FFFF, For e.g. 01-02-03-00-A0034-0001")
                                                                      String delLoanId, HttpServletRequest request){
        logger.info("ReportsController - Inside fetchPaymentHistoryByDelLoanId method");
        return ResponseEntityUtils.get(loanService.fetchPaymentHistoryByDelLoanId(delLoanId,pageable,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))),PAYMENT_HISTORY_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/get-dpd-for-loan")
    public ResponseEntity<ResponseDTO> getDpdForLoan(@RequestParam(required = false,name="delUniqueId") String delUniqueId) {
        logger.info("ReportsController - Inside getDpdForLoan method");
        return ResponseEntityUtils.get(loanService.getDpdForLoan(delUniqueId), DPD_FETCHED_SUCCESSFULLY);
    }
    @PostMapping("/change-loan-status-to-suppress")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentOps') or hasRole('TeamLeadOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AgentOps, TeamLeadOps ONLY")
    public ResponseEntity<ResponseDTO> changeLoanStatusToSuppressed(@RequestPart(name = "files") MultipartFile[] files,
                                                                    @RequestPart(name = "delLoanId")String delLoanId,
                                                                    @RequestPart(name = "comment") String comment,
                                                                    @RequestPart(name = "isSuppressed") String isSuppressed,
                                                                    HttpServletRequest request) {
        logger.info("TaskRequestController - Inside changeLoanStatusToSuppressed method");
        if (files == null)
            throw new NotFoundException(ERROR_MISSING_FILE);
        return ResponseEntityUtils.get(loanService.changeLoanStatusToSuppressed(new AccountSuppressionRequest(delLoanId, comment, List.of(files), isSuppressed.equalsIgnoreCase("true") ? Boolean.TRUE : Boolean.FALSE), CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)), RequestType.ACCOUNT_SUPPRESSED_REQUEST), MSG_LOAN_STATUS_UPDATED);
    }

    @GetMapping("/fetch-loan-additional-details/{delLoanId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps') or hasRole('AdminFinance') or hasRole('AgentFinance') or hasRole('TeamLeadFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData,AdminOps, TeamLeadOps, AgentOps, AdminFinance, AgentFinance,TeamLeadFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchLoanAdditionalDetails(@PathVariable("delLoanId") String delLoanId) {
        logger.info("ReportsController - Inside fetchLoanAdditionalDetails method");
        return ResponseEntityUtils.get(loanService.fetchLoanAdditionalDetails(delLoanId),LOAN_FETCH_SUCCESSFULLY );
    }
}