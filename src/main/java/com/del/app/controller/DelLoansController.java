package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.enums.KycDocType;
import com.del.app.request.DelLoansRequest;
import com.del.app.request.EmiCalculatorRequest;
import com.del.app.request.UpdateBankAccountDetailsRequest;
import com.del.app.request.UploadKycDocRequest;
import com.del.app.response.TemplateDownloadResponse;
import com.del.app.service.IDelLoansService;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.HttpUtils;
import com.del.app.utils.ResponseEntityUtils;
import io.swagger.annotations.ApiOperation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;

import static com.del.app.constants.GeneralMsgConstants.*;
import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;

@RestController
@RequestMapping("/v1/delLoans")
public class DelLoansController {

    private static final Logger logger = LogManager.getLogger(DelLoansController.class);
    @Autowired
    private IDelLoansService delLoansService;

    @PostMapping("/bank-account-details")
    @PreAuthorize("hasRole('SuperAdmin')")
    @ApiOperation("Auth - SuperAdmin ONLY")
    public ResponseEntity<ResponseDTO> updateBankAccountDetails(@RequestBody @Valid UpdateBankAccountDetailsRequest updateBankAccountDetailsRequest, @RequestParam(name = "delLoanId") String delLoanId){
        logger.info("DelLoansController - Inside updateBankAccountDetails method");
        delLoansService.updateBankAccountDetails(updateBankAccountDetailsRequest, delLoanId);
        return ResponseEntityUtils.get(null, MSG_BANK_ACCOUNT_DETAILS_UPDATED_SUCCESSFULLY);
    }

    @PostMapping("/emi-calculator")
    @PreAuthorize("hasRole('SuperAdmin')")
    @ApiOperation("Auth - SuperAdmin ONLY")
    public ResponseEntity<ResponseDTO> calculateEmi(@RequestBody @Valid EmiCalculatorRequest emiCalculatorRequest){
        logger.info("DelLoansController - Inside calculateEmi method");
        return ResponseEntityUtils.get(delLoansService.calculateEmi(emiCalculatorRequest,null,Boolean.FALSE), MSG_EMI_CALCULATED_SUCCESSFULLY);
    }

    @PostMapping("/add-new-loan")
    @PreAuthorize("hasRole('SuperAdmin')")
    @ApiOperation("Auth - SuperAdmin ONLY")
    public ResponseEntity<ResponseDTO> addNewLoan(@RequestBody @Valid DelLoansRequest delLoansRequest,
                                                  HttpServletRequest request) throws MessagingException, IOException {
        logger.info("DelLoansController - Inside addNewLoan method");
        return ResponseEntityUtils.get(delLoansService.addNewLoan(delLoansRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_DEL_LOAN_ADDED_SUCCESSFULLY);
    }

    @PostMapping("/upload-document")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AgentOps') or hasRole('TeamLeadOps')")
    @ApiOperation("Auth - SuperAdmin, AgentOps, TeamLeadOps ONLY")
    public ResponseEntity<ResponseDTO> uploadDocument(@RequestPart("nameAsPerDocument") String nameAsPerDocument,
                                                      @RequestPart("documentNumber") String documentNumber,
                                                      @RequestPart(value = "documentName", required = false) String documentName,
                                                      @RequestPart("kycDocType") String kycDocType,
                                                      @RequestPart(value = "vidNumber", required = false) String vidNumber,
                                                      @RequestPart(value = "validTill", required = false) String validTill,
                                                      @RequestPart MultipartFile file,
                                                      @RequestPart(value = "docAttachmentNo", required = false) String docAttachmentNo) {
        logger.info("DelLoansController - Inside uploadDocument method");
        return ResponseEntityUtils.get(delLoansService.uploadKycDocument(new UploadKycDocRequest(nameAsPerDocument, documentNumber, documentName, kycDocType, vidNumber, validTill, file, docAttachmentNo)), MSG_DOCUMENT_UPLOADED_SUCCESSFULLY);
    }

    @GetMapping("/get-port-loan-kyc-details-temp-by-doc-attachment-no")
    @PreAuthorize("hasRole('SuperAdmin') ")
    @ApiOperation("Auth - SuperAdmin ONLY")
    public ResponseEntity<ResponseDTO> getPortLoanKycDetailsTempByDocAttachmentNo(@RequestParam("docAttachmentNo") String docAttachmentNo) {
        logger.info("DelLoansController - Inside getPortLoanKycDetailsTempByDocAttachmentNo method");
        return ResponseEntityUtils.get(delLoansService.getPortLoanKycDetailsTempByDocAttachmentNo(docAttachmentNo), MSG_DEL_LOAN_ADDED_SUCCESSFULLY);
    }

    @GetMapping("/view-kyc-document")
    @PreAuthorize("hasRole('SuperAdmin')")
    @ApiOperation("Auth - SuperAdmin ONLY")
    public ResponseEntity<byte[]> viewUploadedKycDocument(@RequestParam String attachmentNo,
                                                          @RequestParam KycDocType kycDocType) throws IOException {
        logger.info("DelLoansController - Inside viewUploadedKycDocument method");
        TemplateDownloadResponse downloadResponse = delLoansService.viewUploadedKycDocument(attachmentNo, kycDocType);
        return HttpUtils.fileViewResponseEntity(downloadResponse.getFileName(), downloadResponse.getData());
    }

    @GetMapping("/payment-schedules")
    public ResponseEntity<ResponseDTO> getPaymentSchedules(@RequestParam String delLoanId){
        logger.info("DelLoansController - Inside getPaymentSchedules method");
        return ResponseEntityUtils.get(delLoansService.getPaymentSchedules(delLoanId), MSG_PAYMENT_SCHEDULES_FETCHED_SUCCESSFULLY);
    }
}
