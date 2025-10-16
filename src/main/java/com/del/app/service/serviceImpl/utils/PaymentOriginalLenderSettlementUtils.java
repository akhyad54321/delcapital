package com.del.app.service.serviceImpl.utils;

import com.del.app.cache.PortfolioWiseAmountStatsCache;
import com.del.app.dto.ActivityTrackerDTO;
import com.del.app.entity.*;
import com.del.app.enums.*;
import com.del.app.exception.ErrorRecordsException;
import com.del.app.exception.NotFoundException;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.*;
import com.del.app.request.PaymentRequest;
import com.del.app.response.TokenResponse;
import com.del.app.service.serviceImpl.utils.async.OriginalLenderSettlementExcelMapper;
import com.del.app.service.serviceImpl.utils.async.PortfolioUploadAsyncUtils;
import com.del.app.service.serviceImpl.utils.async.UpdatePortfolioCacheInQueue;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.FileInputStream;
import java.math.BigDecimal;
import java.util.*;

import static com.del.app.constants.ActivityMsgConstants.ACTIVITY_COMMENT_UPLOAD_PAYMENT_ORIGINAL_LENDER_SETTLEMENT;
import static com.del.app.constants.ActivityMsgConstants.ACTIVITY_UPLOAD_PAYMENT_ORIGINAL_LENDER_SETTLEMENT;
import static com.del.app.constants.ErrorMsgConstants.PAYMENT_DETAILS_NOT_FOUND;
import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.GeneralMsgConstants.PORT_LOAN_NOT_FOUND;
import static com.del.app.constants.GeneralMsgConstants.TOTAL_AMOUNT_NOT_MATCHED;
import static com.del.app.utils.ExcelUtils.*;

@Component
public class PaymentOriginalLenderSettlementUtils {

    private static final Logger logger = LogManager.getLogger(PaymentOriginalLenderSettlementUtils.class);

    @Autowired
    private PaymentOriginalLenderSettlementRepository paymentOriginalLenderSettlementRepository;
    @Autowired
    private PaymentDetailsRepository paymentDetailsRepository;
    @Autowired
    private PaymentOriginalLenderSettlementErrorRepository paymentOriginalLenderSettlementErrorRepository;
    @Autowired
    private PortLoanDetailsRepository portLoanDetailsRepository;
    @Autowired
    private PaymentAccountStatementRepository paymentAccountStatementRepository;
    @Autowired
    private JMSProducer producer;
    @Autowired
    private ReportsServiceUtils reportsServiceUtils;
   @Autowired
   private PaymentServiceUtils paymentServiceUtils;



    @Async(value = "asyncTaskExecutor")
    public void uploadPaymentOriginalLenderSettlement(Long paymentDetailsId, String originalLender, TokenResponse tokenResponse) {
        logger.info("PaymentOriginalLenderSettlementServiceImpl - Inside uploadPaymentOriginalLenderSettlement method");

        PaymentDetails paymentDetails;

        try {

            Optional<PaymentDetails> optionalPaymentDetails = paymentDetailsRepository.findById(paymentDetailsId);
            if (optionalPaymentDetails.isEmpty())
                throw new NotFoundException(PAYMENT_DETAILS_NOT_FOUND);

            paymentDetails = optionalPaymentDetails.get();

            File file = new File(paymentDetails.getFilePath());
            FileInputStream fileInputStream = new FileInputStream(file);

            Workbook workbook = new XSSFWorkbook(fileInputStream);
            Sheet sheet = workbook.getSheetAt(0);

            Map<String, BigDecimal> accountStatementUtrMap = new HashMap<>();
            Map<String, BigDecimal> originalLenderUtrMap = new HashMap<>();
            //list lenderID,check if exists
           List<PaymentOriginalLenderSettlementError> paymentOriginalLenderSettlementErrorList = new ArrayList<>();
           List<PaymentOriginalLenderSettlement> paymentOriginalLenderSettlementList = new ArrayList<>();
            Long errorCount = 0L;
            Long duplicateCount = 0L;
            for (Row row : sheet) {
                if (row.getRowNum() == 0)
                    continue;

                boolean isEmptyRow = true;

                for (int i = 0; i < row.getLastCellNum(); i++)
                    if (row.getCell(i) != null
                            && !row.getCell(i).toString().trim().isEmpty()) {
                        isEmptyRow = false;
                        break;
                    }

                if (isEmptyRow)
                    continue;

                try {

                    OriginalLenderSettlementExcelMapper originalLenderSettlementExcelMapper = new OriginalLenderSettlementExcelMapper();
                    originalLenderSettlementMapperSetter(row, originalLenderSettlementExcelMapper);
                    /** Checking Regex validation error **/
                    if (!originalLenderSettlementExcelMapper.getExceptions().isEmpty()){
                        PaymentOriginalLenderSettlementError paymentOriginalLenderSettlementError = new PaymentOriginalLenderSettlementError();
                        paymentOriginalLenderSettlementErrorList.add(PaymentOriginalLenderSettlementErrorMapper(row, paymentOriginalLenderSettlementError, originalLenderSettlementExcelMapper.getExceptions(), paymentDetailsId));
                        errorCount = errorCount +1;
                        continue;
                    }

                    /** Checking for duplicate Entry **/
                    if (Boolean.TRUE.equals(paymentOriginalLenderSettlementRepository.existsByLenderSettlementUtr(originalLenderSettlementExcelMapper.getLenderSettlementUtr()))) {
                        PaymentOriginalLenderSettlementError paymentOriginalLenderSettlementError = new PaymentOriginalLenderSettlementError();
                        Map<String, String> exceptions = new LinkedHashMap<>();
                        exceptions.put(row.getCell(13).toString(), LENDER_SETTLEMENT_UTR_ALREADY_EXISTS);
                        paymentOriginalLenderSettlementErrorList.add(PaymentOriginalLenderSettlementErrorMapper(row, paymentOriginalLenderSettlementError, exceptions, paymentDetailsId));
                        duplicateCount = duplicateCount +1;
                        continue;

                    }

                    /** validating loan with that lender id exists or not **/
                    PaymentOriginalLenderSettlementError paymentOriginalLenderSettlementError= new PaymentOriginalLenderSettlementError();
                    if (Boolean.FALSE.equals(portLoanDetailsRepository.existsByPortfolioNameAndLenderId(originalLender,originalLenderSettlementExcelMapper.getLenderId()))){
                        Map<String, String> exceptions = new LinkedHashMap<>();
                        exceptions.put(LENDER_ID,PORT_LOAN_NOT_FOUND);
                        paymentOriginalLenderSettlementErrorList.add(PaymentOriginalLenderSettlementErrorMapper(row, paymentOriginalLenderSettlementError, exceptions, paymentDetailsId));
                        errorCount = errorCount +1;
                        continue;
                    }

                    /** Checking for utr match in account statement **/
                    Optional<PaymentAccountStatement> paymentAccountStatementOptional= paymentAccountStatementRepository.findByChequeOrReferenceNumberAndValueDateAndIsReconcile(originalLenderSettlementExcelMapper.getLenderSettlementUtr(),originalLenderSettlementExcelMapper.getLenderSettlementDate(),Boolean.FALSE);
                    if(paymentAccountStatementOptional.isPresent()){
                        if (!accountStatementUtrMap.containsKey(paymentAccountStatementOptional.get().getChequeOrReferenceNumber())){
                            accountStatementUtrMap.put(paymentAccountStatementOptional.get().getChequeOrReferenceNumber(),paymentAccountStatementOptional.get().getDepositAmount());
                        }
                    }else {
                        PaymentOriginalLenderSettlementError originalLenderSettlementError= new PaymentOriginalLenderSettlementError();
                        Map<String, String> exceptions = new LinkedHashMap<>();
                        exceptions.put(row.getCell(13).toString(),LENDER_SETTLEMENT_UTR_MATCH_NOT_FOUND);
                        paymentOriginalLenderSettlementErrorList.add(PaymentOriginalLenderSettlementErrorMapper(row, originalLenderSettlementError, exceptions, paymentDetailsId));
                        errorCount = errorCount +1;
                        continue;
                    }

                    /** Adding successfully records in list **/
                    PaymentOriginalLenderSettlement paymentOriginalLenderSettlement = new PaymentOriginalLenderSettlement();
                    List<Object> paymentObjects =   paymentOriginalLenderSettlementSetter(originalLenderSettlementExcelMapper,originalLender ,paymentOriginalLenderSettlement, paymentDetailsId, tokenResponse.getUserId()).getBody();
                    paymentOriginalLenderSettlement = (PaymentOriginalLenderSettlement) paymentObjects.get(0);
                    paymentOriginalLenderSettlementErrorList.add(PaymentOriginalLenderSettlementErrorMapper(row, paymentOriginalLenderSettlementError, null, paymentDetailsId));
                    paymentOriginalLenderSettlementList.add(paymentOriginalLenderSettlement);
                    originalLenderUtrMap.merge(
                            paymentOriginalLenderSettlement.getLenderSettlementUtr(),
                            paymentOriginalLenderSettlement.getTotalEmi(),
                            BigDecimal::add
                    );

                } catch (Exception e) {
                    logger.error(e);
                    PaymentOriginalLenderSettlementError paymentOriginalLenderSettlementError = new PaymentOriginalLenderSettlementError();
                    if (e instanceof ErrorRecordsException) {
                        Map<String, String> exceptions = ((ErrorRecordsException) e).getExceptions();
                        paymentOriginalLenderSettlementErrorList.add(PaymentOriginalLenderSettlementErrorMapper(row, paymentOriginalLenderSettlementError, exceptions, paymentDetailsId));
                        errorCount = errorCount +1;
                    } else {
                        paymentOriginalLenderSettlementErrorList.add(PaymentOriginalLenderSettlementErrorMapper(row, paymentOriginalLenderSettlementError, null, paymentDetailsId));
                        errorCount = errorCount + 1;
                    }
                }
            }
            /** Adding entire records in error records if any one records gives  error **/
            if (errorCount >0L){
                paymentOriginalLenderSettlementErrorRepository.saveAll(paymentOriginalLenderSettlementErrorList);
                paymentDetailsRepository.updateErrorRecordCountByPaymentDetailsId((long) paymentOriginalLenderSettlementErrorList.size(),paymentDetailsId);
            } else if (duplicateCount>0L) {
                paymentOriginalLenderSettlementErrorList.forEach(pd->pd.setUploadErrorType(UploadErrorType.DUPLICATE));
                paymentOriginalLenderSettlementErrorRepository.saveAll(paymentOriginalLenderSettlementErrorList);
                paymentDetailsRepository.updateDuplicateRecordCountByPaymentDetailsId((long) paymentOriginalLenderSettlementErrorList.size(),paymentDetailsId);

            } else {
                paymentReconciliation(paymentOriginalLenderSettlementList,paymentOriginalLenderSettlementErrorList,paymentDetailsId,accountStatementUtrMap,originalLenderUtrMap,paymentDetails);
            }
            paymentDetailsRepository.updateStatusByPaymentDetailsId(JobStatus.COMPLETED,paymentDetailsId);

            producer.updatePortfolioCache(new UpdatePortfolioCacheInQueue(originalLender));
            reportsServiceUtils.updateDataInPaymentScheduleDetails(); //updating payment schedules based on payment history after reconciliation

        } catch (Exception e) {
            logger.error(e);
            paymentOriginalLenderSettlementRepository.deleteByPaymentDetailsId(paymentDetailsId);
            paymentDetailsRepository.updateStatusByPaymentDetailsId(JobStatus.FAILED,paymentDetailsId);
        }


        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_UPLOAD_PAYMENT_ORIGINAL_LENDER_SETTLEMENT, ACTIVITY_COMMENT_UPLOAD_PAYMENT_ORIGINAL_LENDER_SETTLEMENT, tokenResponse, String.valueOf(paymentDetailsId)));
    }

    public synchronized void paymentReconciliation(List<PaymentOriginalLenderSettlement> paymentOriginalLenderSettlementList,List<PaymentOriginalLenderSettlementError> paymentOriginalLenderSettlementErrorList,
                                                    long paymentDetailsId, Map<String, BigDecimal> accountStatementUtrMap,Map<String, BigDecimal> originalLenderUtrMap,PaymentDetails paymentDetails) {
        logger.info("PaymentOriginalLenderSettlementUtils - Inside paymentReconciliation method");
        boolean sizesAreEqual = accountStatementUtrMap.size() == originalLenderUtrMap.size();
       List<PaymentRequest> paymentRequestList = new ArrayList<>();
        if (sizesAreEqual && isAmountMatched(accountStatementUtrMap, originalLenderUtrMap)) {
            for (PaymentOriginalLenderSettlement paymentOriginalLenderSettlement : paymentOriginalLenderSettlementList) {
                paymentRequestList.add(new PaymentRequest(paymentOriginalLenderSettlement.getOriginalLender(), paymentOriginalLenderSettlement.getLenderId(), paymentOriginalLenderSettlement.getTotalEmi(), paymentOriginalLenderSettlement.getLenderSettlementUtr(), paymentOriginalLenderSettlement.getLenderSettlementDate(), (long) TemplateType.PAYMENT_ORIGINAL_LENDER_SETTLEMENT.value(), paymentDetails, PaymentType.ORIGINAL_LENDER_SETTLEMENT,null));
            }
                if(paymentServiceUtils.reconcilePayment(paymentRequestList,originalLenderUtrMap,PaymentStatus.ORIGINAL_LENDER_SETTLEMENT_MATCH)){
                    paymentOriginalLenderSettlementRepository.saveAll(paymentOriginalLenderSettlementList);
                    paymentDetailsRepository.updateSuccessRecordsByPaymentDetailsId((long) paymentOriginalLenderSettlementList.size(), paymentDetailsId);
                }else {
                    for (PaymentOriginalLenderSettlementError paymentOriginalLenderSettlementError : paymentOriginalLenderSettlementErrorList) {
                        Map<String, String> exceptions = new LinkedHashMap<>();
                        exceptions.put(paymentOriginalLenderSettlementError.getTotalEmi(), LENDER_SETTLEMENT_UTR_MATCH_NOT_FOUND);
                        List<ErrorReasons> errorReasonsList = new ArrayList<>();
                        Optional.ofNullable(exceptions).ifPresent(exceptionMap ->
                                exceptionMap.forEach((columnName, reason) -> {
                                    ErrorReasons errorReasons = new ErrorReasons();
                                    errorReasons.setColumnName(columnName);
                                    errorReasons.setReason(reason);
                                    errorReasonsList.add(errorReasons);
                                })
                        );
                        paymentOriginalLenderSettlementError.setErrorReasons(errorReasonsList);
                    }
                    paymentOriginalLenderSettlementErrorRepository.saveAll(paymentOriginalLenderSettlementErrorList);
                    paymentDetailsRepository.updateErrorRecordCountByPaymentDetailsId((long) paymentOriginalLenderSettlementErrorList.size(), paymentDetailsId);
                }
        } else {
            for (PaymentOriginalLenderSettlementError paymentOriginalLenderSettlementError : paymentOriginalLenderSettlementErrorList) {
                Map<String, String> exceptions = new LinkedHashMap<>();
                exceptions.put(paymentOriginalLenderSettlementError.getTotalEmi(), TOTAL_AMOUNT_NOT_MATCHED);
                List<ErrorReasons> errorReasonsList = new ArrayList<>();
                Optional.ofNullable(exceptions).ifPresent(exceptionMap ->
                        exceptionMap.forEach((columnName, reason) -> {
                            ErrorReasons errorReasons = new ErrorReasons();
                            errorReasons.setColumnName(columnName);
                            errorReasons.setReason(reason);
                            errorReasonsList.add(errorReasons);
                        })
                );
                paymentOriginalLenderSettlementError.setErrorReasons(errorReasonsList);
            }
            paymentOriginalLenderSettlementErrorRepository.saveAll(paymentOriginalLenderSettlementErrorList);
            paymentDetailsRepository.updateErrorRecordCountByPaymentDetailsId((long) paymentOriginalLenderSettlementErrorList.size(), paymentDetailsId);
        }
    }

    boolean isAmountMatched( Map<String, BigDecimal> accountStatementUtrMap , Map<String, BigDecimal> originalLenderUtrMap ){
        logger.info("PaymentOriginalLenderSettlementUtils - Inside isAmountMatched method");
        if (!accountStatementUtrMap.keySet().equals(originalLenderUtrMap.keySet())) {
            return false;
        }

        // Check if the values for each key are equal, ignoring precision
        return accountStatementUtrMap.entrySet().stream().allMatch(entry -> {
            BigDecimal accountValue = entry.getValue();
            BigDecimal paymentValue = originalLenderUtrMap.get(entry.getKey());

            // Comparing values while ignoring precision
            return accountValue.stripTrailingZeros().equals(paymentValue.stripTrailingZeros());
        });
    }

    private ResponseEntity<List<Object>> paymentOriginalLenderSettlementSetter(OriginalLenderSettlementExcelMapper originalLenderSettlementExcelMapper,String originalLender,PaymentOriginalLenderSettlement paymentOriginalLenderSettlement, Long paymentDetailsId,  Long userId) {

        PaymentDetails paymentDetails= paymentDetailsRepository.findById(paymentDetailsId).get();
        paymentOriginalLenderSettlement.setUserId(userId);
        paymentOriginalLenderSettlement.setOriginalLender(originalLender);
        paymentOriginalLenderSettlement.setPaymentDetailsId(paymentDetailsId);
        paymentOriginalLenderSettlement.setLenderId(originalLenderSettlementExcelMapper.getLenderId());
        paymentOriginalLenderSettlement.setDebitDate(originalLenderSettlementExcelMapper.getDebitDate());
        paymentOriginalLenderSettlement.setTotalEmi(originalLenderSettlementExcelMapper.getTotalEmi());
        paymentOriginalLenderSettlement.setLenderSettlementDate(originalLenderSettlementExcelMapper.getLenderSettlementDate());
        paymentOriginalLenderSettlement.setCustomerName(originalLenderSettlementExcelMapper.getCustomerName());
        paymentOriginalLenderSettlement.setPrincipalPaid(originalLenderSettlementExcelMapper.getPrincipalPaid());
        paymentOriginalLenderSettlement.setInterestPaid(originalLenderSettlementExcelMapper.getInterestPaid());
        paymentOriginalLenderSettlement.setProcessingFee(originalLenderSettlementExcelMapper.getProcessingFee());
        paymentOriginalLenderSettlement.setInsuranceFee(originalLenderSettlementExcelMapper.getInsuranceFee());
        paymentOriginalLenderSettlement.setLateFee(originalLenderSettlementExcelMapper.getLateFee());
        paymentOriginalLenderSettlement.setRepaymentTag(originalLenderSettlementExcelMapper.getRepaymentTag());
        paymentOriginalLenderSettlement.setPaymentMode(originalLenderSettlementExcelMapper.getPaymentMode());
        paymentOriginalLenderSettlement.setCustomerUtr(originalLenderSettlementExcelMapper.getCustomerUtr());
        paymentOriginalLenderSettlement.setLenderSettlementDate(originalLenderSettlementExcelMapper.getLenderSettlementDate());
        paymentOriginalLenderSettlement.setLenderSettlementUtr(originalLenderSettlementExcelMapper.getLenderSettlementUtr());
        paymentOriginalLenderSettlement.setLenderLoanId(originalLenderSettlementExcelMapper.getLenderLoanId());
        paymentOriginalLenderSettlement.setLenderName(originalLenderSettlementExcelMapper.getLenderName());
        paymentOriginalLenderSettlement.setCreatedBy(paymentDetails.getCreatedBy());
        paymentOriginalLenderSettlement.setCreationDate(paymentDetails.getCreationDate());
        paymentOriginalLenderSettlement.setLastModifiedDate(paymentDetails.getLastModifiedDate());
        paymentOriginalLenderSettlement.setLastModifiedBy(paymentDetails.getLastModifiedBy());

        return ResponseEntity.ok().body(Arrays.asList(paymentOriginalLenderSettlement));
    }

    private PaymentOriginalLenderSettlementError PaymentOriginalLenderSettlementErrorMapper(Row row, PaymentOriginalLenderSettlementError paymentOriginalLenderSettlementError, Map<String, String> exceptions, Long paymentDetailsId) {
        List<ErrorReasons> errorReasonsList = new ArrayList<>();
        DataFormatter dataFormatter = new DataFormatter();
        Optional.ofNullable(exceptions).ifPresent(exceptionMap ->
                exceptionMap.forEach((columnName, reason) -> {
                     ErrorReasons errorReasons = new ErrorReasons();
                    errorReasons.setColumnName(columnName);
                    errorReasons.setReason(reason);
                    errorReasonsList.add(errorReasons);
                })
        );
        paymentOriginalLenderSettlementError.setPaymentDetailsId(paymentDetailsId);
        paymentOriginalLenderSettlementError.setLenderId(row.getCell(0) == null || row.getCell(0).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(0))));
        paymentOriginalLenderSettlementError.setCustomerName(row.getCell(1) == null || row.getCell(1).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(1))));
        paymentOriginalLenderSettlementError.setDebitDate(row.getCell(2) == null || row.getCell(2).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(2))));
        paymentOriginalLenderSettlementError.setTotalEmi(row.getCell(3) == null || row.getCell(3).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(3))));
        paymentOriginalLenderSettlementError.setPrincipalPaid(row.getCell(4) == null || row.getCell(4).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(4))));
        paymentOriginalLenderSettlementError.setInterestPaid(row.getCell(5) == null || row.getCell(5).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(5))));
        paymentOriginalLenderSettlementError.setProcessingFee(row.getCell(6) == null || row.getCell(6).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(6))));
        paymentOriginalLenderSettlementError.setInsuranceFee(row.getCell(7) == null || row.getCell(7).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(7))));
        paymentOriginalLenderSettlementError.setLateFee(row.getCell(8) == null || row.getCell(8).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(8))));
        paymentOriginalLenderSettlementError.setRepaymentTag(row.getCell(9) == null || row.getCell(5).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(9))));
        paymentOriginalLenderSettlementError.setPaymentMode(row.getCell(10) == null || row.getCell(6).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(10))));
        paymentOriginalLenderSettlementError.setCustomerUtr(row.getCell(11) == null || row.getCell(7).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(11))));
        paymentOriginalLenderSettlementError.setLenderSettlementDate(row.getCell(12) == null || row.getCell(8).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(12))));
        paymentOriginalLenderSettlementError.setLenderSettlementUtr(row.getCell(13) == null || row.getCell(9).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(13))));
        paymentOriginalLenderSettlementError.setLenderLoanId(row.getCell(14) == null || row.getCell(10).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(14))));
        paymentOriginalLenderSettlementError.setLenderName(row.getCell(15) == null || row.getCell(11).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(15))));
        paymentOriginalLenderSettlementError.setErrorReasons(errorReasonsList);
        return paymentOriginalLenderSettlementError;
    }



    private void originalLenderSettlementMapperSetter(Row row, OriginalLenderSettlementExcelMapper originalLenderSettlementExcelMapper){
        originalLenderSettlementExcelMapper.setLenderId(row.getCell(0));
        originalLenderSettlementExcelMapper.setCustomerName(row.getCell(1));
        originalLenderSettlementExcelMapper.setDebitDate(row.getCell(2));
        originalLenderSettlementExcelMapper.setTotalEmi(row.getCell(3));
        originalLenderSettlementExcelMapper.setPrincipalPaid(row.getCell(4));
        originalLenderSettlementExcelMapper.setInterestPaid(row.getCell(5));
        originalLenderSettlementExcelMapper.setProcessingFee(row.getCell(6));
        originalLenderSettlementExcelMapper.setInsuranceFee(row.getCell(7));
        originalLenderSettlementExcelMapper.setLateFee(row.getCell(8));
        originalLenderSettlementExcelMapper.setRepaymentTag(row.getCell(9));
        originalLenderSettlementExcelMapper.setPaymentMode(row.getCell(10));
        originalLenderSettlementExcelMapper.setCustomerUtr(row.getCell(11));
        originalLenderSettlementExcelMapper.setLenderSettlementDate(row.getCell(12));
        originalLenderSettlementExcelMapper.setLenderSettlementUtr(row.getCell(13));
        originalLenderSettlementExcelMapper.setLenderLoanId(row.getCell(14));
        originalLenderSettlementExcelMapper.setLenderName(row.getCell(15));

    }


}