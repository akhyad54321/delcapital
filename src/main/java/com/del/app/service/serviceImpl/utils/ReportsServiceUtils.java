package com.del.app.service.serviceImpl.utils;

import com.del.app.entity.*;
import com.del.app.enums.*;
import com.del.app.enums.Gender;
import com.del.app.exception.InternalServerException;
import com.del.app.exception.NotFoundException;
import com.del.app.properties.DocumentPath;
import com.del.app.repository.*;
import com.del.app.response.ReportsResponse;
import com.del.app.response.TemplateDownloadResponse;
import com.del.app.response.TokenResponse;
import com.del.app.service.ILoanService;
import com.del.app.service.servicemapper.IPaymentHistoryAmountMapper;
import com.del.app.utils.CommonUtils;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ErrorMsgConstants.ERROR_EMPTY_LIST;
import static com.del.app.constants.ExcelMsgConstants.*;

@Component
public class ReportsServiceUtils {

    private static final Logger logger = LogManager.getLogger(ReportsServiceUtils.class);

    @Autowired
    private PortLoanDetailsRepository portLoanDetailsRepository;
    @Autowired
    private PaymentHistoryRepository paymentHistoryRepository;
    @Autowired
    private PortLoanDetailsInfoRepository portLoanDetailsInfoRepository;
    @Autowired
    private SuspenseEntryHistoryRepository suspenseEntryHistoryRepository;
    @Autowired
    AlternateLenderRepository alternateLenderRepository;
    @Autowired
    TaskRequestRepository taskRequestRepository;
    @Autowired
    LoanSettlementRepository loanSettlementRepository;
    @Autowired
    CreditBureauReportRepository creditBureauReportRepository;
    @Autowired
    PaymentScheduleDetailsRepository paymentScheduleDetailsRepository;
    @Autowired
    MasterExcelHeadersTemplateRepository masterExcelHeadersTemplateRepository;
    @Autowired
    ILoanService loanService;
    @Autowired
    PinCodeValidationRepository pinCodeValidationRepository;
    @Autowired
    DocumentPath documentPath;

    protected ReportsResponse getReports(PortLoanDetails portLoanDetails, PortLoanDetailsInfo portLoanDetailsInfo) {
        logger.info("ReportsServiceUtils- Inside getReports methods");
        return new ReportsResponse(
                portLoanDetails.getPortfolioName(),
                portLoanDetails.getPortfolioNumber(),
                portLoanDetails.getDelLoanId(),
                portLoanDetails.getDelId(),
                portLoanDetails.getAssignedStatus(),
                portLoanDetails.getLoanStatus(),
                portLoanDetails.getLoanSubStatus(),
                portLoanDetailsInfo.getCurrentPhoneNumber(),
                portLoanDetailsInfo.getCurrentPostalAddress(),
                portLoanDetails.getZipcode(),
                portLoanDetailsInfo.getAadhaarNumber(),
                portLoanDetailsInfo.getPanCardNumber(),
                portLoanDetails.getInitialLoanAmount(),
                portLoanDetailsInfo.getPenalInterestValue(),
                portLoanDetailsInfo.getInterestValue(),
                portLoanDetails.getPrincipalOutstanding(),
                portLoanDetails.getAmountOutstandingOnDate(),
                portLoanDetailsInfo.getNoOfPayments(),
                null,
                null,
                portLoanDetailsInfo.getNocSent(),
                portLoanDetails.getDateOfLastPayment()
        );
    }

    protected void insertIntoSuspenseHistory(SuspenseEntries suspenseEntries, TokenResponse tokenResponse) {
        logger.info("ReportsServiceUtils- Inside insertIntoSuspenseHistory method");
        SuspenseEntryHistory suspenseEntryHistory = new SuspenseEntryHistory();
        suspenseEntryHistory.setAmountPaid(suspenseEntries.getAmountPaid());
        suspenseEntryHistory.setOriginalLender(suspenseEntries.getOriginalLender());
        suspenseEntryHistory.setLenderId(suspenseEntries.getLenderId());
        suspenseEntryHistory.setUpdatedBy(String.valueOf(tokenResponse.getUserId()));
        suspenseEntryHistory.setPaymentDate(suspenseEntries.getPaymentDate());
        suspenseEntryHistory.setPaymentReferenceId(suspenseEntries.getPaymentReferenceId());
        suspenseEntryHistory.setTemplateId(suspenseEntries.getTemplateId());
        suspenseEntryHistoryRepository.save(suspenseEntryHistory);
    }

    protected Boolean isPortLoanExists(String lenderName, String lenderId) {
        if (lenderName == null || lenderId == null) {
            return false;
        } else if (Boolean.TRUE.equals(portLoanDetailsRepository.existsByPortfolioNameAndLenderId(lenderName, lenderId))) {
            return true;
        } else if (Boolean.TRUE.equals(alternateLenderRepository.existsByAlternateNameAndIsDeleted(lenderName, Boolean.FALSE))) {
            String lenderCode = alternateLenderRepository.findLenderCodeByAlternateName(lenderName);
            Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByLenderIdAndLenderCode(lenderId, lenderCode);
            return optionalPortLoanDetails.isPresent();
        } else {
            return false;
        }
    }

    @Async(value = "asyncTaskExecutor")
    public void saveCreditBureauReport(String delUniqueId, Long batchNo, Long dpd) {

        Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(delUniqueId);
        if (optionalPortLoanDetails.isPresent()) {
            PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();

            PortLoanDetailsInfo portLoanDetailsInfo = portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId());

            creditBureauReportRepository.save(new CreditBureauReport(batchNo, portLoanDetails.getPortfolioName(), portLoanDetails.getPortfolioNumber(),
                    portLoanDetails.getLenderId(), portLoanDetails.getDelLoanId(), dpd,
                    portLoanDetailsInfo.getPanCardNumber(), portLoanDetails.getAmountOutstandingOnDate(), portLoanDetails.getAmountCollected()));
        }
    }

    @Async(value = "asyncTaskExecutor")
    public void updateDataInPaymentScheduleDetails() {
        logger.info("ReportsServiceUtils- Inside updateDataInPaymentScheduleDetails method");

        List<IPaymentHistoryAmountMapper> paymentHistoryAmountMapperList = paymentHistoryRepository.findTotalAmountAndPortLoanDetailsId();

        for (IPaymentHistoryAmountMapper paymentHistoryAmountMapper : paymentHistoryAmountMapperList) {
            BigDecimal totalAmountPaid = paymentHistoryAmountMapper.getAmount();

            List<Date> paymentDateList = paymentHistoryRepository.findDateOfPaymentByPortLoanDetailsId(paymentHistoryAmountMapper.getPortLoanDetailsId());

            String delUniqueId = portLoanDetailsRepository.findDelLoanIdById(paymentHistoryAmountMapper.getPortLoanDetailsId());
            Optional<TaskRequest> optionalTaskRequest = taskRequestRepository.findByDelLoanIdAndRequestTypeAndApprovalStatusAndRequestStatus(delUniqueId, RequestType.SETTLEMENT_REQUEST, ApprovalStatus.APPROVED, RequestStatusType.CLOSED);
            if (optionalTaskRequest.isPresent()) {
                Optional<LoanSettlement> optionalLoanSettlement = loanSettlementRepository.findByTaskRequestId(optionalTaskRequest.get().getId());
                if (optionalLoanSettlement.isPresent()) {
                    LoanSettlement loanSettlement = optionalLoanSettlement.get();

                    List<PaymentScheduleDetails> paymentScheduleDetailsList = paymentScheduleDetailsRepository.findAllByLoanSettlementId(loanSettlement.getId());

                    if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Lumpsum)) {
                        for (PaymentScheduleDetails paymentScheduleDetails : paymentScheduleDetailsList)
                            updateLumpsumDataInPaymentSchedule(paymentDateList, paymentScheduleDetails, paymentHistoryAmountMapper);
                    }

                    if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Installment) || loanSettlement.getModeOfPayment().equals(ModeOfPayment.Customized))
                        updateInstallmentAndCustomizedDataInPaymentSchedule(loanSettlement.getId(), paymentDateList, paymentScheduleDetailsList, paymentHistoryAmountMapper, totalAmountPaid);
                }
            }
        }
    }

    protected void updateLumpsumDataInPaymentSchedule(List<Date> paymentDateList, PaymentScheduleDetails paymentScheduleDetails, IPaymentHistoryAmountMapper paymentHistoryAmountMapper) {
        logger.info("ReportsServiceUtils- Inside updateLumpsumDataInPaymentSchedule method");

        BigDecimal receivedAmount = paymentHistoryAmountMapper.getAmount();
        Date firstPaymentDate = paymentDateList.isEmpty() ? null : paymentDateList.get(0);

        paymentScheduleDetails.setReceivedAmount(receivedAmount);
        paymentScheduleDetails.setReceivedDate(firstPaymentDate); // received date

        if (receivedAmount.compareTo(paymentScheduleDetails.getExpectedAmount()) >= 0) {
            Date lastPaymentDate = paymentDateList.isEmpty() ? null : paymentDateList.get(paymentDateList.size() - 1);

            paymentScheduleDetails.setIsSettled(Boolean.TRUE);
            paymentScheduleDetails.setSettlementDate(lastPaymentDate); //settlement date
            paymentHistoryRepository.updateIsTrackedForPayment(paymentHistoryAmountMapper.getPortLoanDetailsId());

        } else
            paymentScheduleDetails.setIsSettled(Boolean.FALSE);

        paymentScheduleDetailsRepository.save(paymentScheduleDetails);
    }

    protected void updateInstallmentAndCustomizedDataInPaymentSchedule(Long loanSettlementId, List<Date> paymentDateList, List<PaymentScheduleDetails> paymentScheduleDetailsList, IPaymentHistoryAmountMapper paymentHistoryAmountMapper, BigDecimal totalAmountPaid) {
        logger.info("ReportsServiceUtils- Inside updateInstallmentAndCustomizedDataInPaymentSchedule method");
        BigDecimal totalExpectedAmountTillToday = paymentScheduleDetailsRepository.getTotalExpectedAmountTillGivenDate(loanSettlementId, new Date());
        BigDecimal totalExpectedAmount = paymentScheduleDetailsRepository.getTotalExpectedAmount(loanSettlementId);

        for (PaymentScheduleDetails paymentScheduleDetails : paymentScheduleDetailsList) {
            BigDecimal totalExpectedAmountTillExpectedDate = paymentScheduleDetailsRepository.getTotalExpectedAmountTillGivenDate(paymentScheduleDetails.getLoanSettlementId(), paymentScheduleDetails.getExpectedDate());

            if (paymentDateList.contains(paymentScheduleDetails.getExpectedDate())) {

                paymentScheduleDetails.setReceivedDate(paymentScheduleDetails.getExpectedDate());
                BigDecimal receivedAmount = paymentHistoryRepository.findAmountByDateOfPaymentAndPortLoanDetailsId(paymentScheduleDetails.getExpectedDate(), paymentHistoryAmountMapper.getPortLoanDetailsId());
                paymentScheduleDetails.setReceivedAmount(receivedAmount);

                if (receivedAmount.compareTo(paymentScheduleDetails.getExpectedAmount()) >= 0) {

                    if (totalAmountPaid.compareTo(totalExpectedAmountTillExpectedDate) >= 0)
                        paymentScheduleDetailsRepository.updatePaymentSchedulesForPendingPayment(paymentScheduleDetails.getLoanSettlementId(), paymentScheduleDetails.getReceivedDate(), paymentScheduleDetails.getExpectedDate());  //if previous unpaid amount given in the current schedule then updating previous schedules to settled

                    paymentScheduleDetails.setIsSettled(Boolean.TRUE);
                    paymentScheduleDetails.setSettlementDate(paymentScheduleDetails.getReceivedDate());

                } else
                    paymentScheduleDetails.setIsSettled(Boolean.FALSE);
            } else
                paymentScheduleDetails.setIsSettled(Boolean.FALSE);

            paymentScheduleDetailsRepository.save(paymentScheduleDetails);
        }
        if (totalAmountPaid.compareTo(totalExpectedAmountTillToday) >= 0)
            paymentScheduleDetailsRepository.updatePaymentSchedulesForPendingPayment(loanSettlementId, getSettlementDate(paymentHistoryAmountMapper.getPortLoanDetailsId(), totalExpectedAmountTillToday), new Date());  //if payment given after every expected date passed

        if (totalAmountPaid.compareTo(totalExpectedAmount) >= 0)
            paymentHistoryRepository.updateIsTrackedForPayment(paymentHistoryAmountMapper.getPortLoanDetailsId()); //after getting total amount as expected updating payment history record
    }

    protected Date getSettlementDate(Long portLoanDetailsId, BigDecimal totalExpectedAmountTillToday) {
        logger.info("ReportsServiceUtils- Inside getSettlementDate method");
        List<PaymentHistory> paymentHistoryList = paymentHistoryRepository.findAllByPortLoanDetailsId(portLoanDetailsId);
        BigDecimal totalAmountPaid = new BigDecimal(0);
        Date settlementDate = new Date();
        for (PaymentHistory paymentHistory : paymentHistoryList) {
            totalAmountPaid = totalAmountPaid.add(paymentHistory.getAmount());
            if (totalAmountPaid.compareTo(totalExpectedAmountTillToday) >= 0) {
                settlementDate = paymentHistory.getDateOfPayment();
            }
        }
        return settlementDate;
    }

    private List<String> getHeaderListByTemplateId(Long templateId) {
        List<MasterExcelHeadersTemplate> headerTemplateList = masterExcelHeadersTemplateRepository
                .findAllHeaderNameByTemplateIdOrderByExcelColumnNumber(templateId);

        if (headerTemplateList.isEmpty()) {
            throw new NotFoundException(ERROR_EMPTY_LIST);
        }

        return headerTemplateList.stream()
                .map(MasterExcelHeadersTemplate::getHeaderName)
                .collect(Collectors.toList());
    }

    protected void saveCibilFile(String portfolioName) throws IOException {
        logger.info("ReportsServiceUtils- Inside saveCibilFile method");

        if (!Files.exists(Paths.get(documentPath.getCibilDocs())))
            new File(documentPath.getCibilDocs()).mkdir();

        String folderPath = documentPath.getCibilDocs() + portfolioName;
        if (!Files.exists(Paths.get(folderPath))) {
            File newFolder = new File(folderPath);
            newFolder.mkdir();
        }

        TemplateDownloadResponse templateDownloadResponse = generateCibilReportFile(portfolioName);
        String fileName = templateDownloadResponse.getFileName();

        String filePath = folderPath + "/" + fileName;
        try (FileOutputStream fileOutputStream = new FileOutputStream(filePath)) {
            byte[] data = templateDownloadResponse.getData();
            fileOutputStream.write(data);
        }
    }

    protected TemplateDownloadResponse  generateCibilReportFile(String portfolioName) {
        logger.info("ReportsServiceUtils- Inside generateCibilReportFile method");

        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(CIBIL_DATE_FORMAT));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 10;
        int tudfRowIndex = 5;
        try {
            List<String> tudfHeaderList = getHeaderListByTemplateId(308L);
            List<String> infoHeaderList = getHeaderListByTemplateId(307L);

            Sheet sheet = workbook.createSheet(SHEET1);

            setCibilLogo(sheet,workbook);
            setCibilHeading(sheet, workbook);
            setTudfHeading(sheet, workbook);

            Row row4 = sheet.createRow(4);
            Font font = createFont(workbook, true, FONT_ARIAL, 10);
            for (int i = 0; i < tudfHeaderList.size(); i++) {
                if (tudfHeaderList.get(i).equals(MEMBER_DATA))
                    createRowWithCellStyle(sheet, row4, i, tudfHeaderList.get(i), font, 1, 2, IndexedColors.WHITE, BorderStyle.THIN, false);
                else
                    createRowWithCellStyle(sheet, row4, i, tudfHeaderList.get(i), font, 1, 2, IndexedColors.YELLOW1, BorderStyle.THIN, false);
            }
            Map<String, Long> tudfColumnMappings = CommonUtils.getExcelHeaderTemplateMap(308L);

            Row tudfDataRow = sheet.createRow(tudfRowIndex);
            //Column Name -> Reporting Member ID
            tudfDataRow.createCell(Math.toIntExact(tudfColumnMappings.get(KEY_REPORTING_MEMBER_ID))).setCellValue(VALUE_REPORTING_MEMBER_ID);
            //Column Name -> Short Name
            tudfDataRow.createCell(Math.toIntExact(tudfColumnMappings.get(KEY_SHORT_NAME))).setCellValue(VALUE_SHORT_NAME);
            //Column Name -> Cycle Identification
            tudfDataRow.createCell(Math.toIntExact(tudfColumnMappings.get(KEY_CYCLE_IDENTIFICATION))).setCellValue(VALUE_CYCLE_IDENTIFICATION);
            //Column Name -> Date Reported
            tudfDataRow.createCell(Math.toIntExact(tudfColumnMappings.get(KEY_DATE_REPORTED))).setCellValue(CommonUtils.getDate(LocalDate.now()));
            tudfDataRow.getCell(Math.toIntExact(tudfColumnMappings.get(KEY_DATE_REPORTED))).setCellStyle(dateCellStyle);
            //Column Name -> Reporting Password
            tudfDataRow.createCell(Math.toIntExact(tudfColumnMappings.get(KEY_REPORTING_PASSWORD))).setCellValue(BLANK);
            //Column Name -> Authentication Method
            tudfDataRow.createCell(Math.toIntExact(tudfColumnMappings.get(KEY_AUTHENTICATION_METHOD))).setCellValue(VALUE_AUTHENTICATION_METHOD);
            //Column Name -> Future Use
            tudfDataRow.createCell(Math.toIntExact(tudfColumnMappings.get(KEY_FUTURE_USE))).setCellValue(VALUE_FUTURE_USE);
            //Column Name -> Member Data
            tudfDataRow.createCell(Math.toIntExact(tudfColumnMappings.get(KEY_MEMBER_DATA))).setCellValue(BLANK);

            setSegmentHeaders(sheet, workbook);

            Row row9 = sheet.createRow(9);
            for (int i = 0; i < infoHeaderList.size(); i++) {
                if (YELLOW_HEADERS.contains(infoHeaderList.get(i)))
                    createRowWithCellStyle(sheet, row9, i, infoHeaderList.get(i), font, 1, 2, IndexedColors.YELLOW, BorderStyle.THIN, false);
                else if (BLUE_HEADERS.contains(infoHeaderList.get(i)))
                    createRowWithCellStyle(sheet, row9, i, infoHeaderList.get(i), font, 1, 2, IndexedColors.CORNFLOWER_BLUE, BorderStyle.THIN, false);
                else if (RED_HEADERS.contains(infoHeaderList.get(i)))
                    createRowWithCellStyle(sheet, row9, i, infoHeaderList.get(i), font, 1, 2, IndexedColors.RED, BorderStyle.THIN, false);
                else
                    createRowWithCellStyle(sheet, row9, i, infoHeaderList.get(i), font, 1, 2, IndexedColors.WHITE, BorderStyle.THIN, false);
            }

            Map<String, Long> columnMappings = CommonUtils.getExcelHeaderTemplateMap(307L);

            List<PortLoanDetails> portLoanDetailsList = portLoanDetailsRepository.findAllByPortfolioName(portfolioName);
            for (PortLoanDetails portLoanDetails : portLoanDetailsList) {
                PortLoanDetailsInfo portLoanDetailsInfo = portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId());
                BigDecimal amountRecoveredByLender = portLoanDetails.getAmountRecoveredByLender() == null ? BigDecimal.ZERO : portLoanDetails.getAmountRecoveredByLender();

                Row excelRow = sheet.createRow(rowIndex);
                //Column Name -> Consumer Name
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BORROWERS_NAME))).setCellValue(portLoanDetailsInfo.getBorrowersName() == null ? BLANK : portLoanDetailsInfo.getBorrowersName());
                //Column Name -> Date of Birth
                if (portLoanDetailsInfo.getDateOfBirth() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_BIRTH))).setCellValue(portLoanDetailsInfo.getDateOfBirth());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_BIRTH))).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_BIRTH))).setCellValue(BLANK);
                //Column Name -> Gender
                setKeyGender(columnMappings.get(KEY_GENDER), excelRow, portLoanDetails.getGender()); //set gender
                //Column Name -> Income Tax ID Number
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PAN_CARD_NUMBER))).setCellValue(portLoanDetailsInfo.getPanCardNumber() == null ? BLANK : portLoanDetailsInfo.getPanCardNumber());
                //Column Name -> Passport Number
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_NUMBER))).setCellValue(portLoanDetailsInfo.getPassportNumber() == null ? BLANK : portLoanDetailsInfo.getPassportNumber());
                //Column Name -> Passport Issue Date
                if (portLoanDetailsInfo.getPassportIssueDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_ISSUE_DATE))).setCellValue(portLoanDetailsInfo.getPassportIssueDate());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_ISSUE_DATE))).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_ISSUE_DATE))).setCellValue(BLANK);
                //Column Name -> Passport Expiry Date
                if (portLoanDetailsInfo.getPassportExpiryDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_EXPIRY_DATE))).setCellValue(portLoanDetailsInfo.getPassportExpiryDate());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_EXPIRY_DATE))).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_EXPIRY_DATE))).setCellValue(BLANK);
                //Column Name -> Voter ID Number
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_VOTERS_ID_NUMBER))).setCellValue(portLoanDetailsInfo.getVotersIdNumber() == null ? BLANK : portLoanDetailsInfo.getVotersIdNumber());
                //Column Name -> Driving License Number
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE))).setCellValue(portLoanDetailsInfo.getDrivingLicenceNumber() == null ? BLANK : portLoanDetailsInfo.getDrivingLicenceNumber());
                //Column Name -> Driving License Issue Date
                if (portLoanDetailsInfo.getDrivingLicenseIssueDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_ISSUE_DATE))).setCellValue(portLoanDetailsInfo.getDrivingLicenseIssueDate());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_ISSUE_DATE))).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_ISSUE_DATE))).setCellValue(BLANK);
                //Column Name -> Driving License Expiry Date
                if (portLoanDetailsInfo.getDrivingLicenseExpiryDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_EXPIRY_DATE))).setCellValue(portLoanDetailsInfo.getDrivingLicenseExpiryDate());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_EXPIRY_DATE))).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_EXPIRY_DATE))).setCellValue(BLANK);
                //Column Name -> Ration Card Number
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_RATION_CARD_NUMBER))).setCellValue(portLoanDetailsInfo.getRationCardNumber() == null ? BLANK : portLoanDetailsInfo.getRationCardNumber());
                //Column Name -> Universal ID Number
                if (portLoanDetailsInfo.getAadhaarNumber() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AADHAAR_NUMBER))).setCellValue(portLoanDetailsInfo.getAadhaarNumber());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AADHAAR_NUMBER))).setCellValue(BLANK);
                //Column Name -> Additional ID #1
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ADDITIONAL_ID_1))).setCellValue(BLANK);
                //Column Name -> Additional ID #2
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ADDITIONAL_ID_2))).setCellValue(BLANK);
                //Column Name -> Telephone No.Mobile
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PHONE_AT_TIME_OF_DISBURSAL))).setCellValue(portLoanDetailsInfo.getPhoneNumberAtTimeOfDisbursal() == null ? BLANK : portLoanDetailsInfo.getPhoneNumberAtTimeOfDisbursal());
                //Column Name -> Telephone No.Residence
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CURRENT_PHONE_NUMBER))).setCellValue(portLoanDetailsInfo.getCurrentPhoneNumber() == null ? BLANK : portLoanDetailsInfo.getCurrentPhoneNumber());
                //Column Name -> Telephone No.Office
                if (portLoanDetailsInfo.getOfficePhoneNumber() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OFFICE_PHONE_NUMBER))).setCellValue(portLoanDetailsInfo.getOfficePhoneNumber());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OFFICE_PHONE_NUMBER))).setCellValue(BLANK);
                //Column Name -> Extension Office
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EXTRACT_OFFICE))).setCellValue(BLANK);
                //Column Name -> Telephone No.Other
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OTHER_NUMBER))).setCellValue(portLoanDetailsInfo.getOtherNumber() == null ? BLANK : portLoanDetailsInfo.getOtherNumber());
                //Column Name -> Extension Other
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EXTRACT_OTHER))).setCellValue(BLANK);
                //Column Name -> Email ID 1
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EMAIL_ID))).setCellValue(portLoanDetailsInfo.getEmailId() == null ? BLANK : portLoanDetailsInfo.getEmailId());
                //Column Name -> Email ID 2
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EMAIL_ID2))).setCellValue(portLoanDetailsInfo.getEmailId2() == null ? BLANK : portLoanDetailsInfo.getEmailId2());
                //Column Name -> Address Line 1
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CURRENT_POSTAL_ADDRESS))).setCellValue(portLoanDetailsInfo.getCurrentPostalAddress() == null ? BLANK : portLoanDetailsInfo.getCurrentPostalAddress());
                //Column Name -> State Code 1
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_STATE_CODE_1))).setCellValue(getStateCode(portLoanDetails.getZipcode()));
                //Column Name -> PIN Code 1
                if (portLoanDetails.getZipcode() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ZIPCODE))).setCellValue(portLoanDetails.getZipcode());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ZIPCODE))).setCellValue(BLANK);
                //Column Name -> Address Category 1
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ADDRESS_CATEGORY_1))).setCellValue(ZERO_ONE);
                //Column Name -> Residence Code 1
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_RESIDENCE_CODE_1))).setCellValue(ZERO_ONE);
                //Column Name -> Address Line 2
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ADDRESS_AS_PER_KYC_DOCUMENT))).setCellValue(portLoanDetailsInfo.getAddressKycDocument() == null ? BLANK : portLoanDetailsInfo.getAddressKycDocument());
                //Column Name -> State Code 2
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_STATE_CODE_2))).setCellValue(getStateCode(portLoanDetailsInfo.getZipcode2()));
                //Column Name -> PIN Code 2
                if (portLoanDetailsInfo.getZipcode2() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ZIPCODE2))).setCellValue(portLoanDetailsInfo.getZipcode2());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ZIPCODE2))).setCellValue(BLANK);
                //Column Name -> Address Category 2
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ADDRESS_CATEGORY_2))).setCellValue(ZERO_TWO);
                //Column Name -> Residence Code 2
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_RESIDENCE_CODE_2))).setCellValue(ZERO_TWO);
                //Column Name -> Current/New Member Code
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CURRENT_NEW_MEMBER_CODE))).setCellValue(VALUE_REPORTING_MEMBER_ID);
                //Column Name -> Current/New Member Short Name
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CURRENT_NEW_MEMBER_SHORT_NAME))).setCellValue(VALUE_SHORT_NAME);
                //Column Name -> Curr/New Account No
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DEL_LOAN_ID))).setCellValue(portLoanDetails.getDelLoanId() == null ? BLANK : portLoanDetails.getDelLoanId());
                //Column Name -> Account Type
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ACCOUNT_TYPE))).setCellValue(portLoanDetailsInfo.getPurposeOfLoan());
                //Column Name -> Ownership Indicator
                /* By default, ownership indicator will be 1 and 5 if user is deceased */
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OWNERSHIP_INDICATOR))).setCellValue(portLoanDetailsInfo.getOwnershipIndicator() == null ? Long.toString(1) : portLoanDetailsInfo.getOwnershipIndicator());
                //Column Name -> Date Opened/Disbursed
                if (portLoanDetails.getDateOfLoanDisbursal() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LOAN_DISBURSAL))).setCellValue(portLoanDetails.getDateOfLoanDisbursal());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LOAN_DISBURSAL))).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LOAN_DISBURSAL))).setCellValue(BLANK);
                //Column Name -> Date of Last Payment
                if (portLoanDetails.getDateOfLastPayment() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LAST_PAYMENT))).setCellValue(portLoanDetails.getDateOfLastPayment());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LAST_PAYMENT))).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LAST_PAYMENT))).setCellValue(BLANK);
                //Column Name -> Date Closed
                if (portLoanDetailsInfo.getAccountClosedSettledDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ACCOUNT_CLOSED_SETTLED_DATE))).setCellValue(portLoanDetailsInfo.getAccountClosedSettledDate());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_ACCOUNT_CLOSED_SETTLED_DATE))).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ACCOUNT_CLOSED_SETTLED_DATE))).setCellValue(BLANK);
                //Column Name -> Date Reported
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_REPORTED))).setCellValue(CommonUtils.getDate(LocalDate.now()));
                excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_DATE_REPORTED))).setCellStyle(dateCellStyle);
                //Column Name -> High Credit/Sanctioned Amt
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INITIAL_LOAN_AMOUNT))).setCellValue(portLoanDetails.getInitialLoanAmount().doubleValue());
                if (portLoanDetails.getLoanStatus().equals(LoanStatus.CLOSED) || portLoanDetails.getLoanStatus().equals(LoanStatus.SETTLED)) {
                    //Column Name -> Current  Balance
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CURRENT_BALANCE))).setCellValue(0);
                    //Column Name -> Amt Overdue
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMT_OVERDUE))).setCellValue(0);
                } else {
                    //Column Name -> Current  Balance
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CURRENT_BALANCE))).setCellValue(portLoanDetails.getPrincipalOutstanding().doubleValue());
                    //Column Name -> Amt Overdue
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMT_OVERDUE))).setCellValue(portLoanDetails.getAmountOutstandingOnDate().doubleValue());
                }
                //Column Name -> No of Days Past Due
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DPD))).setCellValue(loanService.getDpdForLoan(portLoanDetails.getDelLoanId()).getDpd());
                //Column Name -> Old Mbr Code
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OLD_MBR_CODE))).setCellValue(BLANK);
                //Column Name -> Old Mbr Short Name
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OLD_MBR_SHORT_NAME))).setCellValue(BLANK);
                //Column Name -> Old Acc No
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OLD_ACCOUNT_NO))).setCellValue(BLANK);
                //Column Name -> Old Acc Type
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OLD_ACCOUNT_TYPE))).setCellValue(BLANK);
                //Column Name -> Old Ownership Indicator
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OLD_OWNERSHIP_INDICATOR))).setCellValue(BLANK);
                //Column Name -> Suit Filed / Wilful Default
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_SUIT_FILED_WILFUL_DEFAULT))).setCellValue(BLANK);
                //Column Name -> Credit Facility Status
                setCreditFacilityStatus(columnMappings.get(KEY_CREDIT_FACILITY_STATUS), excelRow, portLoanDetails.getLoanStatus(), workbook, portLoanDetails.getIsDelLoan());
                //Column Name -> Asset Classification
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ASSET_CLASSIFICATION))).setCellValue(ZERO_ONE);
                //Column Name -> Value of Collateral
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_VALUE_OF_COLLATERAL))).setCellValue(BLANK);
                //Column Name -> Type of Collateral
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_TYPE_OF_COLLATERAL))).setCellValue(ZERO_ZERO);
                //Column Name -> Credit Limit
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CREDIT_LIMIT))).setCellValue(BLANK);
                //Column Name -> Cash Limit
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CASH_LIMIT))).setCellValue(BLANK);
                //Column Name -> Rate of Interest
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_INTEREST))).setCellValue(Optional.ofNullable(portLoanDetailsInfo.getLoanInterest()).map(BigDecimal::doubleValue).map(String::valueOf).orElse(BLANK));
                //Column Name -> RepaymentTenure
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_TENURE))).setCellValue(Optional.ofNullable(portLoanDetailsInfo.getLoanTenure()).map(Long::doubleValue).map(String::valueOf).orElse(BLANK));
                //Column Name -> EMI Amount
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EMI_AMOUNT))).setCellValue(Optional.ofNullable(portLoanDetailsInfo.getEmiAmount()).map(BigDecimal::doubleValue).map(String::valueOf).orElse(BLANK));
                //Column Name -> Written- off Amount (Total)
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_OUTSTANDING))).setCellValue(Optional.ofNullable(portLoanDetails.getAmountOutstandingOnDate()).map(BigDecimal::doubleValue).map(String::valueOf).orElse(BLANK));
                //Column Name -> Written- off Principal Amount
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PRINCIPAL_OUTSTANDING))).setCellValue(Optional.ofNullable(portLoanDetails.getPrincipalOutstanding()).map(BigDecimal::doubleValue).map(String::valueOf).orElse(BLANK));
                //Column Name -> Settlement Amt
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_COLLECTED))).setCellValue((portLoanDetails.getAmountCollected().add(amountRecoveredByLender)).doubleValue());
                //Column Name -> Payment Frequency
                setPaymentFrequency(columnMappings.get(KEY_PAYMENT_FREQUENCY), excelRow, portLoanDetailsInfo.getPaymentFrequency());
                //Column Name -> Actual Payment Amt
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ACTUAL_PAYMENT_AMOUNT))).setCellValue((portLoanDetails.getAmountCollected().add(amountRecoveredByLender)).doubleValue());
                //Column Name -> Occupation Code
                setKeyOccupationTypeOfBorrower(columnMappings.get(KEY_OCCUPATION_TYPE_OF_BORROWER), excelRow, portLoanDetailsInfo.getOccupationTypeOfBorrower());
                //Column Name -> Income
                if (portLoanDetailsInfo.getFamilyIncome() != null && portLoanDetailsInfo.getFamilyIncome().compareTo(BigDecimal.ZERO) > 0)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_FAMILY_INCOME))).setCellValue(portLoanDetailsInfo.getFamilyIncome().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_FAMILY_INCOME))).setCellValue(BLANK);
                //Column Name -> Net/Gross Income Indicator
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NET_GROSS_INCOME_INDICATOR))).setCellValue(GROSS_INCOME_INDICATOR_VALUE); // for now, we have to show gross income
                //Column Name -> Monthly/Annual Income Indicator
                setIncomeFrequency(columnMappings.get(KEY_INCOME_FREQ), excelRow, Optional.ofNullable(portLoanDetailsInfo.getIncomeFreq()).orElse(BLANK));
                //Column Name -> CKYC
                /** This value will be used in the future.*/
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_C_KYC))).setCellValue(BLANK);
                //Column Name -> NREGA Card Number
                /** This value will be used in the future.*/
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_N_REGA_CARD_NUMBER))).setCellValue(BLANK);

                rowIndex++;
            }
            workbook.write(outputStream);
            return new TemplateDownloadResponse(generateFileName(), outputStream.toByteArray());
        } catch (Exception e) {
            throw new InternalServerException();
        } finally {
            try {
                workbook.close();
                outputStream.close();
            } catch (IOException e) {
                logger.error(e.getMessage());
            }
        }
    }

    protected void setCibilHeading(Sheet sheet, Workbook workbook) {
        logger.info("ReportsServiceUtils- Inside setCibilHeading method");

        sheet.addMergedRegion(new CellRangeAddress(1, 1, 2, 7));
        Row row1 = sheet.createRow(1);
        createRowWithCellStyle(sheet, row1, 2, CIBIL_HEADING, createFont(workbook, true, FONT_ARIAL, 11), 2, 1, IndexedColors.WHITE, null, true);
        sheet.addMergedRegion(new CellRangeAddress(2, 2, 4, 5));
        Row row2 = sheet.createRow(2);
        createRowWithCellStyle(sheet, row2, 4, ALRIGHT_RESERVED, createFont(workbook, true, FONT_ARIAL, 8), 2, 1, IndexedColors.WHITE, null, true);
    }

    protected void setTudfHeading(Sheet sheet, Workbook workbook) {
        logger.info("ReportsServiceUtils- Inside setTudfHeading method");

        sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, 7));
        Row row3 = sheet.createRow(3);
        createRowWithCellStyle(sheet, row3, 0, TUDF_HEADING, createFont(workbook, true, FONT_ARIAL, 16), 2, 1, IndexedColors.LIGHT_ORANGE, BorderStyle.THIN, false);
    }

    protected void setSegmentHeaders(Sheet sheet, Workbook workbook) {
        logger.info("ReportsServiceUtils- Inside setSegmentHeaders method");

        Row row7 = sheet.createRow(7);
        createRowWithCellStyle(sheet, row7, 0, NOTE, createFont(workbook, true, FONT_ARIAL, 10), 1, 1, null, null, false);

        Row row8 = sheet.createRow(8);
        Font boldFont = createFont(workbook, true, FONT_ARIAL, 16);

        IndexedColors[] segmentColors = {
                IndexedColors.LIME,
                IndexedColors.LIGHT_ORANGE,
                IndexedColors.LIME,
                IndexedColors.LIGHT_ORANGE,
                IndexedColors.LIME,
                IndexedColors.LIGHT_ORANGE
        };

        int[][] segmentRanges = {{0, 2}, {3, 14}, {15, 20}, {21, 22}, {23, 32}, {33, 72}};

        for (int i = 0; i < SEGMENT_HEADERS.length; i++) {
            sheet.addMergedRegion(new CellRangeAddress(row8.getRowNum(), row8.getRowNum(), segmentRanges[i][0], segmentRanges[i][1]));
            createRowWithCellStyle(sheet, row8, segmentRanges[i][0], SEGMENT_HEADERS[i], boldFont, 2, 1, segmentColors[i], BorderStyle.THIN, false);
        }
    }

    private void createRowWithCellStyle(Sheet sheet, Row row, int cellIndex, String value, Font font, int hAlign, int vAlign, IndexedColors color, BorderStyle borderStyle, boolean wrapText) {
        Cell cell = row.createCell(cellIndex);
        cell.setCellValue(value);
        CellStyle cellStyle = sheet.getWorkbook().createCellStyle();
        cellStyle.setFont(font);
        cellStyle.setAlignment(HorizontalAlignment.forInt(hAlign));
        cellStyle.setVerticalAlignment(VerticalAlignment.forInt(vAlign));
        cellStyle.setFont(font);
        if (color != null) {
            cellStyle.setFillForegroundColor(color.getIndex());
            cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        if (borderStyle != null) {
            cellStyle.setBorderTop(borderStyle);
            cellStyle.setBorderBottom(borderStyle);
            cellStyle.setBorderLeft(borderStyle);
            cellStyle.setBorderRight(borderStyle);
        }
        cellStyle.setWrapText(wrapText);
        cell.setCellStyle(cellStyle);
    }

    private Font createFont(Workbook workbook, boolean bold, String fontName, int fontSize) {
        Font font = workbook.createFont();
        font.setBold(bold);
        font.setFontName(fontName);
        font.setFontHeightInPoints((short) fontSize);
        return font;
    }

    protected void setKeyGender(Long columnNumber, Row excelRow, String gender) {
        logger.info("ReportsServiceUtils- Inside setKeyGender method");

        if (CommonUtils.changeCaseOfGender(gender).equals(Gender.Female.name()))
            excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(1);

        else if (CommonUtils.changeCaseOfGender(gender).equals(Gender.Male.name()))
            excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(2);

        else if (CommonUtils.changeCaseOfGender(gender).equals(Gender.Others.name()))
            excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(3);

        else
            excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(BLANK);
    }

    protected void setKeyOccupationTypeOfBorrower(Long columnNumber, Row excelRow, String occupationTypeOfBorrower) {
        logger.info("ReportsServiceUtils- Inside setKeyOccupationTypeOfBorrower method");


        switch (Optional.ofNullable(occupationTypeOfBorrower).orElse(BLANK)) {
            case OCCUPATION_TYPE_SALARIED:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(ZERO_ONE);
                break;
            case OCCUPATION_TYPE_SELF_EMPLOYED_PROFESSIONAL:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(ZERO_TWO);
                break;
            case OCCUPATION_TYPE_SELF_EMPLOYED:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(ZERO_THREE);
                break;
            case OCCUPATION_TYPE_OTHERS:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(ZERO_FOUR);
                break;
            default:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(BLANK);
                break;
        }
    }

    protected void setPaymentFrequency(Long columnNumber, Row excelRow, String paymentFrequency) {
        logger.info("ReportsServiceUtils- Inside setPaymentFrequency method");

        switch (paymentFrequency) {
            case PAYMENT_FREQUENCY_TYPE_WEEKLY:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(ZERO_ONE);
                break;
            case PAYMENT_FREQUENCY_TYPE_FORTNIGHTLY:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(ZERO_TWO);
                break;
            case PAYMENT_FREQUENCY_TYPE_MONTHLY:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(ZERO_THREE);
                break;
            case PAYMENT_FREQUENCY_TYPE_QUARTERLY:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(ZERO_FOUR);
                break;
            case PAYMENT_FREQUENCY_TYPE_BULLET_PAYMENT:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(ZERO_FIVE);
                break;
            case PAYMENT_FREQUENCY_TYPE_DAILY:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(ZERO_SIX);
                break;
            case PAYMENT_FREQUENCY_TYPE_HALF_YEARLY:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(ZERO_SEVEN);
                break;
            case PAYMENT_FREQUENCY_TYPE_YEARLY:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(ZERO_EIGHT);
                break;
            case PAYMENT_FREQUENCY_TYPE_ON_DEMAND:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(ZERO_NINE);
                break;
            default:
                excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(BLANK);
                break;
        }
    }

    protected void setIncomeFrequency(Long columnNumber, Row excelRow, String incomeFrequency) {
        logger.info("ReportsServiceUtils- Inside setIncomeFrequency method");

        if (incomeFrequency.startsWith(CAPITAL_M) || incomeFrequency.startsWith(SMALL_M))
            excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(CAPITAL_M);

        else if (incomeFrequency.startsWith(CAPITAL_A) || incomeFrequency.startsWith(SMALL_A))
            excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(CAPITAL_A);

        else
            excelRow.createCell(Math.toIntExact(columnNumber)).setCellValue(BLANK);
    }

    protected String getStateCode(Long pinCode) {
        logger.info("ReportsServiceUtils- Inside getStateCode method");

        if (pinCode == null)
            return BLANK;

        String pinCodePrefix = pinCode.toString().substring(0, 2);

        List<PinCodeValidation> pinCodeValidationList = pinCodeValidationRepository.findByMinPrefixLessThanEqualAndMaxPrefixGreaterThanEqual(pinCodePrefix, pinCodePrefix);
        if (!pinCodeValidationList.isEmpty()) {
            // Generate a random index
            int randomIndex = new Random().nextInt(pinCodeValidationList.size());
            // Get the random PinCodeValidation object
            PinCodeValidation randomPinCodeValidation = pinCodeValidationList.get(randomIndex);
            // Store the stateCode value in a String variable
            return randomPinCodeValidation.getStateCode();
        } else
            return BLANK;
    }

    protected String generateFileName() {
        logger.info("ReportsServiceUtils- Inside generateFileName method");

        String dateOfFileCreation = LocalDate.now().format(DateTimeFormatter.ofPattern(CIBIL_DATE_FORMAT));
        String timeOfFileCreation = LocalDateTime.now().format((DateTimeFormatter.ofPattern(CIBIL_TIME_FORMAT))) + KEY_EXCEL_FILE_EXTENSION;
        // Reporting Member Id - Data Type - data cycle upload date in DDMMYYYY format - Date of file creation in DDMMYYYY format - file creation time in HHMMSS format
        return VALUE_REPORTING_MEMBER_ID + "-" + CIBIL_DATA_TYPE + "-" + dateOfFileCreation + "-" + dateOfFileCreation + "-" + timeOfFileCreation;
    }

    protected void setCibilLogo(Sheet sheet,Workbook workbook) throws IOException {
        logger.info("ReportsServiceUtils- Inside setCibilLogo method");

        try (FileInputStream imageStream = new FileInputStream(TUDF_LOGO_LOCATION)) {
            byte[] bytes = IOUtils.toByteArray(imageStream);
            int pictureIdx = workbook.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);
            Drawing<?> drawing = sheet.createDrawingPatriarch();

            List<ClientAnchor> anchorPositions = Arrays.asList(
                    drawing.createAnchor(0, 0, 0, 0, 11, 2, 14, 4),
                    drawing.createAnchor(0, 0, 0, 0, 19, 2, 22, 4),
                    drawing.createAnchor(0, 0, 0, 0, 28, 2, 31, 4),
                    drawing.createAnchor(0, 0, 0, 0, 44, 2, 47, 4),
                    drawing.createAnchor(0, 0, 0, 0, 11, 2, 14, 4),
                    drawing.createAnchor(0, 0, 0, 0, 53, 2, 56, 4),
                    drawing.createAnchor(0, 0, 0, 0, 63, 2, 66, 4)
            );

            for (ClientAnchor anchor : anchorPositions) {
                Picture picture = drawing.createPicture(anchor, pictureIdx);
                picture.resize(0.75, 1.5);
            }
        }
    }

    protected void setCreditFacilityStatus(Long columnNumber, Row excelRow, LoanStatus loanStatus, Workbook workbook, Boolean isDelLoan) {
        logger.info("ReportsServiceUtils- Inside setCreditFacilityStatus method");

        CellStyle redCellStyle = workbook.createCellStyle();
        redCellStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
        redCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        Cell creditFacilityStatusCell = excelRow.createCell(Math.toIntExact(columnNumber));

        if (loanStatus.equals(LoanStatus.SETTLED) && Boolean.TRUE.equals(isDelLoan)) {
            creditFacilityStatusCell.setCellValue(ZERO_THREE);
        } else if (loanStatus.equals(LoanStatus.SETTLED) && Boolean.FALSE.equals(isDelLoan)) {
            creditFacilityStatusCell.setCellValue(ZERO_NINE);
        } else
            creditFacilityStatusCell.setCellValue(BLANK);

        creditFacilityStatusCell.setCellStyle(redCellStyle);
    }
}