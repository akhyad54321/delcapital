package com.del.app.service.serviceImpl.utils;

import com.del.app.dto.ActivityTrackerDTO;
import com.del.app.entity.*;
import com.del.app.enums.JobStatus;
import com.del.app.enums.UploadErrorType;
import com.del.app.exception.ErrorRecordsException;
import com.del.app.exception.NotFoundException;
import com.del.app.properties.DocumentPath;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.BankRepository;
import com.del.app.repository.PaymentAccountStatementErrorRepository;
import com.del.app.repository.PaymentAccountStatementRepository;
import com.del.app.repository.PaymentDetailsRepository;
import com.del.app.response.TokenResponse;
import com.del.app.service.serviceImpl.utils.async.AccountStatementExcelMapper;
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
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.del.app.constants.ActivityMsgConstants.ACTIVITY_COMMENT_UPLOAD_ACCOUNT_STATEMENT;
import static com.del.app.constants.ActivityMsgConstants.ACTIVITY_UPLOAD_ACCOUNT_STATEMENT;
import static com.del.app.constants.ErrorMsgConstants.PAYMENT_DETAILS_NOT_FOUND;
import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.ValidationConstants.ISO_DATE_FORMAT;
import static com.del.app.utils.CommonUtils.formatDateField;
import static com.del.app.utils.CommonUtils.validateFields;
import static com.del.app.utils.ExcelUtils.*;

@Component
public class PaymentAccountStatementServiceUtils {

    private static final Logger logger = LogManager.getLogger(PaymentAccountStatementServiceUtils.class);

    @Autowired
    private DocumentPath documentPath;
    @Autowired
    private PaymentDetailsRepository paymentDetailsRepository;
    @Autowired
    private PaymentAccountStatementRepository paymentAccountStatementRepository;
    @Autowired
    private PaymentAccountStatementErrorRepository paymentAccountStatementErrorRepository;
    @Autowired
    private BankRepository bankRepository;
    @Autowired
    JMSProducer producer;

    @Async(value = "asyncTaskExecutor")
    public void uploadAccountStatement(Long paymentDetailsId, TokenResponse tokenResponse) {
        logger.info("PaymentAccountStatementServiceUtils - Inside uploadAccountStatement method");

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
                    AccountStatementExcelMapper accountStatementExcelMapper = new AccountStatementExcelMapper();
                    AccountStatementMapperSetter(row,accountStatementExcelMapper);

                    if (!accountStatementExcelMapper.getExceptions().isEmpty())
                        throw new ErrorRecordsException(accountStatementExcelMapper.getExceptions());

                    if (duplicateChequeOrReferenceNumber.contains(accountStatementExcelMapper.getChequeOrReferenceNumber()) || Boolean.TRUE.equals(paymentAccountStatementRepository.existsByChequeOrReferenceNumber(accountStatementExcelMapper.getChequeOrReferenceNumber()))){
                        PaymentAccountStatementError paymentAccountStatementError = new PaymentAccountStatementError();
                        checkDuplicateChequeOrReferenceNumber(paymentDetailsId,paymentAccountStatementError,row,paymentDetails.getBankId());
                        continue;
                    }

                    PaymentAccountStatement paymentAccountStatement = new PaymentAccountStatement();
                    List<Object> paymentObjects = paymentAccountStatementSetter(accountStatementExcelMapper, paymentAccountStatement, paymentDetailsId, tokenResponse.getUserId()).getBody();
                    paymentAccountStatement = (PaymentAccountStatement) paymentObjects.get(0);
                    paymentAccountStatement.setBank(bankRepository.findById(paymentDetails.getBankId()).get());
                    paymentAccountStatementRepository.save(paymentAccountStatement);


                    ++noOfSuccessAccounts;
                } catch (Exception e) {
                    logger.error(e);
                    errorAccountCount++;
                    paymentDetailsRepository.updateErrorRecordByPaymentDetailsId(paymentDetailsId);
                    PaymentAccountStatementError paymentAccountStatementError = new PaymentAccountStatementError();
                    if (e instanceof ErrorRecordsException) {
                        Map<String, String> exceptions = ((ErrorRecordsException) e).getExceptions();
                        paymentAccountStatementError = insertIntoPaymentAccountStatementError(row, paymentAccountStatementError, exceptions, paymentDetailsId,paymentDetails.getBankId());
                    } else
                        paymentAccountStatementError = insertIntoPaymentAccountStatementError(row, paymentAccountStatementError, null, paymentDetailsId,paymentDetails.getBankId());

                    paymentAccountStatementErrorRepository.save(paymentAccountStatementError);
                }

            }
            paymentDetailsRepository.updateStatusByPaymentDetailsId(JobStatus.COMPLETED,paymentDetailsId);
            paymentDetailsRepository.updateNoOfSuccessRecords(paymentDetails.getId(), noOfSuccessAccounts);
        } catch (Exception e) {
            logger.error(e);
            paymentAccountStatementRepository.deleteByPaymentDetailsId(paymentDetailsId);
            paymentDetailsRepository.updateStatusByPaymentDetailsId(JobStatus.FAILED,paymentDetailsId);
        }

        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_UPLOAD_ACCOUNT_STATEMENT, ACTIVITY_COMMENT_UPLOAD_ACCOUNT_STATEMENT, tokenResponse, String.valueOf(paymentDetailsId)));
    }

    private void AccountStatementMapperSetter(Row row, AccountStatementExcelMapper accountStatementExcelMapper){
        accountStatementExcelMapper.setDate(row.getCell(0));
        accountStatementExcelMapper.setNarration(row.getCell(1));
        accountStatementExcelMapper.setChequeOrReferenceNumber(row.getCell(2));
        accountStatementExcelMapper.setValueDate(row.getCell(3));
        accountStatementExcelMapper.setDepositAmount(row.getCell(4));
    }
    private ResponseEntity<List<Object>> paymentAccountStatementSetter(AccountStatementExcelMapper accountStatementExcelMapper, PaymentAccountStatement paymentAccountStatement, Long paymentDetailsId, Long userId) {
        DataFormatter dataFormatter = new DataFormatter();
        PaymentDetails paymentDetails= paymentDetailsRepository.findById(paymentDetailsId).get();
        paymentAccountStatement.setDate(accountStatementExcelMapper.getDate());
        paymentAccountStatement.setNarration(accountStatementExcelMapper.getNarration());
        paymentAccountStatement.setChequeOrReferenceNumber(accountStatementExcelMapper.getChequeOrReferenceNumber());
        paymentAccountStatement.setValueDate(accountStatementExcelMapper.getValueDate());
        paymentAccountStatement.setDepositAmount(accountStatementExcelMapper.getDepositAmount());
        paymentAccountStatement.setPaymentDetailsId(paymentDetailsId);
        paymentAccountStatement.setUserId(userId);
        paymentAccountStatement.setCreatedBy(paymentDetails.getCreatedBy());
        paymentAccountStatement.setCreationDate(paymentDetails.getCreationDate());
        paymentAccountStatement.setLastModifiedDate(paymentDetails.getLastModifiedDate());
        paymentAccountStatement.setLastModifiedBy(paymentDetails.getLastModifiedBy());

        return ResponseEntity.ok().body(Arrays.asList(paymentAccountStatement));

    }

    private PaymentAccountStatementError insertIntoPaymentAccountStatementError(Row row, PaymentAccountStatementError paymentAccountStatementError, Map<String, String> exceptions, Long paymentDetailsId,String bankId) {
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
        paymentAccountStatementError.setPaymentDetailsId(paymentDetailsId);
        paymentAccountStatementError.setDate(row.getCell(0) == null || row.getCell(0).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(0))));
        paymentAccountStatementError.setNarration(row.getCell(1) == null || row.getCell(1).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(1))));
        paymentAccountStatementError.setChequeOrReferenceNumber(row.getCell(2) == null || row.getCell(2).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(2))));
        paymentAccountStatementError.setValueDate(row.getCell(3) == null || row.getCell(3).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(3))));
        paymentAccountStatementError.setDepositAmount(row.getCell(4) == null || row.getCell(4).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(4))));
        paymentAccountStatementError.setErrorReasons(errorReasonsList);
        paymentAccountStatementError.setBankId(bankId);
        return paymentAccountStatementError;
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
                    exceptions.put(DATE, INVALID_DATE_FORMAT);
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
            exceptions.put(NARRATION, NARRATION_MUST_BE_OF_ASCII_CHAR);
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
                    exceptions.put(DATE, INVALID_DATE_FORMAT);
                }
            }
        }
        if (Boolean.TRUE.equals(emptyOrNullNumericCell(row, 4))) {
            exceptions.put(DEPOSIT_AMOUNT, EMPTY_DEPOSIT_AMOUNT);
        } else if (Boolean.TRUE.equals(numericCellType(row, 4))) {
            exceptions.put(DEPOSIT_AMOUNT, INVALID_DEPOSIT_AMOUNT_TYPE);
        } else if (BigDecimal.valueOf(row.getCell(4).getNumericCellValue()).compareTo(BigDecimal.ZERO) <= 0) {
            exceptions.put(DEPOSIT_AMOUNT, DEPOSIT_AMOUNT_LESS_THAN_0);
        } else if (!validateFields(convertIntoString(row, 4), DECIMAL_REGEX_LESS_THAN_TEN)) {
            exceptions.put(DEPOSIT_AMOUNT, DEPOSIT_AMOUNT_LESS_THAN_10_DIGITS);
        }

        if (!exceptions.isEmpty()) {
            throw new ErrorRecordsException(exceptions);
        }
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
    private void checkDuplicateChequeOrReferenceNumber(Long paymentDetailsId, PaymentAccountStatementError paymentAccountStatementError, Row row, String bankId){

        paymentDetailsRepository.updateDuplicateRecordByPaymentDetailsId(paymentDetailsId);
        Map<String, String> exceptions = new LinkedHashMap<>();
        exceptions.put(row.getCell(2).toString(),CHEQUE_OR_REFERENCE_NUMBER_ALREADY_EXISTS);
        paymentAccountStatementError.setUploadErrorType(UploadErrorType.DUPLICATE);
        paymentAccountStatementError = insertIntoPaymentAccountStatementError(row,paymentAccountStatementError,exceptions,paymentDetailsId,bankId);
        paymentAccountStatementErrorRepository.save(paymentAccountStatementError);
    }
}
