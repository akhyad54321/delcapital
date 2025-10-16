package com.del.app.service;

import com.del.app.dto.*;
import com.del.app.entity.LoanSettlement;
import com.del.app.request.*;
import com.del.app.response.*;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import javax.mail.MessagingException;
import java.io.IOException;
import java.text.ParseException;
import java.util.List;

public interface ITaskRequestService {
    TaskResponseDTO createRequest(TaskRequestParameter taskRequestParameter, TokenResponse tokenResponse, List<MultipartFile> files) throws IOException;

    TaskRequestDTO updateRequest(UpdateTaskRequest updateTaskRequest, String delRequestNumber, TokenResponse tokenResponse, List<MultipartFile> files) throws IOException;

    List<CommentsDTO> addCommentToTaskRequest(String delRequestNumber, TokenResponse tokenResponse, AddCommentRequest addCommentRequest) throws IOException;

    TaskRequestDTO approveTask(String delRequestNumber, TokenResponse tokenResponse) throws IOException, MessagingException;

    TaskRequestDTO rejectTask(RejectTaskRequest rejectTaskRequest,TokenResponse tokenResponse) throws IOException, MessagingException;

    TaskRequestDTO getTaskRequest(String delRequestNumber);

    TaskRequestDTO sendBackTask(SendBackTaskRequest sendBackTaskRequest, TokenResponse tokenResponse) throws IOException, MessagingException;

    NocResponse requestNoc(String comments, String delLoanId, TokenResponse tokenResponse, MultipartFile[] files);

    LoanSettlementTaskResponse createLoanSettlementRequest(LoanSettlementRequest loanSettlementRequest, TokenResponse tokenResponse);

    Page<TaskRequestDTO> fetchMyTaskRequests(ManageTaskRequest manageTaskRequest, TokenResponse tokenResponse) throws ParseException;

    TaskResponse resendNoc(ResendNocRequest resendNocRequest,TokenResponse tokenResponse);

    ChangeProfileDetailsResponse createChangeProfileDetailsRequest(ChangeProfileDetailsRequest changeProfileDetailsRequest, TokenResponse tokenResponse);

    LoanSettlementTaskResponse modifyLoanSettlementRequest(String delRequestNumber, LoanSettlementModifyRequest loanSettlementModifyRequest, TokenResponse tokenResponse);

    void generateNoc(String delRequestNumber, TokenResponse tokenResponse) throws IOException;

    String refreshNoc(String delRequestNumber, TokenResponse tokenResponse) throws IOException;

    AssignTaskToUserResponse assignTask(AssignTaskToUserRequest assignTaskToUserRequest, TokenResponse tokenResponse);

    void assignAlternateAdmin(AlternateAdminRequest alternateAdminRequest, TokenResponse tokenResponse);

    byte[] downloadAttachment(String delRequestNumber, String id) throws IOException;

    String getDelRequestNumber();

    String createApplicationNumber(String delLoanId);

    Boolean deleteAttachment(String delRequestNumber, String id, TokenResponse tokenResponse) throws IOException;

    ClosedRequestResponse closeRequest(String delRequestNumber, TokenResponse tokenResponse);

    TaskRequestDTO reOpenTask(ReOpenTaskRequest reOpenTaskRequest,TokenResponse tokenResponse) throws IOException, MessagingException;

    List<SettlementDetails> getScheduleForLoanSettlement(LoanSettlement loanSettlement);

    ViewTaskResponse viewTaskDetails(String delRequestNumber, String applicationNo);

    SendLoanDetailsResponse sendLoanDetails(SendLoanDetailsRequest sendLoanDetailsRequest, TokenResponse tokenResponse) throws MessagingException, IOException;

    TemplateDownloadResponse previewNoc(String delRequestNumber, TokenResponse tokenResponse) throws IOException;

    PaymentDirectTransferResponse createPaymentDirectTransferRequest(List<MultipartFile> files,String chequeOrReferenceNumber,String paymentDate, String depositAmount,String originalLender,String lenderId, TokenResponse tokenResponse) throws ParseException;
    ResendNocDetailsResponse resendNocDetails(ResendNocDetailsRequest resendNocDetailsRequest, TokenResponse tokenResponse) throws MessagingException;

    PaymentDirectTransferRequestDTO editDirectTransferRequest(EditDirectTransferRequest editDirectTransferRequest, TokenResponse tokenResponse);

    UpdateLoanDetailsResponse updateLoanDetails(UpdateLoanDetailsRequest updateLoanDetailsRequest, TokenResponse tokenResponse);

    void moveTaskRequest(MoveTaskRequest moveTaskRequest, TokenResponse tokenResponse);

    void cancelRequest(String delRequestNumber, TokenResponse tokenResponse);

    DeceasedAccountRequestResponse createDeceasedAccountRequest(String deceasedRemark, String delLoanId, MultipartFile[] files, TokenResponse tokenResponse);
    LedgerTransferRequestResponse createLedgerTransferRequest(LedgerTransferRequest ledgerTransferRequest, TokenResponse  tokenResponse);

}


