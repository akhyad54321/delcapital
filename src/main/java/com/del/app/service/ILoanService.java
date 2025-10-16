package com.del.app.service;

import com.del.app.dto.AdditionalRecordsDTO;
import com.del.app.dto.PaymentHistoryDTO;
import com.del.app.dto.PortLoanDetailsDTO;
import com.del.app.dto.PortLoanDetailsHistoryDTO;
import com.del.app.enums.RequestType;
import com.del.app.request.AccountSuppressionRequest;
import com.del.app.request.ChangeLoanStatusRequest;
import com.del.app.response.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ILoanService {

    List<PortLoanDetailsDTO> fetchLoanByPortNameAndNumber(String portName, String portNum);

    List<ActivityTrackerResponse> fetchActivityByLoanId(String delLoanId);

    PortLoanDetailsDTO fetchLoanByDelLoanId(String delLoanId, TokenResponse tokenResponse);

    PortLoanDetailsHistoryDTO fetchLoanHistory(String delLoanId);

    ViewTaskResponse getLoanSettlement(String delRequestNumber, String applicationNo);

    ChangeLoanStatusResponse changeLoanStatus(String comment, String delLoanId, String requestedLoanStatus, String requestedLoanSubStatus, TokenResponse tokenResponse, MultipartFile[] files);

    ChangeLoanStatusResponse changeLoanStatusToSuppressed(AccountSuppressionRequest accountSuppressionRequest, TokenResponse tokenResponse, RequestType requestType);

    Page<PaymentHistoryDTO> fetchPaymentHistoryByDelLoanId(String delLoanId, final Pageable pageable, TokenResponse tokenResponse);
    DpdResponse getDpdForLoan(String delUniqueId);
    AdditionalRecordsDTO fetchLoanAdditionalDetails(String delLoanId);

}
