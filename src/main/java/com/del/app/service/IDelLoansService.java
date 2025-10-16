package com.del.app.service;

import com.del.app.dto.PortLoanKycDetailsTempDTO;
import com.del.app.enums.KycDocType;
import com.del.app.request.DelLoansRequest;
import com.del.app.request.EmiCalculatorRequest;
import com.del.app.request.UpdateBankAccountDetailsRequest;
import com.del.app.request.UploadKycDocRequest;
import com.del.app.response.EmiCalculatorResponse;
import com.del.app.response.TemplateDownloadResponse;
import com.del.app.response.TokenResponse;

import javax.mail.MessagingException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public interface IDelLoansService {
    EmiCalculatorResponse calculateEmi(EmiCalculatorRequest emiCalculatorRequest, LocalDate startDate, Boolean forView);
    void updateBankAccountDetails(UpdateBankAccountDetailsRequest updateBankAccountDetailsRequest, String delLoanId);
    String addNewLoan(DelLoansRequest delLoansRequest, TokenResponse tokenResponse) throws MessagingException, IOException;
    String uploadKycDocument(UploadKycDocRequest uploadKycDocRequest);
    List<PortLoanKycDetailsTempDTO> getPortLoanKycDetailsTempByDocAttachmentNo(String docAttachmentNo);
    TemplateDownloadResponse viewUploadedKycDocument(String attachmentNo, KycDocType kycDocType) throws IOException;
    EmiCalculatorResponse getPaymentSchedules(String delLoanId);
}
