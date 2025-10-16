package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.enums.ApprovalStatus;
import com.del.app.enums.RequestStatusType;
import com.del.app.enums.RequestType;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.request.*;
import com.del.app.response.TemplateDownloadResponse;
import com.del.app.service.ITaskRequestService;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.HttpUtils;
import com.del.app.utils.ResponseEntityUtils;
import io.swagger.annotations.ApiOperation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;
import java.text.ParseException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.GeneralMsgConstants.*;
import static com.del.app.constants.LoanMsgConstants.*;
import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;

@RestController
@RequestMapping("/v1/task/request")
public class TaskRequestController {
    @Autowired
    private ITaskRequestService taskRequestService;
    private static final Logger logger = LogManager.getLogger(TaskRequestController.class);

    @PostMapping()
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> createRequest(@RequestPart(name = "requestTitle", required = false) String requestTitle,
                                                     @RequestPart(name = "description", required = false) String description,
                                                     @RequestPart(name = "comments", required = false) String comments,
                                                     @RequestPart(name = "requestType", required = false) String requestType,
                                                     @RequestPart(name = "severityType", required = false) String severityType,
                                                     HttpServletRequest request,
                                                     @RequestPart(name = "files", required = false) MultipartFile[] files) throws IOException {
        logger.info("TaskRequestController - Inside createRequest method");
        return ResponseEntityUtils.get(taskRequestService.createRequest(new TaskRequestParameter(requestTitle, description, comments, requestType, severityType), CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)), files == null ? null : Arrays.asList(files)), MSG_REQUEST_CREATED);
    }

    @PostMapping("/update/{delRequestNumber}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> updateTask(@RequestPart(value = "requestTitle", required = false) String requestTitle,
                                                  @RequestPart(value = "description", required = false) String description,
                                                  @RequestPart(value = "severityType", required = false) String severityType,
                                                  @RequestPart(value = "requestStatus", required = false) String requestStatus,
                                                  @RequestPart(name = "files", required = false) MultipartFile[] files,
                                                  @PathVariable("delRequestNumber") String delRequestNumber,
                                                  HttpServletRequest request) throws Exception {
        logger.info("TaskRequestController - Inside updateRequest method");

        if(files != null && files.length > 10)
            throw new InvalidException(ERROR_UPLOAD_DOCUMENT_LIMIT_EXCEEDED);
        return ResponseEntityUtils.get(taskRequestService.updateRequest(new UpdateTaskRequest(requestTitle,description,severityType,requestStatus), delRequestNumber, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)), files == null ? null : Arrays.asList(files)), MSG_UPDATED_TASK_REQUEST);
    }

    @PostMapping("/approve/{delRequestNumber}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminTech,AdminData, TeamLeadData, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> approveTask(@PathVariable("delRequestNumber") String delRequestNumber, HttpServletRequest request) throws IOException, MessagingException {
        logger.info("TaskRequestController - Inside approveTask method");
        return ResponseEntityUtils.get(taskRequestService.approveTask(delRequestNumber, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_APPROVED_REQUEST);
    }

    @PostMapping("/reject")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminTech, AdminData, TeamLeadData, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> rejectTask(@RequestBody @Valid RejectTaskRequest rejectTaskRequest,HttpServletRequest request) throws IOException, MessagingException {
        logger.info("TaskRequestController - Inside rejectTask method");
        return ResponseEntityUtils.get(taskRequestService.rejectTask(rejectTaskRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_REJECTED_REQUEST);
    }

    @GetMapping("/{delRequestNumber}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('TeamLeadOps') or hasRole('AdminOps') or hasRole('AgentOps') or hasRole('AgentData')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminTech, AdminData, TeamLeadData, TeamLeadOps, AdminOps,AgentOps,AgentData ONLY")
    public ResponseEntity<ResponseDTO> getTaskRequest(@PathVariable("delRequestNumber") String delRequestNumber) {
        logger.info("TaskRequestController - inside getTaskRequest method");
        return ResponseEntityUtils.get(taskRequestService.getTaskRequest(delRequestNumber), MSG_GET_TASK_REQUEST);
    }

    @PostMapping("/send-back-task")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminTech, AdminData, TeamLeadData, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> sendBackTask(@RequestBody @Valid SendBackTaskRequest sendBackTaskRequest, HttpServletRequest request) throws IOException, MessagingException {
        logger.info("TaskRequestController - Inside sendBackTask method");
        return ResponseEntityUtils.get(taskRequestService.sendBackTask(sendBackTaskRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), SEND_BACK_NOC);
    }

    @PostMapping("/noc")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> requestNoc(@RequestPart(name = "comments") String comments,
                                                  @RequestPart(name = "delLoanId") String delLoanId,
                                                  HttpServletRequest request,
                                                  @RequestPart(name = "files", required = false) MultipartFile[] files) {
        logger.info("TaskRequestController - Inside requestNoc method");

        if(comments.length() < 10)
            throw new InvalidException(ERROR_INVALID_COMMENT_SIZE);
        return ResponseEntityUtils.get(taskRequestService.requestNoc(comments, delLoanId, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)), files), MSG_NOC_REQUEST);
    }

    @PostMapping("settlement/request")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> createLoanSettlementRequest(@RequestBody @Valid LoanSettlementRequest settlementRequest, HttpServletRequest request) {
        logger.info("TaskRequestController - Inside createLoanSettlementRequest method");
        return ResponseEntityUtils.get(taskRequestService.createLoanSettlementRequest(settlementRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_LOAN_SETTLEMENT_REQUEST_CREATED);
    }

    @PostMapping("settlement/modify-request")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> modifyLoanSettlementRequest(@RequestParam String delRequestNumber, @RequestBody @Valid LoanSettlementModifyRequest modifyRequest, HttpServletRequest request) {
        logger.info("TaskRequestController - Inside modifyLoanSettlementRequest method");
        return ResponseEntityUtils.get(taskRequestService.modifyLoanSettlementRequest(delRequestNumber, modifyRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_LOAN_SETTLEMENT_REQUEST_MODIFIED);
    }

    @GetMapping("/refresh-noc/{delRequestNumber}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> refreshNoc(@PathVariable String delRequestNumber, HttpServletRequest request) throws IOException {
        logger.info("TaskRequestController - Inside refreshNoc method");
        return ResponseEntityUtils.get(taskRequestService.refreshNoc(delRequestNumber, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), REFRESH_NOC_DOCUMENT);
    }

    @GetMapping("/fetch-my-task-request")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps') or hasRole('AdminTech') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = " Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AgentOps, TeamLeadOps, AdminOps, AdminTech , AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchMyTaskRequest(final Pageable pageable,
                                                          @RequestParam(required = false, name = "requestStatusType") List<RequestStatusType> requestStatusTypeList,
                                                          @RequestParam(required = false, name = "approvalStatus") List<ApprovalStatus> approvalStatusList,
                                                          @RequestParam(required = false, name = "delRequestNumber") String delRequestNumber,
                                                          @RequestParam(required = false, name = "requestType") List<RequestType> requestTypes,
                                                          @RequestParam(required = false, name = "userId") Long userId,
                                                          @RequestParam(required = false, name = "startDate") @DateTimeFormat(pattern = "yyyy-MM-dd")Date startDate,
                                                          @RequestParam(required = false, name = "endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate,
                                                          @RequestParam(required = false, name = "creationDate") @DateTimeFormat(pattern = "yyyy-MM-dd") Date creationDate,
                                                          HttpServletRequest request) throws ParseException {
        logger.info("TaskRequestController - inside fetchMyTaskRequest method");
        return ResponseEntityUtils.get(taskRequestService.fetchMyTaskRequests(new ManageTaskRequest(requestStatusTypeList,approvalStatusList,delRequestNumber,requestTypes,userId,startDate,endDate,creationDate,pageable),CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_GET_TASK_REQUEST);
    }

    @PostMapping("/change-profile-details")
    @ApiOperation(value = "This Activity is been Tracked .Auth - This Api can be access by all Users")
    public ResponseEntity<ResponseDTO> createChangeProfileDetailsRequest(@RequestBody @Valid ChangeProfileDetailsRequest changeProfileDetailsRequest, HttpServletRequest request) {
        logger.info("TaskRequestController - Inside createChangeProfileDetailsRequest method");
        return ResponseEntityUtils.get(taskRequestService.createChangeProfileDetailsRequest(changeProfileDetailsRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_CHANGE_PROFILE_DETAILS_REQUEST_CREATED);
    }


    @PostMapping("/noc/resend")
    @PreAuthorize("hasRole('SuperAdmin')  or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin , AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> resendNoc(@RequestBody @Valid ResendNocRequest resendNocRequest,HttpServletRequest request){
        logger.info("TaskRequestController - inside resendNoc method");
        return ResponseEntityUtils.get(taskRequestService.resendNoc(resendNocRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_RESEND_NOC_REQUEST);
    }

    @PostMapping("/assign")
    @PreAuthorize("hasRole('SuperAdmin')  or hasRole('AdminOps') or hasRole('AdminData') or hasRole('AdminFinance')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, AdminFinance, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> assignTask(@RequestBody @Valid AssignTaskToUserRequest assignTaskToUserRequest, HttpServletRequest request) {
        logger.info("TaskRequestController - Inside assignTask method");
        return ResponseEntityUtils.get(taskRequestService.assignTask(assignTaskToUserRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_TASK_ASSIGNED_SUCCESSFULLY);
    }

    @PostMapping("/assign-alternate-admin")
    @PreAuthorize("hasRole('SuperAdmin')")
    @ApiOperation(value = "This api is accessible to SuperAdmin ONLY")
    public ResponseEntity<ResponseDTO> assignAlternateAdmin(@RequestBody @Valid AlternateAdminRequest alternateAdminRequest, HttpServletRequest request) {
        logger.info("TaskRequestController - Inside assignAlternateAdmin method");
        taskRequestService.assignAlternateAdmin(alternateAdminRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return ResponseEntityUtils.get(null, MSG_ALTERNATE_ADMIN_ASSIGNED_SUCCESSFULLY);
    }

    @GetMapping("/download/attachment/{delRequestNumber}/{id}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = " Auth - SuperAdmin, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<?> downloadAttachment(@PathVariable("delRequestNumber") String delRequestNumber, @PathVariable("id") String id) throws IOException {
        logger.info("TaskRequestController - Inside downloadAttachment method");
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(HttpUtils.getAttachmentType(taskRequestService.downloadAttachment(delRequestNumber, id)))
                .body(taskRequestService.downloadAttachment(delRequestNumber, id));
    }

    @DeleteMapping("/delete/attachment/{delRequestNumber}/{id}")
    @PreAuthorize("hasRole('SuperAdmin')  or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<?> deleteAttachment(@PathVariable("delRequestNumber") String delRequestNumber, @PathVariable("id") String id, HttpServletRequest request) throws IOException {
        logger.info("TaskRequestController - Inside deleteAttachment method");
        return ResponseEntityUtils.get(taskRequestService.deleteAttachment(delRequestNumber, id, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_ATTACHMENT_DELETED);
    }


    @PutMapping("/add-comment-to-task-request/{delRequestNumber}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> addCommentToTaskRequest(@RequestBody AddCommentRequest addCommentRequest, @PathVariable("delRequestNumber") String delRequestNumber, HttpServletRequest request) throws IOException {
        logger.info("TaskRequestController - Inside addCommentToTaskRequest method");
        return ResponseEntityUtils.get(taskRequestService.addCommentToTaskRequest(delRequestNumber, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)), addCommentRequest), MSG_ADD_COMMENT_TO_TASK_REQUEST);
    }


    @PostMapping("/close/{delRequestNumber}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> closeRequest(@PathVariable("delRequestNumber") String delRequestNumber, HttpServletRequest request) {
        logger.info("TaskRequestController - Inside closedRequest method");
        return ResponseEntityUtils.get(taskRequestService.closeRequest(delRequestNumber, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_CLOSED_REQUEST);
    }

    @PostMapping("/re-open")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminTech') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, AdminTech, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> reOpenTask(@RequestBody @Valid ReOpenTaskRequest reOpenTaskRequest,HttpServletRequest request) throws IOException, MessagingException {
        logger.info("TaskRequestController - Inside reOpenTask method");
        return ResponseEntityUtils.get(taskRequestService.reOpenTask(reOpenTaskRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_REOPEN_REQUEST);
    }

    @GetMapping("/view")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('TeamLeadData') or hasRole('AgentData')or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps') or hasRole('AdminTech') or hasRole('AdminFinance') or hasRole('TeamLeadFinance') or hasRole('AgentFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminData, TeamLeadData, AgentData, AgentOps, TeamLeadOps, AdminOps, AdminTech, AdminFinance, TeamLeadFinance, AgentFinance ONLY")
    public ResponseEntity<ResponseDTO> viewTaskDetails(@RequestParam("delRequestNumber") String delRequestNumber,
                                                   @RequestParam(value = "applicationNo", required = false) String applicationNo){
        logger.info("TaskRequestController - Inside viewTaskDetails method");
        return ResponseEntityUtils.get(taskRequestService.viewTaskDetails(delRequestNumber,applicationNo), DETAILS_FETCH_SUCCESSFULLY);
    }

    @PostMapping("/send/loan-details")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> sendLoanDetails(@RequestBody @Valid SendLoanDetailsRequest sendLoanDetailsRequest, HttpServletRequest request) throws MessagingException, IOException {
        logger.info("TaskRequestController - inside sendLoanDetails method");
        return ResponseEntityUtils.get(taskRequestService.sendLoanDetails(sendLoanDetailsRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_APPLICATION_DETAILS_SENT_SUCCESSFULLY);
    }

    @GetMapping("/preview-noc/{delRequestNumber}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<byte[]> previewNoc(@PathVariable String delRequestNumber,HttpServletRequest request) throws IOException {
        logger.info("TaskRequestController - Inside previewNoc method");
        TemplateDownloadResponse downloadResponse = taskRequestService.previewNoc(delRequestNumber,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileViewResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/download-noc/{delRequestNumber}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "Auth - SuperAdmin, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<byte[]> downloadNoc(@PathVariable String delRequestNumber,HttpServletRequest request) throws IOException {
        logger.info("TaskRequestController - Inside downloadNoc method");
        TemplateDownloadResponse downloadResponse = taskRequestService.previewNoc(delRequestNumber,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return HttpUtils.fileDownloadResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @PostMapping("/payment-direct-transfer")
    @PreAuthorize("hasRole('AgentOps') or hasRole('TeamLeadOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - AgentOps, TeamLeadOps ONLY")
    public ResponseEntity<ResponseDTO> paymentDirectTransferRequest(@RequestPart(name = "files",required = false) MultipartFile[] files,
                                                                    @RequestPart(name = "referenceNumber",required = false)String referenceNumber,
                                                                    @RequestPart(name = "paymentDate",required = false) String paymentDate,
                                                                    @RequestPart(name = "depositAmount",required = false) String depositAmount,
                                                                    @RequestPart(name = "originalLender",required = false) String originalLender,
                                                                    @RequestPart(name = "lenderId",required = false) String lenderId,HttpServletRequest request) throws ParseException {
        logger.info("TaskRequestController - Inside paymentDirectTransferRequest method");

        if(files == null) throw new NotFoundException(ERROR_MISSING_FILE);
        if(referenceNumber == null) throw new NotFoundException(ERROR_CHQ_OR_REFERENCE_NUMBER_CANNOT_BE_EMPTY);
        if(paymentDate == null) throw new NotFoundException(ERROR_PAYMENT_DATE_CANNOT_BE_EMPTY);
        if(depositAmount == null) throw new NotFoundException(ERROR_DEPOSIT_AMOUNT_CANNOT_BE_BE_EMPTY);
        if(originalLender == null) throw new NotFoundException(ERROR_ORIGINAL_LENDER_CANNOT_BE_EMPTY);
        if(lenderId == null) throw new NotFoundException(ERROR_LENDER_ID_CANNOT_BE_EMPTY);

        return ResponseEntityUtils.get(taskRequestService.createPaymentDirectTransferRequest(files == null ? null : Arrays.asList(files),referenceNumber,paymentDate,depositAmount,originalLender,lenderId,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PAYMENT_DIRECT_TRANSFER_REQUEST_CREATED);
    }

    @PostMapping("/resend-noc-details")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AgentOps, TeamLeadOps, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> resendNocDetails(@RequestBody @Valid ResendNocDetailsRequest resendNocDetailsRequest, HttpServletRequest request) throws MessagingException {
        logger.info("TaskRequestController - inside resendNocDetails method");
        return ResponseEntityUtils.get(taskRequestService.resendNocDetails(resendNocDetailsRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_APPLICATION_DETAILS_SENT_SUCCESSFULLY);
    }

    @PostMapping("/edit-direct-transfer-request")
    @PreAuthorize("hasRole('SuperAdmin') or  hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> editDirectTransferRequest(@RequestBody @Valid EditDirectTransferRequest editDirectTransferRequest, HttpServletRequest request) {
        logger.info("TaskRequestController - inside editDirectTransferRequest method");
        return ResponseEntityUtils.get(taskRequestService.editDirectTransferRequest(editDirectTransferRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), REQUEST_UPDATED_SUCCESSFULLY);
    }

    @PostMapping("/update-loan-details")
    @PreAuthorize("hasRole('TeamLeadOps') or hasRole('AgentOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<ResponseDTO> updateLoanDetails(@RequestBody @Valid UpdateLoanDetailsRequest updateLoanDetailsRequest, HttpServletRequest request) {
        logger.info("TaskRequestController - inside updateLoanDetails method");
        return ResponseEntityUtils.get(taskRequestService.updateLoanDetails(updateLoanDetailsRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_UPDATE_LOAN_TASK_REQUEST);
    }

    @PostMapping("/move-task-request")
    @PreAuthorize("hasRole('AdminOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - AdminOps ONLY")
    public ResponseEntity<ResponseDTO> moveTaskRequest(@RequestBody @Valid MoveTaskRequest moveTaskRequest, HttpServletRequest request) {
        logger.info("TaskRequestController - inside moveTaskRequest method");
        taskRequestService.moveTaskRequest(moveTaskRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return ResponseEntityUtils.get(null, MSG_MOVE_LOAN_TASK_REQUEST);
    }

    @PostMapping("/cancel/{delRequestNumber}")
    @PreAuthorize("hasRole('TeamLeadData') or hasRole('AgentData') or hasRole('AdminData') or hasRole('AgentOps') or hasRole('TeamLeadOps') or hasRole('AdminOps') or hasRole('TeamLeadOps') or hasRole('AgentOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - TeamLeadData, AgentData, AdminData, AgentOps, TeamLeadOps, AdminOps, TeamLeadOps, AgentOps ONLY")
    public ResponseEntity<ResponseDTO> cancelRequest(@PathVariable("delRequestNumber") String delRequestNumber, HttpServletRequest request) {
        logger.info("TaskRequestController - Inside cancelRequest method");
        taskRequestService.cancelRequest(delRequestNumber, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)));
        return ResponseEntityUtils.get(null, MSG_CANCEL_REQUEST);
    }

    @PostMapping("/deceased-request")
    @PreAuthorize("hasRole('AgentOps') or hasRole('TeamLeadOps')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - AgentOps, TeamLeadOps ONLY")
    public ResponseEntity<ResponseDTO> createDeceasedAccountRequest(@RequestPart(name = "deceasedRemark") String deceasedRemark,
                                                  @RequestPart(name = "delLoanId") String delLoanId,
                                                  HttpServletRequest request,
                                                  @RequestPart(name = "files", required = false) MultipartFile[] files) {
        logger.info("TaskRequestController - Inside createDeceasedAccountRequest method");

        if(deceasedRemark.length() < 10)
            throw new InvalidException(ERROR_INVALID_COMMENT_SIZE);
        if (files == null || files.length == 0)
            throw new NotFoundException(ERROR_MISSING_FILE);
        return ResponseEntityUtils.get(taskRequestService.createDeceasedAccountRequest(deceasedRemark, delLoanId, files,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_DECEASED_ACCOUNT_REQUEST);
    }

    @PostMapping("/ledger-transfer")
    @PreAuthorize("hasRole('AgentFinance') or hasRole('TeamLeadFinance')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - AgentFinance, TeamLeadFinance ONLY")
    public ResponseEntity<ResponseDTO> ledgerTransferRequest(@RequestPart(name = "attachments",required = false) MultipartFile[] files,
                                                                    @RequestPart(name = "accountStatementId")String accountStatementId,
                                                                    @RequestPart(name = "creditTo") String creditTo,
                                                                    @RequestPart(name = "debitFrom") String debitFrom,
                                                                    @RequestPart(name = "remarks") String remarks,HttpServletRequest request) {
        logger.info("TaskRequestController - Inside ledgerTransferRequest method");
        return ResponseEntityUtils.get(taskRequestService.createLedgerTransferRequest(new LedgerTransferRequest(files == null ? null : Arrays.asList(files),accountStatementId,creditTo,debitFrom,remarks),CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_LEDGER_TRANSFER_REQUEST_CREATED);
    }


}
