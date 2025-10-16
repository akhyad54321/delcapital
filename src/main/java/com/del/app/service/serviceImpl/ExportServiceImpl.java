package com.del.app.service.serviceImpl;

import com.del.app.constants.ExcelMsgConstants;
import com.del.app.dto.*;
import com.del.app.entity.*;
import com.del.app.enums.*;
import com.del.app.exception.InternalServerException;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.filters.FilterBuilder;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.*;
import com.del.app.request.*;
import com.del.app.response.*;
import com.del.app.service.*;
import com.del.app.service.serviceImpl.utils.ExportServiceUtils;
import com.del.app.service.serviceImpl.utils.UserServiceUtils;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.ExcelMsgConstants.ERROR_REASONS;
import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.GeneralMsgConstants.PORTFOLIO_TEMPLATE_ID;
import static com.del.app.constants.GeneralMsgConstants.PORT_LOAN_DOC_DETAILS_ID;
import static com.del.app.constants.PaginationConstants.*;
import static com.del.app.constants.UserNotificationConstant.USER_DETAILS;
import static com.del.app.constants.ValidationConstants.ISO_DATE_FORMAT;
import static com.del.app.utils.CommonUtils.formatDelId;
import static com.del.app.utils.ConstantsUtils.ZERO;

@Service
public class ExportServiceImpl extends ExportServiceUtils implements IExportService {

    private static final Logger logger = LogManager.getLogger(ExportServiceImpl.class);

    @Autowired
    IPortfolioService portfolioService;

    @Autowired
    PortLoanErrorRepository portLoanErrorRepository;

    @Autowired
    PortJobDetailsRepository portJobDetailsRepository;

    @Autowired
    MasterExcelHeadersTemplateRepository masterExcelHeadersTemplateRepository;

    @Autowired
    IReportsService reportsService;

    @Autowired
    IPaymentService paymentService;

    @Autowired
    IPaymentService iPaymentService;

    @Autowired
    PaymentGatewayErrorRepository paymentGatewayErrorRepository;

    @Autowired
    PortSuccessLoansRepository portSuccessLoansRepository;

    @Autowired
    PaymentAccountStatementErrorRepository paymentAccountStatementErrorRepository;

    @Autowired
    PaymentOriginalLenderSettlementErrorRepository paymentOriginalLenderSettlementErrorRepository;
    @Autowired
    PortLoanDocDetailsRepository portLoanDocDetailsRepository;

    @Autowired
    IUserService userService;
    @Autowired
    private JMSProducer producer;

    @Autowired
    ILoanService loanService;
    @Autowired
    ActivityTrackerRepository activityTrackerRepository;

    @Autowired
    private PortLoanDocDetailsErrorRepository portLoanDocDetailsErrorRepository;
    @Autowired
    private IActivityTrackerService activityTrackerService;

    @Autowired
    private PortLoanDetailsRepository portLoanDetailsRepository;

    @Autowired
    private PortLoanAssigneeRepository portLoanAssigneeRepository;

    @Autowired
    private UserServiceUtils userServiceUtils;

    @Autowired
    private MasterPortfolioRepository masterPortfolioRepository;

    @Autowired
    private IMyTaskService myTaskService;

    @Override
    public TemplateDownloadResponse exportAllUsers(ManageUserRequest manageUserRequest, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportAllUsers method");
        Page<UserDTO> userDTOPage = userService.manageUsersList(manageUserRequest, tokenResponse);
        List<UserDTO> userDTOList = userDTOPage.getContent();
        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {
            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < USER_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(USER_HEADERS[i]);
            }
            for (UserDTO userDTO : userDTOList) {
                Row excelRow = sheet.createRow(rowIndex);
                excelRow.createCell(0).setCellValue(userDTO.getFirstname());
                excelRow.createCell(1).setCellValue(userDTO.getLastname());
                excelRow.createCell(2).setCellValue(userDTO.getMobileNumber());
                excelRow.createCell(3).setCellValue(userDTO.getEmail());
                excelRow.createCell(4).setCellValue(userDTO.getUsername());
                excelRow.createCell(5).setCellValue(userDTO.getRole());
                excelRow.createCell(6).setCellValue(userDTO.getIsActive() == Boolean.TRUE ? YES : NO);
                excelRow.createCell(7).setCellValue(userDTO.getParentUsername());
                excelRow.createCell(8).setCellValue(userDTO.getLocation());
                excelRow.createCell(9).setCellValue(userDTO.getDateCreated());
                excelRow.getCell(9).setCellStyle(dateCellStyle);
                excelRow.createCell(10).setCellValue(String.valueOf(userDTO.getGender()));
                excelRow.createCell(11).setCellValue(String.valueOf(userDTO.getStatus() == null ? NA : userDTO.getStatus()));
                rowIndex++;
            }
            workbook.write(outputStream);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_USER_NOTIFICATION, tokenResponse.getUsername(), USER_DETAILS));
            return new TemplateDownloadResponse(EXPORT_USERS_FILE_NAME, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportAllPortfolios(final Pageable pageable, ManagePortfolioRequest managePortfolioRequest, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportAllPortfolios method");
        Page<PortfolioDetailsResponse> portfolioDetailsResponsePage = portfolioService.managePortfolio(pageable, managePortfolioRequest, tokenResponse);
        List<PortfolioDetailsResponse> portfolioDetailsResponseList = portfolioDetailsResponsePage.getContent();
        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {

            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < PORTFOLIO_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(PORTFOLIO_HEADERS[i]);
            }
            for (PortfolioDetailsResponse portfolioDetailsResponse : portfolioDetailsResponseList) {
                Row excelRow = sheet.createRow(rowIndex);
                excelRow.createCell(0).setCellValue(portfolioDetailsResponse.getPortfolioName());
                excelRow.createCell(1).setCellValue(portfolioDetailsResponse.getPortfolioNumber());
                excelRow.createCell(2).setCellValue(portfolioDetailsResponse.getVersion().doubleValue());
                excelRow.createCell(3).setCellValue(portfolioDetailsResponse.getLastModifiedDate());
                excelRow.getCell(3).setCellStyle(dateCellStyle);
                excelRow.createCell(4).setCellValue(portfolioDetailsResponse.getExecutionDate());
                excelRow.getCell(4).setCellStyle(dateCellStyle);
                excelRow.createCell(5).setCellValue(portfolioDetailsResponse.getNoOfSuccessAccounts());
                excelRow.createCell(6).setCellValue(NA);
                excelRow.createCell(7).setCellValue(portfolioDetailsResponse.getAssignedAccount());
                excelRow.createCell(8).setCellValue(portfolioDetailsResponse.getIsActive() == Boolean.TRUE ? YES : NO);
                rowIndex++;
            }
            workbook.write(outputStream);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_PORTFOLIOS_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_PORTFOLIOS_FILE_NAME, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportAllPortfolioLoans(ManagePortfolioLoanRequest managePortfolioLoanRequest, TokenResponse tokenResponse) throws ParseException {
        logger.info("ExportServiceImpl - Inside exportAllPortfolioLoans method");
        Page<ManagePortfolioLoansResponse> portfolioLoansPage = portfolioService.managePortfolioLoans(new ManagePortfolioLoanRequest(managePortfolioLoanRequest.getPageable(), managePortfolioLoanRequest.getAssignTo(), managePortfolioLoanRequest.getLoanStatus(), managePortfolioLoanRequest.getPortfolioName(), managePortfolioLoanRequest.getPortfolioNumber(), managePortfolioLoanRequest.getZipcodeFrom(), managePortfolioLoanRequest.getZipcodeTo(), managePortfolioLoanRequest.getBorrowersName(), managePortfolioLoanRequest.getDelLoanId(), managePortfolioLoanRequest.getAssignedStatus(), managePortfolioLoanRequest.getEscalationList(), managePortfolioLoanRequest.getEscalation(), managePortfolioLoanRequest.getSortBy(), managePortfolioLoanRequest.getSortOrder(), managePortfolioLoanRequest.getRestructured(), managePortfolioLoanRequest.getLenderId(),
                managePortfolioLoanRequest.getIsSuppressed(),managePortfolioLoanRequest.getAmountType(),managePortfolioLoanRequest.getAmountFrom(),managePortfolioLoanRequest.getAmountTo(),managePortfolioLoanRequest.getLoanSubStatus(), managePortfolioLoanRequest.getOwnershipIndicator(), managePortfolioLoanRequest.getLastUpdatedBy()), tokenResponse);
        List<ManagePortfolioLoansResponse> portLoanDetailsInfoList = portfolioLoansPage.getContent();

        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {
            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < PORTFOLIO_LOANS_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(PORTFOLIO_LOANS_HEADERS[i]);
            }
            for (ManagePortfolioLoansResponse managePortfolioLoansResponse : portLoanDetailsInfoList) {
                Row excelRow = sheet.createRow(rowIndex);
                excelRow.createCell(0).setCellValue(managePortfolioLoansResponse.getDelLoanId());
                excelRow.createCell(1).setCellValue(managePortfolioLoansResponse.getLoanStatus() == null ? NA : managePortfolioLoansResponse.getLoanStatus().toString());
                excelRow.createCell(2).setCellValue(managePortfolioLoansResponse.getLoanSubStatus() == null ? NA : managePortfolioLoansResponse.getLoanSubStatus().toString());
                excelRow.createCell(3).setCellValue(managePortfolioLoansResponse.getAmountDisbursedToLoanAccount().doubleValue());
                if(managePortfolioLoansResponse.getTotalOutstandingOnTakeoverDate() != null)
                    excelRow.createCell(4).setCellValue(managePortfolioLoansResponse.getTotalOutstandingOnTakeoverDate().doubleValue());
                else
                    excelRow.createCell(4).setCellValue(NA);

                if (managePortfolioLoansResponse.getPrincipalOutstanding() != null)
                    excelRow.createCell(5).setCellValue(managePortfolioLoansResponse.getPrincipalOutstanding().doubleValue());
                else
                    excelRow.createCell(5).setCellValue(NA);

                if (managePortfolioLoansResponse.getOutstandingTillDate() != null)
                    excelRow.createCell(6).setCellValue(managePortfolioLoansResponse.getOutstandingTillDate().doubleValue());
                else
                    excelRow.createCell(6).setCellValue(NA);

                if (managePortfolioLoansResponse.getInterest() != null)
                    excelRow.createCell(7).setCellValue(managePortfolioLoansResponse.getInterest().doubleValue());
                else
                    excelRow.createCell(7).setCellValue(NA);

                if (managePortfolioLoansResponse.getAmountCollected() != null)
                    excelRow.createCell(8).setCellValue(managePortfolioLoansResponse.getAmountCollected().doubleValue());
                else
                    excelRow.createCell(8).setCellValue(NA);

                if(managePortfolioLoansResponse.getLastPaymentDate() != null){
                    excelRow.createCell(9).setCellValue(managePortfolioLoansResponse.getLastPaymentDate());
                    excelRow.getCell(9).setCellStyle(dateCellStyle);
                }
                if (managePortfolioLoansResponse.getLastPaymentAmount() != null)
                    excelRow.createCell(8).setCellValue(managePortfolioLoansResponse.getLastPaymentAmount().doubleValue());
                else
                    excelRow.createCell(8).setCellValue(NA);

                excelRow.createCell(11).setCellValue(managePortfolioLoansResponse.getPortfolioName() == null ? NA : managePortfolioLoansResponse.getPortfolioName());
                excelRow.createCell(12).setCellValue(managePortfolioLoansResponse.getPortfolioNumber() == null ? NA : managePortfolioLoansResponse.getPortfolioNumber());
                excelRow.createCell(13).setCellValue(managePortfolioLoansResponse.getZipcode());
                excelRow.createCell(14).setCellValue(managePortfolioLoansResponse.getLenderId());
                excelRow.createCell(15).setCellValue(managePortfolioLoansResponse.getAssignedTo() == null ? NA : managePortfolioLoansResponse.getAssignedTo());
                excelRow.createCell(16).setCellValue(managePortfolioLoansResponse.getAssignedBy() == null ? NA : managePortfolioLoansResponse.getAssignedBy());
                excelRow.createCell(17).setCellValue(managePortfolioLoansResponse.getIsActive() == Boolean.TRUE ? YES : NO);
                rowIndex++;
            }
            workbook.write(outputStream);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_PORTFOLIOS_LOANS_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_PORTFOLIOS_LOANS_FILE_NAME, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportAllPortfolioLoanSuccessRecords(Long portJobDetailsId, Pageable pageable, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportAllPortfolioLoanSuccessRecords method");

        List<PortSuccessLoans> portSuccessLoansList = portSuccessLoansRepository.findAllByPortJobDetailsIdAndLoanDetailSavedIsNullOrLoanDetailSavedIsFalse(portJobDetailsId);
        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {

            Optional<PortJobDetails> optionalPortJobDetails = portJobDetailsRepository.findById(portJobDetailsId);
            if (optionalPortJobDetails.isEmpty()) {
                throw new NotFoundException(ERROR_TEMPLATE_ID_NOT_FOUND);
            }
            PortJobDetails portJobDetails = optionalPortJobDetails.get();
            Long templateId = portJobDetails.getTemplateId();
            List<MasterExcelHeadersTemplate> masterExcelHeadersTemplateList = masterExcelHeadersTemplateRepository.findAllHeaderNameByTemplateIdOrderByExcelColumnNumber(templateId);
            if (masterExcelHeadersTemplateList.isEmpty())
                throw new NotFoundException(ERROR_EMPTY_LIST);

            List<String> headerList = masterExcelHeadersTemplateList.stream().map(MasterExcelHeadersTemplate::getHeaderName).collect(Collectors.toList());
            int columnIndex = 0;
            Sheet sheet = workbook.createSheet(SHEET1);
            Row row = sheet.createRow(0);
            for (int i = 0; i < headerList.size(); i++) {
                Cell cell = row.createCell(i);
                cell.setCellValue(headerList.get(i));
                columnIndex++;
            }
            Cell additionalCell = row.createCell(columnIndex);
            additionalCell.setCellValue(DEL_UNIQUE_ID);

            Map<String, Long> columnMappings = CommonUtils.getExcelHeaderTemplateMap(templateId);

            for (PortSuccessLoans portSuccessLoans : portSuccessLoansList) {
                Row excelRow = sheet.createRow(rowIndex);
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DEL_ID))).setCellValue(formatDelId(portSuccessLoans.getDelId()));
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LENDER_ID))).setCellValue(portSuccessLoans.getLenderId());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_GENDER))).setCellValue(portSuccessLoans.getGender());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LOAN_DISBURSAL))).setCellValue(portSuccessLoans.getDateOfLoanDisbursal());
                excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LOAN_DISBURSAL))).setCellStyle(dateCellStyle);
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INITIAL_LOAN_AMOUNT))).setCellValue(portSuccessLoans.getInitialLoanAmount().doubleValue());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PRINCIPAL_OUTSTANDING))).setCellValue(portSuccessLoans.getPrincipalOutstanding().doubleValue());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_OUTSTANDING))).setCellValue(portSuccessLoans.getAmountOutstandingOnDate().doubleValue());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LAST_PAYMENT))).setCellValue(portSuccessLoans.getDateOfLastPayment());
                excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LAST_PAYMENT))).setCellStyle(dateCellStyle);
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ZIPCODE))).setCellValue(portSuccessLoans.getZipcode());

                if (portSuccessLoans.getLoanSanctionDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_SANCTION_DATE))).setCellValue(portSuccessLoans.getLoanSanctionDate());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_LOAN_SANCTION_DATE))).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_SANCTION_DATE))).setCellValue(BLANK);

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BORROWERS_NAME))).setCellValue(portSuccessLoans.getBorrowersName() == null ? BLANK : portSuccessLoans.getBorrowersName());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ADDRESS_AS_PER_KYC_DOCUMENT))).setCellValue(portSuccessLoans.getAddressKycDocument() == null ? BLANK : portSuccessLoans.getAddressKycDocument());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EMAIL_ID))).setCellValue(portSuccessLoans.getEmailId() == null ? BLANK : portSuccessLoans.getEmailId());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PHONE_AT_TIME_OF_DISBURSAL))).setCellValue(portSuccessLoans.getPhoneNumberAtTimeOfDisbursal() == null ? BLANK : portSuccessLoans.getPhoneNumberAtTimeOfDisbursal());

                if (portSuccessLoans.getLoanTenure() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_TENURE))).setCellValue(portSuccessLoans.getLoanTenure());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_TENURE))).setCellValue(BLANK);

                if (portSuccessLoans.getLoanInterest() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_INTEREST))).setCellValue(portSuccessLoans.getLoanInterest().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_INTEREST))).setCellValue(BLANK);

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BANK_ACCOUNT_DETAILS_OF_LOAN))).setCellValue(portSuccessLoans.getBankAccountDetailsOfLoan() == null ? BLANK : portSuccessLoans.getBankAccountDetailsOfLoan());

                if (portSuccessLoans.getAmountDisbursedToLoanAccount() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_DISBURSED_TO_LOAN_ACCOUNT))).setCellValue(portSuccessLoans.getAmountDisbursedToLoanAccount().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_DISBURSED_TO_LOAN_ACCOUNT))).setCellValue(BLANK);

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_UTR_NUMBER_FOR_PAYMENT))).setCellValue(portSuccessLoans.getUtrNumberForPayment() == null ? BLANK : portSuccessLoans.getUtrNumberForPayment());

                if (portSuccessLoans.getInterestValue() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INTEREST_VALUE))).setCellValue(portSuccessLoans.getInterestValue().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INTEREST_VALUE))).setCellValue(BLANK);

                if (portSuccessLoans.getPenalInterestValue() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PENAL_INTEREST_VALUE))).setCellValue(portSuccessLoans.getPenalInterestValue().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PENAL_INTEREST_VALUE))).setCellValue(BLANK);

                if (portSuccessLoans.getDpd() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DPD))).setCellValue(portSuccessLoans.getDpd());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DPD))).setCellValue(BLANK);

                if (portSuccessLoans.getNoOfPayments() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NUMBER_OF_PAYMENTS))).setCellValue(portSuccessLoans.getNoOfPayments());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NUMBER_OF_PAYMENTS))).setCellValue(BLANK);

                if (portSuccessLoans.getAmount() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT))).setCellValue(portSuccessLoans.getAmount().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT))).setCellValue(BLANK);

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_MODE_OF_PAYMENT))).setCellValue(portSuccessLoans.getModeOfPayment() == null ? BLANK : portSuccessLoans.getModeOfPayment());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NEFT_OR_UPI_DETAILS))).setCellValue(portSuccessLoans.getNeftOrUpiDetails() == null ? BLANK : portSuccessLoans.getNeftOrUpiDetails());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CURRENT_POSTAL_ADDRESS))).setCellValue(portSuccessLoans.getCurrentPostalAddress() == null ? BLANK : portSuccessLoans.getCurrentPostalAddress());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CURRENT_PHONE_NUMBER))).setCellValue(portSuccessLoans.getCurrentPhoneNumber() == null ? BLANK : portSuccessLoans.getCurrentPhoneNumber());

                if (portSuccessLoans.getNumberOfEmiPaid() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NUMBER_OF_EMI_PAID))).setCellValue(portSuccessLoans.getNumberOfEmiPaid());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NUMBER_OF_EMI_PAID))).setCellValue(BLANK);

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_DOCUMENT))).setCellValue(portSuccessLoans.getLoanDocument() == null ? BLANK : portSuccessLoans.getLoanDocument());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_DOCUMENT_MAIL))).setCellValue(portSuccessLoans.getLoanDocumentMail() == null ? BLANK : portSuccessLoans.getLoanDocumentMail());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BUREAU_REPORTING_BY_ORIGINAL_LENDER))).setCellValue(portSuccessLoans.getBureauReportingByOriginalLender() == null ? BLANK : portSuccessLoans.getBureauReportingByOriginalLender());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PURPOSE_LOAN))).setCellValue(portSuccessLoans.getPurposeOfLoan() == null ? BLANK : portSuccessLoans.getPurposeOfLoan());

                if (portSuccessLoans.getFamilyIncome() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_FAMILY_INCOME))).setCellValue(portSuccessLoans.getFamilyIncome().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_FAMILY_INCOME))).setCellValue(BLANK);

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_RESTRUCTURED))).setCellValue(portSuccessLoans.getRestructured());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_IF_RESTRUCTURED_ORIGINAL_LOAN_DETAILS))).setCellValue(portSuccessLoans.getIfRestructuredOriginalLoanDetails() == null ? BLANK : portSuccessLoans.getIfRestructuredOriginalLoanDetails());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ANY_LEGAL_ACTION))).setCellValue(portSuccessLoans.getAnyLegalAction() == null ? BLANK : portSuccessLoans.getAnyLegalAction());

                if (portSuccessLoans.getDateOfBirth() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_BIRTH))).setCellValue(portSuccessLoans.getDateOfBirth());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_BIRTH))).setCellStyle(dateCellStyle);
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_BIRTH))).setCellValue(BLANK);

                if (portSuccessLoans.getAadhaarNumber() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AADHAAR_NUMBER))).setCellValue(portSuccessLoans.getAadhaarNumber());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AADHAAR_NUMBER))).setCellValue(BLANK);

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PAN_CARD_NUMBER))).setCellValue(portSuccessLoans.getPanCardNumber() == null ? BLANK : portSuccessLoans.getPanCardNumber());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE))).setCellValue(portSuccessLoans.getDrivingLicenceNumber() == null ? BLANK : portSuccessLoans.getDrivingLicenceNumber());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_NUMBER))).setCellValue(portSuccessLoans.getPassportNumber() == null ? BLANK : portSuccessLoans.getPassportNumber());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_VOTERS_ID_NUMBER))).setCellValue(portSuccessLoans.getVotersIdNumber() == null ? BLANK : portSuccessLoans.getVotersIdNumber());

                if (portSuccessLoans.getLastPaymentAmount() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LAST_PAYMENT_AMOUNT))).setCellValue(portSuccessLoans.getLastPaymentAmount().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LAST_PAYMENT_AMOUNT))).setCellValue(BLANK);

                if(portSuccessLoans.getNocSentDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NOC_SENT_DATE))).setCellValue(portSuccessLoans.getNocSentDate());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_NOC_SENT_DATE))).setCellStyle(dateCellStyle);
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NOC_SENT_DATE))).setCellValue(BLANK);

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BRANCH_ADDRESS))).setCellValue(portSuccessLoans.getBranchAddress() == null ? BLANK : portSuccessLoans.getBranchAddress());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BORROWERS_KYC_NUMBER))).setCellValue(portSuccessLoans.getBorrowerKycNumber() == null ? BLANK : portSuccessLoans.getBorrowerKycNumber());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BANK_ACCOUNT_NUMBER))).setCellValue(portSuccessLoans.getBankAccountNumber() == null ? BLANK : portSuccessLoans.getBankAccountNumber());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BANK_IFSC))).setCellValue(portSuccessLoans.getBankIfsc() == null ? BLANK : portSuccessLoans.getBankIfsc());

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EMAIL_ID2))).setCellValue(portSuccessLoans.getEmailId2() == null ? BLANK : portSuccessLoans.getEmailId2());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OFFICE_PHONE_NUMBER))).setCellValue(portSuccessLoans.getOfficePhoneNumber() == null ? BLANK : portSuccessLoans.getOfficePhoneNumber());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OTHER_NUMBER))).setCellValue(portSuccessLoans.getOtherNumber() == null ? BLANK : portSuccessLoans.getOtherNumber());

                if (portSuccessLoans.getZipcode2() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ZIPCODE2))).setCellValue(portSuccessLoans.getZipcode2());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ZIPCODE2))).setCellValue(BLANK);

                if(portSuccessLoans.getKycDocs() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_KYC_DOCS))).setCellValue(portSuccessLoans.getKycDocs());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_KYC_DOCS))).setCellValue(BLANK);

                if(portSuccessLoans.getDrivingLicenseIssueDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_ISSUE_DATE))).setCellValue(portSuccessLoans.getDrivingLicenseIssueDate());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_ISSUE_DATE))).setCellStyle(dateCellStyle);
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_ISSUE_DATE))).setCellValue(BLANK);

                if(portSuccessLoans.getDrivingLicenseExpiryDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_EXPIRY_DATE))).setCellValue(portSuccessLoans.getDrivingLicenseExpiryDate());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_EXPIRY_DATE))).setCellStyle(dateCellStyle);
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_EXPIRY_DATE))).setCellValue(BLANK);

                if(portSuccessLoans.getPassportIssueDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_ISSUE_DATE))).setCellValue(portSuccessLoans.getPassportIssueDate());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_ISSUE_DATE))).setCellStyle(dateCellStyle);
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_ISSUE_DATE))).setCellValue(BLANK);

                if(portSuccessLoans.getPassportExpiryDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_EXPIRY_DATE))).setCellValue(portSuccessLoans.getPassportExpiryDate());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_EXPIRY_DATE))).setCellStyle(dateCellStyle);
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_EXPIRY_DATE))).setCellValue(BLANK);

                if(portSuccessLoans.getRationCardNumber() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_RATION_CARD_NUMBER))).setCellValue(portSuccessLoans.getRationCardNumber());
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_RATION_CARD_NUMBER))).setCellValue(BLANK);

                if(portSuccessLoans.getOtherOvd() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OTHER_OVD))).setCellValue(portSuccessLoans.getOtherOvd());
                }else {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OTHER_OVD))).setCellValue(BLANK);
                }

                if(portSuccessLoans.getLoanPurchasedIntimationToBorrower() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_PURCHASED_INTIMATION_TO_BORROWER))).setCellValue(portSuccessLoans.getLoanPurchasedIntimationToBorrower());
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_PURCHASED_INTIMATION_TO_BORROWER))).setCellValue(BLANK);

                if(portSuccessLoans.getPrincipalOutstandingOnTakeoverDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PRINCIPAL_OUTSTANDING_ON_TAKE_OVER_DATE))).setCellValue(portSuccessLoans.getPrincipalOutstandingOnTakeoverDate().doubleValue());
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PRINCIPAL_OUTSTANDING_ON_TAKE_OVER_DATE))).setCellValue(BLANK);

                if(portSuccessLoans.getTotalOutstandingOnTakeoverDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_TOTAL_OUTSTANDING_ON_TAKE_OVER_DATE))).setCellValue(portSuccessLoans.getTotalOutstandingOnTakeoverDate().doubleValue());
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_TOTAL_OUTSTANDING_ON_TAKE_OVER_DATE))).setCellValue(BLANK);

                if(portSuccessLoans.getDateOfLastPaymentOnTakeoverDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LAST_PAYMENT_ON_TAKE_OVER_DATE))).setCellValue(portSuccessLoans.getDateOfLastPaymentOnTakeoverDate());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LAST_PAYMENT_ON_TAKE_OVER_DATE))).setCellStyle(dateCellStyle);
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LAST_PAYMENT_ON_TAKE_OVER_DATE))).setCellValue(BLANK);

                if(portSuccessLoans.getInterestAmountOnTakeoverDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INTEREST_AMOUNT_ON_TAKE_OVER_DATE))).setCellValue(portSuccessLoans.getInterestAmountOnTakeoverDate().doubleValue());
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INTEREST_AMOUNT_ON_TAKE_OVER_DATE))).setCellValue(BLANK);

                if(portSuccessLoans.getPenalInterestAmountOnTakeoverDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PENAL_INTEREST_AMOUNT_ON_TAKE_OVER_DATE))).setCellValue(portSuccessLoans.getPenalInterestAmountOnTakeoverDate().doubleValue());
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PENAL_INTEREST_AMOUNT_ON_TAKE_OVER_DATE))).setCellValue(BLANK);

                if(portSuccessLoans.getEmiAmount() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EMI_AMOUNT))).setCellValue(portSuccessLoans.getEmiAmount().doubleValue());
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EMI_AMOUNT))).setCellValue(BLANK);

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PAYMENT_FREQUENCY))).setCellValue(portSuccessLoans.getPaymentFrequency() == null ? BLANK : portSuccessLoans.getPaymentFrequency());

                if(portSuccessLoans.getDpdOnTakeoverDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DPD_ON_TAKE_OVER_DATE))).setCellValue(portSuccessLoans.getDpdOnTakeoverDate());
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DPD_ON_TAKE_OVER_DATE))).setCellValue(BLANK);

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OCCUPATION_TYPE_OF_BORROWER))).setCellValue(portSuccessLoans.getOccupationTypeOfBorrower()== null ? BLANK : portSuccessLoans.getOccupationTypeOfBorrower());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INCOME_FREQ))).setCellValue(portSuccessLoans.getIncomeFreq()== null ? BLANK : portSuccessLoans.getIncomeFreq());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OWNERSHIP_INDICATOR))).setCellValue(portSuccessLoans.getOwnershipIndicator()== null ? BLANK : portSuccessLoans.getOwnershipIndicator());

                if(portSuccessLoans.getNoOfPaymentsDone() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NO_OF_PAYMENT_DONE))).setCellValue(portSuccessLoans.getNoOfPaymentsDone());
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NO_OF_PAYMENT_DONE))).setCellValue(BLANK);

                if(portSuccessLoans.getAccountClosedSettledDate() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ACCOUNT_CLOSED_SETTLED_DATE))).setCellValue(portSuccessLoans.getAccountClosedSettledDate());
                    excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_ACCOUNT_CLOSED_SETTLED_DATE))).setCellStyle(dateCellStyle);
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ACCOUNT_CLOSED_SETTLED_DATE))).setCellValue(BLANK);

                if(portSuccessLoans.getBureauScore() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BUREAU_SCORE))).setCellValue(portSuccessLoans.getBureauScore().doubleValue());
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BUREAU_SCORE))).setCellValue(BLANK);

                if(portSuccessLoans.getInternalScore() != null) {
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INTERNAL_SCORE))).setCellValue(portSuccessLoans.getInternalScore().doubleValue());
                }else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INTERNAL_SCORE))).setCellValue(BLANK);

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_EACH_PAYMENT))).setCellValue(portSuccessLoans.getDateOfEachPayment()== null ? BLANK : portSuccessLoans.getDateOfEachPayment());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_OF_EACH_PAYMENT))).setCellValue(portSuccessLoans.getAmountOfEachPayment()== null ? BLANK : portSuccessLoans.getAmountOfEachPayment());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_STATEMENT_OF_ACCOUNT))).setCellValue(portSuccessLoans.getStatementOfAccount()== null ? BLANK : portSuccessLoans.getStatementOfAccount());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PROCESS_NOTE))).setCellValue(portSuccessLoans.getProcessNote()== null ? BLANK : portSuccessLoans.getProcessNote());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_TAKEN))).setCellValue(portSuccessLoans.getLoanTaken()== null ? BLANK : portSuccessLoans.getLoanTaken());

                if (portSuccessLoans.getAmountRecoveredByLender() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_RECOVERED_BY_LENDER))).setCellValue(portSuccessLoans.getAmountRecoveredByLender().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_RECOVERED_BY_LENDER))).setCellValue(BLANK);

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_STATUS))).setCellValue(portSuccessLoans.getLoanStatus() == null ? BLANK : portSuccessLoans.getLoanStatus());

                if (portSuccessLoans.getExcessPayment() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EXCESS_PAYMENT))).setCellValue(portSuccessLoans.getAmount().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EXCESS_PAYMENT))).setCellValue(BLANK);

                excelRow.createCell(headerList.size()).setCellValue(portSuccessLoans.getDelLoanId());
                rowIndex++;
            }
            workbook.write(outputStream);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_SUCCESS_RECORDS_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_SUCCESS_RECORDS_FILE_NAME, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportAllPaymentAccountStatementSuccessRecords(Long templateId, Long paymentDetailsId, Pageable pageable, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportAllPaymentAccountStatementSuccessRecords method");
        Page<PaymentAccountStatement> paymentAccountStatementsPage = paymentService.fetchAccountStatementSuccessRecords(templateId, paymentDetailsId, pageable);
        List<PaymentAccountStatement> paymentAccountStatementsList = paymentAccountStatementsPage.getContent();
        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            Sheet sheet = workbook.createSheet();
            Row headerRow = sheet.createRow(0);
            List<MasterExcelHeadersTemplate> masterExcelHeadersTemplateList = masterExcelHeadersTemplateRepository.findAllHeaderNameByTemplateIdOrderByExcelColumnNumber(templateId);
            if (masterExcelHeadersTemplateList.isEmpty()) {
                throw new NotFoundException(ERROR_EMPTY_LIST);
            }
            List<String> headerList = masterExcelHeadersTemplateList.stream().map(MasterExcelHeadersTemplate::getHeaderName).collect(Collectors.toList());
            for (int i = 0; i < headerList.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headerList.get(i));
            }
            int rowIndex = 1;
            Map<String, Long> columnMappings = CommonUtils.getExcelHeaderTemplateMap(templateId);
            for (PaymentAccountStatement paymentAccountStatement : paymentAccountStatementsList) {
                Row dataRow = sheet.createRow(rowIndex);
                dataRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE))).setCellValue(paymentAccountStatement.getDate());
                dataRow.getCell(Math.toIntExact(columnMappings.get(KEY_DATE))).setCellStyle(dateCellStyle);
                dataRow.createCell(Math.toIntExact(columnMappings.get(KEY_NARRATION))).setCellValue(paymentAccountStatement.getNarration());
                dataRow.createCell(Math.toIntExact(columnMappings.get(KEY_CHEQUE_NO))).setCellValue(paymentAccountStatement.getChequeOrReferenceNumber());
                dataRow.createCell(Math.toIntExact(columnMappings.get(KEY_VALUE_DATE))).setCellValue(paymentAccountStatement.getValueDate());
                dataRow.getCell(Math.toIntExact(columnMappings.get(KEY_VALUE_DATE))).setCellStyle(dateCellStyle);
                dataRow.createCell(Math.toIntExact(columnMappings.get(KEY_DEPOSIT_AMOUNT))).setCellValue(String.valueOf(paymentAccountStatement.getDepositAmount()));
                rowIndex++;
            }
            workbook.write(outputStream);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_PAYMENT_ACCOUNT_STATEMENT_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_PAYMENT_ACCOUNT_STATEMENT_FILE_NAME, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse  exportAllPaymentAccountStatementErrorRecords(Long paymentDetailsId, UploadErrorType uploadErrorType, TokenResponse tokenResponse) throws IOException {
        logger.info("ExportServiceImpl - Inside exportAllPaymentAccountStatementErrorRecords method");
        List<PaymentAccountStatementError> paymentAccountStatementErrorList = paymentAccountStatementErrorRepository.findByPaymentDetailsIdAndUploadErrorType(paymentDetailsId, uploadErrorType);
        if (paymentAccountStatementErrorList.isEmpty()) {
            throw new NotFoundException(ERROR_EMPTY_LIST);
        }
        Workbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Sheet sheet = workbook.createSheet(PAYMENT_ACCOUNT_STATEMENT_SHEET);
        Row headerRow = sheet.createRow(0);
        CellStyle redStyle = redCellStyle(workbook.createCellStyle(), workbook.createFont());
        CellStyle whiteStyle = whiteCellStyle(workbook.createCellStyle(), workbook.createFont());
        for (int i = 0; i < PAYMENT_ACCOUNT_STATEMENT_SUCCESS_RECORDS_HEADERS.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(PAYMENT_ACCOUNT_STATEMENT_SUCCESS_RECORDS_HEADERS[i]);
        }
        Cell additionalCell = headerRow.createCell(PAYMENT_ACCOUNT_STATEMENT_SUCCESS_RECORDS_HEADERS.length);
        additionalCell.setCellValue(ERROR_REASONS);
        Row dataRow = null;
        int rowIndexx = 1;
        for (PaymentAccountStatementError accountStatementError : paymentAccountStatementErrorList) {
            dataRow = sheet.createRow(rowIndexx);
            matchPaymentAccountStatementErrorCell(dataRow.createCell(0), accountStatementError.getDate() == null ? BLANK : accountStatementError.getDate(), accountStatementError.getErrorReasons(), redStyle, whiteStyle);
            matchPaymentAccountStatementErrorCell(dataRow.createCell(1), accountStatementError.getNarration() == null ? BLANK : accountStatementError.getNarration(), accountStatementError.getErrorReasons(), redStyle, whiteStyle);
            matchPaymentAccountStatementErrorCell(dataRow.createCell(2), accountStatementError.getChequeOrReferenceNumber() == null ? BLANK : accountStatementError.getChequeOrReferenceNumber(), accountStatementError.getErrorReasons(), redStyle, whiteStyle);
            matchPaymentAccountStatementErrorCell(dataRow.createCell(3), accountStatementError.getValueDate() == null ? BLANK : accountStatementError.getValueDate(), accountStatementError.getErrorReasons(), redStyle, whiteStyle);
            matchPaymentAccountStatementErrorCell(dataRow.createCell(4), accountStatementError.getDepositAmount() == null ? BLANK : accountStatementError.getDepositAmount(), accountStatementError.getErrorReasons(), redStyle, whiteStyle);
            dataRow.createCell(5).setCellValue(accountStatementError.getErrorReasons().toString());
            rowIndexx++;
        }
        workbook.write(outputStream);
        workbook.close();
        if (uploadErrorType == UploadErrorType.ERROR){
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_ERROR_PAYMENT_ACCOUNT_STATEMENT_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_ERROR_PAYMENT_ACCOUNT_STATEMENT_FILE_NAME, outputStream.toByteArray());
        } else{
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_DUPLICATE_PAYMENT_ACCOUNT_STATEMENT_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_DUPLICATE_PAYMENT_ACCOUNT_STATEMENT_FILE_NAME, outputStream.toByteArray());
        }
    }

    @Override
    public TemplateDownloadResponse exportAllPortfolioLoanErrorRecords(Long portfolioDetailsId, UploadErrorType uploadErrorType, TokenResponse tokenResponse) throws IOException {
        logger.info("ExportServiceImpl - Inside exportAllPortfolioLoanErrorRecords method");
        List<PortLoanError> portLoanErrorList = portLoanErrorRepository.findByPortfolioDetailsIdAndUploadErrorType(portfolioDetailsId, uploadErrorType);
        if (portLoanErrorList.isEmpty()) {
            throw new NotFoundException(ERROR_EMPTY_LIST);
        }
        Workbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Sheet sheet = workbook.createSheet(SHEET1);
        Row headerRow = sheet.createRow(0);
        CellStyle redStyle = redCellStyle(workbook.createCellStyle(), workbook.createFont());
        CellStyle whiteStyle = whiteCellStyle(workbook.createCellStyle(), workbook.createFont());
        List<MasterExcelHeadersTemplate> masterExcelHeadersTemplateList = masterExcelHeadersTemplateRepository.findAllHeaderNameByTemplateIdOrderByExcelColumnNumber(PORTFOLIO_TEMPLATE_ID);
        if (masterExcelHeadersTemplateList.isEmpty()) {
            throw new NotFoundException(ERROR_EMPTY_LIST);
        }
        List<String> headerList = masterExcelHeadersTemplateList.stream().map(MasterExcelHeadersTemplate::getHeaderName).collect(Collectors.toList());
        for (int i = 0; i < headerList.size(); i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headerList.get(i));
        }
        Cell additionalCell = headerRow.createCell(headerList.size());
        additionalCell.setCellValue(ERROR_REASONS);
        Row excelRow;
        int rowIndex = 1;
        Map<String, Long> columnMappings = CommonUtils.getExcelHeaderTemplateMap((long)TemplateType.PORTFOLIO.value());
        for (PortLoanError loanError : portLoanErrorList) {
            excelRow = sheet.createRow(rowIndex);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DEL_ID))), loanError.getDelId() == null ? BLANK : loanError.getDelId(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LENDER_ID))), loanError.getLenderId() == null ? BLANK : loanError.getLenderId(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_GENDER))), loanError.getGender() == null ? BLANK : loanError.getGender(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LOAN_DISBURSAL))), loanError.getDateOfLoanDisbursal() == null ? BLANK : loanError.getDateOfLoanDisbursal(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INITIAL_LOAN_AMOUNT))), loanError.getInitialLoanAmount() == null ? BLANK : loanError.getInitialLoanAmount(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PRINCIPAL_OUTSTANDING))), loanError.getPrincipalOutstanding() == null ? BLANK : loanError.getPrincipalOutstanding(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_OUTSTANDING))), loanError.getAmountOutstandingOnDate() == null ? BLANK : loanError.getAmountOutstandingOnDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LAST_PAYMENT))), loanError.getDateOfLastPayment() == null ? BLANK : loanError.getDateOfLastPayment(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ZIPCODE))), loanError.getZipcode() == null ? BLANK : loanError.getZipcode(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_SANCTION_DATE))), loanError.getLoanSanctionDate() == null ? BLANK : loanError.getLoanSanctionDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BORROWERS_NAME))), loanError.getBorrowersName() == null ? BLANK : loanError.getBorrowersName(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ADDRESS_AS_PER_KYC_DOCUMENT))), loanError.getAddressKycDocument() == null ? BLANK : loanError.getAddressKycDocument(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EMAIL_ID))), loanError.getEmailId() == null ? BLANK : loanError.getEmailId(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PHONE_AT_TIME_OF_DISBURSAL))), loanError.getPhoneNumberAtTimeOfDisbursal() == null ? BLANK : loanError.getPhoneNumberAtTimeOfDisbursal(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_TENURE))), loanError.getLoanTenure() == null ? BLANK : loanError.getLoanTenure(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_INTEREST))), loanError.getLoanInterest() == null ? BLANK : loanError.getLoanInterest(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BANK_ACCOUNT_DETAILS_OF_LOAN))), loanError.getBankAccountDetailsOfLoan() == null ? BLANK : loanError.getBankAccountDetailsOfLoan(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_DISBURSED_TO_LOAN_ACCOUNT))), loanError.getAmountDisbursedToLoanAccount() == null ? BLANK : loanError.getAmountDisbursedToLoanAccount(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_UTR_NUMBER_FOR_PAYMENT))), loanError.getUtrNumberForPayment() == null ? BLANK : loanError.getUtrNumberForPayment(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INTEREST_VALUE))), loanError.getInterestValue() == null ? BLANK : loanError.getInterestValue(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PENAL_INTEREST_VALUE))), loanError.getPenalInterestValue() == null ? BLANK : loanError.getPenalInterestValue(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DPD))), loanError.getDpd() == null ? BLANK : loanError.getDpd(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NUMBER_OF_PAYMENTS))), loanError.getNoOfPayments() == null ? BLANK : loanError.getNoOfPayments(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT))), loanError.getAmount() == null ? BLANK : loanError.getAmount(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_MODE_OF_PAYMENT))), loanError.getModeOfPayment() == null ? BLANK : loanError.getModeOfPayment(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NEFT_OR_UPI_DETAILS))), loanError.getNeftOrUpiDetails() == null ? BLANK : loanError.getNeftOrUpiDetails(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CURRENT_POSTAL_ADDRESS))), loanError.getCurrentPostalAddress() == null ? BLANK : loanError.getCurrentPostalAddress(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CURRENT_PHONE_NUMBER))), loanError.getCurrentPhoneNumber() == null ? BLANK : loanError.getCurrentPhoneNumber(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NUMBER_OF_EMI_PAID))), loanError.getNumberOfEmiPaid() == null ? BLANK : loanError.getNumberOfEmiPaid(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_DOCUMENT))), loanError.getLoanDocument() == null ? BLANK : loanError.getLoanDocument(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_DOCUMENT_MAIL))), loanError.getLoanDocumentMail() == null ? BLANK : loanError.getLoanDocumentMail(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BUREAU_REPORTING_BY_ORIGINAL_LENDER))), loanError.getBureauReportingByOriginalLender() == null ? BLANK : loanError.getBureauReportingByOriginalLender(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PURPOSE_LOAN))), loanError.getPurposeOfLoan() == null ? BLANK : loanError.getPurposeOfLoan(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_FAMILY_INCOME))), loanError.getFamilyIncome() == null ? BLANK : loanError.getFamilyIncome(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_RESTRUCTURED))), loanError.getRestructured() == null ? BLANK : loanError.getRestructured(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_IF_RESTRUCTURED_ORIGINAL_LOAN_DETAILS))), loanError.getIfRestructuredOriginalLoanDetails() == null ? BLANK : loanError.getIfRestructuredOriginalLoanDetails(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ANY_LEGAL_ACTION))), loanError.getAnyLegalAction() == null ? BLANK : loanError.getAnyLegalAction(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_BIRTH))), loanError.getDateOfBirth() == null ? BLANK : loanError.getDateOfBirth(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AADHAAR_NUMBER))), loanError.getAadhaarNumber() == null ? BLANK : loanError.getAadhaarNumber(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PAN_CARD_NUMBER))), loanError.getPanCardNumber() == null ? BLANK : loanError.getPanCardNumber(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE))), loanError.getDrivingLicenceNumber() == null ? BLANK : loanError.getDrivingLicenceNumber(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_NUMBER))), loanError.getPassportNumber() == null ? BLANK : loanError.getPassportNumber(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_VOTERS_ID_NUMBER))), loanError.getVotersIdNumber() == null ? BLANK : loanError.getVotersIdNumber(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LAST_PAYMENT_AMOUNT))), loanError.getLastPaymentAmount() == null ? BLANK : loanError.getLastPaymentAmount(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NOC_SENT_DATE))), loanError.getNocSentDate() == null ? BLANK : loanError.getNocSentDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_RECOVERED_BY_LENDER))), loanError.getAmountRecoveredByLender() == null ? BLANK : loanError.getAmountRecoveredByLender(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_STATUS))), loanError.getLoanStatus() == null ? BLANK : loanError.getLoanStatus(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BORROWERS_KYC_NUMBER))), loanError.getBorrowerKycNumber() == null ? BLANK : loanError.getBorrowerKycNumber(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BANK_ACCOUNT_NUMBER))), loanError.getBankAccountNumber() == null ? BLANK : loanError.getBankAccountNumber(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BANK_IFSC))), loanError.getBankIfsc() == null ? BLANK : loanError.getBankIfsc(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BRANCH_ADDRESS))), loanError.getBranchAddress() == null ? BLANK : loanError.getBranchAddress(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EMAIL_ID2))), loanError.getEmailId2() == null ? BLANK : loanError.getEmailId2(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OFFICE_PHONE_NUMBER))), loanError.getOfficePhoneNumber() == null ? BLANK : loanError.getOfficePhoneNumber(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OTHER_NUMBER))), loanError.getOtherNumber() == null ? BLANK : loanError.getOtherNumber(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ZIPCODE2))), loanError.getZipcode2() == null ? BLANK : loanError.getZipcode2(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_KYC_DOCS))), loanError.getKycDocs() == null ? BLANK : loanError.getKycDocs(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_ISSUE_DATE))), loanError.getDrivingLicenseIssueDate() == null ? BLANK : loanError.getDrivingLicenseIssueDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_EXPIRY_DATE))), loanError.getDrivingLicenseExpiryDate() == null ? BLANK : loanError.getDrivingLicenseExpiryDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_ISSUE_DATE))), loanError.getPassportIssueDate() == null ? BLANK : loanError.getPassportIssueDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_EXPIRY_DATE))), loanError.getPassportExpiryDate() == null ? BLANK : loanError.getPassportExpiryDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_RATION_CARD_NUMBER))), loanError.getRationCardNumber() == null ? BLANK : loanError.getRationCardNumber(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OTHER_OVD))), loanError.getOtherOvd() == null ? BLANK : loanError.getOtherOvd(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_PURCHASED_INTIMATION_TO_BORROWER))), loanError.getLoanPurchasedIntimationToBorrower() == null ? BLANK : loanError.getLoanPurchasedIntimationToBorrower(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PRINCIPAL_OUTSTANDING_ON_TAKE_OVER_DATE))), loanError.getPrincipalOutstandingOnTakeoverDate() == null ? BLANK : loanError.getPrincipalOutstandingOnTakeoverDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_TOTAL_OUTSTANDING_ON_TAKE_OVER_DATE))), loanError.getTotalOutstandingOnTakeoverDate() == null ? BLANK : loanError.getTotalOutstandingOnTakeoverDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LAST_PAYMENT_ON_TAKE_OVER_DATE))), loanError.getDateOfLastPaymentOnTakeoverDate() == null ? BLANK : loanError.getDateOfLastPaymentOnTakeoverDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INTEREST_AMOUNT_ON_TAKE_OVER_DATE))), loanError.getInterestAmountOnTakeoverDate() == null ? BLANK : loanError.getInterestAmountOnTakeoverDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PENAL_INTEREST_AMOUNT_ON_TAKE_OVER_DATE))), loanError.getPenalInterestAmountOnTakeoverDate() == null ? BLANK : loanError.getPenalInterestAmountOnTakeoverDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EMI_AMOUNT))), loanError.getEmiAmount() == null ? BLANK : loanError.getEmiAmount(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PAYMENT_FREQUENCY))), loanError.getPaymentFrequency() == null ? BLANK : loanError.getPaymentFrequency(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DPD_ON_TAKE_OVER_DATE))), loanError.getDpdOnTakeoverDate() == null ? BLANK : loanError.getDpdOnTakeoverDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OCCUPATION_TYPE_OF_BORROWER))), loanError.getOccupationTypeOfBorrower() == null ? BLANK : loanError.getOccupationTypeOfBorrower(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INCOME_FREQ))), loanError.getIncomeFreq() == null ? BLANK : loanError.getIncomeFreq(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_OWNERSHIP_INDICATOR))), loanError.getOwnershipIndicator() == null ? BLANK : loanError.getOwnershipIndicator(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_NO_OF_PAYMENT_DONE))), loanError.getNoOfPaymentsDone() == null ? BLANK : loanError.getNoOfPaymentsDone(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_ACCOUNT_CLOSED_SETTLED_DATE))), loanError.getAccountClosedSettledDate() == null ? BLANK : loanError.getAccountClosedSettledDate(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_BUREAU_SCORE))), loanError.getBureauScore() == null ? BLANK : loanError.getBureauScore(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INTERNAL_SCORE))), loanError.getInternalScore() == null ? BLANK : loanError.getInternalScore(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_EACH_PAYMENT))), loanError.getDateOfEachPayment() == null ? BLANK : loanError.getDateOfEachPayment(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_OF_EACH_PAYMENT))), loanError.getAmountOfEachPayment() == null ? BLANK : loanError.getAmountOfEachPayment(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_STATEMENT_OF_ACCOUNT))), loanError.getStatementOfAccount() == null ? BLANK : loanError.getStatementOfAccount(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PROCESS_NOTE))), loanError.getProcessNote() == null ? BLANK : loanError.getProcessNote(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LOAN_TAKEN))), loanError.getLoanTaken() == null ? BLANK : loanError.getLoanTaken(), loanError.getErrorReasons(), redStyle, whiteStyle);
            matchCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_EXCESS_PAYMENT))), loanError.getExcessPayment() == null ? BLANK : loanError.getExcessPayment(), loanError.getErrorReasons(), redStyle, whiteStyle);

            excelRow.createCell(headerList.size()).setCellValue(loanError.getErrorReasons().toString());
            rowIndex++;
        }
        workbook.write(outputStream);
        workbook.close();
        if (uploadErrorType == UploadErrorType.ERROR) {
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_ERROR_PORTFOLIO_TEMPLATE_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_ERROR_PORTFOLIO_TEMPLATE_FILE_NAME, outputStream.toByteArray());
        } else{
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_DUPLICATE_PORTFOLIO_TEMPLATE_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_DUPLICATE_PORTFOLIO_TEMPLATE_FILE_NAME, outputStream.toByteArray());
        }
    }

    @Override
    public TemplateDownloadResponse exportDailyReports(List<String> portfolioName, List<String> portfolioNumber, List<LoanStatus> loanStatuses, List<LoanSubStatus> loanSubStatuses, TokenResponse tokenResponse, Pageable pageable) {
        logger.info("ExportServiceImpl - Inside exportDailyReports method");
        Page<ReportsResponse> dailyReportsPage = reportsService.fetchDailyReports(portfolioName, portfolioNumber, loanStatuses, loanSubStatuses, tokenResponse, pageable);
        List<ReportsResponse> dailyReportsList = dailyReportsPage.getContent();

        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {
            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < REPORTS_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(REPORTS_HEADERS[i]);
            }

            for (ReportsResponse reportsResponse : dailyReportsList) {
                Row excelRow = sheet.createRow(rowIndex);
                excelRow.createCell(0).setCellValue(reportsResponse.getPortfolioName() == null ? NA : reportsResponse.getPortfolioName());
                excelRow.createCell(1).setCellValue(reportsResponse.getPortfolioNumber() == null ? NA : reportsResponse.getPortfolioNumber());
                excelRow.createCell(2).setCellValue(NA);
                excelRow.createCell(3).setCellValue(reportsResponse.getDelLoanId() == null ? NA : reportsResponse.getDelLoanId());
                excelRow.createCell(4).setCellValue(NA);
                excelRow.createCell(5).setCellValue(reportsResponse.getCurrentPhoneNumber() == null ? NA : reportsResponse.getCurrentPhoneNumber());
                excelRow.createCell(6).setCellValue(reportsResponse.getCurrentPostalAddress() == null ? NA : reportsResponse.getCurrentPostalAddress());
                excelRow.createCell(7).setCellValue(reportsResponse.getPanCardNumber() == null ? NA : reportsResponse.getPanCardNumber());

                if (reportsResponse.getAadhaarNumber() != null)
                    excelRow.createCell(8).setCellValue(reportsResponse.getAadhaarNumber());
                else
                    excelRow.getCell(8).setCellValue(NA);

                excelRow.createCell(9).setCellValue(NA);
                excelRow.createCell(10).setCellValue(NA);
                excelRow.createCell(11).setCellValue(NA);
                excelRow.createCell(12).setCellValue(NA);
                excelRow.createCell(13).setCellValue(NA);
                excelRow.createCell(14).setCellValue(NA);
                excelRow.createCell(15).setCellValue(NA);
                excelRow.createCell(16).setCellValue(NA);
                excelRow.createCell(17).setCellValue(String.valueOf(reportsResponse.getLoanStatus() == null ? NA : reportsResponse.getLoanStatus()));
                excelRow.createCell(18).setCellValue(String.valueOf(reportsResponse.getLoanSubStatus() == null ? NA : reportsResponse.getLoanSubStatus()));
                excelRow.createCell(19).setCellValue(reportsResponse.getNocSent() == Boolean.TRUE ? YES : NO);
                excelRow.createCell(20).setCellValue(NA);
                excelRow.createCell(21).setCellValue(NA);
                excelRow.createCell(22).setCellValue(NA);

                rowIndex++;
            }
            workbook.write(outputStream);
            return new TemplateDownloadResponse(EXPORT_DAILY_REPORTS_FILE_NAME, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportAdvancedReports(AdvancedReportsRequest advancedReportsRequest, TokenResponse tokenResponse, final Pageable pageable) {
        logger.info("ExportServiceImpl - Inside exportAdvanceReports method");
        Page<ReportsResponse> dailyReportsPage = reportsService.fetchReports(advancedReportsRequest, tokenResponse, pageable);
        List<ReportsResponse> dailyReportsList = dailyReportsPage.getContent();

        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {
            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < REPORTS_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(REPORTS_HEADERS[i]);
            }

            for (ReportsResponse reportsResponse : dailyReportsList) {
                Row excelRow = sheet.createRow(rowIndex);
                excelRow.createCell(0).setCellValue(reportsResponse.getPortfolioName() == null ? NA : reportsResponse.getPortfolioName());
                excelRow.createCell(1).setCellValue(reportsResponse.getPortfolioNumber() == null ? NA : reportsResponse.getPortfolioNumber());
                excelRow.createCell(2).setCellValue(NA);
                excelRow.createCell(3).setCellValue(reportsResponse.getDelLoanId() == null ? NA : reportsResponse.getDelLoanId());
                excelRow.createCell(4).setCellValue(NA);
                excelRow.createCell(5).setCellValue(reportsResponse.getCurrentPhoneNumber() == null ? NA : reportsResponse.getCurrentPhoneNumber());
                excelRow.createCell(6).setCellValue(reportsResponse.getCurrentPostalAddress() == null ? NA : reportsResponse.getCurrentPostalAddress());
                excelRow.createCell(7).setCellValue(reportsResponse.getPanCardNumber() == null ? NA : reportsResponse.getPanCardNumber());

                if (reportsResponse.getAadhaarNumber() != null)
                    excelRow.createCell(8).setCellValue(reportsResponse.getAadhaarNumber());
                else
                    excelRow.getCell(8).setCellValue(NA);

                excelRow.createCell(9).setCellValue(NA);
                excelRow.createCell(10).setCellValue(NA);
                excelRow.createCell(11).setCellValue(NA);
                excelRow.createCell(12).setCellValue(NA);
                excelRow.createCell(13).setCellValue(NA);
                excelRow.createCell(14).setCellValue(NA);
                excelRow.createCell(15).setCellValue(NA);
                excelRow.createCell(16).setCellValue(NA);
                excelRow.createCell(17).setCellValue(String.valueOf(reportsResponse.getLoanStatus() == null ? NA : reportsResponse.getLoanStatus()));
                excelRow.createCell(18).setCellValue(String.valueOf(reportsResponse.getLoanSubStatus() == null ? NA : reportsResponse.getLoanSubStatus()));
                excelRow.createCell(19).setCellValue(reportsResponse.getNocSent() == Boolean.TRUE ? YES : NO);
                excelRow.createCell(20).setCellValue(NA);
                excelRow.createCell(21).setCellValue(NA);
                excelRow.createCell(22).setCellValue(NA);

                rowIndex++;
            }
            workbook.write(outputStream);
            return new TemplateDownloadResponse(EXPORT_ADVANCED_REPORTS_FILE_NAME, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportRequestReports(Pageable pageable, List<RequestType> requestTypes, List<SeverityType> severityTypes, List<RequestStatusType> requestStatusTypes, Long assignedTo) {
        logger.info("ExportServiceImpl - Inside exportRequestReports method");
        Page<RequestReportResponse> requestReportResponsePage = reportsService.getRequestReports(pageable, requestTypes, severityTypes, requestStatusTypes, assignedTo);
        List<RequestReportResponse> requestReportResponseList = requestReportResponsePage.getContent();

        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {
            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < REQUEST_REPORTS_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(REQUEST_REPORTS_HEADERS[i]);
            }

            for (RequestReportResponse requestReportResponse : requestReportResponseList) {
                Row excelRow = sheet.createRow(rowIndex);

                excelRow.createCell(0).setCellValue(requestReportResponse.getDelRequestNumber() == null ? NA : requestReportResponse.getDelRequestNumber());
                excelRow.createCell(1).setCellValue(requestReportResponse.getDelLoanId() == null ? NA : requestReportResponse.getDelLoanId());
                excelRow.createCell(2).setCellValue(requestReportResponse.getLenderId() == null ? NA : requestReportResponse.getLenderId());
                excelRow.createCell(3).setCellValue(requestReportResponse.getBorrowerName() == null ? NA : requestReportResponse.getBorrowerName());
                excelRow.createCell(4).setCellValue(requestReportResponse.getPortfolioName() == null ? NA : requestReportResponse.getPortfolioName());
                excelRow.createCell(5).setCellValue(requestReportResponse.getPortfolioNumber() == null ? NA : requestReportResponse.getPortfolioNumber());
                excelRow.createCell(6).setCellValue(String.valueOf(requestReportResponse.getRequestType() == null ? NA : requestReportResponse.getRequestType()));
                excelRow.createCell(7).setCellValue(String.valueOf(requestReportResponse.getSeverityType() == null ? NA : requestReportResponse.getSeverityType()));
                excelRow.createCell(8).setCellValue(String.valueOf(requestReportResponse.getRequestStatus() == null ? NA : requestReportResponse.getRequestStatus()));

                if (requestReportResponse.getCreationDate() != null) {
                    excelRow.createCell(9).setCellValue(requestReportResponse.getCreationDate());
                    excelRow.getCell(9).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(9).setCellValue(NA);

                if (requestReportResponse.getAssignedTo() != null)
                    excelRow.createCell(10).setCellValue(requestReportResponse.getAssignedTo());
                else
                    excelRow.createCell(10).setCellValue(NA);

                excelRow.createCell(11).setCellValue(NA);
                excelRow.createCell(12).setCellValue(NA);
                excelRow.createCell(13).setCellValue(requestReportResponse.getCreatedBy() == null ? NA : requestReportResponse.getCreatedBy());
                excelRow.createCell(14).setCellValue(NA);
                excelRow.createCell(15).setCellValue(NA);

                rowIndex++;
            }
            workbook.write(outputStream);
            return new TemplateDownloadResponse(EXPORT_REQUEST_REPORTS_FILE_NAME, outputStream.toByteArray());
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



    @Override
    public TemplateDownloadResponse exportPrincipalRecoveredReports(Pageable pageable, PrincipalRecoveredRequest principalRecoveredRequest, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportPrincipalRecoveredReports method");

        Page<PrincipalRecoveredResponse> principalRecoverdResponsePage = reportsService.fetchPrincipalRecoveredReports(principalRecoveredRequest, tokenResponse, pageable);
        List<PrincipalRecoveredResponse> principalRecoveredResponseList = principalRecoverdResponsePage.getContent();

        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {
            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < PRINCIPAL_RECOVERED_REPORTS_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(PRINCIPAL_RECOVERED_REPORTS_HEADERS[i]);
            }

            for (PrincipalRecoveredResponse principalRecoveredResponse : principalRecoveredResponseList) {
                Row excelRow = sheet.createRow(rowIndex);

                excelRow.createCell(0).setCellValue(principalRecoveredResponse.getOriginalLenderName() == null ? NA : principalRecoveredResponse.getOriginalLenderName());
                excelRow.createCell(1).setCellValue(principalRecoveredResponse.getPortfolioNo() == null ? NA : principalRecoveredResponse.getPortfolioNo());
                excelRow.createCell(2).setCellValue(principalRecoveredResponse.getFullName() == null ? NA : principalRecoveredResponse.getFullName());
                excelRow.createCell(3).setCellValue(principalRecoveredResponse.getDelUniqueId() == null ? NA : principalRecoveredResponse.getDelUniqueId());
                excelRow.createCell(4).setCellValue(principalRecoveredResponse.getLenderId() == null ? NA : principalRecoveredResponse.getLenderId());
                excelRow.createCell(5).setCellValue(principalRecoveredResponse.getMobileNumber() == null ? NA : principalRecoveredResponse.getMobileNumber());
                if (principalRecoveredResponse.getInitialLoanAmount() != null)
                    excelRow.createCell(6).setCellValue(principalRecoveredResponse.getInitialLoanAmount().doubleValue());
                else
                    excelRow.createCell(6).setCellValue(NA);
                if (principalRecoveredResponse.getPrincipalOutstanding() != null)
                    excelRow.createCell(7).setCellValue(principalRecoveredResponse.getPrincipalOutstanding().doubleValue());
                else
                    excelRow.createCell(7).setCellValue(NA);
                if (principalRecoveredResponse.getAmountRecovered() != null)
                    excelRow.createCell(8).setCellValue(principalRecoveredResponse.getAmountRecovered().doubleValue());
                else
                    excelRow.createCell(8).setCellValue(NA);
                if (principalRecoveredResponse.getDelRecovery() != null)
                    excelRow.createCell(9).setCellValue(principalRecoveredResponse.getDelRecovery().doubleValue());
                else
                    excelRow.createCell(9).setCellValue(NA);
                if (principalRecoveredResponse.getPortfolioExecutionDate() != null) {
                    excelRow.createCell(10).setCellValue(principalRecoveredResponse.getPortfolioExecutionDate());
                    excelRow.getCell(10).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(10).setCellValue(NA);
                if (principalRecoveredResponse.getPortfolioUploadDate() != null) {
                    excelRow.createCell(11).setCellValue(principalRecoveredResponse.getPortfolioUploadDate());
                    excelRow.getCell(11).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(11).setCellValue(NA);
                if (principalRecoveredResponse.getZipcode() != null)
                    excelRow.createCell(12).setCellValue(principalRecoveredResponse.getZipcode());
                else
                    excelRow.createCell(12).setCellValue(NA);
                excelRow.createCell(13).setCellValue(String.valueOf(principalRecoveredResponse.getLoanStatus() == null ? NA : principalRecoveredResponse.getLoanStatus()));
                excelRow.createCell(14).setCellValue(String.valueOf(principalRecoveredResponse.getLoanSubStatus() == null ? NA : principalRecoveredResponse.getLoanSubStatus()));
                excelRow.createCell(15).setCellValue(principalRecoveredResponse.getNocSent() == Boolean.TRUE ? YES : NO);

                rowIndex++;
            }
            workbook.write(outputStream);
            return new TemplateDownloadResponse(EXPORT_PRINCIPAL_RECOVERED_REPORTS_FILE_NAME, outputStream.toByteArray());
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


    @Override
    public TemplateDownloadResponse exportAllPaymentGatewaySuccessRecords(Long templateId, Long paymentDetailsId, Pageable pageable, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportPaymentGatewaySuccessRecords method");
        Page<PaymentGatewayDTO> paymentGatewayDTOPage = iPaymentService.fetchGatewaySuccessRecords(templateId, paymentDetailsId,  pageable);
        List<PaymentGatewayDTO> paymentGatewayDTOList = paymentGatewayDTOPage.getContent();

        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {
            List<MasterExcelHeadersTemplate> masterExcelHeadersTemplateList = masterExcelHeadersTemplateRepository.findAllHeaderNameByTemplateIdOrderByExcelColumnNumber(templateId);
            if (masterExcelHeadersTemplateList.isEmpty()) {
                throw new NotFoundException(ERROR_EMPTY_LIST);
            }
            List<String> headerList = masterExcelHeadersTemplateList.stream().map(MasterExcelHeadersTemplate::getHeaderName).collect(Collectors.toList());

            int columnIndex = 0;
            Sheet sheet = workbook.createSheet(SHEET1);
            Row row = sheet.createRow(0);
            for (int i = 0; i < headerList.size(); i++) {
                Cell cell = row.createCell(i);
                cell.setCellValue(headerList.get(i));
                columnIndex++;
            }

            for (PaymentGatewayDTO paymentGatewayDTO : paymentGatewayDTOList) {
                Row excelRow = sheet.createRow(rowIndex);

                excelRow.createCell(0).setCellValue(paymentGatewayDTO.getPlatformBillId() == null ? NA : paymentGatewayDTO.getPlatformBillId());
                excelRow.createCell(1).setCellValue(paymentGatewayDTO.getBillerBillId() == null ? NA : paymentGatewayDTO.getBillerBillId());
                excelRow.createCell(2).setCellValue(paymentGatewayDTO.getBillerId() == null ? NA : paymentGatewayDTO.getBillerId());
                excelRow.createCell(3).setCellValue(paymentGatewayDTO.getBillerMcc() == null ? NA : paymentGatewayDTO.getBillerMcc());
                excelRow.createCell(4).setCellValue(paymentGatewayDTO.getPlatformBillStatus() == null ? NA : paymentGatewayDTO.getPlatformBillStatus());

                if (paymentGatewayDTO.getAmountTotal() != null)
                    excelRow.createCell(5).setCellValue(paymentGatewayDTO.getAmountTotal().doubleValue());
                else
                    excelRow.createCell(5).setCellValue(NA);

                excelRow.createCell(6).setCellValue(paymentGatewayDTO.getCampaignId() == null ? NA : paymentGatewayDTO.getCampaignId());
                excelRow.createCell(7).setCellValue(paymentGatewayDTO.getTransactionNote() == null ? NA : paymentGatewayDTO.getTransactionNote());

                if (paymentGatewayDTO.getAmountPaid() != null)
                    excelRow.createCell(8).setCellValue(paymentGatewayDTO.getAmountPaid().doubleValue());
                else
                    excelRow.createCell(8).setCellValue(NA);

                excelRow.createCell(9).setCellValue(paymentGatewayDTO.getPaymentInstrument() == null ? NA : paymentGatewayDTO.getPaymentInstrument());

                if (paymentGatewayDTO.getPaymentDate() != null) {
                    excelRow.createCell(10).setCellValue(paymentGatewayDTO.getPaymentDate());
                    excelRow.getCell(10).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(10).setCellValue(NA);

                excelRow.createCell(11).setCellValue(paymentGatewayDTO.getPaymentReferenceId() == null ? NA : paymentGatewayDTO.getPaymentReferenceId());
                excelRow.createCell(12).setCellValue(paymentGatewayDTO.getPaymentReceipt() == null ? NA : paymentGatewayDTO.getPaymentReceipt());
                excelRow.createCell(13).setCellValue(paymentGatewayDTO.getPaymentNetwork() == null ? NA : paymentGatewayDTO.getPaymentNetwork());
                excelRow.createCell(14).setCellValue(paymentGatewayDTO.getPayerVpa() == null ? NA : paymentGatewayDTO.getPayerVpa());

                if (paymentGatewayDTO.getBpcTotal() != null) {
                    excelRow.createCell(15).setCellValue(paymentGatewayDTO.getBpcTotal().doubleValue());
                } else
                    excelRow.createCell(15).setCellValue(NA);

                if (paymentGatewayDTO.getBpcPercentage() != null) {
                    excelRow.createCell(16).setCellValue(paymentGatewayDTO.getBpcPercentage().doubleValue());
                } else
                    excelRow.createCell(16).setCellValue(NA);

                if (paymentGatewayDTO.getBpcFlat() != null) {
                    excelRow.createCell(17).setCellValue(paymentGatewayDTO.getBpcFlat().doubleValue());
                } else
                    excelRow.createCell(17).setCellValue(NA);

                if (paymentGatewayDTO.getGstTotal() != null) {
                    excelRow.createCell(18).setCellValue(paymentGatewayDTO.getGstTotal());
                } else
                    excelRow.createCell(18).setCellValue(NA);

                if (paymentGatewayDTO.getGstPercentage() != null) {
                    excelRow.createCell(19).setCellValue(paymentGatewayDTO.getGstPercentage().doubleValue());
                } else
                    excelRow.createCell(19).setCellValue(NA);

                if (paymentGatewayDTO.getGstFlat() != null) {
                    excelRow.createCell(20).setCellValue(paymentGatewayDTO.getGstFlat().doubleValue());
                } else
                    excelRow.createCell(20).setCellValue(NA);

                if (paymentGatewayDTO.getSettlementDate() != null) {
                    excelRow.createCell(21).setCellValue(paymentGatewayDTO.getSettlementDate());
                    excelRow.getCell(21).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(21).setCellValue(NA);

                excelRow.createCell(22).setCellValue(paymentGatewayDTO.getSettlementUtr() == null ? NA : paymentGatewayDTO.getSettlementUtr());
                excelRow.createCell(23).setCellValue(paymentGatewayDTO.getPrimaryAccountNumber() == null ? NA : paymentGatewayDTO.getPrimaryAccountNumber());
                excelRow.createCell(24).setCellValue(paymentGatewayDTO.getPrimaryAccountIfsc() == null ? NA : paymentGatewayDTO.getPrimaryAccountIfsc());
                excelRow.createCell(25).setCellValue(paymentGatewayDTO.getPrimaryAccountName() == null ? NA : paymentGatewayDTO.getPrimaryAccountName());

                if (paymentGatewayDTO.getPrimaryAccountSettlementAmount() != null) {
                    excelRow.createCell(26).setCellValue(paymentGatewayDTO.getPrimaryAccountSettlementAmount().doubleValue());
                } else
                    excelRow.createCell(26).setCellValue(NA);

                if (paymentGatewayDTO.getTotalSettlementAmount() != null) {
                    excelRow.createCell(27).setCellValue(paymentGatewayDTO.getTotalSettlementAmount().doubleValue());
                } else
                    excelRow.createCell(27).setCellValue(NA);

                excelRow.createCell(28).setCellValue(paymentGatewayDTO.getSplit() == null ? NA : paymentGatewayDTO.getSplit());

                if (paymentGatewayDTO.getSettlementSplit1Date() != null) {
                    excelRow.createCell(29).setCellValue(paymentGatewayDTO.getSettlementSplit1Date());
                    excelRow.getCell(29).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(29).setCellValue(NA);

                excelRow.createCell(30).setCellValue(paymentGatewayDTO.getSettlementSplit1Utr() == null ? NA : paymentGatewayDTO.getSettlementSplit1Utr());
                excelRow.createCell(31).setCellValue(paymentGatewayDTO.getSettlementSplit1Name() == null ? NA : paymentGatewayDTO.getSettlementSplit1Name());
                excelRow.createCell(32).setCellValue(paymentGatewayDTO.getSettlementSplit1Id() == null ? NA : paymentGatewayDTO.getSettlementSplit1Id());
                excelRow.createCell(33).setCellValue(paymentGatewayDTO.getSettlementSplit1Ifsc() == null ? NA : paymentGatewayDTO.getSettlementSplit1Ifsc());

                if (paymentGatewayDTO.getSettlementSplit1Amount() != null) {
                    excelRow.createCell(34).setCellValue(paymentGatewayDTO.getSettlementSplit1Amount().doubleValue());
                } else
                    excelRow.createCell(34).setCellValue(NA);

                if (paymentGatewayDTO.getSettlementSplit2Date() != null) {
                    excelRow.createCell(35).setCellValue(paymentGatewayDTO.getSettlementSplit2Date());
                    excelRow.getCell(35).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(35).setCellValue(NA);

                excelRow.createCell(36).setCellValue(paymentGatewayDTO.getSettlementSplit2Utr() == null ? NA : paymentGatewayDTO.getSettlementSplit2Utr());
                excelRow.createCell(37).setCellValue(paymentGatewayDTO.getSettlementSplit2Name() == null ? NA : paymentGatewayDTO.getSettlementSplit2Name());
                excelRow.createCell(38).setCellValue(paymentGatewayDTO.getSettlementSplit2Id() == null ? NA : paymentGatewayDTO.getSettlementSplit2Id());
                excelRow.createCell(39).setCellValue(paymentGatewayDTO.getSettlementSplit2Ifsc() == null ? NA : paymentGatewayDTO.getSettlementSplit2Ifsc());

                if (paymentGatewayDTO.getSettlementSplit2Amount() != null) {
                    excelRow.createCell(40).setCellValue(paymentGatewayDTO.getSettlementSplit2Amount().doubleValue());
                } else
                    excelRow.createCell(40).setCellValue(NA);

                if (paymentGatewayDTO.getSettlementSplit3Date() != null) {
                    excelRow.createCell(41).setCellValue(paymentGatewayDTO.getSettlementSplit3Date());
                    excelRow.getCell(41).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(41).setCellValue(NA);

                excelRow.createCell(42).setCellValue(paymentGatewayDTO.getSettlementSplit3Utr() == null ? NA : paymentGatewayDTO.getSettlementSplit3Utr());
                excelRow.createCell(43).setCellValue(paymentGatewayDTO.getSettlementSplit3Name() == null ? NA : paymentGatewayDTO.getSettlementSplit3Name());
                excelRow.createCell(44).setCellValue(paymentGatewayDTO.getSettlementSplit3Id() == null ? NA : paymentGatewayDTO.getSettlementSplit3Id());
                excelRow.createCell(45).setCellValue(paymentGatewayDTO.getSettlementSplit3Ifsc() == null ? NA : paymentGatewayDTO.getSettlementSplit3Ifsc());

                if (paymentGatewayDTO.getSettlementSplit3Amount() != null) {
                    excelRow.createCell(46).setCellValue(paymentGatewayDTO.getSettlementSplit3Amount().doubleValue());
                } else
                    excelRow.createCell(46).setCellValue(NA);

                rowIndex++;
            }
            workbook.write(outputStream);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_PAYMENT_GATEWAY_SUCCESS_RECORDS_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_PAYMENT_GATEWAY_SUCCESS_RECORDS_FILE_NAME, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportAllPaymentGatewayErrorRecords(Long templateId, Long paymentDetailsId, UploadErrorType uploadErrorType, Pageable pageable, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportAllPaymentGatewayErrorRecords method");
        List<PaymentGatewayError> paymentGatewayErrorList = paymentGatewayErrorRepository.findByPaymentDetailsIdAndUploadErrorType(paymentDetailsId, uploadErrorType);
        List<MasterExcelHeadersTemplate> masterExcelHeadersTemplateList = masterExcelHeadersTemplateRepository.findAllHeaderNameByTemplateIdOrderByExcelColumnNumber(templateId);
        if (masterExcelHeadersTemplateList.isEmpty()) {
            throw new NotFoundException(ERROR_EMPTY_LIST);
        }
        Workbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Sheet sheet = workbook.createSheet(SHEET1);
        CreationHelper creationHelper = workbook.getCreationHelper();
        Row headerRow = sheet.createRow(0);
        CellStyle redStyle = redCellStyle(workbook.createCellStyle(), workbook.createFont());
        CellStyle whiteStyle = whiteCellStyle(workbook.createCellStyle(), workbook.createFont());
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        List<String> headerList = masterExcelHeadersTemplateList.stream().map(MasterExcelHeadersTemplate::getHeaderName).collect(Collectors.toList());
        int columnIndex = 0;
        for (int i = 0; i < headerList.size(); i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headerList.get(i));
            columnIndex++;
        }
        Cell cell = headerRow.createCell(headerList.size());
        cell.setCellValue(ExcelMsgConstants.ERROR_REASONS);
        try {
            Row dataRow = null;
            int rowIndex = 1;
            for (PaymentGatewayError paymentGatewayError : paymentGatewayErrorList) {
                dataRow = sheet.createRow(rowIndex);
                matchCellPaymentGatewayError(dataRow.createCell(0), paymentGatewayError.getPlatformBillId() == null ? NA : paymentGatewayError.getPlatformBillId(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(1), paymentGatewayError.getBillerBillId() == null ? NA : paymentGatewayError.getBillerBillId(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(2), paymentGatewayError.getBillerId() == null ? NA : paymentGatewayError.getBillerId(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(3), paymentGatewayError.getBillerMcc() == null ? NA : paymentGatewayError.getBillerMcc(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(4), paymentGatewayError.getPlatformBillStatus() == null ? NA : paymentGatewayError.getPlatformBillStatus(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(5), paymentGatewayError.getAmountTotal() == null ? NA : paymentGatewayError.getAmountTotal(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(6), paymentGatewayError.getCampaignId() == null ? NA : paymentGatewayError.getCampaignId(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(7), paymentGatewayError.getTransactionNote() == null ? NA : paymentGatewayError.getTransactionNote(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(8), paymentGatewayError.getAmountPaid() == null ? NA : paymentGatewayError.getAmountPaid(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(9), paymentGatewayError.getPaymentInstrument() == null ? NA : paymentGatewayError.getPaymentInstrument(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(10), paymentGatewayError.getPaymentDate() == null ? NA : paymentGatewayError.getPaymentDate(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(11), paymentGatewayError.getPaymentReferenceId() == null ? NA : paymentGatewayError.getPaymentReferenceId(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(12), paymentGatewayError.getPaymentReceipt() == null ? NA : paymentGatewayError.getPaymentReceipt(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(13), paymentGatewayError.getPaymentNetwork() == null ? NA : paymentGatewayError.getPaymentNetwork(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(14), paymentGatewayError.getPayerVpa() == null ? NA : paymentGatewayError.getPayerVpa(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(15), paymentGatewayError.getBpcTotal() == null ? NA : paymentGatewayError.getBpcTotal(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(16), paymentGatewayError.getBpcPercentage() == null ? NA : paymentGatewayError.getBpcPercentage(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(17), paymentGatewayError.getBpcFlat() == null ? NA : paymentGatewayError.getBpcFlat(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(18), paymentGatewayError.getGstTotal() == null ? NA : paymentGatewayError.getGstTotal(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(19), paymentGatewayError.getGstPercentage() == null ? NA : paymentGatewayError.getGstPercentage(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(20), paymentGatewayError.getGstFlat() == null ? NA : paymentGatewayError.getGstFlat(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(21), paymentGatewayError.getSettlementDate() == null ? NA : paymentGatewayError.getSettlementDate(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(22), paymentGatewayError.getSettlementUtr() == null ? NA : paymentGatewayError.getSettlementUtr(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(23), paymentGatewayError.getPrimaryAccountNumber() == null ? NA : paymentGatewayError.getPrimaryAccountNumber(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(24), paymentGatewayError.getPrimaryAccountIfsc() == null ? NA : paymentGatewayError.getPrimaryAccountIfsc(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(25), paymentGatewayError.getPrimaryAccountName() == null ? NA : paymentGatewayError.getPrimaryAccountName(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(26), paymentGatewayError.getPrimaryAccountSettlementAmount() == null ? NA : paymentGatewayError.getPrimaryAccountSettlementAmount(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(27), paymentGatewayError.getTotalSettlementAmount() == null ? NA : paymentGatewayError.getTotalSettlementAmount(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(28), paymentGatewayError.getSplit() == null ? NA : paymentGatewayError.getSplit(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(29), paymentGatewayError.getSettlementSplit1Date() == null ? NA : paymentGatewayError.getSettlementSplit1Date(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(30), paymentGatewayError.getSettlementSplit1Utr() == null ? NA : paymentGatewayError.getSettlementSplit1Utr(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(31), paymentGatewayError.getSettlementSplit1Name() == null ? NA : paymentGatewayError.getSettlementSplit1Name(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(32), paymentGatewayError.getSettlementSplit1Id() == null ? NA : paymentGatewayError.getSettlementSplit1Id(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(33), paymentGatewayError.getSettlementSplit1Ifsc() == null ? NA : paymentGatewayError.getSettlementSplit1Ifsc(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(34), paymentGatewayError.getSettlementSplit1Amount() == null ? NA : paymentGatewayError.getSettlementSplit1Amount(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(35), paymentGatewayError.getSettlementSplit2Date() == null ? NA : paymentGatewayError.getSettlementSplit2Date(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(36), paymentGatewayError.getSettlementSplit2Utr() == null ? NA : paymentGatewayError.getSettlementSplit2Utr(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(37), paymentGatewayError.getSettlementSplit2Name() == null ? NA : paymentGatewayError.getSettlementSplit2Name(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(38), paymentGatewayError.getSettlementSplit2Id() == null ? NA : paymentGatewayError.getSettlementSplit2Id(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(39), paymentGatewayError.getSettlementSplit2Ifsc() == null ? NA : paymentGatewayError.getSettlementSplit2Ifsc(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(40), paymentGatewayError.getSettlementSplit2Amount() == null ? NA : paymentGatewayError.getSettlementSplit2Amount(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(41), paymentGatewayError.getSettlementSplit3Date() == null ? NA : paymentGatewayError.getSettlementSplit3Date(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(42), paymentGatewayError.getSettlementSplit3Utr() == null ? NA : paymentGatewayError.getSettlementSplit3Utr(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(43), paymentGatewayError.getSettlementSplit3Name() == null ? NA : paymentGatewayError.getSettlementSplit3Name(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(44), paymentGatewayError.getSettlementSplit3Id() == null ? NA : paymentGatewayError.getSettlementSplit3Id(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(45), paymentGatewayError.getSettlementSplit3Ifsc() == null ? NA : paymentGatewayError.getSettlementSplit3Ifsc(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                matchCellPaymentGatewayError(dataRow.createCell(46), paymentGatewayError.getSettlementSplit3Amount() == null ? NA : paymentGatewayError.getSettlementSplit3Amount(), paymentGatewayError.getErrorReasons(), redStyle, whiteStyle);
                dataRow.createCell(47).setCellValue(paymentGatewayError.getErrorReasons().toString());
                rowIndex++;
            }
            workbook.write(outputStream);
            if (uploadErrorType == UploadErrorType.ERROR){
                producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_PAYMENT_GATEWAY_ERROR_RECORDS_FILE_NAME));
                return new TemplateDownloadResponse(EXPORT_PAYMENT_GATEWAY_ERROR_RECORDS_FILE_NAME, outputStream.toByteArray());
            }
            else{
                producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_PAYMENT_GATEWAY_DUPLICATE_RECORDS_FILE_NAME));
                return new TemplateDownloadResponse(EXPORT_PAYMENT_GATEWAY_DUPLICATE_RECORDS_FILE_NAME, outputStream.toByteArray());
            }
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



    @Override
    public TemplateDownloadResponse exportAllOriginalLenderSettlementSuccessRecords(Long templateId, Long paymentDetailsId, Pageable pageable, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportAllOriginalLenderSettlementSuccessRecords method");
        Page<PaymentOriginalLenderSettlementDTO> originalLenderSettlementDTOPage = paymentService.fetchOriginalLenderSettlementSuccessRecords(templateId, paymentDetailsId,  pageable);
        List<PaymentOriginalLenderSettlementDTO> originalLenderSettlementDTOList = originalLenderSettlementDTOPage.getContent();
        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {

            List<MasterExcelHeadersTemplate> masterExcelHeadersTemplateList = masterExcelHeadersTemplateRepository.findAllHeaderNameByTemplateIdOrderByExcelColumnNumber(templateId);
            if (masterExcelHeadersTemplateList.isEmpty()) {
                throw new NotFoundException(ERROR_EMPTY_LIST);
            }
            List<String> headerList = masterExcelHeadersTemplateList.stream().map(MasterExcelHeadersTemplate::getHeaderName).collect(Collectors.toList());
            int columnIndex = 0;
            Sheet sheet = workbook.createSheet(SHEET1);
            Row row = sheet.createRow(0);
            for (int i = 0; i < headerList.size(); i++) {
                Cell cell = row.createCell(i);
                cell.setCellValue(headerList.get(i));
                columnIndex++;
            }

            Map<String, Long> columnMappings = CommonUtils.getExcelHeaderTemplateMap(templateId);

            for (PaymentOriginalLenderSettlementDTO paymentOriginalLenderSettlementDTO : originalLenderSettlementDTOList) {
                Row excelRow = sheet.createRow(rowIndex);
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LENDER_ID))).setCellValue(paymentOriginalLenderSettlementDTO.getLenderId());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CUSTOMER_NAME))).setCellValue(paymentOriginalLenderSettlementDTO.getCustomerName() == null ? NA : paymentOriginalLenderSettlementDTO.getCustomerName());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DEBIT_DATE))).setCellValue(paymentOriginalLenderSettlementDTO.getDebitDate());
                excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_DEBIT_DATE))).setCellStyle(dateCellStyle);
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_TOTAL_EMI))).setCellValue(paymentOriginalLenderSettlementDTO.getTotalEmi().doubleValue());

                if (paymentOriginalLenderSettlementDTO.getPrincipalPaid() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PRINCIPAL_PAID))).setCellValue(paymentOriginalLenderSettlementDTO.getPrincipalPaid().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PRINCIPAL_PAID))).setCellValue(NA);

                if (paymentOriginalLenderSettlementDTO.getInterestPaid() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INTEREST_PAID))).setCellValue(paymentOriginalLenderSettlementDTO.getInterestPaid().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INTEREST_PAID))).setCellValue(NA);

                if (paymentOriginalLenderSettlementDTO.getProcessingFee() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PROCESSING_FEE))).setCellValue(paymentOriginalLenderSettlementDTO.getProcessingFee().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PROCESSING_FEE))).setCellValue(NA);

                if (paymentOriginalLenderSettlementDTO.getInsuranceFee() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INSURANCE_FEE))).setCellValue(paymentOriginalLenderSettlementDTO.getInsuranceFee().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_INSURANCE_FEE))).setCellValue(NA);

                if (paymentOriginalLenderSettlementDTO.getLateFee() != null)
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LATE_FEE))).setCellValue(paymentOriginalLenderSettlementDTO.getLateFee().doubleValue());
                else
                    excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LATE_FEE))).setCellValue(NA);

                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_REPAYMENT_TAG))).setCellValue(paymentOriginalLenderSettlementDTO.getRepaymentTag() == null ? NA : paymentOriginalLenderSettlementDTO.getRepaymentTag());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_PAYMENT_MODE))).setCellValue(paymentOriginalLenderSettlementDTO.getPaymentMode() == null ? NA : paymentOriginalLenderSettlementDTO.getPaymentMode());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_CUSTOMER_UTR))).setCellValue(paymentOriginalLenderSettlementDTO.getCustomerUtr() == null ? NA : paymentOriginalLenderSettlementDTO.getCustomerUtr());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LENDER_SETTLEMENT_DATE))).setCellValue(paymentOriginalLenderSettlementDTO.getLenderSettlementDate());
                excelRow.getCell(Math.toIntExact(columnMappings.get(KEY_LENDER_SETTLEMENT_DATE))).setCellStyle(dateCellStyle);
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LENDER_SETTLEMENT_UTR))).setCellValue(paymentOriginalLenderSettlementDTO.getLenderSettlementUtr() == null ? NA : paymentOriginalLenderSettlementDTO.getLenderSettlementUtr());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LENDER_LOAN_ID))).setCellValue(paymentOriginalLenderSettlementDTO.getLenderLoanId() == null ? NA : paymentOriginalLenderSettlementDTO.getLenderLoanId());
                excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LENDER_NAME))).setCellValue(paymentOriginalLenderSettlementDTO.getLenderName() == null ? NA : paymentOriginalLenderSettlementDTO.getLenderName());

                rowIndex++;
            }
            workbook.write(outputStream);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_ORIGINAL_LENDER_SETTLEMENT_SUCCESS_RECORDS_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_ORIGINAL_LENDER_SETTLEMENT_SUCCESS_RECORDS_FILE_NAME, outputStream.toByteArray());
        } catch (Exception e) {
            logger.error(ERROR_ORIGINAL_LENDER_SETTLEMENT, e);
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



    @Override
    public TemplateDownloadResponse exportAllOriginalLenderSettlementErrorRecords(Long paymentDetailsId, UploadErrorType uploadErrorType, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportAllOriginalLenderSettlementErrorRecords method");
        List<PaymentOriginalLenderSettlementError> paymentOriginalLenderSettlementErrorsList = paymentOriginalLenderSettlementErrorRepository.findByPaymentDetailsIdAndUploadErrorType(paymentDetailsId, uploadErrorType);
        if (paymentOriginalLenderSettlementErrorsList.isEmpty()) {
            throw new NotFoundException(ERROR_EMPTY_LIST);
        }
        Workbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        CellStyle redStyle = redCellStyle(workbook.createCellStyle(), workbook.createFont());
        CellStyle whiteStyle = whiteCellStyle(workbook.createCellStyle(), workbook.createFont());
        try {

            Sheet sheet = workbook.createSheet(ORIGINAL_LENDER_SETTLEMENT_SHEET);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < ORIGINAL_LENDER_SETTLEMENT_ERROR_RECORDS_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(ORIGINAL_LENDER_SETTLEMENT_ERROR_RECORDS_HEADERS[i]);
            }
            int rowIndex = 1;
            for (PaymentOriginalLenderSettlementError paymentOriginalLenderSettlementError : paymentOriginalLenderSettlementErrorsList) {
                Row dataRow = sheet.createRow(rowIndex);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(0), paymentOriginalLenderSettlementError.getLenderId() == null ? BLANK : paymentOriginalLenderSettlementError.getLenderId(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(1), paymentOriginalLenderSettlementError.getCustomerName() == null ? BLANK : paymentOriginalLenderSettlementError.getCustomerName(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(2), paymentOriginalLenderSettlementError.getDebitDate() == null ? BLANK : paymentOriginalLenderSettlementError.getDebitDate(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(3), paymentOriginalLenderSettlementError.getTotalEmi() == null ? BLANK : paymentOriginalLenderSettlementError.getTotalEmi(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(4), paymentOriginalLenderSettlementError.getPrincipalPaid() == null ? BLANK : paymentOriginalLenderSettlementError.getPrincipalPaid(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(5), paymentOriginalLenderSettlementError.getInterestPaid() == null ? BLANK : paymentOriginalLenderSettlementError.getInterestPaid(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(6), paymentOriginalLenderSettlementError.getProcessingFee() == null ? BLANK : paymentOriginalLenderSettlementError.getProcessingFee(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(7), paymentOriginalLenderSettlementError.getInsuranceFee() == null ? BLANK : paymentOriginalLenderSettlementError.getInsuranceFee(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(8), paymentOriginalLenderSettlementError.getLateFee() == null ? BLANK : paymentOriginalLenderSettlementError.getLateFee(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(9), paymentOriginalLenderSettlementError.getRepaymentTag() == null ? BLANK : paymentOriginalLenderSettlementError.getRepaymentTag(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(10), paymentOriginalLenderSettlementError.getPaymentMode() == null ? BLANK : paymentOriginalLenderSettlementError.getPaymentMode(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(11), paymentOriginalLenderSettlementError.getCustomerUtr() == null ? BLANK : paymentOriginalLenderSettlementError.getCustomerUtr(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(12), paymentOriginalLenderSettlementError.getLenderSettlementDate() == null ? BLANK : paymentOriginalLenderSettlementError.getLenderSettlementDate(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(13), paymentOriginalLenderSettlementError.getLenderSettlementUtr() == null ? BLANK : paymentOriginalLenderSettlementError.getLenderSettlementUtr(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(14), paymentOriginalLenderSettlementError.getLenderLoanId() == null ? BLANK : paymentOriginalLenderSettlementError.getLenderLoanId(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                matchOriginalLenderSettlementErrorCell(dataRow.createCell(15), paymentOriginalLenderSettlementError.getLenderName() == null ? BLANK : paymentOriginalLenderSettlementError.getLenderName(), paymentOriginalLenderSettlementError.getErrorReasons(), redStyle, whiteStyle);
                dataRow.createCell(16).setCellValue(paymentOriginalLenderSettlementError.getErrorReasons().toString());
                rowIndex++;
            }
            workbook.write(outputStream);
            if (uploadErrorType == UploadErrorType.ERROR){
                producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_ORIGINAL_LENDER_SETTLEMENT_ERROR_RECORDS_FILE_NAME));
                return new TemplateDownloadResponse(EXPORT_ORIGINAL_LENDER_SETTLEMENT_ERROR_RECORDS_FILE_NAME, outputStream.toByteArray());
            } else{
                producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_ORIGINAL_LENDER_SETTLEMENT_DUPLICATE_RECORDS_FILE_NAME));
                return new TemplateDownloadResponse(EXPORT_ORIGINAL_LENDER_SETTLEMENT_DUPLICATE_RECORDS_FILE_NAME, outputStream.toByteArray());
            }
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

    @Override
    public TemplateDownloadResponse exportAllPortLoanDocDetailsSuccessRecord(Long portJobDetailsId,Pageable pageable,TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportAllPortLoanDocDetailsSuccessRecord method");
        Page<PortLoanDocDetailsDTO> portLoanDocDetailsPage= portLoanDocDetailsRepository.findAllByPortJobDetailsId(portJobDetailsId,pageable)
                .map(PortLoanDocDetails::getPortLoanDocDetailsDTO);
        List<PortLoanDocDetailsDTO> portLoanDetailsDTOList = portLoanDocDetailsPage.getContent();
        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try {
            Sheet sheet = workbook.createSheet();
            Row headerRow = sheet.createRow(0);
            List<MasterExcelHeadersTemplate> masterExcelHeadersTemplateList = masterExcelHeadersTemplateRepository.findAllHeaderNameByTemplateIdOrderByExcelColumnNumber((long) TemplateType.LENDER_LOAN_DOCUMENTS.value());
            if (masterExcelHeadersTemplateList.isEmpty()) {
                throw new NotFoundException(ERROR_EMPTY_LIST);
            }
            List<String> headerList = masterExcelHeadersTemplateList.stream().map(MasterExcelHeadersTemplate::getHeaderName).collect(Collectors.toList());
            for (int i = 0; i < headerList.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headerList.get(i));
            }
            int rowIndex = 1;
            Map<String, Long> columnMappings = CommonUtils.getExcelHeaderTemplateMap((long) TemplateType.LENDER_LOAN_DOCUMENTS.value());
            for (PortLoanDocDetailsDTO portLoanDocDetailsDTO : portLoanDetailsDTOList) {
                Row dataRow = sheet.createRow(rowIndex);
                List<String> fileLinkList = new ArrayList<>(portLoanDocDetailsDTO.getFileLinks());
                dataRow.createCell(Math.toIntExact(columnMappings.get(KEY_DEL_LOAN_ID))).setCellValue(portLoanDocDetailsDTO.getDelLoanId());
                dataRow.createCell(Math.toIntExact(columnMappings.get(KEY_LENDER_ID))).setCellValue(portLoanDocDetailsDTO.getLenderId());
                dataRow.createCell(Math.toIntExact(columnMappings.get(KEY_FILE_LINK))).setCellValue(String.join(", ",fileLinkList));
                rowIndex++;
            } workbook.write(outputStream);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_LENDER_LOANS_DOCUMENT));
            return new TemplateDownloadResponse(EXPORT_LENDER_LOAN_DOCUMENT_FILE_NAME, outputStream.toByteArray());
        }catch (Exception e) {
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

    @Override
    public TemplateDownloadResponse exportLenderLoanDocErrorRecords(Long portfolioDetailsId, UploadErrorType uploadErrorType, TokenResponse tokenResponse) throws IOException {
        logger.info("ExportServiceImpl - Inside exportLenderLoanDocErrorRecords method");

        List<PortLoanDocDetailsError> portLoanDocDetailsErrorList = portLoanDocDetailsErrorRepository.findByPortfolioDetailsIdAndUploadErrorType(portfolioDetailsId, uploadErrorType);
        if (portLoanDocDetailsErrorList.isEmpty()) {
            throw new NotFoundException(ERROR_EMPTY_LIST);
        }
        Workbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Sheet sheet = workbook.createSheet(SHEET1);
        Row headerRow = sheet.createRow(0);
        CellStyle redStyle = redCellStyle(workbook.createCellStyle(), workbook.createFont());
        CellStyle whiteStyle = whiteCellStyle(workbook.createCellStyle(), workbook.createFont());
        List<MasterExcelHeadersTemplate> masterExcelHeadersTemplateList = masterExcelHeadersTemplateRepository.findAllHeaderNameByTemplateIdOrderByExcelColumnNumber(PORT_LOAN_DOC_DETAILS_ID);
        if (masterExcelHeadersTemplateList.isEmpty()) {
            throw new NotFoundException(ERROR_EMPTY_LIST);
        }
        List<String> headerList = masterExcelHeadersTemplateList.stream().map(MasterExcelHeadersTemplate::getHeaderName).collect(Collectors.toList());
        for (int i = 0; i < headerList.size(); i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headerList.get(i));
        }
        Cell additionalCell = headerRow.createCell(headerList.size());
        additionalCell.setCellValue(ERROR_REASONS);
        try {
            Row excelRow;
            int rowIndex = 1;
            Map<String, Long> columnMappings = CommonUtils.getExcelHeaderTemplateMap((long)TemplateType.LENDER_LOAN_DOCUMENTS.value());
            for (PortLoanDocDetailsError portLoanDocDetailsError : portLoanDocDetailsErrorList) {
                excelRow = sheet.createRow(rowIndex);
                matchPortLoanDocDetailsErrorCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_DEL_LOAN_ID))), portLoanDocDetailsError.getDelLoanId() == null ? BLANK : portLoanDocDetailsError.getDelLoanId(), portLoanDocDetailsError.getErrorReasons(), redStyle, whiteStyle);
                matchPortLoanDocDetailsErrorCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_LENDER_ID))), portLoanDocDetailsError.getLenderId() == null ? BLANK : portLoanDocDetailsError.getLenderId(), portLoanDocDetailsError.getErrorReasons(), redStyle, whiteStyle);
                matchPortLoanDocDetailsErrorCell(excelRow.createCell(Math.toIntExact(columnMappings.get(KEY_FILE_LINK))), portLoanDocDetailsError.getFileLink() == null ? BLANK : portLoanDocDetailsError.getFileLink(), portLoanDocDetailsError.getErrorReasons(), redStyle, whiteStyle);

                excelRow.createCell(headerList.size()).setCellValue(portLoanDocDetailsError.getErrorReasons().toString());
                rowIndex++;
            }
            workbook.write(outputStream);
            workbook.close();
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_LENDER_LOAN_DOCUMENT_ERROR_RECORDS_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_LENDER_LOAN_DOCUMENT_ERROR_RECORDS_FILE_NAME, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportLoanActivityRecords(String delLoanId, Pageable pageable, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportLoanActivityRecords method");
        Page<ActivityTrackerDTO> activityTrackerDTOPage = activityTrackerService.fetchAllActivity(delLoanId,null,null,pageable);
        List<ActivityTrackerDTO> activityTrackerList = activityTrackerDTOPage.getContent();

        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {
            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < ACTIVITY_TRACKER_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(ACTIVITY_TRACKER_HEADERS[i]);
            }

            for (ActivityTrackerDTO activityTrackerDTO : activityTrackerList) {
                Row excelRow = sheet.createRow(rowIndex);

                if (activityTrackerDTO.getActivityName() != null) {
                    excelRow.createCell(0).setCellValue(activityTrackerDTO.getActivityName());
                } else
                    excelRow.createCell(0).setCellValue(NA);

                if (activityTrackerDTO.getComment() != null) {
                    excelRow.createCell(1).setCellValue(activityTrackerDTO.getComment());
                    excelRow.getCell(1).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(1).setCellValue(NA);

                if (activityTrackerDTO.getCreationDate() != null){
                    excelRow.createCell(2).setCellValue(activityTrackerDTO.getCreationDate());
                    excelRow.getCell(2).setCellStyle(dateCellStyle);
                }
                else
                    excelRow.createCell(2).setCellValue(NA);

                if (activityTrackerDTO.getCreatedBy() != null)
                    excelRow.createCell(3).setCellValue(activityTrackerDTO.getCreatedBy());
                else
                    excelRow.createCell(3).setCellValue(NA);

                rowIndex++;
            }
            workbook.write(outputStream);
            String exportFileName = EXPORT_ACTIVITY_PANEL_FILE_NAME;
            exportFileName = exportFileName.replace("$DELLOANID$", delLoanId);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), exportFileName));
            return new TemplateDownloadResponse(exportFileName, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportPaymentHistory(String delLoanId, final Pageable pageable, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportPaymentHistory method");
        Page<PaymentHistoryDTO> paymentHistoryDTOPage = loanService.fetchPaymentHistoryByDelLoanId(delLoanId, pageable, tokenResponse);
        List<PaymentHistoryDTO> paymentHistoryList = paymentHistoryDTOPage.getContent();

        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {
            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < PAYMENT_HISTORY_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(PAYMENT_HISTORY_HEADERS[i]);
            }

            for (PaymentHistoryDTO paymentHistoryDTO : paymentHistoryList) {
                Row excelRow = sheet.createRow(rowIndex);

                if (paymentHistoryDTO.getAmount() != null) {
                    excelRow.createCell(0).setCellValue(paymentHistoryDTO.getAmount().doubleValue());
                } else
                    excelRow.createCell(0).setCellValue(NA);

                if (paymentHistoryDTO.getDateOfPayment() != null) {
                    excelRow.createCell(1).setCellValue(paymentHistoryDTO.getDateOfPayment());
                    excelRow.getCell(1).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(1).setCellValue(NA);

                if (paymentHistoryDTO.getAmountOutstandingBeforePayment() != null)
                    excelRow.createCell(2).setCellValue(paymentHistoryDTO.getAmountOutstandingBeforePayment().doubleValue());
                else
                    excelRow.createCell(2).setCellValue(NA);

                if (paymentHistoryDTO.getAmountOutstandingAfterPayment() != null)
                    excelRow.createCell(3).setCellValue(paymentHistoryDTO.getAmountOutstandingAfterPayment().doubleValue());
                else
                    excelRow.createCell(3).setCellValue(NA);

                if (paymentHistoryDTO.getPrincipalOutstandingBeforePayment() != null)
                    excelRow.createCell(4).setCellValue(paymentHistoryDTO.getPrincipalOutstandingBeforePayment().doubleValue());
                else
                    excelRow.createCell(4).setCellValue(NA);

                if (paymentHistoryDTO.getPrincipalOutstandingAfterPayment() != null)
                    excelRow.createCell(5).setCellValue(paymentHistoryDTO.getPrincipalOutstandingAfterPayment().doubleValue());
                else
                    excelRow.createCell(5).setCellValue(NA);

                rowIndex++;
            }
            workbook.write(outputStream);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_PAYMENT_HISTORY_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_PAYMENT_HISTORY_FILE_NAME, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportManagePayment(String paymentReferenceId, String amountPaid, String narration, Date fromDate, Date toDate, PaymentStatus paymentStatus, Pageable pageable, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportManagePayment method");
        Page<PaymentAccountStatementDTO> paymentAccountStatementDTOPage = paymentService.fetchBankStatementSuspenseEntries(paymentReferenceId, amountPaid, narration, fromDate, toDate, paymentStatus, pageable);
        List<PaymentAccountStatementDTO> paymentAccountStatementDTOList = paymentAccountStatementDTOPage.getContent();

        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {
            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < MANAGE_PAYMENT_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(MANAGE_PAYMENT_HEADERS[i]);
            }

            for (PaymentAccountStatementDTO paymentAccountStatementDTO : paymentAccountStatementDTOList) {
                Row excelRow = sheet.createRow(rowIndex);
                if (paymentAccountStatementDTO.getDepositAmount() != null) {
                    excelRow.createCell(0).setCellValue(paymentAccountStatementDTO.getDepositAmount().doubleValue());
                } else
                    excelRow.createCell(0).setCellValue(NA);

                if (paymentAccountStatementDTO.getValueDate() != null) {
                    excelRow.createCell(1).setCellValue(paymentAccountStatementDTO.getValueDate());
                    excelRow.getCell(1).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(1).setCellValue(NA);

                excelRow.createCell(2).setCellValue(paymentAccountStatementDTO.getChequeOrReferenceNumber() == null ? NA : paymentAccountStatementDTO.getChequeOrReferenceNumber());
                excelRow.createCell(3).setCellValue(paymentAccountStatementDTO.getPaymentStatus().name() == null ? NA : paymentAccountStatementDTO.getPaymentStatus().name());
                excelRow.createCell(4).setCellValue(paymentAccountStatementDTO.getNarration() == null ? NA : paymentAccountStatementDTO.getNarration());

                rowIndex++;
            }
            workbook.write(outputStream);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_MANAGE_PAYMENT_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_MANAGE_PAYMENT_FILE_NAME, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportAllMasterPortfolios(Pageable pageable, ManageMasterPortRequest manageMasterPortRequest, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportAllMasterPortfolios method");
        Page<MasterPortfolioDTO> masterPortfolioPage = portfolioService.manageMasterPortfolio(pageable,new ManageMasterPortRequest(manageMasterPortRequest.getPortfolio(),manageMasterPortRequest.getCreatedBy()));
        List<MasterPortfolioDTO> masterPortfolioInfoList = masterPortfolioPage.getContent();

        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        int rowIndex = 1;
        try {
            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < MASTER_PORTFOLIO_HEADERS.length ; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(MASTER_PORTFOLIO_HEADERS[i]);
            }
            for (MasterPortfolioDTO masterPortfolioDTO : masterPortfolioInfoList) {
                Row excelRow = sheet.createRow(rowIndex);
                excelRow.createCell(0).setCellValue(masterPortfolioDTO.getPortfolioName() == null ? NA : masterPortfolioDTO.getPortfolioName());
                excelRow.createCell(1).setCellValue(masterPortfolioDTO.getLenderCode());
                excelRow.createCell(2).setCellValue(masterPortfolioDTO.getIntermediaryCode());
                excelRow.createCell(3).setCellValue(masterPortfolioDTO.getPortfolioNumber());

                if (masterPortfolioDTO.getIsActive() != null) {
                    excelRow.createCell(4).setCellValue(masterPortfolioDTO.getIsActive() == Boolean.TRUE ? YES : NO);
                } else
                    excelRow.createCell(4).setCellValue(NA);

                if (masterPortfolioDTO.getCreationDate() != null) {
                    excelRow.createCell(5).setCellValue(masterPortfolioDTO.getCreationDate());
                    excelRow.getCell(5).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(5).setCellValue(NA);

                if (masterPortfolioDTO.getExecutionDate() != null) {
                    excelRow.createCell(6).setCellValue(masterPortfolioDTO.getExecutionDate());
                    excelRow.getCell(6).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(6).setCellValue(NA);

                if (masterPortfolioDTO.getCutOffDate() != null) {
                    excelRow.createCell(7).setCellValue(masterPortfolioDTO.getCutOffDate());
                    excelRow.getCell(7).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(7).setCellValue(NA);

                excelRow.createCell(8).setCellValue(masterPortfolioDTO.getCreatedBy() == null ? NA : masterPortfolioDTO.getCreatedBy());
                rowIndex++;
            }
            workbook.write(outputStream);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_MASTER_PORTFOLIO_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_MASTER_PORTFOLIO_FILE_NAME, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportPaymentHistoryByPortfolioLevel(DashboardPortfolioRequest dashboardPortfolioRequest, TokenResponse tokenResponse) throws ParseException {
        logger.info("ExportServiceImpl - Inside exportPaymentHistoryByPortfolioLevel method");

        Date fromDate = dashboardPortfolioRequest.getFromDate();
        Date toDate = dashboardPortfolioRequest.getToDate();
        BigDecimal defaultValue = BigDecimal.ZERO;
        List<PaymentHistoryByPortfolioLevelResponse> paymentHistoryByPortfolioLevelResponseList = new ArrayList<>();

        if (fromDate != null) {
            fromDate = CommonUtils.getFormattedDate(fromDate);
            if (!CommonUtils.isCorrectDateFormat(fromDate, null))
                throw new InvalidException(ERROR_INVALID_DATE);

            if (toDate != null) {
                toDate = CommonUtils.getFormattedDate(toDate);

                if (!CommonUtils.isCorrectDateFormat(toDate, null))
                    throw new InvalidException(ERROR_INVALID_DATE);

                if (!CommonUtils.isToDateAfterFromDate(fromDate, toDate))
                    throw new InvalidException(ERROR_INCORRECT_END_DATE);
            }
        }
        if(dashboardPortfolioRequest.getRangeType() != null && fromDate != null){
            toDate = CommonUtils.calculateEndDate(fromDate,dashboardPortfolioRequest.getRangeType());
            if(Boolean.FALSE.equals(CommonUtils.calculateEndDate(fromDate, toDate, dashboardPortfolioRequest.getRangeType())))
                throw new InvalidException(ERROR_INVALID_DATE_RANGE);
        }

        if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) || tokenResponse.getAuthority().equals(RoleType.AdminData.name())
                || tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name()) || tokenResponse.getAuthority().equals(RoleType.AgentData.name())) {

            List<String> portfolioNameList = masterPortfolioRepository.findAllPortfolioName(Boolean.TRUE);
            for (String portfolioName : portfolioNameList) {
                List<String> portfolioNumberList = masterPortfolioRepository.findAllPortfolioNumberByPortfolioName(portfolioName, Boolean.TRUE);
                for(String portfolioNumber : portfolioNumberList){

                    BigDecimal totalCollection = portLoanDetailsRepository.sumOfCollectionByActivePortfolioNameOrNumberOrPeriod(Boolean.TRUE,
                            portfolioName, portfolioNumber, fromDate, toDate);
                    totalCollection = totalCollection != null ? totalCollection : defaultValue;
                    BigDecimal totalOutstanding = portLoanDetailsRepository.sumOfOutstandingByActivePortfolioNameOrNumberOrPeriod(Boolean.TRUE,
                            portfolioName, portfolioNumber, fromDate, toDate);
                    totalOutstanding = totalOutstanding != null ? totalOutstanding : defaultValue;
                    BigDecimal initialLoanAmountGiven = portLoanDetailsRepository.sumOfInitialLoanAmountOrActivePortNameOrNumberOrPeriod(Boolean.TRUE,
                            portfolioName, portfolioNumber, fromDate, toDate);
                    initialLoanAmountGiven = initialLoanAmountGiven != null ? initialLoanAmountGiven : defaultValue;
                    Long totalNoOfLoan = portLoanDetailsRepository.countActivePortfolioNameOrNumberOrPeriod(Boolean.TRUE, portfolioName, portfolioNumber, fromDate, toDate);
                    totalNoOfLoan = totalNoOfLoan != null ? totalNoOfLoan : ZERO;
                    if(!totalNoOfLoan.equals(ZERO))
                        paymentHistoryByPortfolioLevelResponseList.add(new PaymentHistoryByPortfolioLevelResponse(portfolioName,portfolioNumber,totalNoOfLoan,initialLoanAmountGiven,totalCollection,totalOutstanding));
                }
            }

        } else if (tokenResponse.getAuthority().equals(RoleType.AdminOps.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name())) {
            Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
            List<PortLoanAssignee> portLoanAssigneeList = portLoanAssigneeRepository.findAllByAssignToUserId(userIdSet);
            List<Long> portLoanDetailsIdList = portLoanAssigneeList.stream().map(PortLoanAssignee::getPortLoanDetailsId).collect(Collectors.toList());

            List<String> portfolioNameList = portLoanDetailsRepository.findPortfolioNameByAssignToUserIdsAndIsActive(userIdSet,Boolean.TRUE);
            for (String portfolioName : portfolioNameList) {

                List<String> portfolioNumberList = portLoanDetailsRepository.findPortfolioNumberByPortfolioNameAndIdInAndIsActive(portfolioName,portLoanDetailsIdList,Boolean.TRUE);
                for(String portfolioNumber : portfolioNumberList){

                    BigDecimal totalCollection = portLoanDetailsRepository.sumOfCollectionByPortfolioNameOrNumberOrPeriodAndAssignToUserIdsAndIsActive(
                            portfolioName, portfolioNumber, fromDate, toDate, userIdSet,Boolean.TRUE);
                    totalCollection = totalCollection != null ? totalCollection : defaultValue;
                    BigDecimal totalOutstanding = portLoanDetailsRepository.sumOfOutstandingByPortfolioNameOrNumberOrPeriodAndAssignToUserIdsAnsIsActive(
                            portfolioName, portfolioNumber, fromDate, toDate, userIdSet,Boolean.TRUE);
                    totalOutstanding = totalOutstanding != null ? totalOutstanding : defaultValue;
                    BigDecimal initialLoanAmountGiven = portLoanDetailsRepository.sumOfInitialLoanAmountOrPortNameOrNumberOrPeriodAndAssignToUserIdsAndIsActive(
                            portfolioName, portfolioNumber, fromDate, toDate, userIdSet,Boolean.TRUE);
                    initialLoanAmountGiven = initialLoanAmountGiven != null ? initialLoanAmountGiven : defaultValue;
                    Long totalNoOfLoan = portLoanDetailsRepository.countOfPortfolioNameOrNumberOrPeriodAndAssignToUserIdsAndIsActive(portfolioName,
                            portfolioNumber, fromDate, toDate, userIdSet,Boolean.TRUE);
                    totalNoOfLoan = totalNoOfLoan != null ? totalNoOfLoan : ZERO;
                    if(!totalNoOfLoan.equals(ZERO))
                        paymentHistoryByPortfolioLevelResponseList.add(new PaymentHistoryByPortfolioLevelResponse(portfolioName,portfolioNumber,totalNoOfLoan,initialLoanAmountGiven,totalCollection,totalOutstanding));
                }

            }
        } else
            throw new InvalidException(ERROR_INVALID_ROLE_TYPE);

        if (paymentHistoryByPortfolioLevelResponseList.isEmpty()) {
            throw new NotFoundException(ERROR_EMPTY_LIST);
        }

        Workbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {
            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < DASHBOARD_PORTFOLIO_LOANS_HEADERS.length ; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(DASHBOARD_PORTFOLIO_LOANS_HEADERS[i]);
            }
            for (PaymentHistoryByPortfolioLevelResponse paymentHistoryByPortfolioLevelResponse : paymentHistoryByPortfolioLevelResponseList) {
                Row excelRow = sheet.createRow(rowIndex);
                excelRow.createCell(0).setCellValue(paymentHistoryByPortfolioLevelResponse.getPortfolioName() == null ? NA : paymentHistoryByPortfolioLevelResponse.getPortfolioName());
                excelRow.createCell(1).setCellValue(paymentHistoryByPortfolioLevelResponse.getPortfolioNumber() == null ? NA : paymentHistoryByPortfolioLevelResponse.getPortfolioNumber());

                if (paymentHistoryByPortfolioLevelResponse.getTotalNoOfLoans() != null) {
                    excelRow.createCell(2).setCellValue(paymentHistoryByPortfolioLevelResponse.getTotalNoOfLoans());
                } else
                    excelRow.createCell(2).setCellValue(NA);

                if (paymentHistoryByPortfolioLevelResponse.getTotalInitialLoanAmount() != null) {
                    excelRow.createCell(3).setCellValue(paymentHistoryByPortfolioLevelResponse.getTotalInitialLoanAmount().doubleValue());
                } else
                    excelRow.createCell(3).setCellValue(NA);

                if (paymentHistoryByPortfolioLevelResponse.getTotalCollection() != null) {
                    excelRow.createCell(4).setCellValue(paymentHistoryByPortfolioLevelResponse.getTotalCollection().doubleValue());
                } else
                    excelRow.createCell(4).setCellValue(NA);

                if (paymentHistoryByPortfolioLevelResponse.getTotalOutstanding() != null) {
                    excelRow.createCell(5).setCellValue(paymentHistoryByPortfolioLevelResponse.getTotalOutstanding().doubleValue());
                } else
                    excelRow.createCell(5).setCellValue(NA);
                rowIndex++;
            }
            workbook.write(outputStream);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_MASTER_PORTFOLIO_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_PAYMENT_HISTORY_BY_PORTFOLIO_LEVEL, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportRequestActivityRecords(String delRequestNumber, Pageable pageable, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportRequestActivityRecords method");

        Specification<ActivityTracker> specification = new FilterBuilder<ActivityTracker>()
                .equals(GENERIC_ID, delRequestNumber)
                .build();
        Page<ActivityTracker> page = activityTrackerRepository.findAll(specification, pageable);

        List<ActivityTracker> activityTrackerList = page.getContent();
        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {
            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < ACTIVITY_TRACKER_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(ACTIVITY_TRACKER_HEADERS[i]);
            }

            for (ActivityTracker activityTracker : activityTrackerList) {
                Row excelRow = sheet.createRow(rowIndex);
                if (activityTracker.getActivityName() != null) {
                    excelRow.createCell(0).setCellValue(activityTracker.getActivityName());
                } else
                    excelRow.createCell(0).setCellValue(NA);

                if (activityTracker.getComment() != null) {
                    excelRow.createCell(1).setCellValue(activityTracker.getComment());
                    excelRow.getCell(1).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(1).setCellValue(NA);

                if (activityTracker.getCreationDate() != null){
                    excelRow.createCell(2).setCellValue(activityTracker.getCreationDate());
                    excelRow.getCell(2).setCellStyle(dateCellStyle);
                }
                else
                    excelRow.createCell(2).setCellValue(NA);

                if (activityTracker.getCreatedBy() != null)
                    excelRow.createCell(3).setCellValue(activityTracker.getCreatedBy());
                else
                    excelRow.createCell(3).setCellValue(NA);

                rowIndex++;
            }
            workbook.write(outputStream);
            String exportFileName = EXPORT_REQUEST_ACTIVITY_PANEL_FILE_NAME;
            exportFileName = exportFileName.replace("$DELREQUESTNUMBER$", delRequestNumber);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), exportFileName));
            return new TemplateDownloadResponse(exportFileName, outputStream.toByteArray());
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

    @Override
    public TemplateDownloadResponse exportAllMyTask(ManageMyTaskRequest manageMyTaskRequest,Pageable pageable, TokenResponse tokenResponse) {
        logger.info("ExportServiceImpl - Inside exportAllMyTask method");

        Page<MyTaskDTO> myTaskDTOPage = myTaskService.manageMyTask(manageMyTaskRequest,tokenResponse);
        List<MyTaskDTO> myTaskDTOList = myTaskDTOPage.getContent();

        Workbook workbook = new XSSFWorkbook();
        CreationHelper creationHelper = workbook.getCreationHelper();
        CellStyle dateCellStyle = workbook.createCellStyle();
        dateCellStyle.setDataFormat(creationHelper.createDataFormat().getFormat(ISO_DATE_FORMAT));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int rowIndex = 1;
        try {
            Sheet sheet = workbook.createSheet(SHEET1);
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < MANAGE_MY_TASK_HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(MANAGE_MY_TASK_HEADERS[i]);
            }

            for (MyTaskDTO myTaskDTO : myTaskDTOList) {
                Row excelRow = sheet.createRow(rowIndex);
                if (myTaskDTO.getTaskNumber() != null) {
                    excelRow.createCell(0).setCellValue(myTaskDTO.getTaskNumber());
                } else
                    excelRow.createCell(0).setCellValue(NA);

                if (myTaskDTO.getTaskType() != null) {
                    excelRow.createCell(1).setCellValue(myTaskDTO.getTaskType().toString());
                } else
                    excelRow.createCell(1).setCellValue(NA);

                if (myTaskDTO.getDescription() != null) {
                    excelRow.createCell(2).setCellValue(myTaskDTO.getDescription());
                } else
                    excelRow.createCell(2).setCellValue(NA);

                if (myTaskDTO.getCreationDate() != null) {
                    excelRow.createCell(3).setCellValue(myTaskDTO.getCreationDate());
                    excelRow.getCell(3).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(3).setCellValue(NA);

                if (myTaskDTO.getCreationDate() != null) {
                    excelRow.createCell(4).setCellValue(myTaskDTO.getCreatedBy());
                    excelRow.getCell(4).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(4).setCellValue(NA);

                if (myTaskDTO.getCreationDate() != null) {
                    excelRow.createCell(5).setCellValue(myTaskDTO.getCreatedBy());
                    excelRow.getCell(5).setCellStyle(dateCellStyle);
                } else
                    excelRow.createCell(5).setCellValue(NA);

                if (myTaskDTO.getAssignedTo() != null) {
                    excelRow.createCell(6).setCellValue(myTaskDTO.getAssignedTo());
                } else
                    excelRow.createCell(6).setCellValue(NA);

                if (myTaskDTO.getTaskStatus() != null) {
                    excelRow.createCell(7).setCellValue(myTaskDTO.getTaskStatus().toString());
                } else
                    excelRow.createCell(7).setCellValue(NA);

                rowIndex++;
            }
            workbook.write(outputStream);
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(), NotificationCategory.EXPORT_EXCEL_NOTIFICATION, tokenResponse.getUsername(), EXPORT_MANAGE_MY_TASK_FILE_NAME));
            return new TemplateDownloadResponse(EXPORT_MANAGE_MY_TASK_FILE_NAME, outputStream.toByteArray());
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
}


