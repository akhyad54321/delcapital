package com.del.app.service;

import com.del.app.dto.*;
import com.del.app.entity.Bank;
import com.del.app.entity.PaymentAccountStatement;
import com.del.app.entity.PaymentHistory;
import com.del.app.enums.PaymentStatus;
import com.del.app.enums.UploadErrorType;
import com.del.app.request.*;
import com.del.app.response.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.util.Date;
import java.util.List;

public interface IPaymentService {
    UploadPaymentTemplateResponse uploadPaymentTemplate(MultipartFile file, Long templateId, String originalLender, String bankName, TokenResponse tokenResponse) throws IOException;

    Page<PaymentUploadStatusResponse> getPaymentUploadStatus(Pageable pageable, PaymentUploadStatusRequest paymentUploadStatusRequest,TokenResponse tokenResponse);

    Page<PaymentAccountStatement> fetchAccountStatementSuccessRecords(Long templateId, Long paymentDetailsId, Pageable pageable);

    Page<PaymentAccountStatementErrorDTO> fetchAccountStatementErrorRecords(Long templateId, Long paymentDetailsId, UploadErrorType uploadErrorType, Pageable pageable);

    Page<PaymentGatewayDTO> fetchGatewaySuccessRecords(Long templateId, Long paymentDetailsId, Pageable pageable);

    Page<PaymentGatewayErrorDTO> fetchGatewayErrorRecords(Long templateId, Long paymentDetailsId, UploadErrorType uploadErrorType, Pageable pageable);

    Page<PaymentOriginalLenderSettlementDTO> fetchOriginalLenderSettlementSuccessRecords(Long templateId, Long paymentDetailsId, Pageable pageable);

    Page<PaymentOriginalLenderSettlementErrorDTO> fetchOriginalLenderSettlementErrorRecords(Long templateId, Long paymentDetailsId, UploadErrorType uploadErrorType, Pageable pageable);


    Page<PaymentDirectTransferErrorDTO> fetchDirectTransferErrorRecords(Long templateId, Long paymentDetailsId, UploadErrorType uploadErrorType, Pageable pageable);

    Page<PaymentAccountStatementDTO> fetchBankStatementSuspenseEntries(String paymentReferenceId, String amountPaid, String narration, Date fromDate, Date toDate, PaymentStatus paymentStatus, Pageable pageable);
    ManagePaymentResponse fetchTotalAmountPaidByPaymentType(String paymentReferenceId, String amountPaid, String narration, Date fromDate, Date toDate, PaymentStatus paymentStatus, Pageable pageable);
    void markAsOtherExpense(OtherExpenseRequest otherExpenseRequest);

    void confirmSuspenseEntry(ConfirmSuspenseEntryRequest confirmSuspenseEntryRequest, TokenResponse tokenResponse);

    Page<PaymentHistoryDTO> fetchPaymentHistoryByPortfolioNameNumberAndDate(FetchPaymentHistoryRequest fetchPaymentHistoryRequest,Pageable pageable,TokenResponse tokenResponse) throws ParseException;

    List<PaymentHistory> fetchPaymentHistory(String delLoanId);

    void addNewBank(AddNewBankRequest addNewBankRequest);

    List<BankResponse> fetchAllBanks();

    Object createManualMatchRequest(ManualMatchRequest manualMatchRequest, TokenResponse tokenResponse);

    PaymentLoanAccountResponse fetchPaymentLoanAccount(String delLoanId);

    PaymentAccountStatementLoanDTO addPaymentAccountStatementLoan(PaymentAccountStatementLoanRequest paymentAccountStatementLoanRequest);

    void deletePaymentAccountStatementLoanById(String id);
}
