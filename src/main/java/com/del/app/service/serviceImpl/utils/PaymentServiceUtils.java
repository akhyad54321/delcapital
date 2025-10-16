package com.del.app.service.serviceImpl.utils;

import com.del.app.entity.*;
import com.del.app.enums.PaymentStatus;
import com.del.app.enums.PaymentType;
import com.del.app.exception.InsufficientNoOfHeadersException;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.repository.*;
import com.del.app.request.ConfirmSuspenseEntryRequest;
import com.del.app.request.PaymentRequest;
import com.del.app.service.serviceImpl.utils.async.PortfolioUploadAsyncUtils;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.ExcelMsgConstants.KEY_EXCEL_FILE_CONTENT_TYPE;
import static com.del.app.constants.ExcelMsgConstants.KEY_EXCEL_FILE_EXTENSION;
import static com.del.app.utils.ExcelUtils.*;

@Component
public class PaymentServiceUtils {

    private static final Logger logger = LogManager.getLogger(PaymentServiceUtils.class);

    @Autowired
    MasterExcelTemplateRepository masterExcelTemplateRepository;

    @Autowired
    MasterExcelHeadersTemplateRepository masterExcelHeadersTemplateRepository;
    @Autowired
    private PaymentHistoryRepository paymentHistoryRepository;
    @Autowired
    private PortLoanDetailsInfoRepository portLoanDetailsInfoRepository;
    @Autowired
    private PortfolioUploadAsyncUtils portfolioUploadAsyncUtils;
    @Autowired
    private PaymentDetailsRepository paymentDetailsRepository;

    @Autowired
    private PaymentAccountStatementRepository paymentAccountStatementRepository;
    @Autowired
    private PortLoanDetailsRepository portLoanDetailsRepository;
    @Autowired
    private SuspenseEntryHistoryRepository suspenseEntryHistoryRepository;

    public void validatePaymentExcelHeader(Long templateId, MultipartFile file) throws IOException {
        logger.info("PaymentServiceUtils - Inside validatePaymentExcelHeader method");

        if (!Objects.requireNonNull(file.getOriginalFilename()).endsWith(KEY_EXCEL_FILE_EXTENSION) || !Objects.equals(file.getContentType(), KEY_EXCEL_FILE_CONTENT_TYPE))
            throw new InvalidException(ERROR_INVALID_FILE_FORMAT);

        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);
        List<String> headers = getHeadersList(sheet, templateId);

        Optional<MasterExcelTemplate> masterExcelTemplate = masterExcelTemplateRepository.findById(templateId);
        if (masterExcelTemplate.isEmpty()) throw new NotFoundException(ERROR_TEMPLATE_ID_NOT_FOUND);

        List<MasterExcelHeadersTemplate> masterExcelHeadersTemplates = masterExcelHeadersTemplateRepository.findAllHeaderNameByTemplateIdOrderByExcelColumnNumber(masterExcelTemplate.get().getId());
        if (masterExcelHeadersTemplates == null)
            throw new NotFoundException(ERROR_EXCEL_HEADER_NOT_FOUND);

        List<String> expectedHeaders = masterExcelHeadersTemplates.stream().map(
                MasterExcelHeadersTemplate::getHeaderName
        ).collect(Collectors.toList());

        if (headers.size() != expectedHeaders.size()) throw new InsufficientNoOfHeadersException();

        for (int i = 0; i < expectedHeaders.size(); i++) {
            if (!StringUtils.trimAllWhitespace(headers.get(i)).equalsIgnoreCase(StringUtils.trimAllWhitespace(expectedHeaders.get(i))))
                throw new InvalidException(ERROR_INVALID_EXCEL_HEADERS);
        }
        workbook.close();
    }


    protected synchronized PaymentDetails createPaymentDetails(String fileName,MultipartFile file,String filePath,Long count,Long templateId,String originalLender,String bankId) throws IOException {
        logger.info("PaymentServiceUtils - Inside createPaymentDetails method");
        return  paymentDetailsRepository.save(new PaymentDetails(fileName, savePaymentFile(file, fileName, filePath), count, templateId,originalLender,bankId));
    }

    public synchronized boolean reconcilePayment(List<PaymentRequest> paymentRequestList, Map<String, BigDecimal> originalLenderUtrMap,PaymentStatus paymentStatus){
        logger.info("PaymentServiceUtils - Inside reconcilePayment method");
        Set<String> utrSet = originalLenderUtrMap.keySet();
        for (String utr : utrSet) {
            Optional<PaymentAccountStatement> paymentAccountStatementOptional= paymentAccountStatementRepository.findByChequeOrReferenceNumberAndIsReconcile(utr,Boolean.FALSE);
            if (paymentAccountStatementOptional.isEmpty())
                return false;
        }
        for (PaymentRequest paymentRequest :paymentRequestList){
            PaymentHistory paymentHistory = new PaymentHistory();
            PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByPortfolioNameAndLenderId(paymentRequest.getOriginalLender(),paymentRequest.getLenderId());
            PortLoanDetailsInfo portLoanDetailsInfo = portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId());

            SuspenseEntryHistory suspenseEntryHistory = new SuspenseEntryHistory();
            if (paymentRequest.getPaymentDetails() != null)
            {
                suspenseEntryHistory.setUpdatedBy(paymentRequest.getPaymentDetails().getCreatedBy());
                paymentHistory.setCreatedBy(paymentRequest.getPaymentDetails().getCreatedBy());
                paymentHistory.setCreationDate(paymentRequest.getPaymentDetails().getCreationDate());
            }
            suspenseEntryHistory.setAmountPaid(paymentRequest.getAmountPaid());
            suspenseEntryHistory.setOriginalLender(paymentRequest.getOriginalLender());
            suspenseEntryHistory.setLenderId(paymentRequest.getLenderId());
            suspenseEntryHistory.setPaymentDate(paymentRequest.getPaymentDate());
            suspenseEntryHistory.setPaymentReferenceId(paymentRequest.getUtr());
            suspenseEntryHistory.setTemplateId(paymentRequest.getTemplateId());
            suspenseEntryHistoryRepository.save(suspenseEntryHistory);

            portfolioUploadAsyncUtils.insertIntoPortLoanHistory(portLoanDetails, portLoanDetailsInfo);
            paymentHistory.setTemplateId(paymentRequest.getTemplateId());
            paymentHistory.setPaymentReferenceId(paymentRequest.getUtr());
            paymentHistory.setDateOfPayment(paymentRequest.getPaymentDate());
            paymentHistory.setPaymentType(paymentRequest.getPaymentType());
            if (paymentRequest.getLoanAttachments() !=null && !paymentRequest.getLoanAttachments().isEmpty())
                paymentHistory.setLoanAttachments(paymentRequest.getLoanAttachments());
            updateOutstandingWithPayment(paymentRequest.getAmountPaid(),portLoanDetails,portLoanDetailsInfo,paymentHistory);
        }

        for (String utr : utrSet) {
            PaymentAccountStatement paymentAccountStatement = paymentAccountStatementRepository.findByChequeOrReferenceNumber(utr).get();
            paymentAccountStatement.setIsReconciled(Boolean.TRUE);
            paymentAccountStatement.setPaymentStatus(paymentStatus);
            paymentAccountStatementRepository.save(paymentAccountStatement);
        }
        return true;
    }


    public synchronized void updateOutstandingWithPayment(BigDecimal amount,PortLoanDetails portLoanDetails,PortLoanDetailsInfo portLoanDetailsInfo,PaymentHistory paymentHistory){
        logger.info("PaymentServiceUtils - Inside updateOutstandingWithPayment method");
        BigDecimal difference = portLoanDetails.getAmountOutstandingOnDate().subtract(amount);
        paymentHistory.setAmount(amount);
        paymentHistory.setPortLoanDetailsId(portLoanDetails.getId());
        paymentHistory.setPrincipalOutstandingBeforePayment(portLoanDetails.getPrincipalOutstanding());
        paymentHistory.setAmountOutstandingBeforePayment(portLoanDetails.getAmountOutstandingOnDate());
        if (amount.subtract(portLoanDetails.getAmountOutstandingOnDate()).compareTo(BigDecimal.ZERO) >0){
            BigDecimal excessDifference = amount.subtract(portLoanDetails.getAmountOutstandingOnDate());
            paymentHistory.setAmountSubtractedFromAmountOutstandingOnDate(amount.subtract(excessDifference));
            portLoanDetails.setAmountOutstandingOnDate(portLoanDetails.getAmountOutstandingOnDate().subtract(amount.subtract(excessDifference)));
            if( portLoanDetailsInfo.getExcessPayment() == null)
                portLoanDetailsInfo.setExcessPayment(excessDifference);
            else
                portLoanDetailsInfo.setExcessPayment(portLoanDetailsInfo.getExcessPayment().add(excessDifference));
        }else {
            paymentHistory.setAmountSubtractedFromAmountOutstandingOnDate(amount);
            portLoanDetails.setAmountOutstandingOnDate(difference);
        }
        if (portLoanDetails.getAmountOutstandingOnDate().compareTo(portLoanDetails.getPrincipalOutstanding()) <= 0) {
            paymentHistory.setAmountSubtractedFromPrincipalOutstanding(portLoanDetails.getPrincipalOutstanding().subtract(portLoanDetails.getAmountOutstandingOnDate()));
            portLoanDetails.setPrincipalOutstanding(portLoanDetails.getPrincipalOutstanding().subtract(portLoanDetails.getPrincipalOutstanding().subtract(portLoanDetails.getAmountOutstandingOnDate())));
        }
        paymentHistory.setAmountOutstandingAfterPayment(portLoanDetails.getAmountOutstandingOnDate());
        paymentHistory.setPrincipalOutstandingAfterPayment(portLoanDetails.getPrincipalOutstanding());
        portLoanDetails.setAmountCollected(portLoanDetails.getAmountCollected().add(amount));
        paymentHistoryRepository.save(paymentHistory);
        portLoanDetailsRepository.save(portLoanDetails);
        portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
    }



}
