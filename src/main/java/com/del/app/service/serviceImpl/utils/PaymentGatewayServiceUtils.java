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
import com.del.app.service.serviceImpl.utils.async.PaymentGatewayExcelMapper;
import com.del.app.service.serviceImpl.utils.async.UpdatePortfolioCacheInQueue;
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

import static com.del.app.constants.ActivityMsgConstants.ACTIVITY_COMMENT_UPLOAD_PAYMENT_GATEWAY;
import static com.del.app.constants.ActivityMsgConstants.ACTIVITY_UPLOAD_PAYMENT_GATEWAY;
import static com.del.app.constants.ErrorMsgConstants.PAYMENT_DETAILS_NOT_FOUND;
import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.GeneralMsgConstants.PORT_LOAN_NOT_FOUND;
import static com.del.app.constants.GeneralMsgConstants.TOTAL_AMOUNT_NOT_MATCHED;
import static com.del.app.utils.ExcelUtils.convertIntoString;

@Component
public class PaymentGatewayServiceUtils {
    private static final Logger logger = LogManager.getLogger(PaymentGatewayServiceUtils.class);
    @Autowired
    private PaymentGatewayRepository paymentGatewayRepository;
    @Autowired
    private PaymentDetailsRepository paymentDetailsRepository;
    @Autowired
    private PaymentGatewayErrorRepository paymentGatewayErrorRepository;
    @Autowired
    private PaymentAccountStatementRepository paymentAccountStatementRepository;
    @Autowired
    private JMSProducer producer;
    @Autowired
    private PortLoanDetailsRepository portLoanDetailsRepository;
    @Autowired
    PaymentServiceUtils paymentServiceUtils;
    @Autowired
    AlternateLenderRepository alternateLenderRepository;
    @Autowired
    ReportsServiceUtils reportsServiceUtils;
    @Autowired
    MasterPortfolioRepository masterPortfolioRepository;


    @Async(value = "asyncTaskExecutor")
    public void uploadPaymentGateway(Long paymentDetailsId, TokenResponse tokenResponse) {
        logger.info("PaymentGatewayServiceUtils - Inside uploadPaymentGateway method");

        PaymentDetails paymentDetails;
        String originalLender = null;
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
            Map<String, BigDecimal> paymentGatewayUtrMap = new HashMap<>();
            List<PaymentGateway> paymentGatewayList= new ArrayList<>();
            List<PaymentGatewayError> paymentGatewayErrorList = new ArrayList<>();
            Long errorCount = 0L;
            Long dulicateCount = 0L;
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
                    PaymentGatewayExcelMapper paymentGatewayExcelMapper = new PaymentGatewayExcelMapper();
                    paymentGatwayMapperSetter(row, paymentGatewayExcelMapper);
                    /** Checking Regex validation error **/
                    if (!paymentGatewayExcelMapper.getExceptions().isEmpty()){
                        PaymentGatewayError paymentGatewayError = new PaymentGatewayError();
                        paymentGatewayErrorList.add(paymentGatewayErrorMapper(row,paymentGatewayError,paymentGatewayExcelMapper.getExceptions(),paymentDetailsId));
                        errorCount = errorCount +1;
                        continue;
                    }

                    /** Checking for dupliacte Entry **/
                    if (Boolean.TRUE.equals(paymentGatewayRepository.existsBySettlementUtr(paymentGatewayExcelMapper.getSettlementUtr()))) {
                        PaymentGatewayError paymentGatewayError= new PaymentGatewayError();
                        Map<String, String> exceptions = new LinkedHashMap<>();
                        exceptions.put(row.getCell(22).toString(), SETTLEMENT_UTR_ALREADY_EXISTS);
                        paymentGatewayErrorList.add(paymentGatewayErrorMapper(row, paymentGatewayError, exceptions, paymentDetailsId));
                        dulicateCount = dulicateCount +1;
                        continue;
                    }


                    /** validating loan with that lender id exists or not **/
                    PaymentGatewayError paymentGatewayError= new PaymentGatewayError();
                    String originalLenderName =  StringUtils.trimAllWhitespace(paymentGatewayExcelMapper.getBillerBillId());
                    int loanIdIndex = originalLenderName.lastIndexOf("-");
                    String lenderId = originalLenderName.substring(loanIdIndex + 1).trim();
                   originalLender = originalLenderName.substring(0,originalLenderName.indexOf("-"));
                   if (Boolean.FALSE.equals(portLoanDetailsRepository.existsByPortfolioNameAndLenderId(originalLender,lenderId))) {
                       if (Boolean.TRUE.equals(alternateLenderRepository.existsByAlternateNameAndIsDeleted(originalLender, Boolean.FALSE))) {
                           String lenderCode = alternateLenderRepository.findLenderCodeByAlternateName(originalLender);
                           Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByLenderIdAndLenderCode(lenderId, lenderCode);
                           if (optionalPortLoanDetails.isEmpty()) {
                               Map<String, String> exceptions = new LinkedHashMap<>();
                               exceptions.put(BILLER_BILL_ID, PORT_LOAN_NOT_FOUND);
                               paymentGatewayErrorList.add(paymentGatewayErrorMapper(row, paymentGatewayError, exceptions, paymentDetailsId));
                               errorCount = errorCount + 1;
                               continue;
                           }
                       } else {
                           Map<String, String> exceptions = new LinkedHashMap<>();
                           exceptions.put(BILLER_BILL_ID, PORT_LOAN_NOT_FOUND);
                           paymentGatewayErrorList.add(paymentGatewayErrorMapper(row, paymentGatewayError, exceptions, paymentDetailsId));
                           errorCount = errorCount + 1;
                           continue;
                       }
                   }

                    /** Checking for utr match in account statement **/
                    Optional<PaymentAccountStatement> paymentAccountStatementOptional =  paymentAccountStatementRepository.findByChequeOrReferenceNumberAndValueDateAndIsReconcile(paymentGatewayExcelMapper.getSettlementUtr(),paymentGatewayExcelMapper.getSettlementDate(),Boolean.FALSE);
                    if(paymentAccountStatementOptional.isPresent()){
                        if (!accountStatementUtrMap.containsKey(paymentAccountStatementOptional.get().getChequeOrReferenceNumber())){
                            accountStatementUtrMap.put(paymentAccountStatementOptional.get().getChequeOrReferenceNumber(),paymentAccountStatementOptional.get().getDepositAmount());
                        }
                    } else {
                        PaymentGatewayError paymentGatewayError1= new PaymentGatewayError();
                        Map<String, String> exceptions = new LinkedHashMap<>();
                        exceptions.put(row.getCell(22).toString(),SETTLEMENT_UTR_MATCH_NOT_FOUND);
                        paymentGatewayErrorList.add(paymentGatewayErrorMapper(row, paymentGatewayError1, exceptions, paymentDetailsId));
                        errorCount = errorCount +1;
                        continue;
                    }

                    /** Adding successfull records in list **/
                    PaymentGateway paymentGateway = new PaymentGateway();
                    Map<String, String> regexExceptions = new LinkedHashMap<>();
                    List<Object> paymentObjects = paymentGatewaySetter(paymentGatewayExcelMapper, paymentGateway, paymentDetailsId, regexExceptions,tokenResponse.getUserId()).getBody();
                    paymentGateway = (PaymentGateway) paymentObjects.get(0);
                    paymentGatewayList.add(paymentGateway);
                    paymentGatewayErrorList.add(paymentGatewayErrorMapper(row, paymentGatewayError, null, paymentDetailsId));
                    paymentGatewayUtrMap.merge(
                            paymentGateway.getSettlementUtr(),
                            paymentGateway.getAmountPaid(),
                            BigDecimal::add
                    );

                } catch (Exception e) {
                        logger.error(e);
                    PaymentGatewayError paymentGatewayError = new PaymentGatewayError();
                    if (e instanceof ErrorRecordsException) {
                        Map<String, String> exceptions = ((ErrorRecordsException) e).getExceptions();
                        paymentGatewayErrorList.add(paymentGatewayErrorMapper(row, paymentGatewayError, exceptions, paymentDetailsId));
                        errorCount = errorCount +1;
                    } else {
                        paymentGatewayErrorList.add(paymentGatewayErrorMapper(row, paymentGatewayError, null, paymentDetailsId));
                        errorCount = errorCount + 1;
                    }

                }
            }
            /** Adding entire records in error records if any one records gives  error **/
            if (errorCount >0L){
                paymentGatewayErrorRepository.saveAll(paymentGatewayErrorList);
                paymentDetailsRepository.updateErrorRecordCountByPaymentDetailsId((long) paymentGatewayErrorList.size(),paymentDetailsId);
            } else if (dulicateCount>0L) {
                paymentGatewayErrorList.stream().forEach(pd->pd.setUploadErrorType(UploadErrorType.DUPLICATE));
                paymentGatewayErrorRepository.saveAll(paymentGatewayErrorList);
                paymentDetailsRepository.updateDuplicateRecordCountByPaymentDetailsId((long) paymentGatewayErrorList.size(),paymentDetailsId);

            } else {
                paymentReconciliation(paymentGatewayList,paymentGatewayErrorList,paymentDetailsId,accountStatementUtrMap,paymentGatewayUtrMap,paymentDetails);
            }
            paymentDetailsRepository.updateStatusByPaymentDetailsId(JobStatus.COMPLETED,paymentDetailsId);
            for(PaymentGateway paymentGateway : paymentGatewayList) {
                producer.updatePortfolioCache(new UpdatePortfolioCacheInQueue(paymentGateway.getOriginalLender()));
            }
            reportsServiceUtils.updateDataInPaymentScheduleDetails(); //updating payment schedules based on payment history after reconciliation

        } catch (Exception e) {
            logger.error(e);
            paymentDetailsRepository.updateStatusByPaymentDetailsId(JobStatus.FAILED,paymentDetailsId);
            paymentGatewayRepository.deleteByPaymentDetailsId(paymentDetailsId);
        }
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_UPLOAD_PAYMENT_GATEWAY, ACTIVITY_COMMENT_UPLOAD_PAYMENT_GATEWAY, tokenResponse, String.valueOf(paymentDetailsId)));
    }

    public synchronized void paymentReconciliation(List<PaymentGateway> paymentGatewayList,List<PaymentGatewayError> paymentGatewayErrorList,
                                                   long paymentDetailsId, Map<String, BigDecimal> accountStatementUtrMap,Map<String, BigDecimal> paymentGatewayUtrMap,PaymentDetails paymentDetails) {
        logger.info("PaymentGatewayServiceUtils - Inside paymentReconciliation method");
        boolean sizesAreEqual = accountStatementUtrMap.size() == paymentGatewayUtrMap.size();
        List<PaymentRequest> paymentRequestList = new ArrayList<>();
        if (sizesAreEqual && isAmountMatched(accountStatementUtrMap,paymentGatewayUtrMap)){ /** Substracting amount from corresponding loans **/
            for (PaymentGateway paymentGateway: paymentGatewayList) {
                paymentRequestList.add(new PaymentRequest(paymentGateway.getOriginalLender(),paymentGateway.getLenderId(),paymentGateway.getAmountPaid(),paymentGateway.getSettlementUtr(),paymentGateway.getSettlementDate(),(long) TemplateType.PAYMENT_GATEWAY.value(),paymentDetails, PaymentType.PAYMENT_GATEWAY,null));
            }
                if(paymentServiceUtils.reconcilePayment(paymentRequestList,paymentGatewayUtrMap,PaymentStatus.PAYMENT_GATEWAY_MATCH)) {
                    paymentGatewayRepository.saveAll(paymentGatewayList);
                    paymentDetailsRepository.updateSuccessRecordsByPaymentDetailsId((long) paymentGatewayList.size(),paymentDetailsId);
                }else {
                    for (PaymentGatewayError paymentGatewayError:paymentGatewayErrorList) {
                        Map<String, String> exceptions = new LinkedHashMap<>();
                        exceptions.put(paymentGatewayError.getAmountPaid(),SETTLEMENT_UTR_MATCH_NOT_FOUND);
                        List<ErrorReasons> errorReasonsList = new ArrayList<>();
                        Optional.ofNullable(exceptions).ifPresent(exceptionMap ->
                                exceptionMap.forEach((columnName, reason) -> {
                                    ErrorReasons errorReasons = new ErrorReasons();
                                    errorReasons.setColumnName(columnName);
                                    errorReasons.setReason(reason);
                                    errorReasonsList.add(errorReasons);
                                })
                        );
                        paymentGatewayError.setErrorReasons(errorReasonsList);
                    }
                    paymentGatewayErrorRepository.saveAll(paymentGatewayErrorList);
                    paymentDetailsRepository.updateErrorRecordCountByPaymentDetailsId((long) paymentGatewayErrorList.size(),paymentDetailsId);
                }
        }else {
            for (PaymentGatewayError paymentGatewayError:paymentGatewayErrorList) {
                Map<String, String> exceptions = new LinkedHashMap<>();
                exceptions.put(paymentGatewayError.getAmountPaid(),TOTAL_AMOUNT_NOT_MATCHED);
                List<ErrorReasons> errorReasonsList = new ArrayList<>();
                Optional.ofNullable(exceptions).ifPresent(exceptionMap ->
                        exceptionMap.forEach((columnName, reason) -> {
                            ErrorReasons errorReasons = new ErrorReasons();
                            errorReasons.setColumnName(columnName);
                            errorReasons.setReason(reason);
                            errorReasonsList.add(errorReasons);
                        })
                );
                paymentGatewayError.setErrorReasons(errorReasonsList);
            }
            paymentGatewayErrorRepository.saveAll(paymentGatewayErrorList);
            paymentDetailsRepository.updateErrorRecordCountByPaymentDetailsId((long) paymentGatewayErrorList.size(),paymentDetailsId);
        }
    }

     boolean isAmountMatched( Map<String, BigDecimal> accountStatementUtrMap , Map<String, BigDecimal> paymentGatewayUtrMap ){
        logger.info("PaymentGatewayServiceUtils - Inside isAmountMatched method");

         if (!accountStatementUtrMap.keySet().equals(paymentGatewayUtrMap.keySet())) {
             return false;
         }

         // Check if the values for each key are equal, ignoring precision
         return accountStatementUtrMap.entrySet().stream().allMatch(entry -> {
             BigDecimal accountValue = entry.getValue();
             BigDecimal paymentValue = paymentGatewayUtrMap.get(entry.getKey());

             // Comparing values while ignoring precision
             return accountValue.stripTrailingZeros().equals(paymentValue.stripTrailingZeros());
         });

     }

    private ResponseEntity<List<Object>> paymentGatewaySetter(PaymentGatewayExcelMapper paymentGatewayExcelMapper, PaymentGateway paymentGateway, Long paymentDetailsId,Map<String, String> regexExceptions, Long userId) throws ErrorRecordsException {
        PaymentDetails paymentDetails= paymentDetailsRepository.findById(paymentDetailsId).get();
        paymentGateway.setUserId(userId);
        paymentGateway.setPaymentDetailsId(paymentDetailsId);
        String originalLenderName =  StringUtils.trimAllWhitespace(paymentGatewayExcelMapper.getBillerBillId());
        String portfolioName = originalLenderName.substring(0,originalLenderName.indexOf("-"));
        int loanIdIndex = originalLenderName.lastIndexOf("-");
        String lenderId = originalLenderName.substring(loanIdIndex + 1).trim();
        paymentGateway.setLenderId(originalLenderName.substring(loanIdIndex + 1).trim());
        if (Boolean.TRUE.equals(portLoanDetailsRepository.existsByPortfolioNameAndLenderId(portfolioName,lenderId))){
            paymentGateway.setOriginalLender(portfolioName);
        }else {
            String lenderCode = alternateLenderRepository.findLenderCodeByAlternateName(portfolioName);
            portfolioName = masterPortfolioRepository.findPortfolioNameByLenderCode(lenderCode);
            paymentGateway.setOriginalLender(portfolioName);
        }
       paymentGateway.setPlatformBillId(paymentGatewayExcelMapper.getPlatformBillId());
       paymentGateway.setBillerBillId(paymentGatewayExcelMapper.getBillerBillId());
       paymentGateway.setBillerId(paymentGatewayExcelMapper.getBillerId());
       paymentGateway.setBillerMcc(paymentGatewayExcelMapper.getBillerMcc());
       paymentGateway.setPlatformBillStatus(paymentGatewayExcelMapper.getPlatformBillStatus());
        paymentGateway.setAmountTotal(paymentGatewayExcelMapper.getAmountTotal());
        paymentGateway.setCampaignId(paymentGatewayExcelMapper.getCampaignId());
        paymentGateway.setTransactionNote(paymentGatewayExcelMapper.getTransactionNote());
        paymentGateway.setAmountPaid(paymentGatewayExcelMapper.getAmountPaid());
        paymentGateway.setPaymentInstrument(paymentGatewayExcelMapper.getPaymentInstrument());
        paymentGateway.setPaymentDate(paymentGatewayExcelMapper.getPaymentDate());
        paymentGateway.setPaymentReferenceId(paymentGatewayExcelMapper.getPaymentReferenceId());
        paymentGateway.setPaymentReceipt(paymentGatewayExcelMapper.getPaymentReceipt());
        paymentGateway.setPaymentNetwork(paymentGatewayExcelMapper.getPaymentNetwork());
        paymentGateway.setPayerVpa(paymentGatewayExcelMapper.getPayerVpa());
        paymentGateway.setBpcTotal(paymentGatewayExcelMapper.getBpcTotal());
        paymentGateway.setBpcPercentage(paymentGatewayExcelMapper.getBpcPercentage());
        paymentGateway.setBpcFlat(paymentGatewayExcelMapper.getBpcFlat());
        paymentGateway.setGstTotal(paymentGatewayExcelMapper.getGstTotal());
        paymentGateway.setGstPercentage(paymentGatewayExcelMapper.getGstPercentage());
        paymentGateway.setGstFlat(paymentGatewayExcelMapper.getGstFlat());
        paymentGateway.setSettlementDate(paymentGatewayExcelMapper.getSettlementDate());
        paymentGateway.setSettlementUtr(paymentGatewayExcelMapper.getSettlementUtr());
        paymentGateway.setPrimaryAccountNumber(paymentGatewayExcelMapper.getPrimaryAccountNumber());
        paymentGateway.setPrimaryAccountIfsc(paymentGatewayExcelMapper.getPrimaryAccountIfsc());
        paymentGateway.setPrimaryAccountName(paymentGatewayExcelMapper.getPrimaryAccountName());
        paymentGateway.setPrimaryAccountSettlementAmount(paymentGatewayExcelMapper.getPrimaryAccountSettlementAmount());
        paymentGateway.setTotalSettlementAmount(paymentGatewayExcelMapper.getTotalSettlementAmount());
        paymentGateway.setSplit(paymentGatewayExcelMapper.getSplit());
        paymentGateway.setSettlementSplit1Date(paymentGatewayExcelMapper.getSettlementSplit1Date());
        paymentGateway.setSettlementSplit1Utr(paymentGatewayExcelMapper.getSettlementSplit1Utr());
        paymentGateway.setSettlementSplit1Name(paymentGatewayExcelMapper.getSettlementSplit1Name());
        paymentGateway.setSettlementSplit1Id(paymentGatewayExcelMapper.getSettlementSplit1Id());
        paymentGateway.setSettlementSplit1Ifsc(paymentGatewayExcelMapper.getSettlementSplit1Ifsc());
        paymentGateway.setSettlementSplit1Amount(paymentGatewayExcelMapper.getSettlementSplit1Amount());

        paymentGateway.setSettlementSplit2Date(paymentGatewayExcelMapper.getSettlementSplit2Date());
        paymentGateway.setSettlementSplit2Utr(paymentGatewayExcelMapper.getSettlementSplit2Utr());
        paymentGateway.setSettlementSplit2Name(paymentGatewayExcelMapper.getSettlementSplit2Name());
        paymentGateway.setSettlementSplit2Id(paymentGatewayExcelMapper.getSettlementSplit2Id());
        paymentGateway.setSettlementSplit2Ifsc(paymentGatewayExcelMapper.getSettlementSplit2Ifsc());
        paymentGateway.setSettlementSplit2Amount(paymentGatewayExcelMapper.getSettlementSplit2Amount());

        paymentGateway.setSettlementSplit3Date(paymentGatewayExcelMapper.getSettlementSplit3Date());
        paymentGateway.setSettlementSplit3Utr(paymentGatewayExcelMapper.getSettlementSplit3Utr());
        paymentGateway.setSettlementSplit3Name(paymentGatewayExcelMapper.getSettlementSplit3Name());
        paymentGateway.setSettlementSplit3Id(paymentGatewayExcelMapper.getSettlementSplit3Id());
        paymentGateway.setSettlementSplit3Ifsc(paymentGatewayExcelMapper.getSettlementSplit3Ifsc());
        paymentGateway.setSettlementSplit3Amount(paymentGatewayExcelMapper.getSettlementSplit3Amount());
        paymentGateway.setPaymentStatus(PaymentStatus.NON_SUSPICIOUS);

        paymentGateway.setCreatedBy(paymentDetails.getCreatedBy());
        paymentGateway.setCreationDate(paymentDetails.getCreationDate());
        paymentGateway.setLastModifiedDate(paymentDetails.getLastModifiedDate());
        paymentGateway.setLastModifiedBy(paymentDetails.getLastModifiedBy());

        return ResponseEntity.ok().body(Arrays.asList(paymentGateway));
    }

    private PaymentGatewayError paymentGatewayErrorMapper(Row row, PaymentGatewayError paymentGatewayError, Map<String, String> exceptions, Long paymentDetailsId) {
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
        paymentGatewayError.setPaymentDetailsId(paymentDetailsId);
        paymentGatewayError.setPlatformBillId(row.getCell(0) == null || row.getCell(0).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(0))));
        paymentGatewayError.setBillerBillId(row.getCell(1) == null || row.getCell(1).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(1))));
        paymentGatewayError.setBillerId(row.getCell(2) == null || row.getCell(2).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(2))));
        paymentGatewayError.setBillerMcc(row.getCell(3) == null || row.getCell(3).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(3))));
        paymentGatewayError.setPlatformBillStatus(row.getCell(4) == null || row.getCell(4).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(4))));
        paymentGatewayError.setAmountTotal(row.getCell(5) == null || row.getCell(5).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(5))));
        paymentGatewayError.setCampaignId(row.getCell(6) == null || row.getCell(6).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(6))));
        paymentGatewayError.setTransactionNote(row.getCell(7) == null || row.getCell(7).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(7))));
        paymentGatewayError.setAmountPaid(row.getCell(8) == null || row.getCell(8).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(8))));
        paymentGatewayError.setPaymentInstrument(row.getCell(9) == null || row.getCell(9).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(9))));
        paymentGatewayError.setPaymentDate(row.getCell(10) == null || row.getCell(10).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(10))));
        paymentGatewayError.setPaymentReferenceId(row.getCell(11) == null || row.getCell(11).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(11))));
        paymentGatewayError.setPaymentReceipt(row.getCell(12) == null || row.getCell(12).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(12))));
        paymentGatewayError.setPaymentNetwork(row.getCell(13) == null || row.getCell(13).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(13))));
        paymentGatewayError.setPayerVpa(row.getCell(14) == null || row.getCell(14).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(14))));
        paymentGatewayError.setBpcTotal(row.getCell(15) == null || row.getCell(15).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(15))));
        paymentGatewayError.setBpcPercentage(row.getCell(16) == null || row.getCell(16).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(16))));
        paymentGatewayError.setBpcFlat(row.getCell(17) == null || row.getCell(17).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(17))));
        paymentGatewayError.setGstTotal(row.getCell(18) == null || row.getCell(18).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(18))));
        paymentGatewayError.setGstPercentage(row.getCell(19) == null || row.getCell(19).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(19))));
        paymentGatewayError.setGstFlat(row.getCell(20) == null || row.getCell(20).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(20))));
        paymentGatewayError.setSettlementDate(row.getCell(21) == null || row.getCell(21).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(21))));
        paymentGatewayError.setSettlementUtr(row.getCell(22) == null || row.getCell(22).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(22))));
        paymentGatewayError.setPrimaryAccountNumber(row.getCell(23) == null || row.getCell(23).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(23))));
        paymentGatewayError.setPrimaryAccountIfsc(row.getCell(24) == null || row.getCell(24).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(24))));
        paymentGatewayError.setPrimaryAccountName(row.getCell(25) == null || row.getCell(25).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(25))));
        paymentGatewayError.setPrimaryAccountSettlementAmount(row.getCell(26) == null || row.getCell(26).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(26))));
        paymentGatewayError.setTotalSettlementAmount(row.getCell(27) == null || row.getCell(27).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(27))));
        paymentGatewayError.setSplit(row.getCell(28) == null || row.getCell(28).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(28))));
        paymentGatewayError.setSettlementSplit1Date(row.getCell(29) == null || row.getCell(29).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(29))));
        paymentGatewayError.setSettlementSplit1Utr(row.getCell(30) == null || row.getCell(30).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(30))));
        paymentGatewayError.setSettlementSplit1Name(row.getCell(31) == null || row.getCell(31).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(31))));
        paymentGatewayError.setSettlementSplit1Id(row.getCell(32) == null || row.getCell(32).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(32))));
        paymentGatewayError.setSettlementSplit1Ifsc(row.getCell(33) == null || row.getCell(33).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(33))));
        paymentGatewayError.setSettlementSplit1Amount(row.getCell(34) == null || row.getCell(34).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(34))));
        paymentGatewayError.setSettlementSplit2Date(row.getCell(35) == null || row.getCell(35).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(35))));
        paymentGatewayError.setSettlementSplit2Utr(row.getCell(36) == null || row.getCell(36).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(36))));
        paymentGatewayError.setSettlementSplit2Name(row.getCell(37) == null || row.getCell(37).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(37))));
        paymentGatewayError.setSettlementSplit2Id(row.getCell(38) == null || row.getCell(38).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(38))));
        paymentGatewayError.setSettlementSplit2Ifsc(row.getCell(39) == null || row.getCell(39).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(39))));
        paymentGatewayError.setSettlementSplit2Amount(row.getCell(40) == null || row.getCell(40).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(40))));
        paymentGatewayError.setSettlementSplit3Date(row.getCell(41) == null || row.getCell(41).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(41))));
        paymentGatewayError.setSettlementSplit3Utr(row.getCell(42) == null || row.getCell(42).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(42))));
        paymentGatewayError.setSettlementSplit3Name(row.getCell(43) == null || row.getCell(43).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(43))));
        paymentGatewayError.setSettlementSplit3Id(row.getCell(44) == null || row.getCell(44).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(44))));
        paymentGatewayError.setSettlementSplit3Ifsc(row.getCell(45) == null || row.getCell(45).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(45))));
        paymentGatewayError.setSettlementSplit3Amount(row.getCell(46) == null || row.getCell(46).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(46))));
        paymentGatewayError.setErrorReasons(errorReasonsList);
        return paymentGatewayError;
    }
    private void paymentGatwayMapperSetter(Row row, PaymentGatewayExcelMapper paymentGatewayExcelMapper){
        paymentGatewayExcelMapper.setPlatformBillId(row.getCell(0));
        paymentGatewayExcelMapper.setBillerBillId(row.getCell(1));
        paymentGatewayExcelMapper.setBillerId(row.getCell(2));
        paymentGatewayExcelMapper.setBillerMcc(row.getCell(3));
        paymentGatewayExcelMapper.setPlatformBillStatus(row.getCell(4));
        paymentGatewayExcelMapper.setAmountTotal(row.getCell(5));
        paymentGatewayExcelMapper.setCampaignId(row.getCell(6));
        paymentGatewayExcelMapper.setTransactionNote(row.getCell(7));
        paymentGatewayExcelMapper.setAmountPaid(row.getCell(8));
        paymentGatewayExcelMapper.setPaymentInstrument(row.getCell(9));
        paymentGatewayExcelMapper.setPaymentDate(row.getCell(10));

        paymentGatewayExcelMapper.setPaymentReferenceId(row.getCell(11));
        paymentGatewayExcelMapper.setPaymentReceipt(row.getCell(12));
        paymentGatewayExcelMapper.setPaymentNetwork(row.getCell(13));
        paymentGatewayExcelMapper.setPayerVpa(row.getCell(14));

        paymentGatewayExcelMapper.setBpcTotal(row.getCell(15));
        paymentGatewayExcelMapper.setBpcPercentage(row.getCell(16));
        paymentGatewayExcelMapper.setBpcFlat(row.getCell(17));

        paymentGatewayExcelMapper.setGstTotal(row.getCell(18));
        paymentGatewayExcelMapper.setGstPercentage(row.getCell(19));
        paymentGatewayExcelMapper.setGstFlat(row.getCell(20));

        paymentGatewayExcelMapper.setSettlementDate(row.getCell(21));
        paymentGatewayExcelMapper.setSettlementUtr(row.getCell(22));
        paymentGatewayExcelMapper.setPrimaryAccountNumber(row.getCell(23));
        paymentGatewayExcelMapper.setPrimaryAccountIfsc(row.getCell(24));
        paymentGatewayExcelMapper.setPrimaryAccountName(row.getCell(25));
        paymentGatewayExcelMapper.setPrimaryAccountSettlementAmount(row.getCell(26));
        paymentGatewayExcelMapper.setTotalSettlementAmount(row.getCell(27));
        paymentGatewayExcelMapper.setSplit(row.getCell(28));

        paymentGatewayExcelMapper.setSettlementSplit1Date(row.getCell(29));
        paymentGatewayExcelMapper.setSettlementSplit1Utr(row.getCell(30));

        paymentGatewayExcelMapper.setSettlementSplit1Name(row.getCell(31));
        paymentGatewayExcelMapper.setSettlementSplit1Id(row.getCell(32));
        paymentGatewayExcelMapper.setSettlementSplit1Ifsc(row.getCell(33));
        paymentGatewayExcelMapper.setSettlementSplit1Amount(row.getCell(34));

        paymentGatewayExcelMapper.setSettlementSplit2Date(row.getCell(35));
        paymentGatewayExcelMapper.setSettlementSplit2Utr(row.getCell(36));
        paymentGatewayExcelMapper.setSettlementSplit2Name(row.getCell(37));
        paymentGatewayExcelMapper.setSettlementSplit2Id(row.getCell(38));
        paymentGatewayExcelMapper.setSettlementSplit2Ifsc(row.getCell(39));
        paymentGatewayExcelMapper.setSettlementSplit2Amount(row.getCell(40));

        paymentGatewayExcelMapper.setSettlementSplit3Date(row.getCell(41));
        paymentGatewayExcelMapper.setSettlementSplit3Utr(row.getCell(42));
        paymentGatewayExcelMapper.setSettlementSplit3Name(row.getCell(43));
        paymentGatewayExcelMapper.setSettlementSplit3Id(row.getCell(44));
        paymentGatewayExcelMapper.setSettlementSplit3Ifsc(row.getCell(45));
        paymentGatewayExcelMapper.setSettlementSplit3Amount(row.getCell(46));

    }
}
