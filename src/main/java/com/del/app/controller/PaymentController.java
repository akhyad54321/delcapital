package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.enums.PaymentStatus;
import com.del.app.enums.TemplateType;
import com.del.app.enums.UploadErrorType;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.request.*;
import com.del.app.service.IPaymentService;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.ResponseEntityUtils;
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
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;
import java.text.ParseException;
import java.util.Date;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.ExcelMsgConstants.KEY_EXCEL_FILE_CONTENT_TYPE;
import static com.del.app.constants.ExcelMsgConstants.KEY_EXCEL_FILE_EXTENSION;
import static com.del.app.constants.GeneralMsgConstants.*;
import static com.del.app.constants.ReportsMsgConstants.*;
import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;


@RestController
@RequestMapping("/v1/payment")
public class PaymentController {

    private static final Logger logger = LogManager.getLogger(PaymentController.class);

    @Autowired
    IPaymentService paymentAccountStatementService;

    @PostMapping("/upload-payment-template")
    @PreAuthorize("hasRole('AgentFinance') or hasRole('TeamLeadFinance') or hasRole('AdminFinance')")
    @ApiOperation(value = "This Activity is been Tracked. Auth -  AgentFinance, TeamLeadFinance, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> uploadPaymentTemplate(@RequestPart(name = "file") MultipartFile file,
                                                             HttpServletRequest request,
                                                             @RequestPart(value = "originalLender", required = false) String originalLender,
                                                             @RequestPart(value = "bankName",required = false) String bankName,
                                                             @RequestParam(value = "templateId") String templateId) throws IOException {
        logger.info("PaymentController - Inside uploadPaymentTemplate method");
        if (file == null)
            throw new NotFoundException(ERROR_MISSING_FILE);

        if (!file.getOriginalFilename().endsWith(KEY_EXCEL_FILE_EXTENSION) || !file.getContentType().equals(KEY_EXCEL_FILE_CONTENT_TYPE))
            throw new InvalidException(ERROR_INVALID_FILE_FORMAT);

        if (templateId == null)
            throw new NotFoundException(ERROR_NULL_TEMPLATE_ID);
        if(Long.valueOf(templateId) == TemplateType.PAYMENT_ORIGINAL_LENDER_SETTLEMENT.value() && originalLender == null)
            throw new InvalidException(ERROR_NULL_ORIGINAL_LENDER);

        return ResponseEntityUtils.get(paymentAccountStatementService.uploadPaymentTemplate(file, Long.valueOf(templateId),originalLender,bankName,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PAYMENT_UPLOADED_SUCCESSFULLY);
    }

    @PostMapping("/get-payment-upload-status")
    @PreAuthorize("hasRole('AgentFinance') or hasRole('TeamLeadFinance') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - AgentFinance, TeamLeadFinance, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> getPaymentUploadStatus(final Pageable pageable,
                                                              @RequestBody @Nullable PaymentUploadStatusRequest paymentUploadStatusRequest, HttpServletRequest request) {
        logger.info("PaymentController - Inside getPaymentUploadStatus method");
        return ResponseEntityUtils.get(paymentAccountStatementService.getPaymentUploadStatus(pageable, paymentUploadStatusRequest,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_UPLOAD_PAYMENT_STATUS_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-accountstatement-success-records/{paymentDetailsId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchAccountStatementSuccessRecords(@RequestParam(name = "templateId") Long templateId,
                                                                           @PathVariable(name = "paymentDetailsId") Long paymentDetailsId,
                                                                           final Pageable pageable) {
        logger.info("PaymentController - Inside fetchAccountStatementSuccessRecords method");
        return ResponseEntityUtils.get(paymentAccountStatementService.fetchAccountStatementSuccessRecords(templateId ,paymentDetailsId, pageable), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-accountstatement-error-records/{paymentDetailsId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchAccountStatementErrorRecords(@RequestParam(name = "templateId") Long templateId,
                                                                         @PathVariable(name = "paymentDetailsId") Long paymentDetailsId,
                                                                         @RequestParam(name = "uploadErrorType") UploadErrorType uploadErrorType,
                                                                         Pageable pageable) {
        logger.info("PaymentController - Inside fetchAccountStatementErrorRecords method");
        return ResponseEntityUtils.get(paymentAccountStatementService.fetchAccountStatementErrorRecords(templateId, paymentDetailsId, uploadErrorType, pageable), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-gateway-success-suspense-records/{paymentDetailsId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentFinance') or hasRole('TeamLeadFinance') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AgentFinance, TeamLeadFinance, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchGatewaySuccessRecords(@RequestParam(name = "templateId") Long templateId,
                                                                  @PathVariable(name = "paymentDetailsId") Long paymentDetailsId,
                                                                  Pageable pageable){
        logger.info("PaymentController - Inside fetchGatewaySuccessRecords method");
        return ResponseEntityUtils.get(paymentAccountStatementService.fetchGatewaySuccessRecords(templateId, paymentDetailsId, pageable), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-gateway-error-records/{paymentDetailsId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentFinance') or hasRole('TeamLeadFinance') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AgentFinance, TeamLeadFinance, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchGatewayErrorRecords(@RequestParam(name = "templateId") Long templateId,
                                                                @PathVariable(name = "paymentDetailsId") Long paymentDetailsId,
                                                                @RequestParam(name = "uploadErrorType") UploadErrorType uploadErrorType,
                                                                Pageable pageable) {
        logger.info("PaymentController - Inside fetchGatewayErrorRecords method");
        return ResponseEntityUtils.get(paymentAccountStatementService.fetchGatewayErrorRecords(templateId, paymentDetailsId, uploadErrorType, pageable), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-originallendersettlement-success-suspense-records/{paymentDetailsId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentFinance') or hasRole('TeamLeadFinance') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AgentFinance, TeamLeadFinance, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchOriginalLenderSettlementSuccessRecords(@RequestParam(name = "templateId") Long templateId,
                                                                                   @PathVariable(name = "paymentDetailsId") Long paymentDetailsId,
                                                                                   Pageable pageable){
        logger.info("PaymentController - Inside fetchOriginalLenderSettlementSuccessRecords method");
        return ResponseEntityUtils.get(paymentAccountStatementService.fetchOriginalLenderSettlementSuccessRecords(templateId, paymentDetailsId,  pageable), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-originallendersettlement-error-records/{paymentDetailsId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentFinance') or hasRole('TeamLeadFinance') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AgentFinance, TeamLeadFinance, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchOriginalLenderSettlementErrorRecords(@RequestParam(name = "templateId") Long templateId,
                                                                                 @PathVariable(name = "paymentDetailsId") Long paymentDetailsId,
                                                                                 @RequestParam(name = "uploadErrorType") UploadErrorType uploadErrorType,
                                                                                 Pageable pageable) {
        logger.info("PaymentController - Inside fetchOriginalLenderSettlementErrorRecords method");
        return ResponseEntityUtils.get(paymentAccountStatementService.fetchOriginalLenderSettlementErrorRecords(templateId, paymentDetailsId, uploadErrorType, pageable), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }



    @GetMapping("/fetch-directtransfer-error-records/{paymentDetailsId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentFinance') or hasRole('TeamLeadFinance') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AgentFinance, TeamLeadFinance, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchDirectTransferErrorRecords(@RequestParam(name = "templateId") Long templateId,
                                                                       @PathVariable(name = "paymentDetailsId") Long paymentDetailsId,
                                                                       @RequestParam(name = "uploadErrorType") UploadErrorType uploadErrorType,
                                                                       Pageable pageable) {
        logger.info("PaymentController - Inside fetchDirectTransferErrorRecords method");
        return ResponseEntityUtils.get(paymentAccountStatementService.fetchDirectTransferErrorRecords(templateId, paymentDetailsId, uploadErrorType, pageable), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/bank-statement-suspense-entries")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance') or hasRole('AdminOps') or hasRole('AgentFinance') or hasRole('TeamLeadFinance')or hasRole('AdminData') ")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance, AgentFinance, TeamLeadFinance,AdminOps,AdminData ONLY")
    public ResponseEntity<ResponseDTO> fetchBankStatementSuspenseEntries(final Pageable pageable,
                                                                         @RequestParam(required = false,name="paymentReferenceId") String paymentReferenceId,
                                                                         @RequestParam(required = false,name="amountPaid") String amountPaid,
                                                                         @RequestParam(required = false,name="narration") String narration,
                                                                         @RequestParam(required = false,name="fromDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date fromDate,
                                                                         @RequestParam(required = false,name="toDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date toDate,
                                                                         @RequestParam (required = false,name = "paymentStatus") PaymentStatus paymentStatus) {
        logger.info("PaymentController - Inside fetchBankStatementSuspenseEntries method");
        return ResponseEntityUtils.get(paymentAccountStatementService.fetchBankStatementSuspenseEntries(paymentReferenceId,amountPaid,narration, fromDate,toDate,paymentStatus,pageable), SUSPENSE_ENTRIES_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/total-amount-paid")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance') or hasRole('AdminOps') or hasRole('AgentFinance') or hasRole('TeamLeadFinance')or hasRole('AdminData') ")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance, AgentFinance, TeamLeadFinance,AdminOps,AdminData ONLY")
    public ResponseEntity<ResponseDTO> fetchTotalAmountPaidByPaymentType(final  Pageable pageable,
                                                                         @RequestParam(required = false,name = "paymentReferenceId") String paymentReferenceId,
                                                                         @RequestParam(required = false,name="amountPaid") String amountPaid,
                                                                         @RequestParam(required = false,name="narration") String narration,
                                                                         @RequestParam(required = false,name="fromDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date fromDate,
                                                                         @RequestParam(required = false,name="toDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date toDate,
                                                                         @RequestParam (required = false,name = "paymentStatus") PaymentStatus paymentStatus){
        logger.info("PaymentController - Inside fetchTotalAmountPaidByPaymentType method");
        return ResponseEntityUtils.get(paymentAccountStatementService.fetchTotalAmountPaidByPaymentType(paymentReferenceId,amountPaid,narration, fromDate,toDate,paymentStatus,pageable),TOTAL_AMOUNT_PAID_FETCHED_SUCCESSFULLY);
    }



    @PostMapping("/mark-as-other-expense")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> markAsOtherExpense(@RequestBody @Valid OtherExpenseRequest otherExpenseRequest) {
        logger.info("ReportsController - Inside markAsOtherExpense method");
        paymentAccountStatementService.markAsOtherExpense(otherExpenseRequest);
        return ResponseEntityUtils.get(null, MARKED_AS_OTHER_EXPENSE);
    }

    @PostMapping("/confirm-suspense-entry")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> confirmSuspenseEntry(@RequestBody @Valid ConfirmSuspenseEntryRequest confirmSuspenseEntryRequest,
                                                            HttpServletRequest request){
        logger.info("ReportsController - Inside confirmSuspenseEntry method");
        paymentAccountStatementService.confirmSuspenseEntry(confirmSuspenseEntryRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return ResponseEntityUtils.get(null, SUSPENSE_ENTRY_CONFIRMED_SUCCESSFULLY);
    }

    @PostMapping("/fetch-payment-history-by-portfolio-name-number-and-date")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchPaymentHistoryByPortfolioNameNumberAndDate(@RequestBody FetchPaymentHistoryRequest fetchPaymentHistoryRequest,
                                                                                       Pageable pageable,
                                                                                       HttpServletRequest request) throws ParseException {
        logger.info("PaymentController - Inside fetchPaymentHistoryByPortfolioNameNumberAndDate method");

        return ResponseEntityUtils.get(paymentAccountStatementService.fetchPaymentHistoryByPortfolioNameNumberAndDate(fetchPaymentHistoryRequest,pageable,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), SUSPENSE_ENTRY_CONFIRMED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-payment-history/{delLoanId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentFinance') or hasRole('TeamLeadFinance') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AgentFinance, TeamLeadFinance, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchPaymentHistory(@PathVariable("delLoanId") String delLoanId) {
        logger.info("PaymentController - Inside fetchPaymentHistory method");
        return ResponseEntityUtils.get(paymentAccountStatementService.fetchPaymentHistory(delLoanId), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/add-new-bank")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> addNewBank(@RequestBody @Valid AddNewBankRequest addNewBankRequest) {
        logger.info("PaymentController - Inside addNewBank method");
        paymentAccountStatementService.addNewBank(addNewBankRequest);
        return ResponseEntityUtils.get(null,MSG_BANK_ADDED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-all-banks")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchAllBanks() {
        logger.info("PaymentController - Inside fetchAllBanks method");
        return ResponseEntityUtils.get(paymentAccountStatementService.fetchAllBanks(), MSG_RECORD_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/create-manual-match-request")
    @PreAuthorize("hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> createManualMatchRequest(@RequestBody ManualMatchRequest manualMatchRequest,
                                                                                       HttpServletRequest request){
        logger.info("PaymentController - Inside createManualMatchRequest method");

        return ResponseEntityUtils.get(paymentAccountStatementService.createManualMatchRequest(manualMatchRequest,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), SUSPENSE_ENTRY_CONFIRMED_SUCCESSFULLY);
    }

    @PostMapping("/add-payment-loan-account")
    @PreAuthorize("hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> addPaymentAccountStatementLoan(@RequestBody PaymentAccountStatementLoanRequest paymentAccountStatementLoanRequest){
        logger.info("PaymentController - Inside addPaymentAccountStatementLoan method");
        return ResponseEntityUtils.get(paymentAccountStatementService.addPaymentAccountStatementLoan(paymentAccountStatementLoanRequest), PAYMENT_ACCOUNT_STATEMENT_LOAN_ADDED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-payment-loan-account")
    @PreAuthorize("hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchPaymentLoanAccount(@RequestParam(required = true,name = "delLoanId") String delLoanId){
        logger.info("PaymentController - Inside fetchPaymentLoanAccount method");
        return ResponseEntityUtils.get(paymentAccountStatementService.fetchPaymentLoanAccount(delLoanId), PAYMENT_LOAN_DETAILS_FETCHED_SUCCESSFULLY);
    }

    @DeleteMapping("/delete-payment-loan-account/{id}")
    @PreAuthorize("hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> deletePaymentAccountStatementLoan(@PathVariable("id") String id){
        logger.info("PaymentController - Inside deletePaymentAccountStatementLoan method");
        paymentAccountStatementService.deletePaymentAccountStatementLoanById(id);
        return ResponseEntityUtils.get(null, PAYMENT_ACCOUNT_STATEMENT_LOAN_DELETED_SUCCESSFULLY);
    }

}