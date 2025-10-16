package com.del.app.service.serviceImpl.utils.async;

import com.del.app.dto.ActivityTrackerDTO;
import com.del.app.dto.MasterPortfolioDTO;
import com.del.app.dto.PortfolioDetailsDTO;
import com.del.app.entity.*;
import com.del.app.enums.*;
import com.del.app.exception.ErrorRecordsException;
import com.del.app.exception.NotFoundException;
import com.del.app.properties.DocumentPath;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.*;
import com.del.app.request.AssignPortLoanToUserRequest;
import com.del.app.request.NotificationRequest;
import com.del.app.response.TokenResponse;
import com.del.app.service.BeanFactoryDynamicAutowireService;
import com.del.app.service.ITaskRequestService;
import com.del.app.service.serviceImpl.utils.LoanServiceUtils;
import com.del.app.service.serviceImpl.utils.PortfolioServiceUtils;
import com.del.app.utils.CommonUtils;
import org.apache.catalina.core.ApplicationContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ActivityMsgConstants.*;
import static com.del.app.constants.ErrorMsgConstants.ERROR_FOLDER_PATH_NOT_FOUND;
import static com.del.app.constants.ErrorMsgConstants.ERROR_PORTFOLIO_NOT_FOUND;
import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.LoanMsgConstants.PORTFOLIO_APPROVAL_REQUEST_DESCRIPTION;
import static com.del.app.constants.TaskRequestMsgConstants.PORTFOLIO_APPROVAL_REQUEST_TITLE;
import static com.del.app.constants.ValidationConstants.*;
import static com.del.app.utils.CommonUtils.formatDelId;
import static com.del.app.utils.ConstantsUtils.PORTFOLIO_LOAN_NOT_FOUND;

@Component
public class PortfolioUploadAsyncUtils extends PortfolioServiceUtils {
    private static final Logger logger = LogManager.getLogger(PortfolioUploadAsyncUtils.class);

    @Autowired
    PortJobDetailsRepository portJobDetailsRepository;

    @Autowired
    PortLoanDetailsRepository portLoanDetailsRepository;

    @Autowired
    MasterPortfolioRepository masterPortfolioRepository;

    @Autowired
    PortLoanErrorRepository portLoanErrorRepository;

    @Autowired
    PortfolioDetailsRepository portfolioDetailsRepository;

    @Autowired
    PortLoanDetailsHistoryRepository portLoanDetailsHistoryRepository;

    @Autowired
    PortLoanDetailsInfoRepository portLoanDetailsInfoRepository;

    @Autowired
    JMSProducer producer;

    @Autowired
    MasterExcelHeadersTemplateRepository masterExcelHeadersTemplateRepository;

    @Autowired
    PortLoanAdditionalDetailsRepository portLoanAdditionalDetailsRepository;

    @Autowired
    private PortLoanEscalationRepository portLoanEscalationRepository;

    @Autowired
    LoanServiceUtils loanServiceUtils;

    @Autowired
    private PortLoanDocDetailsRepository portLoanDocDetailsRepository;

    @Autowired
    private PortLoanDocDetailsErrorRepository portLoanDocDetailsErrorRepository;

    @Autowired
    private PortLoanDetailsTempRepository portLoanDetailsTempRepository;

    @Autowired
    DocumentPath documentPath;

    @Autowired
    private TaskRequestRepository taskRequestRepository;

    @Autowired
    private PortfolioApprovalRepository portfolioApprovalRepository;

    @Autowired
    private PortLoanAssigneeRepository portLoanAssigneeRepository;

    @Autowired
    private PortLoanAssigneeHistoryRepository portLoanAssigneeHistoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    PortLoanAssigneeJobDetailsRepository portLoanAssigneeJobDetailsRepository;
    @Autowired
    PortLoanAdditionalDetailsTempRepository portLoanAdditionalDetailsTempRepository;

    @Autowired
    private LoanAttachmentRepository loanAttachmentRepository;

    @Autowired
    BeanFactoryDynamicAutowireService beanFactoryDynamicAutowireService;

    @Autowired
    private ITaskRequestService taskRequestService;

    @Async(value = "asyncTaskExecutor")
    public void portfolioUploadAsyncNew(Long portfolioDetailsId, String delUniqueIdPrefix, Long portJobDetailsId, TokenResponse tokenResponse) {
        logger.info("PortfolioUploadAsyncUtils - Inside portfolioUploadAsyncNew method");

        Long noOfSuccessAccounts = 0L;
        PortfolioDetailsDTO portfolioDetailsDTO;
        MasterPortfolioDTO masterPortfolioDTO;

        try {
            portfolioDetailsDTO = getPortfolioDetails(portfolioDetailsId);

            File file = new File(portfolioDetailsDTO.getFilePath());
            FileInputStream fileInputStream = new FileInputStream(file);

            Workbook workbook = new XSSFWorkbook(fileInputStream);
            Sheet sheet = workbook.getSheetAt(0);

            Optional<MasterPortfolio> optionalMasterPortfolio = masterPortfolioRepository.findByPortfolioNameAndPortfolioNumber(portfolioDetailsDTO.getPortfolioName(), portfolioDetailsDTO.getPortfolioNumber());
            masterPortfolioDTO = optionalMasterPortfolio.get().getMasterPortfolioDTO();

            Long eCount = 0L;

            if (portLoanDetailsRepository.existsByPortfolioName(portfolioDetailsDTO.getPortfolioName()))
                eCount = portLoanDetailsRepository.findMaxDelLoanIdByPortfolioName(portfolioDetailsDTO.getPortfolioName());

            Set duplicateLenderId = getDuplicateLenderId(sheet);

            for (Row row : sheet) {
                if (row.getRowNum() == 0)
                    continue;

                boolean isEmptyRow = true;

                for (int i = 0; i < row.getPhysicalNumberOfCells(); i++) {
                    if (row.getCell(i) != null && !row.getCell(i).toString().trim().isEmpty()) {
                        isEmptyRow = false;
                        break;
                    }
                }

                if (isEmptyRow)
                    continue;

                try {

                    PortfolioLoanExcelMapper loanExcelMapper = beanFactoryDynamicAutowireService.getBean(PortfolioLoanExcelMapper.class);
                    LoanExcelMapperSetter(row, loanExcelMapper, portJobDetailsId);

                    if (!loanExcelMapper.getExceptions().isEmpty())
                        throw new ErrorRecordsException(loanExcelMapper.getExceptions());

                    if (duplicateLenderId.contains(loanExcelMapper.getLenderId()) || portLoanDetailsTempRepository.existsByPortfolioNameAndLenderIdAndLoanDetailSaved(portfolioDetailsDTO.getPortfolioName(),
                            loanExcelMapper.getLenderId(), Boolean.TRUE)) {
                        checkDuplicateLenderId(portfolioDetailsId, portfolioDetailsDTO,portJobDetailsId, row, tokenResponse.getUserId());
                        continue;
                    }

                    String restructuredValue = loanExcelMapper.getRestructured() != null ? StringUtils.trimWhitespace(loanExcelMapper.getRestructured()).equalsIgnoreCase("YES") ? "01" : "00" : "00";

                    PortLoanDetailsTemp portLoanDetailsTemp = new PortLoanDetailsTemp();

                    portLoanDetailsTempSetter(loanExcelMapper, portLoanDetailsTemp, portfolioDetailsDTO, tokenResponse.getUserId(), PortUploadType.New);

                    String eSeqNo = String.format("A%04d", ++eCount);
                    StringBuilder delLoanId = new StringBuilder(delUniqueIdPrefix).append("-").append(restructuredValue).append("-")
                            .append(eSeqNo).append("-").append(formatDelId(loanExcelMapper.getDelId()));

                    portLoanDetailsTemp.setDelLoanId(delLoanId.toString());
                    portLoanDetailsTemp.setLenderCode(masterPortfolioDTO.getLenderCode());
                    portLoanDetailsTemp.setIntermediaryCode(masterPortfolioDTO.getIntermediaryCode());
                    portLoanDetailsTemp.setPortfolioNumber(masterPortfolioDTO.getPortfolioNumber());
                    portLoanDetailsTemp.setRestructured(restructuredValue);
                    portLoanDetailsTemp.setESeqNo(eSeqNo);
                    portLoanDetailsTemp.setDelId(loanExcelMapper.getDelId());
                    portLoanDetailsTemp.setPortJobDetailsId(portJobDetailsId);
                    portLoanDetailsTempRepository.save(portLoanDetailsTemp);

                    portJobDetailsRepository.updatePortJobDetailsSuccessRecordByPortJobDetailsId(portfolioDetailsId, portJobDetailsId);

                    int totalColumns =  countHeadersColumn(sheet);
                    int numberOfPortfolioExcelColumns = masterExcelHeadersTemplateRepository.getMaxExcelColumnNumberByTemplateId(TemplateType.PORTFOLIO.value()) + 1;

                    if(totalColumns > numberOfPortfolioExcelColumns) {
                        List<String> headerList = getAllHeadersList(sheet);
                        portLoanAdditionalDataTemp(row, headerList, portfolioDetailsId, String.valueOf(delLoanId),numberOfPortfolioExcelColumns);
                    }
                    ++noOfSuccessAccounts;

                } catch (Exception e) {
                    logger.error(e);
                    portJobDetailsRepository.updatePortJobDetailsErrorRecordByPortJobDetailsId(portfolioDetailsId, portJobDetailsId);
                    PortLoanError portLoanError = new PortLoanError();

                    if (e instanceof ErrorRecordsException) {
                        Map<String, String> exceptions = ((ErrorRecordsException) e).getExceptions();
                        portLoanError = insertIntoPortLoanError(row, portLoanError, portfolioDetailsDTO, UploadErrorType.ERROR, tokenResponse.getUserId(), exceptions);
                    } else {
                        logger.error("================== Exception Map is Null =====================");
                        portLoanError = insertIntoPortLoanError(row, portLoanError, portfolioDetailsDTO, UploadErrorType.ERROR, tokenResponse.getUserId(), null);
                    }

                    portLoanError.setPortJobDetailsId(portJobDetailsId);
                    portLoanErrorRepository.save(portLoanError);
                }
            }

            portJobDetailsRepository.updatePortJobStatus(JobStatus.COMPLETED, portfolioDetailsId);
            portfolioDetailsRepository.updateNoOfSuccessAccounts(portfolioDetailsDTO.getId(), noOfSuccessAccounts);

            String delRequestNumber = taskRequestService.getDelRequestNumber();
            portfolioApprovalRepository.updateDelRequestNumberByPortfolioDetailsId(delRequestNumber, portfolioDetailsId);
            TaskRequest taskRequest = new TaskRequest(tokenResponse.getUserId().toString(), delRequestNumber,
                    RequestType.PORTFOLIO_APPROVAL_REQUEST, PORTFOLIO_APPROVAL_REQUEST_DESCRIPTION, RequestStatusType.PENDING, ApprovalStatus.PENDING,SeverityType.HIGH,PORTFOLIO_APPROVAL_REQUEST_TITLE,
                    tokenResponse.getUserId());
            taskRequestRepository.save(taskRequest);

            producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(),taskRequest.getAssignedTo(),tokenResponse.getUsername(),CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()),NotificationCategory.TASK_REQUEST_CREATED_NOTIFICATION));
            producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_UPLOAD_NEW_PORTFOLIO, ACTIVITY_COMMENT_UPLOAD_NEW_PORTFOLIO, tokenResponse, String.valueOf(portfolioDetailsDTO.getId())));
        } catch (Exception e) {
            logger.error(e);
            portJobDetailsRepository.updatePortJobStatus(JobStatus.FAILED, portfolioDetailsId);
            portLoanDetailsRepository.deleteByPortfolioDetailsId(portfolioDetailsId);
            portLoanDetailsInfoRepository.deleteByPortfolioDetailsId(portfolioDetailsId);
            portLoanEscalationRepository.deleteByPortfolioDetailsId(portfolioDetailsId);
            portfolioDetailsRepository.updateIsActiveStatus(portfolioDetailsId, Boolean.FALSE);
        }
    }

    @Async(value = "asyncTaskExecutor")
    public void existingPortfolioUploadAsyncNew(Long portfolioDetailsId, Long portJobDetailsId, TokenResponse tokenResponse) {
        logger.info("PortfolioUploadAsyncUtils - Inside existingPortfolioUploadAsyncNew method");

        Long noOfSuccessAccounts = 0L;
        PortfolioDetailsDTO portfolioDetailsDTO;

        try {
            Optional<PortfolioDetails> optionalPortfolioDetails = portfolioDetailsRepository.findById(portfolioDetailsId);

            if (optionalPortfolioDetails.isEmpty())
                throw new NotFoundException(ERROR_PORTFOLIO_NOT_FOUND);

            portfolioDetailsDTO = optionalPortfolioDetails.get().getPortfolioDetailsDTO();

            File file = new File(portfolioDetailsDTO.getFilePath());
            FileInputStream fileInputStream = new FileInputStream(file);

            Workbook workbook = new XSSFWorkbook(fileInputStream);
            Sheet sheet = workbook.getSheetAt(0);


            Set duplicateLenderId = getDuplicateLenderId(sheet);


            int totalColumns =  countHeadersColumn(sheet);
            List<String> headerList = getAllHeadersList(sheet);
            int numberOfPortfolioExcelColumns = masterExcelHeadersTemplateRepository.getMaxExcelColumnNumberByTemplateId(TemplateType.PORTFOLIO.value()) + 1;

            for (Row row : sheet) {

                if (row.getRowNum() == 0)
                    continue;

                boolean isEmptyRow = true;
                for (int i = 0; i < row.getLastCellNum(); i++)
                    if (row.getCell(i) != null && !row.getCell(i).toString().trim().isEmpty()) {
                        isEmptyRow = false;
                        break;
                    }

                if (isEmptyRow)
                    continue;

                try {
                    PortfolioLoanExcelMapper loanExcelMapper = new PortfolioLoanExcelMapper();
                    LoanExcelMapperSetter(row, loanExcelMapper, portJobDetailsId);

                    if (!loanExcelMapper.getExceptions().isEmpty())
                        throw new ErrorRecordsException(loanExcelMapper.getExceptions());

                    if (duplicateLenderId.contains(loanExcelMapper.getLenderId())) {
                        checkDuplicateLenderId(portfolioDetailsId, portfolioDetailsDTO,portJobDetailsId, row, tokenResponse.getUserId());
                        continue;
                    }

                    PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByPortfolioNameAndPortfolioNumberAndLenderIdAndDelLoanIdAndDelId(
                            portfolioDetailsDTO.getPortfolioName(), portfolioDetailsDTO.getPortfolioNumber(),
                            loanExcelMapper.getLenderId(), row.getCell(row.getLastCellNum() - 1).getStringCellValue(), loanExcelMapper.getDelId());

                    if (Objects.isNull(portLoanDetails)) {
                        portJobDetailsRepository.updatePortJobDetailsErrorRecordByPortJobDetailsId(portfolioDetailsId, portJobDetailsId);

                        PortLoanError portLoanError = new PortLoanError(loanExcelMapper.getDelId().toString(), loanExcelMapper.getLenderId(),
                                portfolioDetailsId, portfolioDetailsDTO.getPortfolioName(), portfolioDetailsDTO.getPortfolioNumber(), portfolioDetailsDTO.getVersion(),
                                UploadErrorType.ERROR, loanExcelMapper.getDelLoanId(), PORTFOLIO_LOAN_NOT_FOUND, portfolioDetailsDTO.getCreatedBy(), portfolioDetailsDTO.getLastModifiedBy(), portJobDetailsId);
                        portLoanErrorRepository.save(portLoanError);
                        continue;
                    }

                    PortLoanDetailsInfo portLoanDetailsInfo = portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId());

                    insertIntoPortLoanHistory(portLoanDetails, portLoanDetailsInfo);

                    portLoanDetails.setPortJobDetailsId(portJobDetailsId);
                    existingPortLoanDetailSetter(loanExcelMapper, portLoanDetails, portLoanDetailsInfo, portfolioDetailsDTO, tokenResponse.getUserId(), PortUploadType.Existing);
                    portLoanDetailsRepository.save(portLoanDetails);

                    portLoanDetailsInfoRepository.save(portLoanDetailsInfo);

                    portJobDetailsRepository.updatePortJobDetailsSuccessRecordByPortJobDetailsId(portfolioDetailsId, portJobDetailsId);
                    CommonUtils.updateCacheAtUploadPortLoanDetails(portfolioDetailsId);

                    if(totalColumns > (numberOfPortfolioExcelColumns + 1))
                        portLoanAdditionalData(row,headerList,portfolioDetailsId, String.valueOf(loanExcelMapper.getDelLoanId()),numberOfPortfolioExcelColumns);

                    ++noOfSuccessAccounts;

                } catch (Exception e) {

                    logger.error(e);
                    portJobDetailsRepository.updatePortJobDetailsErrorRecordByPortJobDetailsId(portfolioDetailsId, portJobDetailsId);
                    PortLoanError portLoanError = new PortLoanError();

                    if (e instanceof ErrorRecordsException) {
                        Map<String, String> exceptions = ((ErrorRecordsException) e).getExceptions();
                        portLoanError = insertIntoPortLoanError(row, portLoanError, portfolioDetailsDTO, UploadErrorType.ERROR, tokenResponse.getUserId(), exceptions);
                    } else
                        portLoanError = insertIntoPortLoanError(row, portLoanError, portfolioDetailsDTO, UploadErrorType.ERROR, tokenResponse.getUserId(), null);

                    portLoanError.setPortJobDetailsId(portJobDetailsId);
                    portLoanErrorRepository.save(portLoanError);
                }
            }

            portJobDetailsRepository.updatePortJobStatus(JobStatus.COMPLETED, portfolioDetailsId);

            portfolioDetailsRepository.updateNoOfSuccessAccounts(portfolioDetailsDTO.getId(), noOfSuccessAccounts);

            producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_UPLOAD_EXISTING_PORTFOLIO, ACTIVITY_COMMENT_UPLOAD_EXSITING_PORTFOLIO, tokenResponse, String.valueOf(portfolioDetailsDTO.getId())));

        } catch (Exception e) {
            logger.error(e);
            portJobDetailsRepository.updatePortJobStatus(JobStatus.FAILED, portfolioDetailsId);
            portLoanDetailsRepository.deleteByPortfolioDetailsId(portfolioDetailsId);
            portLoanDetailsInfoRepository.deleteByPortfolioDetailsId(portfolioDetailsId);
            portfolioDetailsRepository.updateIsActiveStatus(portfolioDetailsId, Boolean.FALSE);
        }
    }

    @Async(value = "asyncTaskExecutor")
    public void additionalPortfolioUploadAsync(Long portfolioDetailsId, Long portJobDetailsId, TokenResponse tokenResponse) {
        logger.info("PortfolioUploadAsyncUtils - Inside additionalPortfolioUploadAsync method");

        long start = System.currentTimeMillis();
        Long noOfSuccessAccounts = 0L;
        Long errorAccountCount = 0L;
        PortfolioDetailsDTO portfolioDetailsDTO;

        try {
            Optional<PortfolioDetails> optionalPortfolioDetails = portfolioDetailsRepository.findById(portfolioDetailsId);

            if (optionalPortfolioDetails.isEmpty())
                throw new NotFoundException(ERROR_PORTFOLIO_NOT_FOUND);

            portfolioDetailsDTO = optionalPortfolioDetails.get().getPortfolioDetailsDTO();

            File file = new File(portfolioDetailsDTO.getFilePath());
            FileInputStream fileInputStream = new FileInputStream(file);

            Workbook workbook = new XSSFWorkbook(fileInputStream);
            Sheet sheet = workbook.getSheetAt(0);
            int numberOfPortfolioExcelColumns = masterExcelHeadersTemplateRepository.getMaxExcelColumnNumberByTemplateId(TemplateType.PORTFOLIO.value()) + 1;

            Set duplicateDelLoanId = getDuplicateDelLoanId(sheet);

            List<String> headerList = getAllHeadersList(sheet);

            for (Row row : sheet) {

                if (row.getRowNum() == 0)
                    continue;

                boolean isEmptyRow = true;
                for (int i = 0; i < row.getLastCellNum(); i++)
                    if (row.getCell(i) != null && !row.getCell(i).toString().trim().isEmpty()) {
                        isEmptyRow = false;
                        break;
                    }

                if (isEmptyRow)
                    continue;

                try {

                    String delLoanId = row.getCell(0).getStringCellValue();
                    Optional<PortLoanDetails> portLoanDetailsOptional = portLoanDetailsRepository.findByDelLoanId(delLoanId);

                    if (portLoanDetailsOptional.isEmpty()) {
                        portJobDetailsRepository.updatePortJobDetailsErrorRecordByPortJobDetailsId(portfolioDetailsId, portJobDetailsId);
                        PortLoanError portLoanError = new PortLoanError(portfolioDetailsId, portfolioDetailsDTO.getPortfolioName(), portfolioDetailsDTO.getPortfolioNumber(), portfolioDetailsDTO.getVersion(), UploadErrorType.ERROR, delLoanId,
                                PORTFOLIO_LOAN_NOT_FOUND, portfolioDetailsDTO.getCreatedBy(), portfolioDetailsDTO.getLastModifiedBy(), portJobDetailsId);
                        portLoanErrorRepository.save(portLoanError);
                        errorAccountCount++;
                        continue;
                    }

                    if (duplicateDelLoanId.contains(row.getCell(0).getStringCellValue())) {
                        portJobDetailsRepository.updatePortJobDetailsDuplicateRecord(portfolioDetailsId);
                        Map<String, String> exceptions = new LinkedHashMap<>();
                        exceptions.put(row.getCell(0).toString(),DUPLICATE_RECORD);
                        portLoanErrorRepository.save(insertIntoPortLoanError(row, new PortLoanError(), portfolioDetailsDTO,UploadErrorType.DUPLICATE, tokenResponse.getUserId(), exceptions));
                        continue;
                    }
                    portJobDetailsRepository.updatePortJobDetailsSuccessRecordByPortJobDetailsId(portfolioDetailsId, portJobDetailsId);

                    insertAdditionalData(row,headerList,delLoanId);
                    ++noOfSuccessAccounts;

                } catch (Exception e) {

                    logger.error(e);
                    errorAccountCount++;

                    portJobDetailsRepository.updatePortJobDetailsErrorRecordByPortJobDetailsId(portfolioDetailsId, portJobDetailsId);
                    PortLoanError portLoanError = new PortLoanError();

                    if (e instanceof ErrorRecordsException) {
                        Map<String, String> exceptions = ((ErrorRecordsException) e).getExceptions();
                        portLoanError = insertIntoPortLoanError(row, portLoanError, portfolioDetailsDTO, UploadErrorType.ERROR, tokenResponse.getUserId(), exceptions);
                    } else
                        portLoanError = insertIntoPortLoanError(row, portLoanError, portfolioDetailsDTO, UploadErrorType.ERROR, tokenResponse.getUserId(), null);

                    portLoanError.setPortJobDetailsId(portJobDetailsId);
                    portLoanErrorRepository.save(portLoanError);
                }
            }

            portJobDetailsRepository.updatePortJobStatus(JobStatus.COMPLETED, portfolioDetailsId);

            portfolioDetailsRepository.updateNoOfSuccessAccounts(portfolioDetailsDTO.getId(), noOfSuccessAccounts);

            producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_UPLOAD_EXISTING_PORTFOLIO, ACTIVITY_COMMENT_UPLOAD_EXSITING_PORTFOLIO, tokenResponse, String.valueOf(portfolioDetailsDTO.getId())));

        } catch (Exception e) {
            logger.error(e);
            portJobDetailsRepository.updatePortJobStatus(JobStatus.FAILED, portfolioDetailsId);
            portLoanDetailsRepository.deleteByPortfolioDetailsId(portfolioDetailsId);
            portLoanDetailsInfoRepository.deleteByPortfolioDetailsId(portfolioDetailsId);
            portfolioDetailsRepository.updateIsActiveStatus(portfolioDetailsId, Boolean.FALSE);
        }
    }

    @Async(value = "asyncTaskExecutor")
    public void savePortfolioUploadAsyncNew(Long portfolioDetailsId, TokenResponse tokenResponse) {
        logger.info("PortfolioUploadAsyncUtils - Inside savePortfolioUploadAsyncNew method");

        try {
            List<Long> portLoanDetailsTempIdList = portLoanDetailsTempRepository.findAllByPortfolioDetailsId(portfolioDetailsId);
            if (portLoanDetailsTempIdList.isEmpty())
                throw new Exception();
            portLoanDetailsTempIdList.forEach(portLoanDetailsTempId -> newPortLoanDetailSetter(portLoanDetailsTempId, tokenResponse.getUserId()));
            portLoanDetailsTempIdList.forEach(this::newPortLoanAdditionalDetailSetter);
            portfolioApprovalRepository.updateUploadStatusByDelRequestNumber(JobStatus.COMPLETED,
                    portfolioApprovalRepository.findByPortfolioDetailsId(portfolioDetailsId).getDelRequestNumber());

            //updating cache for getting updated portfolio details for amount statistics at dashboard
            CommonUtils.updateCacheAtUploadPortLoanDetails(portfolioDetailsId);
        } catch (Exception e) {
            logger.error(e);
            portfolioDetailsRepository.updateIsActiveStatus(portfolioDetailsId, Boolean.FALSE);
            String delRequestNumber = portfolioApprovalRepository.findByPortfolioDetailsId(portfolioDetailsId).getDelRequestNumber();
            portfolioApprovalRepository.updateStatusByDelRequestNumber(ApprovalStatus.PENDING, delRequestNumber);
            taskRequestRepository.updateTaskRequestByDelRequestNumber(delRequestNumber, RequestStatusType.PENDING, ApprovalStatus.PENDING);
        }
    }

    private void LoanExcelMapperSetter(Row row, PortfolioLoanExcelMapper loanExcelMapper, Long portJobDetailsId) {
        Map<String, Long> columnMappings = CommonUtils.getExcelHeaderTemplateMap(portJobDetailsRepository.findTemplateIdById(portJobDetailsId));

        loanExcelMapper.setDelId(row.getCell(Math.toIntExact(columnMappings.get(KEY_DEL_ID))));
        loanExcelMapper.setLenderId(row.getCell(Math.toIntExact(columnMappings.get(KEY_LENDER_ID))));
        loanExcelMapper.setGender(row.getCell(Math.toIntExact(columnMappings.get(KEY_GENDER))));
        loanExcelMapper.setDateOfLoanDisbursal(row.getCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LOAN_DISBURSAL))));
        loanExcelMapper.setInitialLoanAmount(row.getCell(Math.toIntExact(columnMappings.get(KEY_INITIAL_LOAN_AMOUNT))));
        loanExcelMapper.setPrincipalOutstanding(row.getCell(Math.toIntExact(columnMappings.get(KEY_PRINCIPAL_OUTSTANDING))));
        loanExcelMapper.setAmountOutstandingOnDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_OUTSTANDING))));
        loanExcelMapper.setDateOfLastPayment(row.getCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LAST_PAYMENT))));
        loanExcelMapper.setZipcode(row.getCell(Math.toIntExact(columnMappings.get(KEY_ZIPCODE))));
        loanExcelMapper.setLoanSanctionDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_LOAN_SANCTION_DATE))));
        loanExcelMapper.setBorrowersName(row.getCell(Math.toIntExact(columnMappings.get(KEY_BORROWERS_NAME))));
        loanExcelMapper.setAddressKycDocument(row.getCell(Math.toIntExact(columnMappings.get(KEY_ADDRESS_AS_PER_KYC_DOCUMENT))));
        loanExcelMapper.setEmailId(row.getCell(Math.toIntExact(columnMappings.get(KEY_EMAIL_ID))));
        loanExcelMapper.setPhoneNumberAtTimeOfDisbursal(row.getCell(Math.toIntExact(columnMappings.get(KEY_PHONE_AT_TIME_OF_DISBURSAL))));
        loanExcelMapper.setLoanTenure(row.getCell(Math.toIntExact(columnMappings.get(KEY_LOAN_TENURE))));
        loanExcelMapper.setLoanInterest(row.getCell(Math.toIntExact(columnMappings.get(KEY_LOAN_INTEREST))));
        loanExcelMapper.setBankAccountDetailsOfLoan(row.getCell(Math.toIntExact(columnMappings.get(KEY_BANK_ACCOUNT_DETAILS_OF_LOAN))));
        loanExcelMapper.setAmountDisbursedToLoanAccount(row.getCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_DISBURSED_TO_LOAN_ACCOUNT))));
        loanExcelMapper.setUtrNumberForPayment(row.getCell(Math.toIntExact(columnMappings.get(KEY_UTR_NUMBER_FOR_PAYMENT))));
        loanExcelMapper.setInterestValue(row.getCell(Math.toIntExact(columnMappings.get(KEY_INTEREST_VALUE))));
        loanExcelMapper.setPenalInterestValue(row.getCell(Math.toIntExact(columnMappings.get(KEY_PENAL_INTEREST_VALUE))));
        loanExcelMapper.setDpd(row.getCell(Math.toIntExact(columnMappings.get(KEY_DPD))));
        loanExcelMapper.setNoOfPayments(row.getCell(Math.toIntExact(columnMappings.get(KEY_NUMBER_OF_PAYMENTS))));
        loanExcelMapper.setAmount(row.getCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT))));
        loanExcelMapper.setModeOfPayment(row.getCell(Math.toIntExact(columnMappings.get(KEY_MODE_OF_PAYMENT))));
        loanExcelMapper.setNeftOrUpiDetails(row.getCell(Math.toIntExact(columnMappings.get(KEY_NEFT_OR_UPI_DETAILS))));
        loanExcelMapper.setCurrentPostalAddress(row.getCell(Math.toIntExact(columnMappings.get(KEY_CURRENT_POSTAL_ADDRESS))));
        loanExcelMapper.setCurrentPhoneNumber(row.getCell(Math.toIntExact(columnMappings.get(KEY_CURRENT_PHONE_NUMBER))));
        loanExcelMapper.setNumberOfEmiPaid(row.getCell(Math.toIntExact(columnMappings.get(KEY_NUMBER_OF_EMI_PAID))));
        loanExcelMapper.setLoanDocument(row.getCell(Math.toIntExact(columnMappings.get(KEY_LOAN_DOCUMENT))));
        loanExcelMapper.setLoanDocumentMail(row.getCell(Math.toIntExact(columnMappings.get(KEY_LOAN_DOCUMENT_MAIL))));
        loanExcelMapper.setBureauReportingByOriginalLender(row.getCell(Math.toIntExact(columnMappings.get(KEY_BUREAU_REPORTING_BY_ORIGINAL_LENDER))));
        loanExcelMapper.setPurposeOfLoan(row.getCell(Math.toIntExact(columnMappings.get(KEY_PURPOSE_LOAN))));
        loanExcelMapper.setFamilyIncome(row.getCell(Math.toIntExact(columnMappings.get(KEY_FAMILY_INCOME))));
        loanExcelMapper.setRestructured(row.getCell(Math.toIntExact(columnMappings.get(KEY_RESTRUCTURED))));
        loanExcelMapper.setIfRestructuredOriginalLoanDetails(row.getCell(Math.toIntExact(columnMappings.get(KEY_IF_RESTRUCTURED_ORIGINAL_LOAN_DETAILS))));
        loanExcelMapper.setAnyLegalAction(row.getCell(Math.toIntExact(columnMappings.get(KEY_ANY_LEGAL_ACTION))));
        loanExcelMapper.setDateOfBirth(row.getCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_BIRTH))));
        loanExcelMapper.setAadhaarNumber(row.getCell(Math.toIntExact(columnMappings.get(KEY_AADHAAR_NUMBER))));
        loanExcelMapper.setPanCardNumber(row.getCell(Math.toIntExact(columnMappings.get(KEY_PAN_CARD_NUMBER))));
        loanExcelMapper.setDrivingLicenceNumber(row.getCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE))));
        loanExcelMapper.setPassportNumber(row.getCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_NUMBER))));
        loanExcelMapper.setVotersIdNumber(row.getCell(Math.toIntExact(columnMappings.get(KEY_VOTERS_ID_NUMBER))));
        loanExcelMapper.setLastPaymentAmount(row.getCell(Math.toIntExact(columnMappings.get(KEY_LAST_PAYMENT_AMOUNT))));
        loanExcelMapper.setNocSentDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_NOC_SENT_DATE))));
        loanExcelMapper.setBorrowerKycNumber(row.getCell(Math.toIntExact(columnMappings.get(KEY_BORROWERS_KYC_NUMBER))));
        loanExcelMapper.setBankAccountNumber(row.getCell(Math.toIntExact(columnMappings.get(KEY_BANK_ACCOUNT_NUMBER))));
        loanExcelMapper.setBankIfsc(row.getCell(Math.toIntExact(columnMappings.get(KEY_BANK_IFSC))));
        loanExcelMapper.setBranchAddress(row.getCell(Math.toIntExact(columnMappings.get(KEY_BRANCH_ADDRESS))));
        loanExcelMapper.setAmountRecoveredByLender(row.getCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_RECOVERED_BY_LENDER))));
        loanExcelMapper.setLoanStatus(row.getCell(Math.toIntExact(columnMappings.get(KEY_LOAN_STATUS))));
        loanExcelMapper.setEmailId2(row.getCell(Math.toIntExact(columnMappings.get(KEY_EMAIL_ID2))));
        loanExcelMapper.setOfficePhoneNumber(row.getCell(Math.toIntExact(columnMappings.get(KEY_OFFICE_PHONE_NUMBER))));
        loanExcelMapper.setOtherNumber(row.getCell(Math.toIntExact(columnMappings.get(KEY_OTHER_NUMBER))));
        loanExcelMapper.setZipcode2(row.getCell(Math.toIntExact(columnMappings.get(KEY_ZIPCODE2))));
        loanExcelMapper.setKycDocs(row.getCell(Math.toIntExact(columnMappings.get(KEY_KYC_DOCS))));
        loanExcelMapper.setDrivingLicenseIssueDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_ISSUE_DATE))));
        loanExcelMapper.setDrivingLicenseExpiryDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_DRIVING_LICENSE_EXPIRY_DATE))));
        loanExcelMapper.setPassportIssueDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_ISSUE_DATE))));
        loanExcelMapper.setPassportExpiryDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_PASSPORT_EXPIRY_DATE))));
        loanExcelMapper.setRationCardNumber(row.getCell(Math.toIntExact(columnMappings.get(KEY_RATION_CARD_NUMBER))));
        loanExcelMapper.setOtherOvd(row.getCell(Math.toIntExact(columnMappings.get(KEY_OTHER_OVD))));
        loanExcelMapper.setLoanPurchasedIntimationToBorrower(row.getCell(Math.toIntExact(columnMappings.get(KEY_LOAN_PURCHASED_INTIMATION_TO_BORROWER))));
        loanExcelMapper.setPrincipalOutstandingOnTakeoverDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_PRINCIPAL_OUTSTANDING_ON_TAKE_OVER_DATE))));
        loanExcelMapper.setTotalOutstandingOnTakeoverDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_TOTAL_OUTSTANDING_ON_TAKE_OVER_DATE))));
        loanExcelMapper.setDateOfLastPaymentOnTakeoverDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_LAST_PAYMENT_ON_TAKE_OVER_DATE))));
        loanExcelMapper.setInterestAmountOnTakeoverDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_INTEREST_AMOUNT_ON_TAKE_OVER_DATE))));
        loanExcelMapper.setPenalInterestAmountOnTakeoverDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_PENAL_INTEREST_AMOUNT_ON_TAKE_OVER_DATE))));
        loanExcelMapper.setEmiAmount(row.getCell(Math.toIntExact(columnMappings.get(KEY_EMI_AMOUNT))));
        loanExcelMapper.setPaymentFrequency(row.getCell(Math.toIntExact(columnMappings.get(KEY_PAYMENT_FREQUENCY))));
        loanExcelMapper.setDpdOnTakeoverDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_DPD_ON_TAKE_OVER_DATE))));
        loanExcelMapper.setOccupationTypeOfBorrower(row.getCell(Math.toIntExact(columnMappings.get(KEY_OCCUPATION_TYPE_OF_BORROWER))));
        loanExcelMapper.setIncomeFreq(row.getCell(Math.toIntExact(columnMappings.get(KEY_INCOME_FREQ))));
        loanExcelMapper.setOwnershipIndicator(row.getCell(Math.toIntExact(columnMappings.get(KEY_OWNERSHIP_INDICATOR))));
        loanExcelMapper.setNoOfPaymentsDone(row.getCell(Math.toIntExact(columnMappings.get(KEY_NO_OF_PAYMENT_DONE))));
        loanExcelMapper.setAccountClosedSettledDate(row.getCell(Math.toIntExact(columnMappings.get(KEY_ACCOUNT_CLOSED_SETTLED_DATE))));
        loanExcelMapper.setBureauScore(row.getCell(Math.toIntExact(columnMappings.get(KEY_BUREAU_SCORE))));
        loanExcelMapper.setInternalScore(row.getCell(Math.toIntExact(columnMappings.get(KEY_INTERNAL_SCORE))));
        loanExcelMapper.setDateOfEachPayment(row.getCell(Math.toIntExact(columnMappings.get(KEY_DATE_OF_EACH_PAYMENT))));
        loanExcelMapper.setAmountOfEachPayment(row.getCell(Math.toIntExact(columnMappings.get(KEY_AMOUNT_OF_EACH_PAYMENT))));
        loanExcelMapper.setStatementOfAccount(row.getCell(Math.toIntExact(columnMappings.get(KEY_STATEMENT_OF_ACCOUNT))));
        loanExcelMapper.setProcessNote(row.getCell(Math.toIntExact(columnMappings.get(KEY_PROCESS_NOTE))));
        loanExcelMapper.setLoanTaken(row.getCell(Math.toIntExact(columnMappings.get(KEY_LOAN_TAKEN))));
        loanExcelMapper.setExcessPayment(row.getCell(Math.toIntExact(columnMappings.get(KEY_EXCESS_PAYMENT))));

    }

    private void portLoanDocsExcelMapperSetter(Row row, PortLoanDocsDetailsMapper portLoanDocsDetailsMapper){
        portLoanDocsDetailsMapper.setDelLoanId(row.getCell(0));
        portLoanDocsDetailsMapper.setLenderId(row.getCell(1));
        portLoanDocsDetailsMapper.setFileLink(row.getCell(2));
    }

    private Set getDuplicateLenderId(Sheet sheet) {
        Set<String> lenderIdColumn = new HashSet<>();
        Set<String> duplicateLenderId = new HashSet<>();

        Iterator<Row> rowIterator = sheet.rowIterator();
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            if (row.getRowNum() == 0)
                continue;
            Cell cell = row.getCell(1, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            String cellValue = convertIntoString(cell.getRow(), cell.getColumnIndex());

            if (!lenderIdColumn.add(cellValue)) {
                duplicateLenderId.add(cellValue);
            }
        }
        return duplicateLenderId;
    }

    private Set getDuplicateDelLoanId(Sheet sheet) {
        Set<String> delLoanIdColumn = new HashSet<>();
        Set<String> duplicateDelLoanId = new HashSet<>();

        Iterator<Row> rowIterator = sheet.rowIterator();
        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            if (row.getRowNum() == 0)
                continue;
            Cell cell = row.getCell(0, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            String cellValue = cell.getStringCellValue();

            if (!delLoanIdColumn.add(cellValue)) {
                duplicateDelLoanId.add(cellValue);
            }
        }
        return duplicateDelLoanId;
    }


    private  void portLoanAdditionalData(Row row,List<String> headerList,Long portfolioDetailsId,String delLoanId,int numberOfPortfolioExcelColumns){
        logger.info("PortfolioUploadAsyncUtils - Inside portLoanAdditionalData method");
        int startColumnIndex = numberOfPortfolioExcelColumns;
        PortfolioDetails portfolioDetails = portfolioDetailsRepository.findById(portfolioDetailsId).get();
        String portfolioName = portfolioDetails.getPortfolioName();
        String lenderId = row.getCell(1).getStringCellValue();
        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByPortfolioNameAndLenderId(portfolioName, lenderId);
            int columnNumber = numberOfPortfolioExcelColumns;
            Set<AdditionalColumns> additionalColumnsList = new HashSet<>();
            for (int i = startColumnIndex ; i < row.getLastCellNum(); i++) {
                Cell cell = row.getCell(i);
                String header = headerList.get(columnNumber - 1);
                AdditionalColumns additionalColumns = new AdditionalColumns();
                if(header.equalsIgnoreCase(DEL_UNIQUE_ID)){
                    continue;
                }
                if (cell != null) {
                    switch (cell.getCellType()) {
                        case NUMERIC:
                            additionalColumns.setColumn(header);
                            additionalColumns.setValue(String.valueOf(cell.getNumericCellValue()));
                            break;
                        case STRING:
                            additionalColumns.setColumn(header);
                            additionalColumns.setValue(cell.getStringCellValue());
                            break;
                        case BOOLEAN:
                            additionalColumns.setColumn(header);
                            additionalColumns.setValue(String.valueOf(cell.getBooleanCellValue()));
                            break;
                        case BLANK:
                            additionalColumns.setColumn(header);
                            additionalColumns.setValue(null);
                            break;
                        default:
                            break;
                    }
                    columnNumber++;
                    additionalColumnsList.add(additionalColumns);
                }else {
                    columnNumber++;
                    additionalColumnsList.add(additionalColumns);
                }
            }
            Optional<PortLoanAdditionalDetails> portLoanAdditionalDetailsOptional =  portLoanAdditionalDetailsRepository.findByDelLoanId(delLoanId);
            PortLoanAdditionalDetails portLoanAdditionalDetails = null;
            if(portLoanAdditionalDetailsOptional.isPresent()){
                portLoanAdditionalDetails = portLoanAdditionalDetailsOptional.get();
                portLoanAdditionalDetails.getAdditionalColumnsList().addAll(additionalColumnsList);
                portLoanAdditionalDetailsRepository.save(portLoanAdditionalDetails);
            }else{
                portLoanAdditionalDetails = new PortLoanAdditionalDetails();
                portLoanAdditionalDetails.setDelLoanId(delLoanId);
                portLoanAdditionalDetails.setPortLoanDetailsId(portLoanDetails.getId());
                portLoanAdditionalDetails.getAdditionalColumnsList().addAll(additionalColumnsList);
                portLoanAdditionalDetailsRepository.save(portLoanAdditionalDetails);
            }
    }

    private  void portLoanAdditionalDataTemp(Row row,List<String> headerList,Long portfolioDetailsId,String delLoanId,int numberOfPortfolioExcelColumns){
        logger.info("PortfolioUploadAsyncUtils - Inside portLoanAdditionalData method");
        int startColumnIndex = numberOfPortfolioExcelColumns;
        PortfolioDetails portfolioDetails = portfolioDetailsRepository.findById(portfolioDetailsId).get();
        String portfolioName = portfolioDetails.getPortfolioName();
        String lenderId = row.getCell(1).getStringCellValue();
        PortLoanDetailsTemp portLoanDetailsTemp = portLoanDetailsTempRepository.findByPortfolioNameAndLenderId(portfolioName, lenderId);
        int columnNumber = numberOfPortfolioExcelColumns;
        Set<AdditionalColumns> additionalColumnsList = new HashSet<>();
        for (int i = startColumnIndex ; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            String header = headerList.get(columnNumber);
            AdditionalColumns additionalColumns = new AdditionalColumns();
            if(header.equalsIgnoreCase(DEL_UNIQUE_ID)){
                continue;
            }
            if (cell != null) {
                switch (cell.getCellType()) {
                    case NUMERIC:
                        additionalColumns.setColumn(header);
                        additionalColumns.setValue(String.valueOf(cell.getNumericCellValue()));
                        break;
                    case STRING:
                        additionalColumns.setColumn(header);
                        additionalColumns.setValue(cell.getStringCellValue());
                        break;
                    case BOOLEAN:
                        additionalColumns.setColumn(header);
                        additionalColumns.setValue(String.valueOf(cell.getBooleanCellValue()));
                        break;
                    case BLANK:
                        additionalColumns.setColumn(header);
                        additionalColumns.setValue(null);
                        break;
                    default:
                        break;
                }
                columnNumber++;
                additionalColumnsList.add(additionalColumns);
            }else {
                columnNumber++;
                additionalColumnsList.add(additionalColumns);
            }
        }
        Optional<PortLoanAdditionalDetailsTemp> portLoanAdditionalDetailsTempOptional =  portLoanAdditionalDetailsTempRepository.findByDelLoanId(delLoanId);
        PortLoanAdditionalDetailsTemp portLoanAdditionalDetailsTemp = null;
        if(portLoanAdditionalDetailsTempOptional.isPresent()){
            portLoanAdditionalDetailsTemp = portLoanAdditionalDetailsTempOptional.get();
            portLoanAdditionalDetailsTemp.getAdditionalColumnsList().addAll(additionalColumnsList);
            portLoanAdditionalDetailsTemp.setPortfolioName(portfolioName);
            portLoanAdditionalDetailsTemp.setPortfolioName(portfolioDetails.getPortfolioNumber());
            portLoanAdditionalDetailsTemp.setPortfolioVersion(portfolioDetails.getVersion());
            portLoanAdditionalDetailsTempRepository.save(portLoanAdditionalDetailsTemp);
        }else{
            portLoanAdditionalDetailsTemp = new PortLoanAdditionalDetailsTemp();
            portLoanAdditionalDetailsTemp.setDelLoanId(delLoanId);
            portLoanAdditionalDetailsTemp.setPortLoanDetailsTempId(portLoanDetailsTemp.getId());
            portLoanAdditionalDetailsTemp.getAdditionalColumnsList().addAll(additionalColumnsList);
            portLoanAdditionalDetailsTemp.setPortfolioName(portfolioName);
            portLoanAdditionalDetailsTemp.setPortfolioName(portfolioDetails.getPortfolioNumber());
            portLoanAdditionalDetailsTemp.setPortfolioVersion(portfolioDetails.getVersion());
            portLoanAdditionalDetailsTempRepository.save(portLoanAdditionalDetailsTemp);
        }
    }

    private void portLoanDetailsTempSetter(PortfolioLoanExcelMapper loanExcelMapper, PortLoanDetailsTemp portLoanDetailsTemp,  PortfolioDetailsDTO portfolioDetailsDTO, Long userId, PortUploadType uploadType) {
        portLoanDetailsTemp.setUserId(userId);
        portLoanDetailsTemp.setPortfolioDetailsId(portfolioDetailsDTO.getId());
        portLoanDetailsTemp.setAssignedStatus(AssignedStatus.UNASSIGNED);
        portLoanDetailsTemp.setLoanStatus(LoanStatus.OPEN);
        portLoanDetailsTemp.setLoanSubStatus(LoanSubStatus.PARTIALLY_PAID);
        portLoanDetailsTemp.setPortfolioName(portfolioDetailsDTO.getPortfolioName());
        portLoanDetailsTemp.setPortfolioVersion(portfolioDetailsDTO.getVersion());
        portLoanDetailsTemp.setLenderId(loanExcelMapper.getLenderId());
        portLoanDetailsTemp.setGender(loanExcelMapper.getGender());
        portLoanDetailsTemp.setDateOfLoanDisbursal(loanExcelMapper.getDateOfLoanDisbursal());
        portLoanDetailsTemp.setInitialLoanAmount(loanExcelMapper.getInitialLoanAmount());
        portLoanDetailsTemp.setPrincipalOutstanding(loanExcelMapper.getPrincipalOutstanding());
        portLoanDetailsTemp.setAmountOutstandingOnDate(loanExcelMapper.getAmountOutstandingOnDate());
        portLoanDetailsTemp.setDateOfLastPayment(loanExcelMapper.getDateOfLastPayment());
        portLoanDetailsTemp.setZipcode(loanExcelMapper.getZipcode());
        portLoanDetailsTemp.setLoanStatus(loanExcelMapper.getLoanStatus());
        portLoanDetailsTemp.setAmountRecoveredByLender(loanExcelMapper.getAmountRecoveredByLender());
        portLoanDetailsTemp.setPortfolioDetailsId(portfolioDetailsDTO.getId());
        portLoanDetailsTemp.setPortfolioName(portfolioDetailsDTO.getPortfolioName());
        portLoanDetailsTemp.setPortfolioNumber(portfolioDetailsDTO.getPortfolioNumber());
        portLoanDetailsTemp.setPortfolioVersion(portfolioDetailsDTO.getVersion());
        portLoanDetailsTemp.setLenderId(loanExcelMapper.getLenderId());
        portLoanDetailsTemp.setLoanSanctionDate(loanExcelMapper.getLoanSanctionDate());
        portLoanDetailsTemp.setBorrowersName(loanExcelMapper.getBorrowersName());
        portLoanDetailsTemp.setAddressKycDocument(loanExcelMapper.getAddressKycDocument());
        portLoanDetailsTemp.setEmailId(loanExcelMapper.getEmailId());
        portLoanDetailsTemp.setPhoneNumberAtTimeOfDisbursal(loanExcelMapper.getPhoneNumberAtTimeOfDisbursal());
        portLoanDetailsTemp.setLoanTenure(loanExcelMapper.getLoanTenure());
        portLoanDetailsTemp.setLoanInterest(loanExcelMapper.getLoanInterest());
        portLoanDetailsTemp.setBankAccountDetailsOfLoan(loanExcelMapper.getBankAccountDetailsOfLoan());
        portLoanDetailsTemp.setAmountDisbursedToLoanAccount(loanExcelMapper.getAmountDisbursedToLoanAccount());
        portLoanDetailsTemp.setUtrNumberForPayment(loanExcelMapper.getUtrNumberForPayment());
        portLoanDetailsTemp.setInterestValue(loanExcelMapper.getInterestValue());
        portLoanDetailsTemp.setPenalInterestValue(loanExcelMapper.getPenalInterestValue());
        portLoanDetailsTemp.setDpd(loanExcelMapper.getDpd());
        portLoanDetailsTemp.setNoOfPayments(loanExcelMapper.getNoOfPayments());
        portLoanDetailsTemp.setAmount(loanExcelMapper.getAmount());
        portLoanDetailsTemp.setModeOfPayment(loanExcelMapper.getModeOfPayment());
        portLoanDetailsTemp.setNeftOrUpiDetails(loanExcelMapper.getNeftOrUpiDetails());
        portLoanDetailsTemp.setCurrentPostalAddress(loanExcelMapper.getCurrentPostalAddress());
        portLoanDetailsTemp.setCurrentPhoneNumber(loanExcelMapper.getCurrentPhoneNumber());
        portLoanDetailsTemp.setNumberOfEmiPaid(loanExcelMapper.getNumberOfEmiPaid());
        portLoanDetailsTemp.setLoanDocument(loanExcelMapper.getLoanDocument());
        portLoanDetailsTemp.setLoanDocumentMail(loanExcelMapper.getLoanDocumentMail());
        portLoanDetailsTemp.setBureauReportingByOriginalLender(loanExcelMapper.getBureauReportingByOriginalLender());
        portLoanDetailsTemp.setPurposeOfLoan(loanExcelMapper.getPurposeOfLoan());
        portLoanDetailsTemp.setFamilyIncome(loanExcelMapper.getFamilyIncome());
        portLoanDetailsTemp.setRestructured(loanExcelMapper.getRestructured());
        portLoanDetailsTemp.setIfRestructuredOriginalLoanDetails(loanExcelMapper.getIfRestructuredOriginalLoanDetails());
        portLoanDetailsTemp.setAnyLegalAction(loanExcelMapper.getAnyLegalAction());
        portLoanDetailsTemp.setDateOfBirth(loanExcelMapper.getDateOfBirth());
        portLoanDetailsTemp.setAadhaarNumber(loanExcelMapper.getAadhaarNumber());
        portLoanDetailsTemp.setPanCardNumber(loanExcelMapper.getPanCardNumber());
        portLoanDetailsTemp.setDrivingLicenceNumber(loanExcelMapper.getDrivingLicenceNumber());
        portLoanDetailsTemp.setPassportNumber(loanExcelMapper.getPassportNumber());
        portLoanDetailsTemp.setVotersIdNumber(loanExcelMapper.getVotersIdNumber());
        portLoanDetailsTemp.setLastPaymentAmount(loanExcelMapper.getLastPaymentAmount());
        portLoanDetailsTemp.setNocSent(loanExcelMapper.getNocSent());
        portLoanDetailsTemp.setNocSentDate(loanExcelMapper.getNocSentDate());
        portLoanDetailsTemp.setBorrowerKycNumber(loanExcelMapper.getBorrowerKycNumber());
        portLoanDetailsTemp.setBankAccountNumber(loanExcelMapper.getBankAccountNumber());
        portLoanDetailsTemp.setBankIfsc(loanExcelMapper.getBankIfsc());
        portLoanDetailsTemp.setBranchAddress(loanExcelMapper.getBranchAddress());
        portLoanDetailsTemp.setEmailId2(loanExcelMapper.getEmailId2());
        portLoanDetailsTemp.setOfficePhoneNumber(loanExcelMapper.getOfficePhoneNumber());
        portLoanDetailsTemp.setOtherNumber(loanExcelMapper.getOtherNumber());
        portLoanDetailsTemp.setZipcode2(loanExcelMapper.getZipcode2());
        portLoanDetailsTemp.setKycDocs(loanExcelMapper.getKycDocs());
        portLoanDetailsTemp.setDrivingLicenseIssueDate(loanExcelMapper.getDrivingLicenseIssueDate());
        portLoanDetailsTemp.setDrivingLicenseExpiryDate(loanExcelMapper.getDrivingLicenseExpiryDate());
        portLoanDetailsTemp.setPassportIssueDate(loanExcelMapper.getPassportIssueDate());
        portLoanDetailsTemp.setPassportExpiryDate(loanExcelMapper.getPassportExpiryDate());
        portLoanDetailsTemp.setRationCardNumber(loanExcelMapper.getRationCardNumber());
        portLoanDetailsTemp.setOtherOvd(loanExcelMapper.getOtherOvd());
        portLoanDetailsTemp.setLoanPurchasedIntimationToBorrower(loanExcelMapper.getLoanPurchasedIntimationToBorrower());
        portLoanDetailsTemp.setPrincipalOutstandingOnTakeoverDate(loanExcelMapper.getPrincipalOutstandingOnTakeoverDate());
        portLoanDetailsTemp.setTotalOutstandingOnTakeoverDate(loanExcelMapper.getTotalOutstandingOnTakeoverDate());
        portLoanDetailsTemp.setDateOfLastPaymentOnTakeoverDate(loanExcelMapper.getDateOfLastPaymentOnTakeoverDate());
        portLoanDetailsTemp.setInterestAmountOnTakeoverDate(loanExcelMapper.getInterestAmountOnTakeoverDate());
        portLoanDetailsTemp.setPenalInterestAmountOnTakeoverDate(loanExcelMapper.getPenalInterestAmountOnTakeoverDate());
        portLoanDetailsTemp.setEmiAmount(loanExcelMapper.getEmiAmount());
        portLoanDetailsTemp.setPaymentFrequency(loanExcelMapper.getPaymentFrequency());
        portLoanDetailsTemp.setDpdOnTakeoverDate(loanExcelMapper.getDpdOnTakeoverDate());
        portLoanDetailsTemp.setOccupationTypeOfBorrower(loanExcelMapper.getOccupationTypeOfBorrower());
        portLoanDetailsTemp.setIncomeFreq(loanExcelMapper.getIncomeFreq());
        portLoanDetailsTemp.setOwnershipIndicator(loanExcelMapper.getOwnershipIndicator());
        portLoanDetailsTemp.setNoOfPaymentsDone(loanExcelMapper.getNoOfPaymentsDone());
        portLoanDetailsTemp.setAccountClosedSettledDate(loanExcelMapper.getAccountClosedSettledDate());
        portLoanDetailsTemp.setBureauScore(loanExcelMapper.getBureauScore());
        portLoanDetailsTemp.setInternalScore(loanExcelMapper.getInternalScore());
        portLoanDetailsTemp.setDateOfEachPayment(loanExcelMapper.getDateOfEachPayment());
        portLoanDetailsTemp.setAmountOfEachPayment(loanExcelMapper.getAmountOfEachPayment());
        portLoanDetailsTemp.setStatementOfAccount(loanExcelMapper.getStatementOfAccount());
        portLoanDetailsTemp.setProcessNote(loanExcelMapper.getProcessNote());
        portLoanDetailsTemp.setLoanTaken(loanExcelMapper.getLoanTaken());
        portLoanDetailsTemp.setExcessPayment(loanExcelMapper.getExcessPayment());
        portLoanDetailsTemp.setCreatedBy(String.valueOf(userId));
        portLoanDetailsTemp.setLastModifiedBy(String.valueOf(userId));
        portLoanDetailsTemp.setCreatedBy(String.valueOf(userId));
        portLoanDetailsTemp.setLastModifiedBy(String.valueOf(userId));
    }

    private void newPortLoanDetailSetter(Long portLoanDetailsTempId, Long userId) {
        PortLoanDetailsTemp portLoanDetailsTemp = portLoanDetailsTempRepository.findById(portLoanDetailsTempId).get();

        PortLoanDetails portLoanDetails = new PortLoanDetails();
        PortLoanDetailsInfo portLoanDetailsInfo = new PortLoanDetailsInfo();

        portLoanDetails.setUserId(portLoanDetailsTemp.getUserId());
        portLoanDetails.setPortfolioDetailsId(portLoanDetailsTemp.getPortfolioDetailsId());
        portLoanDetails.setAssignedStatus(portLoanDetailsTemp.getAssignedStatus());
        portLoanDetails.setLoanStatus(portLoanDetailsTemp.getLoanStatus());
        portLoanDetails.setLoanSubStatus(portLoanDetailsTemp.getLoanSubStatus());
        portLoanDetails.setPortfolioName(portLoanDetailsTemp.getPortfolioName());
        portLoanDetails.setPortfolioVersion(portLoanDetailsTemp.getPortfolioVersion());
        portLoanDetails.setLenderId(portLoanDetailsTemp.getLenderId());
        portLoanDetails.setGender(portLoanDetailsTemp.getGender());
        portLoanDetails.setDateOfLoanDisbursal(portLoanDetailsTemp.getDateOfLoanDisbursal());
        portLoanDetails.setInitialLoanAmount(portLoanDetailsTemp.getInitialLoanAmount());
        portLoanDetails.setPrincipalOutstanding(portLoanDetailsTemp.getPrincipalOutstanding());
        portLoanDetails.setAmountOutstandingOnDate(portLoanDetailsTemp.getAmountOutstandingOnDate());
        portLoanDetails.setDateOfLastPayment(portLoanDetailsTemp.getDateOfLastPayment());
        portLoanDetails.setZipcode(portLoanDetailsTemp.getZipcode());
        portLoanDetails.setLoanStatus(portLoanDetailsTemp.getLoanStatus());
        portLoanDetails.setAmountRecoveredByLender(portLoanDetailsTemp.getAmountRecoveredByLender());
        portLoanDetails.setIsActive(Boolean.TRUE);
        portLoanDetails.setDelLoanId(portLoanDetailsTemp.getDelLoanId());
        portLoanDetails.setLenderCode(portLoanDetailsTemp.getLenderCode());
        portLoanDetails.setIntermediaryCode(portLoanDetailsTemp.getIntermediaryCode());
        portLoanDetails.setPortfolioNumber(portLoanDetailsTemp.getPortfolioNumber());
        portLoanDetails.setRestructured(portLoanDetailsTemp.getRestructured());
        portLoanDetails.setESeqNo(portLoanDetailsTemp.getESeqNo());
        portLoanDetails.setDelId(portLoanDetailsTemp.getDelId());
        portLoanDetails.setPortJobDetailsId(portLoanDetailsTemp.getPortJobDetailsId());
        portLoanDetailsInfo.setPortfolioDetailsId(portLoanDetailsTemp.getPortfolioDetailsId());
        portLoanDetailsInfo.setPortfolioName(portLoanDetailsTemp.getPortfolioName());
        portLoanDetailsInfo.setPortfolioNumber(portLoanDetailsTemp.getPortfolioNumber());
        portLoanDetailsInfo.setPortfolioVersion(portLoanDetailsTemp.getPortfolioVersion());
        portLoanDetailsInfo.setLenderId(portLoanDetailsTemp.getLenderId());
        portLoanDetailsInfo.setLoanSanctionDate(portLoanDetailsTemp.getLoanSanctionDate());
        portLoanDetailsInfo.setBorrowersName(portLoanDetailsTemp.getBorrowersName());
        portLoanDetailsInfo.setAddressKycDocument(portLoanDetailsTemp.getAddressKycDocument());
        portLoanDetailsInfo.setEmailId(portLoanDetailsTemp.getEmailId());
        portLoanDetailsInfo.setPhoneNumberAtTimeOfDisbursal(portLoanDetailsTemp.getPhoneNumberAtTimeOfDisbursal());
        portLoanDetailsInfo.setLoanTenure(portLoanDetailsTemp.getLoanTenure());
        portLoanDetailsInfo.setLoanInterest(portLoanDetailsTemp.getLoanInterest());
        portLoanDetailsInfo.setBankAccountDetailsOfLoan(portLoanDetailsTemp.getBankAccountDetailsOfLoan());
        portLoanDetailsInfo.setAmountDisbursedToLoanAccount(portLoanDetailsTemp.getAmountDisbursedToLoanAccount());
        portLoanDetailsInfo.setUtrNumberForPayment(portLoanDetailsTemp.getUtrNumberForPayment());
        portLoanDetailsInfo.setInterestValue(portLoanDetailsTemp.getInterestValue());
        portLoanDetailsInfo.setPenalInterestValue(portLoanDetailsTemp.getPenalInterestValue());
        portLoanDetailsInfo.setDpd(portLoanDetailsTemp.getDpd());
        portLoanDetailsInfo.setNoOfPayments(portLoanDetailsTemp.getNoOfPayments());
        portLoanDetailsInfo.setAmount(portLoanDetailsTemp.getAmount());
        portLoanDetailsInfo.setModeOfPayment(portLoanDetailsTemp.getModeOfPayment());
        portLoanDetailsInfo.setNeftOrUpiDetails(portLoanDetailsTemp.getNeftOrUpiDetails());
        portLoanDetailsInfo.setCurrentPostalAddress(portLoanDetailsTemp.getCurrentPostalAddress());
        portLoanDetailsInfo.setCurrentPhoneNumber(portLoanDetailsTemp.getCurrentPhoneNumber());
        portLoanDetailsInfo.setNumberOfEmiPaid(portLoanDetailsTemp.getNumberOfEmiPaid());
        portLoanDetailsInfo.setLoanDocument(portLoanDetailsTemp.getLoanDocument());
        portLoanDetailsInfo.setLoanDocumentMail(portLoanDetailsTemp.getLoanDocumentMail());
        portLoanDetailsInfo.setBureauReportingByOriginalLender(portLoanDetailsTemp.getBureauReportingByOriginalLender());
        portLoanDetailsInfo.setPurposeOfLoan(portLoanDetailsTemp.getPurposeOfLoan());
        portLoanDetailsInfo.setFamilyIncome(portLoanDetailsTemp.getFamilyIncome());
        portLoanDetailsInfo.setRestructured(portLoanDetailsTemp.getRestructured());
        portLoanDetailsInfo.setIfRestructuredOriginalLoanDetails(portLoanDetailsTemp.getIfRestructuredOriginalLoanDetails());
        portLoanDetailsInfo.setAnyLegalAction(portLoanDetailsTemp.getAnyLegalAction());
        portLoanDetailsInfo.setDateOfBirth(portLoanDetailsTemp.getDateOfBirth());
        portLoanDetailsInfo.setAadhaarNumber(portLoanDetailsTemp.getAadhaarNumber());
        portLoanDetailsInfo.setPanCardNumber(portLoanDetailsTemp.getPanCardNumber());
        portLoanDetailsInfo.setDrivingLicenceNumber(portLoanDetailsTemp.getDrivingLicenceNumber());
        portLoanDetailsInfo.setPassportNumber(portLoanDetailsTemp.getPassportNumber());
        portLoanDetailsInfo.setVotersIdNumber(portLoanDetailsTemp.getVotersIdNumber());
        portLoanDetailsInfo.setLastPaymentAmount(portLoanDetailsTemp.getLastPaymentAmount());
        portLoanDetailsInfo.setNocSent(portLoanDetailsTemp.getNocSent());
        portLoanDetailsInfo.setNocSentDate(portLoanDetailsTemp.getNocSentDate());
        portLoanDetailsInfo.setBorrowerKycNumber(portLoanDetailsTemp.getBorrowerKycNumber());
        portLoanDetailsInfo.setBankAccountNumber(portLoanDetailsTemp.getBankAccountNumber());
        portLoanDetailsInfo.setBankIfsc(portLoanDetailsTemp.getBankIfsc());
        portLoanDetailsInfo.setBranchAddress(portLoanDetailsTemp.getBranchAddress());
        portLoanDetailsInfo.setEmailId2(portLoanDetailsTemp.getEmailId2());
        portLoanDetailsInfo.setOfficePhoneNumber(portLoanDetailsTemp.getOfficePhoneNumber());
        portLoanDetailsInfo.setOtherNumber(portLoanDetailsTemp.getOtherNumber());
        portLoanDetailsInfo.setZipcode2(portLoanDetailsTemp.getZipcode2());
        portLoanDetailsInfo.setKycDocs(portLoanDetailsTemp.getKycDocs());
        portLoanDetailsInfo.setDrivingLicenseIssueDate(portLoanDetailsTemp.getDrivingLicenseIssueDate());
        portLoanDetailsInfo.setDrivingLicenseExpiryDate(portLoanDetailsTemp.getDrivingLicenseExpiryDate());
        portLoanDetailsInfo.setPassportIssueDate(portLoanDetailsTemp.getPassportIssueDate());
        portLoanDetailsInfo.setPassportExpiryDate(portLoanDetailsTemp.getPassportExpiryDate());
        portLoanDetailsInfo.setRationCardNumber(portLoanDetailsTemp.getRationCardNumber());
        portLoanDetailsInfo.setOtherOvd(portLoanDetailsTemp.getOtherOvd());
        portLoanDetailsInfo.setLoanPurchasedIntimationToBorrower(portLoanDetailsTemp.getLoanPurchasedIntimationToBorrower());
        portLoanDetailsInfo.setPrincipalOutstandingOnTakeoverDate(portLoanDetailsTemp.getPrincipalOutstandingOnTakeoverDate());
        portLoanDetailsInfo.setTotalOutstandingOnTakeoverDate(portLoanDetailsTemp.getTotalOutstandingOnTakeoverDate());
        portLoanDetailsInfo.setDateOfLastPaymentOnTakeoverDate(portLoanDetailsTemp.getDateOfLastPaymentOnTakeoverDate());
        portLoanDetailsInfo.setInterestAmountOnTakeoverDate(portLoanDetailsTemp.getInterestAmountOnTakeoverDate());
        portLoanDetailsInfo.setPenalInterestAmountOnTakeoverDate(portLoanDetailsTemp.getPenalInterestAmountOnTakeoverDate());
        portLoanDetailsInfo.setEmiAmount(portLoanDetailsTemp.getEmiAmount());
        portLoanDetailsInfo.setPaymentFrequency(portLoanDetailsTemp.getPaymentFrequency());
        portLoanDetailsInfo.setDpdOnTakeoverDate(portLoanDetailsTemp.getDpdOnTakeoverDate());
        portLoanDetailsInfo.setOccupationTypeOfBorrower(portLoanDetailsTemp.getOccupationTypeOfBorrower());
        portLoanDetailsInfo.setIncomeFreq(portLoanDetailsTemp.getIncomeFreq());
        portLoanDetailsInfo.setOwnershipIndicator(portLoanDetailsTemp.getOwnershipIndicator());
        portLoanDetailsInfo.setNoOfPaymentsDone(portLoanDetailsTemp.getNoOfPaymentsDone());
        portLoanDetailsInfo.setAccountClosedSettledDate(portLoanDetailsTemp.getAccountClosedSettledDate());
        portLoanDetailsInfo.setBureauScore(portLoanDetailsTemp.getBureauScore());
        portLoanDetailsInfo.setInternalScore(portLoanDetailsTemp.getInternalScore());
        portLoanDetailsInfo.setDateOfEachPayment(portLoanDetailsTemp.getDateOfEachPayment());
        portLoanDetailsInfo.setAmountOfEachPayment(portLoanDetailsTemp.getAmountOfEachPayment());
        portLoanDetailsInfo.setStatementOfAccount(portLoanDetailsTemp.getStatementOfAccount());
        portLoanDetailsInfo.setProcessNote(portLoanDetailsTemp.getProcessNote());
        portLoanDetailsInfo.setLoanTaken(portLoanDetailsTemp.getLoanTaken());
        portLoanDetailsInfo.setExcessPayment(portLoanDetailsTemp.getExcessPayment());
        portLoanDetails.setCreatedBy(portLoanDetailsTemp.getCreatedBy());
        portLoanDetails.setLastModifiedBy(String.valueOf(userId));
        portLoanDetailsInfo.setCreatedBy(portLoanDetailsTemp.getCreatedBy());
        portLoanDetailsInfo.setLastModifiedBy(String.valueOf(userId));
        portLoanDetails = portLoanDetailsRepository.save(portLoanDetails);

        portLoanDetailsInfo.setPortLoanDetailsId(portLoanDetails.getId());
        portLoanDetailsInfoRepository.save(portLoanDetailsInfo);

        portLoanEscalationRepository.save(new PortLoanEscalation(portLoanDetailsTemp.getPortfolioDetailsId(), portLoanDetailsTemp.getDelLoanId(),portLoanDetailsTemp.getPortfolioName(),portLoanDetailsTemp.getPortfolioNumber()));

        portLoanDetailsTempRepository.updateLoanDetailSavedById(Boolean.TRUE, portLoanDetailsTempId);
    }

    private void newPortLoanAdditionalDetailSetter(Long portLoanDetailsTempId) {
        Optional<PortLoanAdditionalDetailsTemp> optionalPortLoanAdditionalDetailsTemp = portLoanAdditionalDetailsTempRepository.findByPortLoanDetailsTempId(portLoanDetailsTempId);
        if(optionalPortLoanAdditionalDetailsTemp.isPresent()){
            PortLoanAdditionalDetailsTemp portLoanAdditionalDetailsTemp = optionalPortLoanAdditionalDetailsTemp.get();
            PortLoanAdditionalDetails portLoanAdditionalDetails = new PortLoanAdditionalDetails();
            portLoanAdditionalDetails.setDelLoanId(portLoanAdditionalDetailsTemp.getDelLoanId());
            portLoanAdditionalDetails.setPortLoanDetailsId(portLoanDetailsRepository.findByDelLoanId(portLoanAdditionalDetailsTemp.getDelLoanId()).get().getId());
            portLoanAdditionalDetails.setAdditionalColumnsList(portLoanAdditionalDetailsTemp.getAdditionalColumnsList());
            portLoanAdditionalDetails = portLoanAdditionalDetailsRepository.save(portLoanAdditionalDetails);
            portLoanAdditionalDetailsTempRepository.updateLoanDetailSavedById(Boolean.TRUE, portLoanDetailsTempId);
        }
    }

    private void existingPortLoanDetailSetter(PortfolioLoanExcelMapper loanExcelMapper, PortLoanDetails portLoanDetails, PortLoanDetailsInfo portLoanDetailsInfo, PortfolioDetailsDTO portfolioDetailsDTO, Long userId, PortUploadType uploadType) {
        portLoanDetails.setUserId(userId);
        portLoanDetails.setPortfolioDetailsId(portfolioDetailsDTO.getId());
        portLoanDetails.setAssignedStatus(portLoanDetails.getAssignedStatus());
        portLoanDetails.setLoanStatus(portLoanDetails.getLoanStatus());
        portLoanDetails.setLoanSubStatus(portLoanDetails.getLoanSubStatus());
        portLoanDetails.setPortfolioName(portfolioDetailsDTO.getPortfolioName());
        portLoanDetails.setPortfolioVersion(portfolioDetailsDTO.getVersion());
        portLoanDetails.setLenderId(loanExcelMapper.getLenderId());
        portLoanDetails.setGender(loanExcelMapper.getGender());
        portLoanDetails.setDateOfLoanDisbursal(loanExcelMapper.getDateOfLoanDisbursal());
        portLoanDetails.setInitialLoanAmount(loanExcelMapper.getInitialLoanAmount());
        portLoanDetails.setPrincipalOutstanding(loanExcelMapper.getPrincipalOutstanding());
        portLoanDetails.setAmountOutstandingOnDate(loanExcelMapper.getAmountOutstandingOnDate());
        portLoanDetails.setDateOfLastPayment(loanExcelMapper.getDateOfLastPayment());
        portLoanDetails.setZipcode(loanExcelMapper.getZipcode());
        portLoanDetails.setLoanStatus(loanExcelMapper.getLoanStatus());
        portLoanDetails.setAmountRecoveredByLender(loanExcelMapper.getAmountRecoveredByLender());
        portLoanDetailsInfo.setPortfolioDetailsId(portfolioDetailsDTO.getId());
        portLoanDetailsInfo.setPortfolioName(portfolioDetailsDTO.getPortfolioName());
        portLoanDetailsInfo.setPortfolioNumber(portfolioDetailsDTO.getPortfolioNumber());
        portLoanDetailsInfo.setPortfolioVersion(portfolioDetailsDTO.getVersion());
        portLoanDetailsInfo.setLenderId(loanExcelMapper.getLenderId());
        portLoanDetailsInfo.setLoanSanctionDate(loanExcelMapper.getLoanSanctionDate());
        portLoanDetailsInfo.setBorrowersName(loanExcelMapper.getBorrowersName());
        portLoanDetailsInfo.setAddressKycDocument(loanExcelMapper.getAddressKycDocument());
        portLoanDetailsInfo.setEmailId(loanExcelMapper.getEmailId());
        portLoanDetailsInfo.setPhoneNumberAtTimeOfDisbursal(loanExcelMapper.getPhoneNumberAtTimeOfDisbursal());
        portLoanDetailsInfo.setLoanTenure(loanExcelMapper.getLoanTenure());
        portLoanDetailsInfo.setLoanInterest(loanExcelMapper.getLoanInterest());
        portLoanDetailsInfo.setBankAccountDetailsOfLoan(loanExcelMapper.getBankAccountDetailsOfLoan());
        portLoanDetailsInfo.setAmountDisbursedToLoanAccount(loanExcelMapper.getAmountDisbursedToLoanAccount());
        portLoanDetailsInfo.setUtrNumberForPayment(loanExcelMapper.getUtrNumberForPayment());
        portLoanDetailsInfo.setInterestValue(loanExcelMapper.getInterestValue());
        portLoanDetailsInfo.setPenalInterestValue(loanExcelMapper.getPenalInterestValue());
        portLoanDetailsInfo.setDpd(loanExcelMapper.getDpd());
        portLoanDetailsInfo.setNoOfPayments(loanExcelMapper.getNoOfPayments());
        portLoanDetailsInfo.setAmount(loanExcelMapper.getAmount());
        portLoanDetailsInfo.setModeOfPayment(loanExcelMapper.getModeOfPayment());
        portLoanDetailsInfo.setNeftOrUpiDetails(loanExcelMapper.getNeftOrUpiDetails());
        portLoanDetailsInfo.setCurrentPostalAddress(loanExcelMapper.getCurrentPostalAddress());
        portLoanDetailsInfo.setCurrentPhoneNumber(loanExcelMapper.getCurrentPhoneNumber());
        portLoanDetailsInfo.setNumberOfEmiPaid(loanExcelMapper.getNumberOfEmiPaid());
        portLoanDetailsInfo.setLoanDocument(loanExcelMapper.getLoanDocument());
        portLoanDetailsInfo.setLoanDocumentMail(loanExcelMapper.getLoanDocumentMail());
        portLoanDetailsInfo.setBureauReportingByOriginalLender(loanExcelMapper.getBureauReportingByOriginalLender());
        portLoanDetailsInfo.setPurposeOfLoan(loanExcelMapper.getPurposeOfLoan());
        portLoanDetailsInfo.setFamilyIncome(loanExcelMapper.getFamilyIncome());
        portLoanDetailsInfo.setRestructured(loanExcelMapper.getRestructured());
        portLoanDetailsInfo.setIfRestructuredOriginalLoanDetails(loanExcelMapper.getIfRestructuredOriginalLoanDetails());
        portLoanDetailsInfo.setAnyLegalAction(loanExcelMapper.getAnyLegalAction());
        portLoanDetailsInfo.setDateOfBirth(loanExcelMapper.getDateOfBirth());
        portLoanDetailsInfo.setAadhaarNumber(loanExcelMapper.getAadhaarNumber());
        portLoanDetailsInfo.setPanCardNumber(loanExcelMapper.getPanCardNumber());
        portLoanDetailsInfo.setDrivingLicenceNumber(loanExcelMapper.getDrivingLicenceNumber());
        portLoanDetailsInfo.setPassportNumber(loanExcelMapper.getPassportNumber());
        portLoanDetailsInfo.setVotersIdNumber(loanExcelMapper.getVotersIdNumber());
        portLoanDetailsInfo.setLastPaymentAmount(loanExcelMapper.getLastPaymentAmount());
        portLoanDetailsInfo.setNocSent(loanExcelMapper.getNocSent());
        portLoanDetailsInfo.setNocSentDate(loanExcelMapper.getNocSentDate());
        portLoanDetailsInfo.setBorrowerKycNumber(loanExcelMapper.getBorrowerKycNumber());
        portLoanDetailsInfo.setBankAccountNumber(loanExcelMapper.getBankAccountNumber());
        portLoanDetailsInfo.setBankIfsc(loanExcelMapper.getBankIfsc());
        portLoanDetailsInfo.setBranchAddress(loanExcelMapper.getBranchAddress());
        portLoanDetailsInfo.setEmailId2(loanExcelMapper.getEmailId2());
        portLoanDetailsInfo.setOfficePhoneNumber(loanExcelMapper.getOfficePhoneNumber());
        portLoanDetailsInfo.setOtherNumber(loanExcelMapper.getOtherNumber());
        portLoanDetailsInfo.setZipcode2(loanExcelMapper.getZipcode2());
        portLoanDetailsInfo.setKycDocs(loanExcelMapper.getKycDocs());
        portLoanDetailsInfo.setDrivingLicenseIssueDate(loanExcelMapper.getDrivingLicenseIssueDate());
        portLoanDetailsInfo.setDrivingLicenseExpiryDate(loanExcelMapper.getDrivingLicenseExpiryDate());
        portLoanDetailsInfo.setPassportIssueDate(loanExcelMapper.getPassportIssueDate());
        portLoanDetailsInfo.setPassportExpiryDate(loanExcelMapper.getPassportExpiryDate());
        portLoanDetailsInfo.setRationCardNumber(loanExcelMapper.getRationCardNumber());
        portLoanDetailsInfo.setOtherOvd(loanExcelMapper.getOtherOvd());
        portLoanDetailsInfo.setLoanPurchasedIntimationToBorrower(loanExcelMapper.getLoanPurchasedIntimationToBorrower());
        portLoanDetailsInfo.setPrincipalOutstandingOnTakeoverDate(loanExcelMapper.getPrincipalOutstandingOnTakeoverDate());
        portLoanDetailsInfo.setTotalOutstandingOnTakeoverDate(loanExcelMapper.getTotalOutstandingOnTakeoverDate());
        portLoanDetailsInfo.setDateOfLastPaymentOnTakeoverDate(loanExcelMapper.getDateOfLastPaymentOnTakeoverDate());
        portLoanDetailsInfo.setInterestAmountOnTakeoverDate(loanExcelMapper.getInterestAmountOnTakeoverDate());
        portLoanDetailsInfo.setPenalInterestAmountOnTakeoverDate(loanExcelMapper.getPenalInterestAmountOnTakeoverDate());
        portLoanDetailsInfo.setEmiAmount(loanExcelMapper.getEmiAmount());
        portLoanDetailsInfo.setPaymentFrequency(loanExcelMapper.getPaymentFrequency());
        portLoanDetailsInfo.setDpdOnTakeoverDate(loanExcelMapper.getDpdOnTakeoverDate());
        portLoanDetailsInfo.setOccupationTypeOfBorrower(loanExcelMapper.getOccupationTypeOfBorrower());
        portLoanDetailsInfo.setIncomeFreq(loanExcelMapper.getIncomeFreq());
        portLoanDetailsInfo.setOwnershipIndicator(loanExcelMapper.getOwnershipIndicator());
        portLoanDetailsInfo.setNoOfPaymentsDone(loanExcelMapper.getNoOfPaymentsDone());
        portLoanDetailsInfo.setAccountClosedSettledDate(loanExcelMapper.getAccountClosedSettledDate());
        portLoanDetailsInfo.setBureauScore(loanExcelMapper.getBureauScore());
        portLoanDetailsInfo.setInternalScore(loanExcelMapper.getInternalScore());
        portLoanDetailsInfo.setDateOfEachPayment(loanExcelMapper.getDateOfEachPayment());
        portLoanDetailsInfo.setAmountOfEachPayment(loanExcelMapper.getAmountOfEachPayment());
        portLoanDetailsInfo.setStatementOfAccount(loanExcelMapper.getStatementOfAccount());
        portLoanDetailsInfo.setProcessNote(loanExcelMapper.getProcessNote());
        portLoanDetailsInfo.setLoanTaken(loanExcelMapper.getLoanTaken());
        portLoanDetailsInfo.setExcessPayment(loanExcelMapper.getExcessPayment());
        portLoanDetails.setLastModifiedBy(String.valueOf(userId));
        portLoanDetailsInfo.setLastModifiedBy(portfolioDetailsDTO.getLastModifiedBy());
    }

    private PortLoanError insertIntoPortLoanError(Row row, PortLoanError portLoanError, PortfolioDetailsDTO portfolioDetailsDTO, UploadErrorType uploadErrorType, Long userId, Map<String, String> exceptions) {
        List<ErrorReasons> errorReasonsList = new ArrayList<>();
        Optional.ofNullable(exceptions).ifPresent(exceptionMap ->
                exceptionMap.forEach((columnName, reason) -> {
                    ErrorReasons errorReasons = new ErrorReasons();
                    errorReasons.setColumnName(columnName);
                    errorReasons.setReason(reason);
                    errorReasonsList.add(errorReasons);
                })
        );

        portLoanError.setPortfolioDetailsId(portfolioDetailsDTO.getId());
        portLoanError.setPortfolioName(portfolioDetailsDTO.getPortfolioName());
        portLoanError.setPortfolioNumber(portfolioDetailsDTO.getPortfolioNumber());
        portLoanError.setPortfolioVersion(portfolioDetailsDTO.getVersion());
        portLoanError.setUploadErrorType(uploadErrorType);

        portLoanError.setDelId(getRowValue(row, KEY_DEL_ID));
        portLoanError.setLenderId(getRowValue(row, KEY_LENDER_ID));
        portLoanError.setGender(getRowValue(row, KEY_GENDER));
        portLoanError.setDateOfLoanDisbursal(getRowValue(row, KEY_DATE_OF_LOAN_DISBURSAL));
        portLoanError.setInitialLoanAmount(getRowValue(row, KEY_INITIAL_LOAN_AMOUNT));
        portLoanError.setPrincipalOutstanding(getRowValue(row, KEY_PRINCIPAL_OUTSTANDING));
        portLoanError.setAmountOutstandingOnDate(getRowValue(row, KEY_AMOUNT_OUTSTANDING));
        portLoanError.setDateOfLastPayment(getRowValue(row, KEY_DATE_OF_LAST_PAYMENT));
        portLoanError.setZipcode(getRowValue(row, KEY_ZIPCODE));
        portLoanError.setLoanSanctionDate(getRowValue(row, KEY_LOAN_SANCTION_DATE));
        portLoanError.setBorrowersName(getRowValue(row, KEY_BORROWERS_NAME));
        portLoanError.setAddressKycDocument(getRowValue(row, KEY_ADDRESS_AS_PER_KYC_DOCUMENT));
        portLoanError.setEmailId(getRowValue(row, KEY_EMAIL_ID));
        portLoanError.setPhoneNumberAtTimeOfDisbursal(getRowValue(row, KEY_PHONE_AT_TIME_OF_DISBURSAL));
        portLoanError.setLoanTenure(getRowValue(row, KEY_LOAN_TENURE));
        portLoanError.setLoanInterest(getRowValue(row, KEY_LOAN_INTEREST));
        portLoanError.setBankAccountDetailsOfLoan(getRowValue(row, KEY_BANK_ACCOUNT_DETAILS_OF_LOAN));
        portLoanError.setAmountDisbursedToLoanAccount(getRowValue(row, KEY_AMOUNT_DISBURSED_TO_LOAN_ACCOUNT));
        portLoanError.setUtrNumberForPayment(getRowValue(row, KEY_UTR_NUMBER_FOR_PAYMENT));
        portLoanError.setInterestValue(getRowValue(row, KEY_INTEREST_VALUE));
        portLoanError.setPenalInterestValue(getRowValue(row, KEY_PENAL_INTEREST_VALUE));
        portLoanError.setDpd(getRowValue(row, KEY_DPD));
        portLoanError.setNoOfPayments(getRowValue(row, KEY_NUMBER_OF_PAYMENTS));
        portLoanError.setAmount(getRowValue(row, KEY_AMOUNT));
        portLoanError.setModeOfPayment(getRowValue(row, KEY_MODE_OF_PAYMENT));
        portLoanError.setNeftOrUpiDetails(getRowValue(row, KEY_NEFT_OR_UPI_DETAILS));
        portLoanError.setCurrentPostalAddress(getRowValue(row, KEY_CURRENT_POSTAL_ADDRESS));
        portLoanError.setCurrentPhoneNumber(getRowValue(row, KEY_CURRENT_PHONE_NUMBER));
        portLoanError.setNumberOfEmiPaid(getRowValue(row, KEY_NUMBER_OF_EMI_PAID));
        portLoanError.setLoanDocument(getRowValue(row, KEY_LOAN_DOCUMENT));
        portLoanError.setLoanDocumentMail(getRowValue(row, KEY_LOAN_DOCUMENT_MAIL));
        portLoanError.setBureauReportingByOriginalLender(getRowValue(row, KEY_BUREAU_REPORTING_BY_ORIGINAL_LENDER));
        portLoanError.setPurposeOfLoan(getRowValue(row, KEY_PURPOSE_LOAN));
        portLoanError.setFamilyIncome(getRowValue(row, KEY_FAMILY_INCOME));
        portLoanError.setRestructured(getRowValue(row, KEY_RESTRUCTURED));
        portLoanError.setIfRestructuredOriginalLoanDetails(getRowValue(row, KEY_IF_RESTRUCTURED_ORIGINAL_LOAN_DETAILS));
        portLoanError.setAnyLegalAction(getRowValue(row, KEY_ANY_LEGAL_ACTION));
        portLoanError.setDateOfBirth(getRowValue(row, KEY_DATE_OF_BIRTH));
        portLoanError.setAadhaarNumber(getRowValue(row, KEY_AADHAAR_NUMBER));
        portLoanError.setPanCardNumber(getRowValue(row, KEY_PAN_CARD_NUMBER));
        portLoanError.setDrivingLicenceNumber(getRowValue(row, KEY_DRIVING_LICENSE));
        portLoanError.setPassportNumber(getRowValue(row, KEY_PASSPORT_NUMBER));
        portLoanError.setVotersIdNumber(getRowValue(row, KEY_VOTERS_ID_NUMBER));
        portLoanError.setLastPaymentAmount(getRowValue(row, KEY_LAST_PAYMENT_AMOUNT));
        portLoanError.setNocSentDate(getRowValue(row, KEY_NOC_SENT_DATE));
        portLoanError.setAmountRecoveredByLender(getRowValue(row, KEY_AMOUNT_RECOVERED_BY_LENDER));
        portLoanError.setLoanStatus(getRowValue(row, KEY_LOAN_STATUS));
        portLoanError.setBorrowerKycNumber(getRowValue(row, KEY_BORROWERS_KYC_NUMBER));
        portLoanError.setBankAccountNumber(getRowValue(row, KEY_BANK_ACCOUNT_NUMBER));
        portLoanError.setBankIfsc(getRowValue(row, KEY_BANK_IFSC));
        portLoanError.setBranchAddress(getRowValue(row, KEY_BRANCH_ADDRESS));
        portLoanError.setEmailId2(getRowValue(row, KEY_EMAIL_ID2));
        portLoanError.setOfficePhoneNumber(getRowValue(row, KEY_OFFICE_PHONE_NUMBER));
        portLoanError.setOtherNumber(getRowValue(row, KEY_OTHER_NUMBER));
        portLoanError.setZipcode2(getRowValue(row, KEY_ZIPCODE2));
        portLoanError.setKycDocs(getRowValue(row, KEY_KYC_DOCS));
        portLoanError.setDrivingLicenseIssueDate(getRowValue(row, KEY_DRIVING_LICENSE_ISSUE_DATE));
        portLoanError.setDrivingLicenseExpiryDate(getRowValue(row, KEY_DRIVING_LICENSE_EXPIRY_DATE));
        portLoanError.setPassportIssueDate(getRowValue(row, KEY_PASSPORT_ISSUE_DATE));
        portLoanError.setPassportExpiryDate(getRowValue(row, KEY_PASSPORT_EXPIRY_DATE));
        portLoanError.setRationCardNumber(getRowValue(row, KEY_RATION_CARD_NUMBER));
        portLoanError.setOtherOvd(getRowValue(row, KEY_OTHER_OVD));
        portLoanError.setLoanPurchasedIntimationToBorrower(getRowValue(row, KEY_LOAN_PURCHASED_INTIMATION_TO_BORROWER));
        portLoanError.setPrincipalOutstandingOnTakeoverDate(getRowValue(row, KEY_PRINCIPAL_OUTSTANDING_ON_TAKE_OVER_DATE));
        portLoanError.setTotalOutstandingOnTakeoverDate(getRowValue(row, KEY_TOTAL_OUTSTANDING_ON_TAKE_OVER_DATE));
        portLoanError.setDateOfLastPaymentOnTakeoverDate(getRowValue(row, KEY_DATE_OF_LAST_PAYMENT_ON_TAKE_OVER_DATE));
        portLoanError.setInterestAmountOnTakeoverDate(getRowValue(row, KEY_INTEREST_AMOUNT_ON_TAKE_OVER_DATE));
        portLoanError.setPenalInterestAmountOnTakeoverDate(getRowValue(row, KEY_PENAL_INTEREST_AMOUNT_ON_TAKE_OVER_DATE));
        portLoanError.setEmiAmount(getRowValue(row, KEY_EMI_AMOUNT));
        portLoanError.setPaymentFrequency(getRowValue(row, KEY_PAYMENT_FREQUENCY));
        portLoanError.setDpdOnTakeoverDate(getRowValue(row, KEY_DPD_ON_TAKE_OVER_DATE));
        portLoanError.setOccupationTypeOfBorrower(getRowValue(row, KEY_OCCUPATION_TYPE_OF_BORROWER));
        portLoanError.setIncomeFreq(getRowValue(row, KEY_INCOME_FREQ));
        portLoanError.setOwnershipIndicator(getRowValue(row, KEY_OWNERSHIP_INDICATOR));
        portLoanError.setNoOfPaymentsDone(getRowValue(row, KEY_NO_OF_PAYMENT_DONE));
        portLoanError.setAccountClosedSettledDate(getRowValue(row, KEY_ACCOUNT_CLOSED_SETTLED_DATE));
        portLoanError.setBureauScore(getRowValue(row, KEY_BUREAU_SCORE));
        portLoanError.setInternalScore(getRowValue(row, KEY_INTERNAL_SCORE));
        portLoanError.setDateOfEachPayment(getRowValue(row, KEY_DATE_OF_EACH_PAYMENT));
        portLoanError.setAmountOfEachPayment(getRowValue(row, KEY_AMOUNT_OF_EACH_PAYMENT));
        portLoanError.setStatementOfAccount(getRowValue(row, KEY_STATEMENT_OF_ACCOUNT));
        portLoanError.setProcessNote(getRowValue(row, KEY_PROCESS_NOTE));
        portLoanError.setLoanTaken(getRowValue(row, KEY_LOAN_TAKEN));
        portLoanError.setExcessPayment(getRowValue(row, KEY_EXCESS_PAYMENT));
        portLoanError.setErrorReasons(errorReasonsList);
        portLoanError.setCreatedBy(String.valueOf(userId));
        portLoanError.setLastModifiedBy(String.valueOf(userId));
        return portLoanError;
    }

    private String getRowValue(Row row, String key) {
        DataFormatter dataFormatter = new DataFormatter();
        dataFormatter.addFormat("0", null);
        Map<String, Long> columnMappings = CommonUtils.getExcelHeaderTemplateMap((long) TemplateType.PORTFOLIO.value());
        Cell cell = row.getCell(Math.toIntExact(columnMappings.get(key)));
        if (cell == null || cell.getCellType() == CellType.BLANK)
            return null;

        if (key.equals(KEY_AADHAAR_NUMBER) && cell.getCellType() == CellType.NUMERIC) {
            double numericValue = cell.getNumericCellValue();
            if (numericValue == (long) numericValue) {
                return String.format("%d", (long) numericValue); // Remove decimal point for whole numbers
            } else {
                return String.valueOf(numericValue);
            }
        }

        String dataFormatString = cell.getCellStyle().getDataFormatString();
        if (cell.getCellType() == CellType.NUMERIC && ((dataFormatString.startsWith(PRE_GREGORIAN_DATE_FORMAT) && dataFormatString.endsWith(POST_GREGORIAN_DATE_FORMAT)) || DateUtil.isCellDateFormatted(cell))) {
            double numericValue = cell.getNumericCellValue();
            return new SimpleDateFormat(ISO_DATE_FORMAT).format(DateUtil.getJavaDate((long) numericValue));
        }
        return StringUtils.trimWhitespace(dataFormatter.formatCellValue(cell));
    }
    private void portLoanDocDetailsSetter(PortLoanDocsDetailsMapper portLoanDocsDetailsMapper,PortLoanDocDetails portLoanDocDetails,String portfolioName){
        portLoanDocDetails.setDelLoanId(portLoanDocsDetailsMapper.getDelLoanId());
        portLoanDocDetails.setLenderId(portLoanDocsDetailsMapper.getLenderId());
        portLoanDocDetails.setFileLinks(portLoanDocsDetailsMapper.getFileLink().stream().map(String::new).collect(Collectors.toList()));
        portLoanDocDetails.setPortfolioName(portfolioName);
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

    private PortLoanDocDetailsError insertIntoPortLoanDocDetailsError(Row row,PortLoanDocDetailsError portLoanDocDetailsError,UploadErrorType uploadErrorType, Long userId, Map<String, String> exceptions,String portfolioName,Long portfolioDetailsId,Long portJobDetailsId){
        List<ErrorReasons> errorReasonsList = new ArrayList<>();
        DataFormatter dataFormatter = new DataFormatter();
        dataFormatter.addFormat("0", null);
        Optional.ofNullable(exceptions).ifPresent(exceptionMap ->
                exceptionMap.forEach((columnName, reason) -> {
                    ErrorReasons errorReasons = new ErrorReasons();
                    errorReasons.setColumnName(columnName);
                    errorReasons.setReason(reason);
                    errorReasonsList.add(errorReasons);
                })
        );
        portLoanDocDetailsError.setPortJobDetailsId(portJobDetailsId);
        portLoanDocDetailsError.setPortfolioDetailsId(portfolioDetailsId);
        portLoanDocDetailsError.setPortfolioName(portfolioName);
        portLoanDocDetailsError.setDelLoanId(row.getCell(0) == null || row.getCell(0).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(0))));
        portLoanDocDetailsError.setLenderId(row.getCell(1) == null || row.getCell(1).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(1))));
        portLoanDocDetailsError.setFileLink(row.getCell(2) == null || row.getCell(2).getCellType() == CellType.BLANK ? null : StringUtils.trimWhitespace(dataFormatter.formatCellValue(row.getCell(2))));
        portLoanDocDetailsError.setErrorReasons(errorReasonsList);
        portLoanDocDetailsError.setCreatedBy(String.valueOf(userId));
        portLoanDocDetailsError.setLastModifiedBy(String.valueOf(userId));
        portLoanDocDetailsError.setUploadErrorType(uploadErrorType);
        return  portLoanDocDetailsError;
    }

    private boolean emptyOrNullStringCell(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return true;
        } else if (cell.getCellType() == CellType.STRING) {
            String cellValue = cell.getStringCellValue();
            return cellValue == null || cellValue.trim().isEmpty();
        }
        return false;
    }

    private boolean stringCellType(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell != null && cell.getCellType() == CellType.NUMERIC) {
            return true;
        }
        return false;
    }

    private boolean emptyOrNullNumericCell(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return true;
        } else if (cell.getCellType() == CellType.STRING && cell.getStringCellValue().isEmpty()) {
            return true;
        }
        return false;
    }

    private boolean numericCellType(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell != null && cell.getCellType() == CellType.NUMERIC) {
            if (DateUtil.isCellDateFormatted(cell)) {
                return true;
            }
        } else if (cell.getCellType() == CellType.STRING) {
            return true;
        }
        return false;
    }

    public void insertIntoPortLoanHistory(PortLoanDetails portLoanDetails, PortLoanDetailsInfo portLoanDetailsInfo) {
        logger.info("PortfolioUploadAsyncUtils - Inside insertIntoPortLoanHistory method");
        Long loanVersion = loanServiceUtils.createLoanVersion(portLoanDetails.getDelLoanId());

        PortLoanDetailsHistory portLoanDetailsHistory = new PortLoanDetailsHistory(portLoanDetails.getUserId(), portLoanDetails.getPortfolioDetailsId(), portLoanDetails.getDelLoanId(),
                portLoanDetails.getLenderCode(), portLoanDetails.getIntermediaryCode(), portLoanDetails.getESeqNo(),
                portLoanDetails.getAssignedStatus(), portLoanDetails.getLoanStatus(), portLoanDetails.getLoanSubStatus(), portLoanDetails.getPortfolioVersion(), portLoanDetails.getPortfolioName(),
                portLoanDetails.getPortfolioNumber(), loanVersion, portLoanDetails.getPortJobDetailsId(), portLoanDetails.getAmountRecoveredByLender(), portLoanDetails.getDelId(), portLoanDetails.getLenderId(),
                portLoanDetails.getGender(), portLoanDetails.getDateOfLoanDisbursal(), portLoanDetails.getInitialLoanAmount(), portLoanDetails.getPrincipalOutstanding(), portLoanDetails.getAmountOutstandingOnDate(),
                portLoanDetails.getDateOfLastPayment(), portLoanDetails.getZipcode(), portLoanDetailsInfo.getLoanSanctionDate(), portLoanDetailsInfo.getBorrowersName(), portLoanDetailsInfo.getAddressKycDocument(),
                portLoanDetailsInfo.getEmailId(), portLoanDetailsInfo.getPhoneNumberAtTimeOfDisbursal(), portLoanDetailsInfo.getLoanTenure(), portLoanDetailsInfo.getLoanInterest(),
                portLoanDetailsInfo.getBankAccountDetailsOfLoan(), portLoanDetailsInfo.getAmountDisbursedToLoanAccount(), portLoanDetailsInfo.getUtrNumberForPayment(), portLoanDetailsInfo.getInterestValue(),
                portLoanDetailsInfo.getPenalInterestValue(), portLoanDetailsInfo.getDpd(), portLoanDetailsInfo.getNoOfPayments(), portLoanDetailsInfo.getAmount(), portLoanDetailsInfo.getModeOfPayment(),
                portLoanDetailsInfo.getNeftOrUpiDetails(), portLoanDetailsInfo.getCurrentPostalAddress(), portLoanDetailsInfo.getCurrentPhoneNumber(), portLoanDetailsInfo.getNumberOfEmiPaid(),
                portLoanDetailsInfo.getLoanDocument(), portLoanDetailsInfo.getLoanDocumentMail(), portLoanDetailsInfo.getBureauReportingByOriginalLender(), portLoanDetailsInfo.getPurposeOfLoan(),
                portLoanDetailsInfo.getFamilyIncome(), portLoanDetailsInfo.getRestructured(), portLoanDetailsInfo.getIfRestructuredOriginalLoanDetails(), portLoanDetailsInfo.getAnyLegalAction(),
                portLoanDetailsInfo.getDateOfBirth(), portLoanDetailsInfo.getAadhaarNumber(), portLoanDetailsInfo.getPanCardNumber(), portLoanDetailsInfo.getDrivingLicenceNumber(), portLoanDetailsInfo.getPassportNumber(),
                portLoanDetailsInfo.getVotersIdNumber(), portLoanDetailsInfo.getLastPaymentAmount(), portLoanDetails.getIsActive(),portLoanDetailsInfo.getBorrowerKycNumber(), portLoanDetailsInfo.getBankAccountNumber(), portLoanDetailsInfo.getBankIfsc(), portLoanDetailsInfo.getBranchAddress(), portLoanDetailsInfo.getNocSent(), portLoanDetailsInfo.getNocSentDate(),
                portLoanDetails.getCreatedBy(), portLoanDetails.getLastModifiedBy(), portLoanDetailsInfo.getEmailId2(), portLoanDetailsInfo.getOfficePhoneNumber(), portLoanDetailsInfo.getOtherNumber(), portLoanDetailsInfo.getZipcode2(),
                portLoanDetailsInfo.getKycDocs(), portLoanDetailsInfo.getDrivingLicenseIssueDate(), portLoanDetailsInfo.getDrivingLicenseExpiryDate(), portLoanDetailsInfo.getPassportIssueDate(), portLoanDetailsInfo.getPassportExpiryDate(),
                portLoanDetailsInfo.getRationCardNumber(), portLoanDetailsInfo.getOtherOvd(), portLoanDetailsInfo.getLoanPurchasedIntimationToBorrower(), portLoanDetailsInfo.getPrincipalOutstandingOnTakeoverDate(), portLoanDetailsInfo.getTotalOutstandingOnTakeoverDate(),
                portLoanDetailsInfo.getDateOfLastPaymentOnTakeoverDate(), portLoanDetailsInfo.getInterestAmountOnTakeoverDate(), portLoanDetailsInfo.getPenalInterestAmountOnTakeoverDate(), portLoanDetailsInfo.getEmiAmount(), portLoanDetailsInfo.getPaymentFrequency(),
                portLoanDetailsInfo.getDpdOnTakeoverDate(), portLoanDetailsInfo.getOccupationTypeOfBorrower(), portLoanDetailsInfo.getIncomeFreq(), portLoanDetailsInfo.getOwnershipIndicator(), portLoanDetailsInfo.getOldOwnershipIndicator(), portLoanDetailsInfo.getNoOfPaymentsDone(),
                portLoanDetailsInfo.getAccountClosedSettledDate(), portLoanDetailsInfo.getBureauScore(), portLoanDetailsInfo.getInternalScore(), portLoanDetailsInfo.getDateOfEachPayment(), portLoanDetailsInfo.getAmountOfEachPayment(), portLoanDetailsInfo.getStatementOfAccount(),
                portLoanDetailsInfo.getProcessNote(), portLoanDetailsInfo.getLoanTaken(),portLoanDetailsInfo.getIsSuppressed(),portLoanDetails.getAmountCollected()
        );

        portLoanDetailsHistoryRepository.save(portLoanDetailsHistory);
    }

    private PortfolioDetailsDTO getPortfolioDetails(Long portfolioDetailsId) {
        Optional<PortfolioDetails> optionalPortfolioDetails = portfolioDetailsRepository.findById(portfolioDetailsId);
        if (optionalPortfolioDetails.isEmpty())
            throw new NotFoundException(ERROR_PORTFOLIO_NOT_FOUND);
        return optionalPortfolioDetails.get().getPortfolioDetailsDTO();
    }

    private void checkDuplicateLenderId(Long portfolioDetailsId, PortfolioDetailsDTO portfolioDetailsDTO, Long portJobDetailsId, Row row, Long userId) {
        portJobDetailsRepository.updatePortJobDetailsDuplicateRecord(portfolioDetailsId);
        Map<String, String> exceptions = new LinkedHashMap<>();
        exceptions.put(row.getCell(1).toString(),LENDER_ID_ALREADY_EXISTS);
        PortLoanError portLoanError = new PortLoanError();
        insertIntoPortLoanError(row, portLoanError, portfolioDetailsDTO, UploadErrorType.DUPLICATE, userId, exceptions);
        portLoanError.setPortJobDetailsId(portJobDetailsId);
        portLoanErrorRepository.save(portLoanError);
    }

    private void insertAdditionalData(Row row,List<String> headerList,String delLoanId) {
        logger.info("PortfolioUploadAsyncUtils - Inside insertAdditionalData method");
        PortLoanAdditionalDetails portLoanAdditionalDetails = null;
        if(portLoanAdditionalDetailsRepository.existsByDelLoanId(delLoanId)){
            portLoanAdditionalDetails =  portLoanAdditionalDetailsRepository.findByDelLoanId(delLoanId).get();
            portLoanAdditionalDetails.setPortLoanDetailsId(portLoanDetailsRepository.findByDelLoanId(delLoanId).get().getId());
            Set<AdditionalColumns> additionalColumnsList = portLoanAdditionalDetails.getAdditionalColumnsList();
            int columnNumber = 1;
            for (int i = 1; i < row.getLastCellNum(); i++) {
                Cell cell = row.getCell(i);
                String header = headerList.get(columnNumber);
                AdditionalColumns additionalColumns = null;
                if (cell != null) {
                    for (AdditionalColumns additionalColumns1 : additionalColumnsList){
                        additionalColumns = additionalColumnSetter(additionalColumns1,cell,header);
                    }
                    columnNumber++;
                }
                additionalColumnsList.add(additionalColumns);
            }
            portLoanAdditionalDetails.getAdditionalColumnsList().addAll(additionalColumnsList);
            portLoanAdditionalDetailsRepository.save(portLoanAdditionalDetails);
        }else{
            portLoanAdditionalDetails = new PortLoanAdditionalDetails();
            portLoanAdditionalDetails.setDelLoanId(delLoanId);
            portLoanAdditionalDetails.setPortLoanDetailsId(portLoanDetailsRepository.findByDelLoanId(delLoanId).get().getId());
            Set<AdditionalColumns> additionalColumnsList = portLoanAdditionalDetails.getAdditionalColumnsList();
            int columnNumber = 1;
            for (int i = 1; i < row.getLastCellNum(); i++) {
                Cell cell = row.getCell(i);
                String header = headerList.get(columnNumber);
                AdditionalColumns additionalColumns = new AdditionalColumns();
                if (cell != null) {
                    switch (cell.getCellType()) {
                        case NUMERIC:
                            additionalColumns.setColumn(header);
                            additionalColumns.setValue(String.valueOf(cell.getNumericCellValue()));
                            break;
                        case STRING:
                            additionalColumns.setColumn(header);
                            additionalColumns.setValue(cell.getStringCellValue());
                            break;
                        case BOOLEAN:
                            additionalColumns.setColumn(header);
                            additionalColumns.setValue(String.valueOf(cell.getBooleanCellValue()));
                            break;
                        case BLANK:
                            additionalColumns.setColumn(header);
                            additionalColumns.setValue(null);
                            break;
                        default:
                            break;
                    }
                    columnNumber++;
                }
                additionalColumnsList.add(additionalColumns);
            }
            portLoanAdditionalDetails.getAdditionalColumnsList().addAll(additionalColumnsList);
            portLoanAdditionalDetailsRepository.save(portLoanAdditionalDetails);
        }
    }

    @Async(value = "asyncTaskExecutor")
    public void portLoanDocUpload(Long portfolioDetailsId, Long portJobDetailsId, TokenResponse tokenResponse,String portfolioName) {
        logger.info("PortfolioUploadAsyncUtils - Inside portLoanDocUpload method");
        Long noOfSuccessAccounts = 0L;
        PortfolioDetailsDTO portfolioDetailsDTO;
        try {
            portfolioDetailsDTO = getPortfolioDetails(portfolioDetailsId);

            File file = new File(portfolioDetailsDTO.getFilePath());
            FileInputStream fileInputStream = new FileInputStream(file);

            Workbook workbook = new XSSFWorkbook(fileInputStream);
            Sheet sheet = workbook.getSheetAt(0);

            for (Row row : sheet) {
                if (row.getRowNum() == 0)
                    continue;

                boolean isEmptyRow = true;

                for (int i = 0; i < row.getPhysicalNumberOfCells(); i++) {
                    if (row.getCell(i) != null && !row.getCell(i).toString().trim().isEmpty()) {
                        isEmptyRow = false;
                        break;
                    }
                }

                if (isEmptyRow)
                    continue;

                try {
                    PortLoanDocsDetailsMapper portLoanDocsDetailsMapper = new PortLoanDocsDetailsMapper();
                    portLoanDocsExcelMapperSetter(row, portLoanDocsDetailsMapper);

                    if (!portLoanDocsDetailsMapper.getExceptions().isEmpty())
                        throw new ErrorRecordsException(portLoanDocsDetailsMapper.getExceptions());

                    if (Boolean.FALSE.equals(portLoanDetailsRepository.existsByDelLoanIdAndLenderIdAndPortfolioName(portLoanDocsDetailsMapper.getDelLoanId(), portLoanDocsDetailsMapper.getLenderId(), portfolioName))) {
                        PortLoanDocDetailsError portLoanDocDetailsError = new PortLoanDocDetailsError();
                        Map<String, String> exceptions = new LinkedHashMap<>();
                        exceptions.put(row.getCell(0).toString(), ERROR_PORT_LOAN_DETAILS_NOT_FOUND);
                      PortLoanDocDetailsError portLoanDocDetailsError1 =  insertIntoPortLoanDocDetailsError(row,portLoanDocDetailsError,UploadErrorType.ERROR,tokenResponse.getUserId(),exceptions,portfolioName,portfolioDetailsId,portJobDetailsId);
                        portLoanDocDetailsErrorRepository.save(portLoanDocDetailsError1);
                        portJobDetailsRepository.updatePortJobDetailsErrorRecordByPortJobDetailsId(portfolioDetailsId, portJobDetailsId);
                        continue;

                    }

                    Long errorCount = 0L;
                    PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanIdAndLenderIdAndPortfolioName(portLoanDocsDetailsMapper.getDelLoanId(), portLoanDocsDetailsMapper.getLenderId(), portfolioName).get();

                    String targetDirectory= saveFileLinksDocs(portLoanDetails.getPortfolioName(),portLoanDetails.getPortfolioNumber(),portLoanDocsDetailsMapper.getDelLoanId());

                    errorCount = downloadFiles(portLoanDocsDetailsMapper.getFileLink(),targetDirectory,errorCount);
                    if (errorCount >0){
                        Map<String, String> exceptions = new LinkedHashMap<>();
                        exceptions.put(FILE_LINK, ERROR_INVALID_FILE_LINK);
                        PortLoanDocDetailsError portLoanDocDetailsError = new PortLoanDocDetailsError();
                        PortLoanDocDetailsError portLoanDocDetailsError1 =  insertIntoPortLoanDocDetailsError(row,portLoanDocDetailsError,UploadErrorType.ERROR,tokenResponse.getUserId(),exceptions,portfolioName,portfolioDetailsId,portJobDetailsId);
                        portLoanDocDetailsErrorRepository.save(portLoanDocDetailsError1);
                        portJobDetailsRepository.updatePortJobDetailsErrorRecordByPortJobDetailsId(portfolioDetailsId, portJobDetailsId);
                        continue;
                    }

                    List<LoanAttachment> loanAttachments = setLoanAttachments(portLoanDocsDetailsMapper.getFileLink(), portLoanDetails.getId(), targetDirectory);
                    loanAttachmentRepository.saveAll(loanAttachments);

                    PortLoanDocDetails portLoanDocDetails = new PortLoanDocDetails();
                    portLoanDocDetailsSetter(portLoanDocsDetailsMapper, portLoanDocDetails,portfolioName);
                    portLoanDocDetails.setPortfolioDetailsId(portfolioDetailsId);
                    portLoanDocDetails.setPortJobDetailsId(portJobDetailsId);
                    portLoanDocDetails = portLoanDocDetailsRepository.save(portLoanDocDetails);

                    portLoanDetails.setFileLinks(portLoanDocDetails.getFileLinks());
                    portLoanDetailsRepository.save(portLoanDetails);

                    portJobDetailsRepository.updatePortJobDetailsSuccessRecordByPortJobDetailsId(portfolioDetailsId, portJobDetailsId);
                    ++noOfSuccessAccounts;

                } catch (Exception e){
                    logger.error(e);
                    portJobDetailsRepository.updatePortJobDetailsErrorRecordByPortJobDetailsId(portfolioDetailsId, portJobDetailsId);
                    PortLoanDocDetailsError portLoanDocDetailsError = new PortLoanDocDetailsError();
                    if (e instanceof ErrorRecordsException) {
                        Map<String, String> exceptions = ((ErrorRecordsException) e).getExceptions();
                        portLoanDocDetailsError = insertIntoPortLoanDocDetailsError(row,portLoanDocDetailsError,UploadErrorType.ERROR,tokenResponse.getUserId(),exceptions,portfolioName,portfolioDetailsId,portJobDetailsId);
                    } else {
                        logger.error("================== Exception Map is Null =====================");
                        portLoanDocDetailsError = insertIntoPortLoanDocDetailsError(row,portLoanDocDetailsError,UploadErrorType.ERROR,tokenResponse.getUserId(),null,portfolioName,portfolioDetailsId,portJobDetailsId);
                    }
                    portLoanDocDetailsErrorRepository.save(portLoanDocDetailsError);
                }
            }
            portJobDetailsRepository.updatePortJobStatus(JobStatus.COMPLETED, portfolioDetailsId);
            portfolioDetailsRepository.updateNoOfSuccessAccounts(portfolioDetailsDTO.getId(), noOfSuccessAccounts);
            producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_PORT_LOAN_DOCS_UPLOAD, ACTIVITY_COMMENT_PORT_LOAN_DOCS_UPLOAD, tokenResponse, String.valueOf(portJobDetailsId)));

        } catch (Exception e) {
            logger.error(e);
            portJobDetailsRepository.updatePortJobStatus(JobStatus.FAILED, portfolioDetailsId);
            portLoanDocDetailsRepository.deleteByPortfolioDetailsId(portfolioDetailsId);
        }
    }

    @Async(value = "asyncTaskExecutor")
    public void assignAllPortLoansAsync(AssignPortLoanToUserRequest assignPortLoanToUserRequest, List<Long> portLoanDetailsIdList,
                                        Long requestUserId, Long tokenUserId, TokenResponse tokenResponse, Long portLoanAssigneeJobDetailsId) {
        logger.info("PortfolioUploadAsyncUtils - Inside assignAllPortLoansAsync method");
        assignAllPortLoans(assignPortLoanToUserRequest, portLoanDetailsIdList, requestUserId, tokenUserId, tokenResponse, portLoanAssigneeJobDetailsId);
    }

    public void assignAllPortLoans(AssignPortLoanToUserRequest assignPortLoanToUserRequest, List<Long> portLoanDetailsIdList,
                                   Long requestUserId, Long tokenUserId, TokenResponse tokenResponse, Long portLoanAssigneeJobDetailsId) {
        logger.info("PortfolioUploadAsyncUtils - Inside assignAllPortLoans method");

        Long assignedCount = 0L;
        try {
            for (Long portLoanDetailsId : portLoanDetailsIdList) {
                Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findById(portLoanDetailsId);

                if (optionalPortLoanDetails.isPresent()) {
                    PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();
                    Optional<PortLoanAssignee> optionalPortLoanDetailsAssignee = portLoanAssigneeRepository.findByPortLoanDetailsId(portLoanDetailsId);
                    PortLoanAssignee portLoanAssignee;

                    if (optionalPortLoanDetailsAssignee.isPresent()) {
                        portLoanAssignee = optionalPortLoanDetailsAssignee.get();

                        PortLoanAssigneeHistory portLoanAssigneeHistory = new PortLoanAssigneeHistory(portLoanAssignee);
                        portLoanAssigneeHistoryRepository.save(portLoanAssigneeHistory);

                        portLoanAssigneeRepository.deleteByPortLoanDetailsId(portLoanDetails.getId());
                    }

                    portLoanAssignee = new PortLoanAssignee();

                    portLoanAssignee.setAssignToUserId(requestUserId);
                    portLoanAssignee.setAssignByUserId(tokenUserId);
                    portLoanAssignee.setPortfolioNumber(portLoanDetails.getPortfolioNumber());
                    portLoanAssignee.setPortfolioName(portLoanDetails.getPortfolioName());
                    portLoanAssignee.setPortfolioDetailsId(portLoanDetails.getPortfolioDetailsId());
                    portLoanAssignee.setPortLoanDetailsId(portLoanDetailsId);
                    portLoanAssignee.setComments(assignPortLoanToUserRequest.getComment());
                    portLoanAssigneeRepository.save(portLoanAssignee);

                    portLoanDetails.setAssignedStatus(AssignedStatus.ASSIGNED);
                    portLoanDetailsRepository.save(portLoanDetails);

                    if (assignPortLoanToUserRequest.getAssignAll().equals(Boolean.TRUE)) {
                        try {
                            PortLoanAssigneeJobDetails portLoanAssigneeJobDetails;
                            Optional<PortLoanAssigneeJobDetails> optionalPortLoanAssigneeJobDetails =
                                    portLoanAssigneeJobDetailsRepository.findById(portLoanAssigneeJobDetailsId);
                            assignedCount++;
                            if (optionalPortLoanAssigneeJobDetails.isPresent()) {
                                portLoanAssigneeJobDetails = optionalPortLoanAssigneeJobDetails.get();
                                portLoanAssigneeJobDetails.setTotalLoansAssigned(assignedCount);
                                portLoanAssigneeJobDetailsRepository.save(portLoanAssigneeJobDetails);
                            }
                        } catch (Exception ex) {
                            logger.error(ex);
                            portLoanAssigneeJobDetailsRepository.updatePortLoanAssigneeJobDetails(portLoanAssigneeJobDetailsId, JobStatus.FAILED);
                        }
                    }
                    if(assignPortLoanToUserRequest.getAssignAll().equals(Boolean.FALSE)){
                        String usernameByUserId = userRepository.findUsernameById(requestUserId);
                        producer.addNotification(new NotificationRequest(assignPortLoanToUserRequest.getUserId(), tokenResponse.getUsername(), NotificationCategory.LOAN_ASSIGNED_NOTIFICATION,
                                portLoanDetails.getDelLoanId(), usernameByUserId));
                    }
                    producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_ASSIGN_PORTFOLIO_LOAN, ACTIVITY_COMMENT_ASSIGN_PORTFOLIO_LOAN, portLoanDetails.getDelLoanId(), tokenResponse, null));
                }
            }

            if (Objects.nonNull(portLoanAssigneeJobDetailsId))
                portLoanAssigneeJobDetailsRepository.updatePortLoanAssigneeJobDetails(portLoanAssigneeJobDetailsId, JobStatus.COMPLETED);

            if(assignPortLoanToUserRequest.getAssignAll().equals(Boolean.TRUE)){
                Optional<PortLoanAssigneeJobDetails> optionalPortLoanAssigneeJobDetails =
                        portLoanAssigneeJobDetailsRepository.findById(portLoanAssigneeJobDetailsId);
                if(optionalPortLoanAssigneeJobDetails.isPresent()){
                    PortLoanAssigneeJobDetails portLoanAssigneeJobDetails = optionalPortLoanAssigneeJobDetails.get();
                    Optional<PortfolioDetails> optionalPortfolioDetails = portfolioDetailsRepository.findById(portLoanAssigneeJobDetails.getPortfolioDetailsId());
                    optionalPortfolioDetails.ifPresent(portfolioDetails -> producer.addNotification(new NotificationRequest(assignPortLoanToUserRequest.getUserId(), tokenResponse.getUsername(), NotificationCategory.ALL_LOAN_ASSIGNED_NOTIFICATION,
                            portfolioDetails.getPortfolioName(), portLoanAssigneeJobDetails.getTotalLoansAssigned())));
                }

            }

        } catch (Exception ex) {
            logger.error(ex);
            if (Objects.nonNull(portLoanAssigneeJobDetailsId))
                portLoanAssigneeJobDetailsRepository.updatePortLoanAssigneeJobDetails(portLoanAssigneeJobDetailsId, JobStatus.FAILED);
        }
    }

    private Long downloadFiles(List<String> remoteUrlList,String targetDirectory,Long errorCount){
        for (String remoteUrl : remoteUrlList) {
            try (InputStream validationStream = new URL(remoteUrl).openStream()) {
                // Checking file link is valid or not
            } catch (IOException e) {
                return errorCount + 1;
                // If any URL is invalid then increase error count and return
            }
        }
        for(String remoteUrl : remoteUrlList){
            try {
                // Create Path object for the target directory
                Path targetPath = Paths.get(targetDirectory);

                // Ensure the target directory exists, create it if necessary
                if (!Files.exists(targetPath)) {
                    Files.createDirectories(targetPath);
                }

                // Extract the file name from the URL
                String fileName = remoteUrl.substring(remoteUrl.lastIndexOf('/') + 1);

                // Build the target file path by appending the file name to the target directory
                Path targetFile = targetPath.resolve(fileName);

                // Download and copy the file to the target directory
                try (InputStream fileInputStream = new URL(remoteUrl).openStream()) {
                    Files.copy(fileInputStream, targetFile, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    errorCount++;
                    e.printStackTrace();
                }

                /**
                 // Create a URL object for the remote directory
                 URL remoteDirectoryUrl = new URL(remoteUrl);

                 // Open a connection to the remote directory
                 try (InputStream in = remoteDirectoryUrl.openStream()) {
                 // Read the directory listing line by line
                 BufferedReader reader = new BufferedReader(new InputStreamReader(in));
                 String line;
                 while ((line = reader.readLine()) != null) {
                 // Extract file names from the directory listing
                 String fileName = line.trim();

                 // Build the target file path by appending the file name to the target directory
                 Path targetFile = targetPath.resolve(fileName);

                 // Download and copy the file to the target directory
                 try (InputStream fileInputStream1 = new URL(remoteUrl + "/" + fileName).openStream()) {
                 Files.copy(fileInputStream1, targetFile, StandardCopyOption.REPLACE_EXISTING);
                 }
                 }
                 } catch (IOException e) {
                 errorCount++;
                 e.printStackTrace();
                 }
                 **/
            } catch (IOException e) {
                errorCount++;
                e.printStackTrace();
            }
        }
        return errorCount;
    }

    protected String saveFileLinksDocs(String portfolioName, String portfolioNumber,String delLoanId)  {
        logger.info("PortfolioServiceUtils - Inside savePortfolioFile method");

        if(!Files.exists(Paths.get(documentPath.getLoanDocs())))
            throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

        if (!Files.exists(Paths.get(documentPath.getLoanDocs() + portfolioName))) {
            File newFolder = new File(documentPath.getPortfolioUploadDocs() + portfolioName);
            newFolder.mkdir();
        }

        if (!Files.exists(Paths.get(documentPath.getLoanDocs() + portfolioName + "/" + portfolioNumber))) {
            File newFolder = new File(documentPath.getPortfolioUploadDocs() + portfolioName + "/" + portfolioNumber);
            newFolder.mkdir();
        }
        if (!Files.exists(Paths.get(documentPath.getLoanDocs() + portfolioName + "/" + portfolioNumber + "/" + "file-links-docs"))) {
            File newFolder = new File(documentPath.getLoanDocs() + portfolioName + "/" + portfolioNumber + "/" + "file-links-docs");
            newFolder.mkdir();
        }
        if (!Files.exists(Paths.get(documentPath.getLoanDocs() + portfolioName + "/" + portfolioNumber + "/" + "file-links-docs" + "/" + delLoanId))) {
            File newFolder = new File(documentPath.getLoanDocs() + portfolioName + "/" + portfolioNumber + "/" + "file-links-docs"+ "/" + delLoanId);
            newFolder.mkdir();
        }
        return documentPath.getLoanDocs() + portfolioName + "/" + portfolioNumber + "/" + "file-links-docs" + "/" + delLoanId;

    }

    protected List<String> getFileName(List<String> remoteUrlList) {
        logger.info("PortfolioServiceUtils - Inside getFileName method");

        List<String> fileNames = new ArrayList<>();
        for (String remoteUrl : remoteUrlList) {
            String fileName = remoteUrl.substring(remoteUrl.lastIndexOf('/') + 1);
            fileNames.add(fileName);
        }
        return fileNames;
    }

    protected List<LoanAttachment> setLoanAttachments(List<String> remoteUrlList, Long portLoanDetailsId, String targetDirectory) {
        List<String> fileNames = getFileName(remoteUrlList);
        LoanAttachment loanAttachment = new LoanAttachment();
        List<LoanAttachment> loanAttachments = new ArrayList<>();
        for (String fileName : fileNames) {
            loanAttachment.setPortLoanDetailsId(portLoanDetailsId);
            loanAttachment.setFilename(fileName.trim());
            loanAttachment.setLoanAttachmentType(LoanAttachmentType.LENDER_LOAN_DOCUMENT);
            loanAttachment.setFilePath(targetDirectory.trim());
            loanAttachments.add(loanAttachment);
        }
        return loanAttachments;
    }

    private AdditionalColumns additionalColumnSetter(AdditionalColumns additionalColumns, Cell cell, String header) {
        if(additionalColumns.getColumn().equalsIgnoreCase(header)){
            switch (cell.getCellType()) {
                case NUMERIC:
                    additionalColumns.setValue(String.valueOf(cell.getNumericCellValue()));
                    break;
                case STRING:
                    additionalColumns.setValue(cell.getStringCellValue());
                    break;
                case BOOLEAN:
                    additionalColumns.setValue(String.valueOf(cell.getBooleanCellValue()));
                    break;
                case BLANK:
                    additionalColumns.setValue(null);
                    break;
                default:
                    break;
            }
        }else{
            additionalColumns = new AdditionalColumns();
            switch (cell.getCellType()) {
                case NUMERIC:
                    additionalColumns.setColumn(header);
                    additionalColumns.setValue(String.valueOf(cell.getNumericCellValue()));
                    break;
                case STRING:
                    additionalColumns.setColumn(header);
                    additionalColumns.setValue(cell.getStringCellValue());
                    break;
                case BOOLEAN:
                    additionalColumns.setColumn(header);
                    additionalColumns.setValue(String.valueOf(cell.getBooleanCellValue()));
                    break;
                case BLANK:
                    additionalColumns.setColumn(header);
                    additionalColumns.setValue(null);
                    break;
                default:
                    break;
            }
        }
        return additionalColumns;
    }
}
