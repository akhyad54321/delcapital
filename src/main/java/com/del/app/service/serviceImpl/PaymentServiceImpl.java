package com.del.app.service.serviceImpl;

import com.del.app.dto.*;
import com.del.app.entity.*;
import com.del.app.enums.*;
import com.del.app.exception.AlreadyExistsException;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.filters.FilterBuilder;
import com.del.app.properties.DocumentPath;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.*;
import com.del.app.request.*;
import com.del.app.response.*;
import com.del.app.service.IPaymentService;
import com.del.app.service.serviceImpl.utils.PaymentServiceUtils;
import com.del.app.service.serviceImpl.utils.ReportsServiceUtils;
import com.del.app.service.serviceImpl.utils.UploadDocumentServiceUtils;
import com.del.app.service.serviceImpl.utils.UserServiceUtils;
import com.del.app.service.serviceImpl.utils.async.PortfolioUploadAsyncUtils;
import com.del.app.service.serviceImpl.utils.async.SendPaymentDataInQueue;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.transaction.Transactional;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.PaginationConstants.*;
import static com.del.app.constants.PaginationConstants.CHEQUE_OR_REFERENCE_NUMBER;
import static com.del.app.constants.PaginationConstants.CREATION_DATE;
import static com.del.app.constants.PaginationConstants.DEPOSIT_AMOUNT;
import static com.del.app.constants.PaginationConstants.FILE_NAME;
import static com.del.app.constants.PaginationConstants.NARRATION;
import static com.del.app.constants.PaginationConstants.VALUE_DATE;
import static com.del.app.utils.ExcelUtils.countRowsWithData;


@Service
public class PaymentServiceImpl extends PaymentServiceUtils implements IPaymentService{

    private static final Logger logger = LogManager.getLogger(PaymentServiceImpl.class);

    @Autowired
    JMSProducer producer;

    @Autowired
    PaymentDetailsRepository paymentDetailsRepository;

    @Autowired
    MasterExcelTemplateRepository masterExcelTemplateRepository;

    @Autowired
    MasterPortfolioRepository masterPortfolioRepository;

    @Autowired
    PaymentAccountStatementRepository paymentAccountStatementRepository;

    @Autowired
    PaymentAccountStatementErrorRepository paymentAccountStatementErrorRepository;

    @Autowired
    PaymentGatewayRepository paymentGatewayRepository;

    @Autowired
    PaymentGatewayErrorRepository paymentGatewayErrorRepository;

    @Autowired
    PaymentOriginalLenderSettlementRepository paymentOriginalLenderSettlementRepository;

    @Autowired
    PaymentOriginalLenderSettlementErrorRepository paymentOriginalLenderSettlementErrorRepository;

    @Autowired
    PaymentDirectTransferErrorRepository paymentDirectTransferErrorRepository;

    @Autowired
    PortLoanDetailsInfoRepository portLoanDetailsInfoRepository;

    @Autowired
    PortLoanDetailsRepository portLoanDetailsRepository;

    @Autowired
    PortfolioUploadAsyncUtils portfolioUploadAsyncUtils;

    @Autowired
    PaymentHistoryRepository paymentHistoryRepository;

    @Autowired
    ReportsServiceUtils reportsServiceUtils;

    @Autowired
    SuspenseEntryHistoryRepository suspenseEntryHistoryRepository;

    @Autowired
    UserServiceUtils userServiceUtils;

    @Autowired
    DocumentPath documentPath;

    @Autowired
    BankRepository bankRepository;

    @Autowired
    private UploadDocumentServiceUtils uploadDocumentServiceUtils;

    @Autowired
    private PaymentAccountStatementManualRepository paymentAccountStatementManualRepository;

    @Autowired
    private PaymentAccountStatementLoanRepository paymentAccountStatementLoanRepository;

    @Override
    @Transactional
    public UploadPaymentTemplateResponse uploadPaymentTemplate(MultipartFile file, Long templateId,String originalLender,String bankName, TokenResponse tokenResponse) throws IOException {
        logger.info("PaymentServiceImpl - Inside uploadPaymentTemplate method");
        SimpleDateFormat dateFormat = new SimpleDateFormat(EXCEL_FILE_DATE_FORMAT);
        String formattedDate = dateFormat.format(new Date());
        String fileName = file.getOriginalFilename().replace(KEY_EXCEL_FILE_EXTENSION, "-" + formattedDate + KEY_EXCEL_FILE_EXTENSION);
        PaymentDetails paymentDetails;
        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        if (sheet == null || sheet.getLastRowNum() == 0)
            throw new InvalidException(ERROR_INVALID_INPUT_FILE);

        Bank bank = bankRepository.findByBankName(bankName);
        if(bank == null) throw new InvalidException(ERROR_INVALID_BANK_NAME);
        if(!bank.getIsActive()) throw new InvalidException(ERROR_BANK_IS_NOT_ACTIVE);

        if (!masterExcelTemplateRepository.existsById(templateId))
            throw new NotFoundException(ERROR_PAYMENT_TEMPLATE_NOT_FOUND);
        if (templateId == (TemplateType.PAYMENT_ACCOUNT_STATEMENT.value())) {
           if( tokenResponse.getRoleId() == RoleType.AdminFinance.value() || tokenResponse.getRoleId() == RoleType.SuperAdmin.value()){
               if(!Files.exists(Paths.get(documentPath.getAccountStatementUploadDocs())))
                   throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

               paymentDetails = createPaymentDetails(fileName,file,documentPath.getAccountStatementUploadDocs(), (long) countRowsWithData(sheet), templateId,null,bank.getId());
               producer.uploadAccountStatementRecord(new SendPaymentDataInQueue(paymentDetails.getId(), templateId,null, tokenResponse, bank.getId()));
               producer.addNotification(new NotificationRequest(tokenResponse.getUserId(),tokenResponse.getUsername(),tokenResponse.getAuthority(), NotificationCategory.PAYMENT_FILE_UPLOADED_NOTIFICATION,TemplateType.PAYMENT_ACCOUNT_STATEMENT));
               return new UploadPaymentTemplateResponse(paymentDetails.getId());
           }else
               throw  new InvalidException(ERROR_ROLE_TYPE_NOT_ALLOWED_FOR_BANK_STATEMENT_UPLOAD);

        } else if (templateId == (TemplateType.PAYMENT_GATEWAY.value())) {
            if(tokenResponse.getRoleId() == RoleType.AdminFinance.value() ){
                throw  new InvalidException(ERROR_ROLE_TYPE_NOT_ALLOWED);
            }
            if(!Files.exists(Paths.get(documentPath.getPaymentGatewayUploadDocs())))
                throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

            paymentDetails = createPaymentDetails(fileName,file,documentPath.getPaymentGatewayUploadDocs(), (long) countRowsWithData(sheet), templateId,null,null);
            producer.uploadPaymentGatewayRecord(new SendPaymentDataInQueue(paymentDetails.getId(), templateId, tokenResponse));
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(),tokenResponse.getUsername(),tokenResponse.getAuthority(), NotificationCategory.PAYMENT_FILE_UPLOADED_NOTIFICATION,TemplateType.PAYMENT_GATEWAY));
            return new UploadPaymentTemplateResponse(paymentDetails.getId());
        } else if (templateId == (TemplateType.PAYMENT_ORIGINAL_LENDER_SETTLEMENT.value())) {
            if(tokenResponse.getRoleId() == RoleType.AdminFinance.value()){
                throw  new InvalidException(ERROR_ROLE_TYPE_NOT_ALLOWED);
            }

            if(!Files.exists(Paths.get(documentPath.getPaymentOriginalLenderUploadDocs())))
                throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

            if (!Files.exists(Paths.get(documentPath.getPaymentOriginalLenderUploadDocs() + originalLender))) {
                File newFolder = new File(documentPath.getPaymentOriginalLenderUploadDocs() + originalLender);
                newFolder.mkdir();
            }
            String filePath = documentPath.getPaymentOriginalLenderUploadDocs() + originalLender + "/";

            if (Boolean.FALSE.equals(masterPortfolioRepository.existsByPortfolioName(originalLender)))
                throw new NotFoundException(ERROR_MASTER_PORTFOLIO_NOT_FOUND);
            paymentDetails = createPaymentDetails(fileName,file,filePath, (long) countRowsWithData(sheet), templateId,originalLender,null);
            producer.uploadOriginalLenderSettlementRecord(new SendPaymentDataInQueue(paymentDetails.getId(), templateId, originalLender, tokenResponse,null));
            producer.addNotification(new NotificationRequest(tokenResponse.getUserId(),tokenResponse.getUsername(),tokenResponse.getAuthority(), NotificationCategory.PAYMENT_FILE_UPLOADED_NOTIFICATION,TemplateType.PAYMENT_ORIGINAL_LENDER_SETTLEMENT));
            return new UploadPaymentTemplateResponse(paymentDetails.getId());
        } else
            throw new InvalidException(ERROR_PAYMENT_TEMPLATE_NOT_FOUND);
    }

    @Override
    public Page<PaymentUploadStatusResponse> getPaymentUploadStatus(Pageable pageable, PaymentUploadStatusRequest paymentUploadStatusRequest,TokenResponse tokenResponse){
        logger.info("PaymentServiceImpl - Inside getPaymentUploadStatus method");
        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(),null,Boolean.TRUE);
        Set<String> userIdSetString = userIdSet.stream()
                .map(String::valueOf) // Convert Long to String
                .collect(Collectors.toSet());
        Specification<PaymentDetails> specification = new FilterBuilder<PaymentDetails>()
                .in("portfolioName", paymentUploadStatusRequest == null ? null : paymentUploadStatusRequest.getPortfolioNames() == null ? null : paymentUploadStatusRequest.getPortfolioNames().isEmpty() ? null : paymentUploadStatusRequest.getPortfolioNames())
                .in("jobStatus", paymentUploadStatusRequest == null ? null : paymentUploadStatusRequest.getJobStatusList() == null ? null : paymentUploadStatusRequest.getJobStatusList().isEmpty() ? null : paymentUploadStatusRequest.getJobStatusList())
                .in("templateId", paymentUploadStatusRequest == null ? null : paymentUploadStatusRequest.getTemplateTypes() == null ? null : paymentUploadStatusRequest.getTemplateTypes().isEmpty() ? null : paymentUploadStatusRequest.getTemplateTypes().stream().map(templateType -> templateType.value()).collect(Collectors.toList()))
                .greaterThanOrEqualTo(CREATION_DATE,  paymentUploadStatusRequest == null ? null : paymentUploadStatusRequest.getFromDate())
                .lessThanOrEqualTo(CREATION_DATE, paymentUploadStatusRequest == null ? null : paymentUploadStatusRequest.getToDate())
                .like(FILE_NAME,paymentUploadStatusRequest == null? null : paymentUploadStatusRequest.getFileName())
                .in("createdBy",userIdSetString)
                .build();

        Page<PaymentDetails> page = paymentDetailsRepository.findAll(specification, pageable);
       return  page.map(paymentDetails -> new PaymentUploadStatusResponse(paymentDetails.getId(), paymentDetails.getPortfolioName(), paymentDetails.getFileName(), paymentDetails.getTotalAccounts(), paymentDetails.getNoOfSuccessRecords(), paymentDetails.getNoOfErrorAccounts(), paymentDetails.getNoOfDuplicateAccounts(), paymentDetails.getNoOfSuspenseRecords(), paymentDetails.getJobStatus(), paymentDetails.getCreationDate(), paymentDetails.getTemplateId()));
    }
    @Override
    public Page<PaymentAccountStatement> fetchAccountStatementSuccessRecords(Long templateId, Long paymentDetailsId, Pageable pageable){
        logger.info("PaymentServiceImpl - Inside fetchAccountStatementSuccessRecords method");
        if(templateId != TemplateType.PAYMENT_ACCOUNT_STATEMENT.value())
            throw new InvalidException(ERROR_INVALID_TEMPLATE_ID);
        return paymentAccountStatementRepository.findAllByPaymentDetailsId(paymentDetailsId, pageable);
    }

    @Override
    public Page<PaymentAccountStatementErrorDTO> fetchAccountStatementErrorRecords(Long templateId, Long paymentDetailsId, UploadErrorType uploadErrorType, Pageable pageable){
        logger.info("PaymentServiceImpl - Inside fetchAccountStatementErrorRecords method");
        if(templateId != TemplateType.PAYMENT_ACCOUNT_STATEMENT.value())
            throw new InvalidException(ERROR_INVALID_TEMPLATE_ID);
        Specification<PaymentAccountStatementError> specification = new FilterBuilder<PaymentAccountStatementError>()
                .equals("paymentDetailsId", paymentDetailsId)
                .equals("uploadErrorType", uploadErrorType)
                .build();
        Page<PaymentAccountStatementError> page = paymentAccountStatementErrorRepository.findAll(specification, pageable);
        return page.map(PaymentAccountStatementError::getPaymentAccountStatementErrorDTO);
    }

    @Override
    public Page<PaymentGatewayDTO> fetchGatewaySuccessRecords(Long templateId, Long paymentDetailsId, Pageable pageable){
        logger.info("PaymentServiceImpl - Inside fetchGatewaySuccessRecords method");
        if(templateId != TemplateType.PAYMENT_GATEWAY.value())
            throw new InvalidException(ERROR_INVALID_TEMPLATE_ID);
        Specification<PaymentGateway> specification = new FilterBuilder<PaymentGateway>()
                .equals("paymentDetailsId", paymentDetailsId)
                .build();
        Page<PaymentGateway> page = paymentGatewayRepository.findAll(specification, pageable);
        return page.map(PaymentGateway::getPaymentGatewayDTO);
    }

    @Override
    public Page<PaymentGatewayErrorDTO> fetchGatewayErrorRecords(Long templateId, Long paymentDetailsId, UploadErrorType uploadErrorType, Pageable pageable){
        logger.info("PaymentServiceImpl - Inside fetchPaymentGatewayErrorRecords method");
        if(templateId != TemplateType.PAYMENT_GATEWAY.value())
            throw new InvalidException(ERROR_INVALID_TEMPLATE_ID);
        Specification<PaymentGatewayError> specification = new FilterBuilder<PaymentGatewayError>()
                .equals("paymentDetailsId", paymentDetailsId)
                .equals("uploadErrorType", uploadErrorType)
                .build();
        Page<PaymentGatewayError> page = paymentGatewayErrorRepository.findAll(specification, pageable);
        return page.map(PaymentGatewayError::getPaymentGatewayErrorDTO);
    }

    @Override
    public Page<PaymentOriginalLenderSettlementDTO> fetchOriginalLenderSettlementSuccessRecords(Long templateId, Long paymentDetailsId, Pageable pageable){
        logger.info("PaymentServiceImpl - Inside fetchOriginalLenderSettlementSuccessRecords method");
        if(templateId != TemplateType.PAYMENT_ORIGINAL_LENDER_SETTLEMENT.value())
            throw new InvalidException(ERROR_INVALID_TEMPLATE_ID);
        Specification<PaymentOriginalLenderSettlement> specification = new FilterBuilder<PaymentOriginalLenderSettlement>()
                .equals("paymentDetailsId", paymentDetailsId)
                .build();
        Page<PaymentOriginalLenderSettlement> page = paymentOriginalLenderSettlementRepository.findAll(specification, pageable);
        return page.map(PaymentOriginalLenderSettlement::getPaymentOriginalLenderSettlementDTO);
    }

    @Override
    public Page<PaymentOriginalLenderSettlementErrorDTO> fetchOriginalLenderSettlementErrorRecords(Long templateId, Long paymentDetailsId, UploadErrorType uploadErrorType, Pageable pageable){
        logger.info("PaymentServiceImpl - Inside fetchOriginalLenderSettlementErrorRecords method");
        if(templateId != TemplateType.PAYMENT_ORIGINAL_LENDER_SETTLEMENT.value())
            throw new InvalidException(ERROR_INVALID_TEMPLATE_ID);
        Specification<PaymentOriginalLenderSettlementError> specification = new FilterBuilder<PaymentOriginalLenderSettlementError>()
                .equals("paymentDetailsId", paymentDetailsId)
                .equals("uploadErrorType", uploadErrorType)
                .build();
        Page<PaymentOriginalLenderSettlementError> page = paymentOriginalLenderSettlementErrorRepository.findAll(specification, pageable);
        return page.map(PaymentOriginalLenderSettlementError::getPaymentOriginalLenderSettlementErrorDTO);
    }



    @Override
    public Page<PaymentDirectTransferErrorDTO> fetchDirectTransferErrorRecords(Long templateId, Long paymentDetailsId, UploadErrorType uploadErrorType, Pageable pageable){
        logger.info("PaymentServiceImpl - Inside fetchDirectTransferErrorRecords method");
        if(templateId != TemplateType.PAYMENT_DIRECT_TRANSFER.value())
            throw new InvalidException(ERROR_INVALID_TEMPLATE_ID);
        Specification<PaymentDirectTransferError> specification = new FilterBuilder<PaymentDirectTransferError>()
                .equals("paymentDetailsId", paymentDetailsId)
                .equals("uploadErrorType", uploadErrorType)
                .build();
        Page<PaymentDirectTransferError> page = paymentDirectTransferErrorRepository.findAll(specification, pageable);
        return page.map(PaymentDirectTransferError::getPaymentDirectTransferErrorDTO);
    }

    @Override
    public Page<PaymentAccountStatementDTO> fetchBankStatementSuspenseEntries(String paymentReferenceId, String amountPaid, String narration, Date fromDate, Date toDate, PaymentStatus paymentStatus, Pageable pageable) {
        logger.info("PaymentServiceImpl - Inside fetchBankStatementSuspenseEntries method");

        Specification<PaymentAccountStatement> specification = new FilterBuilder<PaymentAccountStatement>()
                .greaterThanOrEqualTo(VALUE_DATE, fromDate)
                .lessThanOrEqualTo(VALUE_DATE, toDate)
                .equals(CHEQUE_OR_REFERENCE_NUMBER, paymentReferenceId)
                .equals(DEPOSIT_AMOUNT, amountPaid)
                .like(NARRATION, narration)
                .equals(PAYMENT_STATUS, paymentStatus)
                .build();

        Page<PaymentAccountStatement> bankStatementSuspenseEntriesPage =
                paymentAccountStatementRepository.findAll(specification, pageable);

        return bankStatementSuspenseEntriesPage.map(PaymentAccountStatement::getPaymentAccountStatementDTO);
    }

    @Override
    public ManagePaymentResponse fetchTotalAmountPaidByPaymentType(String paymentReferenceId, String amountPaid, String narration, Date fromDate, Date toDate, PaymentStatus paymentStatus, Pageable pageable) {
        logger.info("PaymentServiceImpl - Inside fetchTotalAmountPaidByPaymentType method");
        ManagePaymentResponse managePaymentResponse = new ManagePaymentResponse();
        Page<PaymentAccountStatementDTO> paymentAccountStatementPage=  fetchBankStatementSuspenseEntries(paymentReferenceId,amountPaid,narration,fromDate,toDate,paymentStatus,pageable);
       List<PaymentAccountStatementDTO>  paymentAccountStatementDTOList =  paymentAccountStatementPage.getContent();
       managePaymentResponse.setTotalAmountPaid(paymentAccountStatementDTOList.stream().map(PaymentAccountStatementDTO::getDepositAmount).reduce(BigDecimal.ZERO,BigDecimal::add));
        return managePaymentResponse;
    }

    @Override
    public void markAsOtherExpense(OtherExpenseRequest otherExpenseRequest) {
        logger.info("ReportsServiceImpl - Inside markAsOtherExpense method");
        PaymentAccountStatement paymentAccountStatement = paymentAccountStatementRepository.findByChequeOrReferenceNumber(otherExpenseRequest.getChequeOrReferenceNumber()).get();

        SuspenseEntryHistory suspenseEntryHistory = new SuspenseEntryHistory();
        suspenseEntryHistory.setAmountPaid(paymentAccountStatement.getDepositAmount());
        suspenseEntryHistory.setUpdatedBy(paymentAccountStatement.getCreatedBy());
        suspenseEntryHistory.setPaymentDate(paymentAccountStatement.getDate());
        suspenseEntryHistory.setPaymentReferenceId(paymentAccountStatement.getChequeOrReferenceNumber());
        suspenseEntryHistoryRepository.save(suspenseEntryHistory);

        paymentAccountStatement.setCredit(otherExpenseRequest.getCredit());
        paymentAccountStatement.setDebit(otherExpenseRequest.getDebit());
        paymentAccountStatement.setRemark(otherExpenseRequest.getRemark());
        paymentAccountStatement.setPaymentStatus(PaymentStatus.LEDGER_TRANSFER);
        paymentAccountStatementRepository.save(paymentAccountStatement);
    }

    @Override
    public void confirmSuspenseEntry(ConfirmSuspenseEntryRequest confirmSuspenseEntryRequest, TokenResponse tokenResponse) {
        logger.info("ReportsServiceImpl - Inside confirmSuspenseEntry method");

        Optional<PaymentAccountStatement> paymentAccountStatementOptional = paymentAccountStatementRepository.findByChequeOrReferenceNumberAndIsReconcile(confirmSuspenseEntryRequest.getPaymentReferenceId(),Boolean.FALSE);
        if (paymentAccountStatementOptional.isEmpty())
            throw new NotFoundException(ERROR_ACCOUNT_STATEMENT_NOT_FOUND);

        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByLenderIdAndPortfolioNameAndPortfolioNumber(confirmSuspenseEntryRequest.getLenderId(), confirmSuspenseEntryRequest.getOriginalLender(), confirmSuspenseEntryRequest.getPortfolioNumber());
        if (portLoanDetails == null)
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND);

        PaymentAccountStatement paymentAccountStatement = paymentAccountStatementOptional.get();
        List<PaymentRequest> paymentRequestList = new ArrayList<>();
        paymentRequestList.add(new PaymentRequest(confirmSuspenseEntryRequest.getOriginalLender(),confirmSuspenseEntryRequest.getLenderId(),confirmSuspenseEntryRequest.getAmount(),confirmSuspenseEntryRequest.getPaymentReferenceId(),paymentAccountStatement.getValueDate(), (long) TemplateType.PAYMENT_ACCOUNT_STATEMENT.value(),null,PaymentType.MANUAL,null));
        Map<String, BigDecimal>  utrAmountMap = new HashMap<>();
        utrAmountMap.put(confirmSuspenseEntryRequest.getPaymentReferenceId(),confirmSuspenseEntryRequest.getAmount());
        if (Boolean.FALSE.equals(reconcilePayment(paymentRequestList,utrAmountMap,PaymentStatus.MANUAL_MATCH)))
            throw new NotFoundException(ERROR_ACCOUNT_STATEMENT_NOT_FOUND);
        reportsServiceUtils.updateDataInPaymentScheduleDetails();
    }

    @Override
    public Page<PaymentHistoryDTO> fetchPaymentHistoryByPortfolioNameNumberAndDate(FetchPaymentHistoryRequest fetchPaymentHistoryRequest,Pageable pageable,TokenResponse tokenResponse) throws ParseException {
        logger.info("PaymentServiceImpl - Inside fetchPaymentHistoryByPortfolioNameNumberAndDate method");

        List<Long> portLoanDetailsIdList = portLoanDetailsRepository.findIdByPortfolioNameAndPortfolioNumber(fetchPaymentHistoryRequest.getPortfolioName(),fetchPaymentHistoryRequest.getPortfolioNumber());

        Date fromDate = fetchPaymentHistoryRequest.getFromDate();
        Date toDate = fetchPaymentHistoryRequest.getToDate();

        if(fetchPaymentHistoryRequest.getPortfolioName() == null && fetchPaymentHistoryRequest.getPortfolioNumber() != null)
            throw new InvalidException(ERROR_INVALID_LENDER_NAME);
        if(fetchPaymentHistoryRequest.getRangeType() == null && fetchPaymentHistoryRequest.getFromDate() == null && fetchPaymentHistoryRequest.getToDate() != null)
            throw new InvalidException(ERROR_INVALID_FROM_DATE);
        if(fetchPaymentHistoryRequest.getRangeType() != null && fetchPaymentHistoryRequest.getFromDate() == null)
            throw new InvalidException(ERROR_INVALID_FROM_DATE);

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

        if(fetchPaymentHistoryRequest.getRangeType() != null){
            toDate = CommonUtils.calculateEndDate(fromDate,fetchPaymentHistoryRequest.getRangeType());
            if(Boolean.FALSE.equals(CommonUtils.calculateEndDate(fromDate, toDate, fetchPaymentHistoryRequest.getRangeType())))
                throw new InvalidException(ERROR_INVALID_DATE_RANGE);
        }

        Specification<PaymentHistory> specification = new FilterBuilder<PaymentHistory>()
                .in("portLoanDetailsId", portLoanDetailsIdList)
                .greaterThanOrEqualTo("dateOfPayment", fromDate)
                .lessThanOrEqualTo("dateOfPayment", toDate)
                .build();
        Page<PaymentHistory> page = paymentHistoryRepository.findAll(specification, pageable);

        return page.map(PaymentHistory::getPaymentHistoryDTO);
    }

    @Override
    public List<PaymentHistory> fetchPaymentHistory(String delLoanId) {
        logger.info("PaymentServiceImpl - Inside fetchPaymentHistory method");
        Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId);
        if(optionalPortLoanDetails.isPresent()){
            return paymentHistoryRepository.findAllPaymentHistory(optionalPortLoanDetails.get().getId());
        }else {
            throw new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND_WITH_DEL_LOAN_ID);
        }
    }

    @Override
    public void addNewBank(AddNewBankRequest addNewBankRequest) {
        logger.info("PaymentServiceImpl - Inside addNewBank method");

        if (bankRepository.existsByBankName(addNewBankRequest.getBankName()))
            throw new AlreadyExistsException(ERROR_BANK_WITH_SAME_NAME_ALREADY_EXISTS);
        bankRepository.save(new Bank(addNewBankRequest.getBankName()));
    }

    @Override
    public List<BankResponse> fetchAllBanks() {
        logger.info("PaymentServiceImpl - Inside fetchAllBanks method");
        return bankRepository.findAllByIsActive(Boolean.TRUE).stream().map(bank -> new BankResponse(bank.getId(),bank.getBankName())).collect(Collectors.toList());
    }

    @Override
    public Object createManualMatchRequest(ManualMatchRequest manualMatchRequest, TokenResponse tokenResponse) {
        logger.info("PaymentServiceImpl - Inside fetchPaymentHistory method");

        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findById(1L).get();
        List<LoanAttachment> attachmentList = new ArrayList<>();
        if (manualMatchRequest.getFiles() == null)
            throw new NotFoundException(ERROR_MISSING_FILE);

        for (MultipartFile file : manualMatchRequest.getFiles()) {
            if (file.isEmpty())
                throw new NotFoundException(ERROR_MISSING_FILE);

            if (!Files.exists(Paths.get(documentPath.getLoanDocs())))
                throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

            if (!Files.exists(Paths.get(documentPath.getLoanDocs() + portLoanDetails.getPortfolioName()))) {
                File newFolder = new File(documentPath.getLoanDocs() + portLoanDetails.getPortfolioName());
                newFolder.mkdir();
            }
            if (!Files.exists(Paths.get(documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber()))) {
                File newFolder = new File(documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber());
                newFolder.mkdir();
            }

            String filePath = uploadDocumentServiceUtils.uploadDocuments(file, documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/", portLoanDetails.getDelLoanId());
            String[] parts = filePath.split("/");
            String fileName = parts[parts.length - 1];
            attachmentList.add(new LoanAttachment(filePath, fileName, portLoanDetails.getId(), LoanAttachmentType.DIRECT_TRANSFER));
        }

        return null;
    }

    @Override
    public PaymentLoanAccountResponse fetchPaymentLoanAccount(String delLoanId) {
        logger.info("PaymentServiceImpl - Inside fetchPaymentLoanAccount method");

        Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId);
        if (optionalPortLoanDetails.isEmpty()) throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND);
        PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();

        PortLoanDetailsInfo portLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()))
                .orElseThrow(() -> new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND));

        return new PaymentLoanAccountResponse(portLoanDetailsInfo.getBorrowersName(), portLoanDetails.getPrincipalOutstanding(), portLoanDetails.getAmountOutstandingOnDate(), portLoanDetails.getInitialLoanAmount(),
                portLoanDetails.getLoanStatus(), portLoanDetails.getAmountCollected());
    }

    @Override
    public PaymentAccountStatementLoanDTO addPaymentAccountStatementLoan(PaymentAccountStatementLoanRequest paymentAccountStatementLoanRequest) {
        logger.info("PaymentServiceImpl - Inside addPaymentAccountStatementLoan method");
        return paymentAccountStatementLoanRepository.save(new PaymentAccountStatementLoan(paymentAccountStatementLoanRequest.getDelLoanId(),
                paymentAccountStatementLoanRequest.getAmount())).getPaymentAccountStatementLoanDTO();
    }

    @Override
    public void deletePaymentAccountStatementLoanById(String id) {
        logger.info("PaymentServiceImpl - Inside deletePaymentAccountStatementLoanById method");

        if (paymentAccountStatementLoanRepository.existsById(id)) paymentAccountStatementLoanRepository.deleteById(id);
        else throw new NotFoundException(ERROR_PAYMENT_ACCOUNT_STATEMENT_LOAN_NOT_FOUND);
    }
}
