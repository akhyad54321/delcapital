package com.del.app.service.serviceImpl.utils;

import com.del.app.dto.ActivityTrackerDTO;
import com.del.app.entity.*;
import com.del.app.enums.JobStatus;
import com.del.app.enums.PaymentStatus;
import com.del.app.enums.TemplateType;
import com.del.app.enums.UploadErrorType;
import com.del.app.exception.ErrorRecordsException;
import com.del.app.exception.NotFoundException;
import com.del.app.properties.DocumentPath;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.*;
import com.del.app.response.TokenResponse;
import com.del.app.service.serviceImpl.utils.async.PaymentDirectTransferExcelMapper;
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
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.del.app.constants.ActivityMsgConstants.ACTIVITY_COMMENT_DIRECT_TRANSFER;
import static com.del.app.constants.ActivityMsgConstants.ACTIVITY_UPLOAD_DIRECT_TRANSFER;
import static com.del.app.constants.ErrorMsgConstants.PAYMENT_DETAILS_NOT_FOUND;
import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.ValidationConstants.ISO_DATE_FORMAT;
import static com.del.app.utils.CommonUtils.formatDateField;
import static com.del.app.utils.CommonUtils.validateFields;
import static com.del.app.utils.ExcelUtils.*;

@Component
public class PaymentDirectTransferServiceUtils {

    private static final Logger logger = LogManager.getLogger(PaymentDirectTransferServiceUtils.class);

    @Autowired
    PaymentDirectTransferRepository paymentDirectTransferRepository;
    @Autowired
    PaymentDirectTransferErrorRepository paymentDirectTransferErrorRepository;
    @Autowired
    PortJobDetailsRepository portJobDetailsRepository;
    @Autowired
    PaymentDetailsRepository paymentDetailsRepository;
    @Autowired
    private DocumentPath documentPath;
    @Autowired
    SuspenseEntriesRepository suspenseEntriesRepository;
    @Autowired
    PortLoanDetailsRepository portLoanDetailsRepository;
    @Autowired
    MasterPortfolioRepository masterPortfolioRepository;
    @Autowired
    AlternateLenderRepository alternateLenderRepository;
    @Autowired
    JMSProducer producer;

    @Async(value = "asyncTaskExecutor")
    public void uploadDirectTransfer(Long paymentDetailsId, TokenResponse tokenResponse) {
        logger.info("PaymentDirectTransferServiceUtils - Inside uploadDirectTransfer method");

        long start = System.currentTimeMillis();
        Long noOfSuccessAccounts = 0L;
        Long errorAccountCount = 0L;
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


            Set duplicateChequeOrReferenceNumber = getDuplicateChequeOrReferenceNumber(sheet);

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
                    PaymentDirectTransferExcelMapper paymentDirectTransferExcelMapper = new PaymentDirectTransferExcelMapper();
                    DirectTransferMapperSetter(row, paymentDirectTransferExcelMapper);
                    if (!paymentDirectTransferExcelMapper.getExceptions().isEmpty())
                        throw new ErrorRecordsException(paymentDirectTransferExcelMapper.getExceptions());


                    if (duplicateChequeOrReferenceNumber.contains(paymentDirectTransferExcelMapper.getChequeOrReferenceNumber()) || paymentDirectTransferRepository.existsByChequeOrReferenceNumber(convertIntoString(row,2))) {
                        PaymentDirectTransferError paymentDirectTransferError= new PaymentDirectTransferError();
                        checkDuplicateChequeOrReferenceNumber(paymentDetailsId, paymentDirectTransferError,row );
                        continue;
                    }
                    PaymentDirectTransfer paymentDirectTransfer = new PaymentDirectTransfer();
                    Map<String, String> regexExceptions = new LinkedHashMap<>();
                    List<Object> paymentObjects = paymentDirectTransferSetter(paymentDirectTransferExcelMapper, paymentDirectTransfer,regexExceptions, paymentDetailsId, tokenResponse.getUserId()).getBody();
                    paymentDirectTransfer = (PaymentDirectTransfer) paymentObjects.get(0);
                    paymentDirectTransferRepository.save(paymentDirectTransfer);
                    if (paymentDirectTransfer.getPaymentStatus().equals(PaymentStatus.SUSPICIOUS)) {
                        SuspenseEntries suspenseEntries = new SuspenseEntries();
                        suspenseEntries.setAmountPaid(paymentDirectTransfer.getDepositAmount());
                        suspenseEntries.setOriginalLender(paymentDirectTransfer.getOriginalLender());
                        suspenseEntries.setLenderId(paymentDirectTransfer.getLenderId());
                        suspenseEntries.setPortfolioNumber(null);
                        suspenseEntries.setPaymentDate(paymentDirectTransfer.getValueDate());
                        suspenseEntries.setPaymentReferenceId(paymentDirectTransfer.getChequeOrReferenceNumber());
                        suspenseEntries.setPaymentTemplateId(paymentDirectTransfer.getId());
                        suspenseEntries.setTemplateId((long) TemplateType.PAYMENT_DIRECT_TRANSFER.value());
                        suspenseEntries.setCreatedBy(paymentDetails.getCreatedBy());
                        suspenseEntries.setCreationDate(paymentDetails.getCreationDate());
                        suspenseEntries.setLastModifiedDate(paymentDetails.getLastModifiedDate());
                        suspenseEntries.setLastModifiedBy(paymentDetails.getLastModifiedBy());
                        suspenseEntriesRepository.save(suspenseEntries);
                        paymentDetailsRepository.updateSuspenseRecordByPaymentDetailsId(paymentDetailsId);

                    }
                    ++noOfSuccessAccounts;

                } catch (Exception e) {
                    logger.error(e);
                    errorAccountCount++;
                    paymentDetailsRepository.updateErrorRecordByPaymentDetailsId(paymentDetailsId);
                    PaymentDirectTransferError paymentDirectTransferError = new PaymentDirectTransferError();
                    if (e instanceof ErrorRecordsException) {
                        Map<String, String> exceptions = ((ErrorRecordsException) e).getExceptions();
                        paymentDirectTransferError = insertIntoPaymentDirectTransferError(row, paymentDirectTransferError, exceptions, paymentDetailsId);
                    } else
                        paymentDirectTransferError = insertIntoPaymentDirectTransferError(row, paymentDirectTransferError, null, paymentDetailsId);

                    paymentDirectTransferErrorRepository.save(paymentDirectTransferError);
                }
            }
            paymentDetailsRepository.updateStatusByPaymentDetailsId(JobStatus.COMPLETED,paymentDetailsId);
            paymentDetailsRepository.updateNoOfSuccessRecords(paymentDetails.getId(), noOfSuccessAccounts);
        } catch (Exception e) {
            logger.error(e);
            paymentDirectTransferRepository.deleteByPaymentDetailsId(paymentDetailsId);
            paymentDetailsRepository.updateStatusByPaymentDetailsId(JobStatus.FAILED,paymentDetailsId);
        }

        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_UPLOAD_DIRECT_TRANSFER, ACTIVITY_COMMENT_DIRECT_TRANSFER, tokenResponse, String.valueOf(paymentDetailsId)));
    }

    private void DirectTransferMapperSetter(Row row, PaymentDirectTransferExcelMapper paymentDirectTransferExcelMapper){
        paymentDirectTransferExcelMapper.setNarration(row.getCell(1));
        paymentDirectTransferExcelMapper.setChequeOrReferenceNumber(row.getCell(2));
        paymentDirectTransferExcelMapper.setValueDate(row.getCell(3));
        paymentDirectTransferExcelMapper.setDepositAmount(row.getCell(4));
        paymentDirectTransferExcelMapper.setOriginalLender(row.getCell(5));
        paymentDirectTransferExcelMapper.setLenderId(row.getCell(6));

    }
    private Set getDuplicateChequeOrReferenceNumber(Sheet sheet) {
        Set<String> chequeOrReferenceNumberColumn = new HashSet<>();
        Set<String> duplicatechequeOrReferenceNumber = new HashSet<>();

        Iterator<Row> rowIterator = sheet.rowIterator();
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            if (row.getRowNum() == 0)
                continue;
            Cell cell = row.getCell(2, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            String cellValue =convertIntoString(row,2);
           // String cellValue = cell.getStringCellValue();

            if (!chequeOrReferenceNumberColumn.add(cellValue)) {
                duplicatechequeOrReferenceNumber.add(cellValue);
            }
        }
        return duplicatechequeOrReferenceNumber;
    }

    private void validateMandatoryColumns(Row row) throws ErrorRecordsException {
        Map<String, String> exceptions = new HashMap<>();
        if (Boolean.TRUE.equals(emptyOrNullNumericCell(row, 0))) {
            exceptions.put(DATE, EMPTY_DATE);
        } else {
            if (row.getCell(0).getCellType() != CellType.NUMERIC) {
                exceptions.put(DATE, INVALID_DATE_TYPE);
            } else {
                try {
                    if (!validateFields(formatDateField(row.getCell(0)), DATE_FORMAT_REGEX))
                        throw new Exception();
                } catch (Exception e) {
                    exceptions.put(DATE_OF_LAST_PAYMENT, INVALID_DATE_FORMAT);
                }
            }
        }
        if (Boolean.TRUE.equals(emptyOrNullStringCell(row, 1))) {
            exceptions.put(NARRATION, EMPTY_NARRATION);
        } else if (Boolean.TRUE.equals(stringCellType(row, 1))) {
            exceptions.put(NARRATION, INVALID_NARRATION_TYPE);
        }else if (!validateFields(convertIntoString(row, 1), ASCII_CHAR_REGEX)) {
            exceptions.put(NARRATION, NARRATION_MUST_BE_OF_ASCII_CHAR);
        }
        if (Boolean.TRUE.equals(emptyOrNullStringCell(row, 2))) {
            exceptions.put(CHEQUE_OR_REFERENCE_NUMBER, EMPTY_CHEQUE_OR_REFERENCE_NUMBER);
        } else if (Boolean.TRUE.equals(stringCellType(row, 2))) {
            exceptions.put(CHEQUE_OR_REFERENCE_NUMBER, INVALID_CHEQUE_OR_REFERENCE_NUMBER_TYPE);
        }else if (!validateFields(convertIntoString(row, 2), ASCII_CHAR_REGEX)) {
            exceptions.put(CHEQUE_OR_REFERENCE_NUMBER, CHEQUE_OR_REFERENCE_NUMBER_MUST_BE_OF_ASCII_CHAR);
        }
        if (Boolean.TRUE.equals(emptyOrNullNumericCell(row, 3))) {
            exceptions.put(VALUE_DATE, EMPTY_VALUE_DATE);
        } else {
            if (row.getCell(3).getCellType() != CellType.NUMERIC) {
                exceptions.put(VALUE_DATE, INVALID_VALUE_DATE_TYPE);
            } else {
                try {
                    if (!validateFields(formatDateField(row.getCell(3)), DATE_FORMAT_REGEX))
                        throw new Exception();
                } catch (Exception e) {
                    exceptions.put(VALUE_DATE, INVALID_VALUE_DATE_FORMAT);
                }
            }
        }
        if (Boolean.TRUE.equals(emptyOrNullNumericCell(row, 4))) {
            exceptions.put(DEPOSIT_AMOUNT, EMPTY_DEPOSIT_AMOUNT);
        } else if (Boolean.TRUE.equals(numericCellType(row, 4))) {
            exceptions.put(DEPOSIT_AMOUNT, INVALID_DEPOSIT_AMOUNT_TYPE);
        }  else if (!validateFields(convertIntoString(row, 4), DECIMAL_REGEX)) {
            exceptions.put(DEPOSIT_AMOUNT, INVALID_DEPOSIT_AMOUNT_TYPE);
        }
        if (!exceptions.isEmpty()) {
            throw new ErrorRecordsException(exceptions);
        }
    }

    private PaymentDirectTransferError insertIntoPaymentDirectTransferError(Row row, PaymentDirectTransferError paymentDirectTransferError, Map<String, String> exceptions, Long paymentDetailsId) {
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
        paymentDirectTransferError.setPaymentDetailsId(paymentDetailsId);
        paymentDirectTransferError.setDate(row.getCell(0) == null || row.getCell(0).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(0))));
        paymentDirectTransferError.setNarration(row.getCell(1) == null || row.getCell(1).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(1))));
        paymentDirectTransferError.setChequeReferenceNumber(row.getCell(2) == null || row.getCell(2).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(2))));
        paymentDirectTransferError.setValueDate(row.getCell(3) == null || row.getCell(3).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(3))));
        paymentDirectTransferError.setDepositAmount(row.getCell(4) == null || row.getCell(4).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(4))));
        paymentDirectTransferError.setOriginalLender(row.getCell(5) == null || row.getCell(5).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(5))));
        paymentDirectTransferError.setLenderId(row.getCell(6) == null || row.getCell(6).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(6))));
        paymentDirectTransferError.setErrorReasons(errorReasonsList);
        return paymentDirectTransferError;
    }

    private ResponseEntity<List<Object>> paymentDirectTransferSetter(PaymentDirectTransferExcelMapper paymentDirectTransferExcelMapper, PaymentDirectTransfer paymentDirectTransfer, Map<String, String> regexExceptions, Long paymentDetailsId, Long userId) {
        DataFormatter dataFormatter = new DataFormatter();
        PaymentDetails paymentDetails= paymentDetailsRepository.findById(paymentDetailsId).get();
        paymentDirectTransfer.setUserId(userId);
        paymentDirectTransfer.setPaymentDetailsId(paymentDetailsId);
        paymentDirectTransfer.setNarration(paymentDirectTransferExcelMapper.getNarration());
        paymentDirectTransfer.setChequeOrReferenceNumber(paymentDirectTransferExcelMapper.getChequeOrReferenceNumber());
        paymentDirectTransfer.setValueDate(paymentDirectTransferExcelMapper.getValueDate());
        paymentDirectTransfer.setDepositAmount(paymentDirectTransferExcelMapper.getDepositAmount());
        paymentDirectTransfer.setOriginalLender(paymentDirectTransferExcelMapper.getOriginalLender());
        paymentDirectTransfer.setLenderId(paymentDirectTransferExcelMapper.getLenderId());
       paymentDirectTransfer.setCreatedBy(paymentDetails.getCreatedBy());
       paymentDirectTransfer.setCreationDate(paymentDetails.getCreationDate());
       paymentDirectTransfer.setLastModifiedDate(paymentDetails.getLastModifiedDate());
       paymentDirectTransfer.setLastModifiedBy(paymentDetails.getLastModifiedBy());

        if (paymentDirectTransfer.getOriginalLender() == null || paymentDirectTransfer.getLenderId() == null) {
            paymentDirectTransfer.setPaymentStatus(PaymentStatus.SUSPICIOUS);
        } else if (Boolean.TRUE.equals(portLoanDetailsRepository.existsByPortfolioNameAndLenderId(paymentDirectTransfer.getOriginalLender(), paymentDirectTransfer.getLenderId()))) {
            paymentDirectTransfer.setPaymentStatus(PaymentStatus.NON_SUSPICIOUS);
        } else if (Boolean.TRUE.equals(alternateLenderRepository.existsByAlternateNameAndIsDeleted(paymentDirectTransfer.getOriginalLender(),Boolean.TRUE))) {
            String lenderCode = alternateLenderRepository.findLenderCodeByAlternateName(paymentDirectTransfer.getOriginalLender());
            Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByLenderIdAndLenderCode(paymentDirectTransfer.getLenderId(), lenderCode);
            if (optionalPortLoanDetails.isEmpty())
                paymentDirectTransfer.setPaymentStatus(PaymentStatus.SUSPICIOUS);
        } else {
            paymentDirectTransfer.setPaymentStatus(PaymentStatus.SUSPICIOUS);
        }
        return ResponseEntity.ok().body(Arrays.asList(paymentDirectTransfer));
    }


    private String convertIntoString(Row row, Integer columnIndex) {
        Cell cell = row.getCell(columnIndex);
        String cellValue = null;

        if (cell != null) {
            CellType cellType = cell.getCellType();
            switch (cellType) {
                case STRING:
                    cellValue = cell.getStringCellValue();
                    break;
                case NUMERIC:
                    if (DateUtil.isCellDateFormatted(cell)) {
                        cellValue = new SimpleDateFormat(ISO_DATE_FORMAT).format(cell.getDateCellValue());
                    } else {
                        double numericValue = cell.getNumericCellValue();
                        cellValue = new DecimalFormat("#.##").format(numericValue);
                    }
                    break;
                default:
                    break;
            }
        }
        return cellValue;
    }

    private void checkDuplicateChequeOrReferenceNumber(Long paymentDetailsId, PaymentDirectTransferError paymentDirectTransferError, Row row){
        paymentDetailsRepository.updateDuplicateRecordByPaymentDetailsId(paymentDetailsId);
        Map<String, String> exceptions = new LinkedHashMap<>();
        exceptions.put(row.getCell(2).toString(),CHEQUE_OR_REFERENCE_NUMBER_ALREADY_EXISTS);
        paymentDirectTransferError=insertIntoPaymentDirectTransferError(row,paymentDirectTransferError,exceptions,paymentDetailsId);
        paymentDirectTransferError.setUploadErrorType(UploadErrorType.DUPLICATE);
        paymentDirectTransferErrorRepository.save(paymentDirectTransferError);
    }
}