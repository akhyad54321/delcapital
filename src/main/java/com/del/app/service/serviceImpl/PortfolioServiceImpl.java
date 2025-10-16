package com.del.app.service.serviceImpl;

import com.del.app.dto.*;
import com.del.app.entity.*;
import com.del.app.enums.*;
import com.del.app.exception.*;
import com.del.app.filters.FilterBuilder;
import com.del.app.properties.DocumentPath;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.*;
import com.del.app.request.*;
import com.del.app.response.*;
import com.del.app.service.IPortfolioService;
import com.del.app.service.ITaskRequestService;
import com.del.app.service.serviceImpl.specification.PortfolioSpecification;
import com.del.app.service.serviceImpl.utils.PaymentServiceUtils;
import com.del.app.service.serviceImpl.utils.PortfolioServiceUtils;
import com.del.app.service.serviceImpl.utils.UploadDocumentServiceUtils;
import com.del.app.service.serviceImpl.utils.UserServiceUtils;
import com.del.app.service.serviceImpl.utils.async.AssignAllPortLoansInQueue;
import com.del.app.service.serviceImpl.utils.async.PortfolioUploadAsyncUtils;
import com.del.app.service.serviceImpl.utils.async.SendFileLinkUploadDataInQueue;
import com.del.app.service.serviceImpl.utils.async.SendPortfolioDataInQueue;
import com.del.app.service.servicemapper.IOriginalLenderMapper;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.ConstantsUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.transaction.Transactional;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.del.app.constants.ActivityMsgConstants.*;
import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.PaginationConstants.PORTFOLIO_NUMBER;
import static com.del.app.utils.CommonUtils.getApprovalStatusType;
import static com.del.app.utils.ConstantsUtils.*;


@Service
public class PortfolioServiceImpl extends PortfolioServiceUtils implements IPortfolioService {
    private static final Logger logger = LogManager.getLogger(PortfolioServiceImpl.class);

    @Autowired
    MasterPortfolioRepository masterPortfolioRepository;
    @Autowired
    PortfolioDetailsRepository portfolioDetailsRepository;
    @Autowired
    MasterExcelTemplateRepository masterExcelTemplateRepository;
    @Autowired
    PortLoanErrorRepository portLoanErrorRepository;
    @Autowired
    MasterExcelHeadersTemplateRepository masterExcelHeadersTemplateRepository;
    @Autowired
    JMSProducer producer;
    @Autowired
    PortLoanDetailsRepository portLoanDetailsRepository;
    @Autowired
    PortJobDetailsRepository portJobDetailsRepository;
    @Autowired
    UserRolesRepository userRolesRepository;
    @Autowired
    PortLoanAssigneeRepository portLoanAssigneeRepository;
    @Autowired
    PortLoanAssigneeHistoryRepository portLoanAssigneeHistoryRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    PortLoanDetailsInfoRepository portLoanDetailsInfoRepository;
    @Autowired
    IntermediaryRepository intermediaryRepository;
    @Autowired
    PaymentServiceUtils paymentServiceUtils;
    @Autowired
    AlternateLenderRepository alternateLenderRepository;
    @Autowired
    PortfolioApprovalRepository portfolioApprovalRepository;

    @Autowired
    DocumentPath documentPath;
    @Autowired
    PortSuccessLoansRepository portSuccessLoansRepository;
    @Autowired
    PortLoanDocDetailsRepository portLoanDocDetailsRepository;
    @Autowired
    private UploadDocumentServiceUtils uploadDocumentServiceUtils;
    @Autowired
    AttachmentRepository attachmentRepository;
    @Autowired
    UserServiceUtils userServiceUtils;

    @Autowired
    PortLoanEscalationHistoryRepository portLoanEscalationHistoryRepository;

    @Autowired
    PortLoanEscalationRepository portLoanEscalationRepository;

    @Autowired
    PortLoanAdditionalDetailsRepository portLoanAdditionalDetailsRepository;

    @Autowired
    private PortLoanDocDetailsErrorRepository portLoanDocDetailsErrorRepository;

    @Autowired
    private PortfolioUploadAsyncUtils portfolioUploadAsyncUtils;

    @Autowired
    PortLoanAssigneeJobDetailsRepository portLoanAssigneeJobDetailsRepository;

    @Autowired
    private LoanAttachmentRepository loanAttachmentRepository;

    @Autowired
    private PortLoanKycDetailsRepository portLoanKycDetailsRepository;

    @Autowired
    private TaskRequestRepository taskRequestRepository;

    @Override
    public MasterPortfolioDTO addMasterPortfolio(AddMasterPortfolioRequest addMasterPortfolioRequest, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside addMasterPortfolio method");

        Date currentDate = new Date();
        Date cutOffDate = addMasterPortfolioRequest.getCutOffDate();
        Date executionDate = addMasterPortfolioRequest.getExecutionDate();

        if (cutOffDate != null && !isSameDay(cutOffDate, currentDate) && cutOffDate.before(currentDate))
            throw new BadRequestException(ERROR_FUTURE_EXECUTION_DATE);

        if (executionDate != null && !isSameDay(executionDate, currentDate) && !executionDate.after(cutOffDate))
            throw new BadRequestException(ERROR_FUTURE_CUT_OFF_DATE);

        Integer maxPortIntermediaryNo = masterPortfolioRepository.findMaxPortIntermediaryNoByPortfolioNameAndIntermediaryCode(addMasterPortfolioRequest.getPortfolioName(), addMasterPortfolioRequest.getIntermediaryCode());
        String portIntermediaryNo = String.format(NUMBER_FORMATTER, maxPortIntermediaryNo != null ? maxPortIntermediaryNo + 1 : 1);
        Integer maxPortfolioNumber = masterPortfolioRepository.findMaxPortfolioNumberByPortfolioName(addMasterPortfolioRequest.getPortfolioName());
        String portfolioNumber = String.format(NUMBER_FORMATTER, maxPortfolioNumber != null ? maxPortfolioNumber + 1 : 1);
        Integer maxLenderCode = masterPortfolioRepository.findMaxLenderCode();
        maxLenderCode = (maxLenderCode != null ? maxLenderCode + 1 : 0);
        String lenderCode = String.format(NUMBER_FORMATTER, maxLenderCode);
        if (!addMasterPortfolioRequest.isExisting()) {
            if (Boolean.TRUE.equals(masterPortfolioRepository.existsByPortfolioName(addMasterPortfolioRequest.getPortfolioName())))
                throw new AlreadyExistsException(ERROR_PORTFOLIO_NAME_ALREADY_EXISTS);
            if (!addMasterPortfolioRequest.getLenderCode().equals(lenderCode))
                throw new InvalidException(ERROR_INVALID_LENDER_CODE);
            if (maxLenderCode > MAX_LIMIT)
                throw new BadRequestException(ERROR_LENDER_CODE_LIMIT);
            if (!portfolioNumber.equals(addMasterPortfolioRequest.getPortfolioNumber()))
                throw new BadRequestException(ERROR_PORTFOLIO_NUMBER_INVALID);
        } else {
            if (Boolean.FALSE.equals(masterPortfolioRepository.existsByPortfolioName(addMasterPortfolioRequest.getPortfolioName())))
                throw new BadRequestException(ERROR_PORTFOLIO_NAME_NOT_EXISTS);
            if (!masterPortfolioRepository.existsByPortfolioNameAndLenderCode(addMasterPortfolioRequest.getPortfolioName(), addMasterPortfolioRequest.getLenderCode()))
                throw new InvalidException(ERROR_INVALID_LENDER_CODE);
            if (!portfolioNumber.equals(addMasterPortfolioRequest.getPortfolioNumber()))
                throw new BadRequestException(ERROR_PORTFOLIO_NUMBER_INVALID);
            if (masterPortfolioRepository.existsByPortfolioNumberAndPortfolioName(addMasterPortfolioRequest.getPortfolioNumber(), addMasterPortfolioRequest.getPortfolioName()))
                throw new AlreadyExistsException(ERROR_PORTFOLIO_NAME_NUMBER_ALREADY_EXISTS);
            if (Boolean.TRUE.equals(masterPortfolioRepository.existsByPortfolioNameAndLenderCodeAndIntermediaryCodeAndPortfolioNumber(addMasterPortfolioRequest.getPortfolioName(), addMasterPortfolioRequest.getLenderCode(),
                    addMasterPortfolioRequest.getIntermediaryCode(), addMasterPortfolioRequest.getPortfolioNumber())))
                throw new AlreadyExistsException(ERROR_PORTFOLIO_NAME_AND_UNIQUE_ID_ALREADY_EXISTS);
        }

        for (AlternateLenderDTO alternateLenderDTO : addMasterPortfolioRequest.getAlternateLenderDTOList()) {
            if (Objects.isNull(alternateLenderDTO.getId()))  {
                if (alternateLenderDTO.getAlternateName() == null || alternateLenderDTO.getAlternateName().isEmpty() || alternateLenderDTO.getAlternateName().isBlank())
                    throw new InvalidException(ERROR_INVALID_ALTERNATE_NAME);

                if (addMasterPortfolioRequest.getPortfolioName().equalsIgnoreCase(alternateLenderDTO.getAlternateName()))
                    throw new InvalidException(ERROR_SAME_ALTERNATE_NAME);

                if (Boolean.TRUE.equals(alternateLenderRepository.existsByAlternateNameAndIsDeleted(alternateLenderDTO.getAlternateName(), Boolean.TRUE))) {
                    Optional<AlternateLender> alternateLenderOptional = alternateLenderRepository.findByAlternateName(alternateLenderDTO.getAlternateName());
                    if(alternateLenderOptional.isPresent()){
                        AlternateLender alternateLender = alternateLenderOptional.get();
                        alternateLender.setIsDeleted(Boolean.FALSE);
                        alternateLender.setLenderCode(addMasterPortfolioRequest.getLenderCode());
                        alternateLenderRepository.save(alternateLender);
                    }
                }

                if (Boolean.TRUE.equals(alternateLenderRepository.existsByAlternateNameAndIsDeleted(alternateLenderDTO.getAlternateName(), Boolean.TRUE)))
                    throw new AlreadyExistsException(ERROR_ALREADY_EXIST_ALTERNATE_LENDER);

                AlternateLender alternateLender = new AlternateLender(alternateLenderDTO.getAlternateName(), addMasterPortfolioRequest.getLenderCode());
                alternateLenderRepository.save(alternateLender);
            }
        }

        MasterPortfolio masterPortfolio = new MasterPortfolio(addMasterPortfolioRequest.getPortfolioName().toUpperCase(), addMasterPortfolioRequest.getLenderCode(), addMasterPortfolioRequest.getIntermediaryCode(),
                portfolioNumber, addMasterPortfolioRequest.getCutOffDate(), addMasterPortfolioRequest.getExecutionDate(), portIntermediaryNo);
        masterPortfolio = masterPortfolioRepository.save(masterPortfolio);

        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_ADD_MASTER_PORTFOLIO, ACTIVITY_COMMENT_ADD_MASTER_PORTFOLIO, tokenResponse,
                String.valueOf(masterPortfolio.getId())));
        return masterPortfolio.getMasterPortfolioDTO();
    }

    @Override
    public MasterPortfolioDTO editMasterPortfolio(long masterPortfolioId, EditMasterPortfolioRequest editMasterPortfolioRequest,TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside editMasterPortfolio method");
        Optional<MasterPortfolio> masterPortfolioOptional = masterPortfolioRepository.findById(masterPortfolioId);

        if (masterPortfolioOptional.isEmpty())
            throw new NotFoundException(ERROR_MASTER_PORTFOLIO_NOT_FOUND);

        MasterPortfolio masterPortfolio = masterPortfolioOptional.get();

        if (Boolean.compare(editMasterPortfolioRequest.isActive(), masterPortfolio.getIsActive()) != 0) {
            portLoanDetailsRepository.updateIsActiveByPortfolioNameAndPortfolioNumber(editMasterPortfolioRequest.isActive(),
                    masterPortfolio.getPortfolioName(), masterPortfolio.getPortfolioNumber());
//            portfolioDetailsRepository.updateIsActiveStatusByPortfolioNameAndPortfolioNumber(editMasterPortfolioRequest.isActive(),
//                    masterPortfolio.getPortfolioName(), masterPortfolio.getPortfolioNumber());
        }

        for (AlternateLenderDTO alternateLenderDTO : editMasterPortfolioRequest.getAlternateLenderDTOList()) {
            if (Objects.isNull(alternateLenderDTO.getId())) {

                if (alternateLenderDTO.getAlternateName() == null || alternateLenderDTO.getAlternateName().isEmpty() || alternateLenderDTO.getAlternateName().isBlank())
                    throw new InvalidException(ERROR_INVALID_ALTERNATE_NAME);

                if (masterPortfolio.getPortfolioName().equalsIgnoreCase(alternateLenderDTO.getAlternateName()))
                    throw new InvalidException(ERROR_SAME_ALTERNATE_NAME);

                if (Boolean.TRUE.equals(alternateLenderRepository.existsByAlternateNameAndIsDeleted(alternateLenderDTO.getAlternateName(),  Boolean.FALSE)))
                    throw new AlreadyExistsException(ERROR_ALREADY_EXIST_ALTERNATE_LENDER);

                if (Boolean.TRUE.equals(alternateLenderRepository.existsByAlternateNameAndIsDeleted(alternateLenderDTO.getAlternateName(), Boolean.TRUE))) {
                    Optional<AlternateLender> alternateLenderOptional = alternateLenderRepository.findByAlternateName(alternateLenderDTO.getAlternateName());
                    if(alternateLenderOptional.isPresent()){
                        AlternateLender alternateLender = alternateLenderOptional.get();
                        alternateLender.setIsDeleted(alternateLenderDTO.getIsDeleted());
                        alternateLender.setLenderCode(masterPortfolio.getLenderCode());
                        alternateLenderRepository.save(alternateLender);
                    }
                } else {
                    AlternateLender alternateLender = new AlternateLender(alternateLenderDTO.getAlternateName(), masterPortfolio.getLenderCode());
                    alternateLenderRepository.save(alternateLender);
                }
            } else {
                AlternateLender alternateLender = alternateLenderRepository.findById(alternateLenderDTO.getId()).get();
                if (alternateLenderDTO.getAlternateName() == null || alternateLenderDTO.getAlternateName().isEmpty() || alternateLenderDTO.getAlternateName().isBlank())
                    throw new InvalidException(ERROR_INVALID_ALTERNATE_NAME);
                if (!alternateLenderDTO.getAlternateName().trim().equals(alternateLender.getAlternateName()) && alternateLender.getIsDeleted() == Boolean.FALSE){
                    alternateLender.setAlternateName(alternateLenderDTO.getAlternateName().trim());
                    alternateLenderRepository.save(alternateLender);
                }

                if (Boolean.TRUE.equals(alternateLenderRepository.existsByAlternateNameAndIsDeleted(alternateLenderDTO.getAlternateName(), Boolean.TRUE))) {
                    Optional<AlternateLender> alternateLenderOptional = alternateLenderRepository.findByAlternateName(alternateLenderDTO.getAlternateName());
                    if(alternateLenderOptional.isPresent()){
                        alternateLenderOptional.get().setIsDeleted(alternateLenderDTO.getIsDeleted());
                        alternateLenderOptional.get().setLenderCode(masterPortfolio.getLenderCode());
                        alternateLenderRepository.save(alternateLenderOptional.get());
                    }
                }

                if (alternateLenderDTO.getIsDeleted() == Boolean.TRUE) {
                    alternateLender.setIsDeleted(Boolean.TRUE);
                    alternateLenderRepository.save(alternateLender);
                }
            }
        }
        masterPortfolio.setCutOffDate(editMasterPortfolioRequest.getCutOffDate());
        masterPortfolio.setExecutionDate(editMasterPortfolioRequest.getExecutionDate());
        masterPortfolio.setIsActive(editMasterPortfolioRequest.isActive());
        masterPortfolioRepository.save(masterPortfolio);
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_EDIT_PORTFOLIO,ACTIVITY_COMMENT_EDIT_MASTER_PORTFOLIO,null,tokenResponse,null));

        return masterPortfolio.getMasterPortfolioDTO();
    }

    @Override
    @Transactional
    public PortfolioUploadResponse uploadPortfolio(PortfolioDetailsRequest portfolioDetailsRequest, MultipartFile file, TokenResponse tokenResponse) throws IOException, ParseException {
        logger.info("PortfolioServiceImpl - Inside uploadPortfolio method");

        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);
        if (sheet == null || sheet.getLastRowNum() == 0)
            throw new NotFoundException(ERROR_INVALID_INPUT_FILE);

        if (!masterExcelTemplateRepository.existsById(portfolioDetailsRequest.getTemplateId()) || portfolioDetailsRequest.getTemplateId() != TemplateType.PORTFOLIO.value())
            throw new NotFoundException(ERROR_PAYMENT_TEMPLATE_NOT_FOUND);

        MasterPortfolio masterPortfolio = masterPortfolioRepository
                .findByPortfolioNameAndPortfolioNumber(portfolioDetailsRequest.getPortfolioName(), portfolioDetailsRequest.getPortfolioNumber())
                .orElseThrow(() -> new NotFoundException(ERROR_MASTER_PORTFOLIO_NOT_FOUND));

        String delUniquePrefix = masterPortfolio.getLenderCode() + "-" + masterPortfolio.getIntermediaryCode() + "-" + masterPortfolio.getPortIntermediaryNo();

        if (!new SimpleDateFormat(DATE_FORMAT).parse(String.valueOf(masterPortfolio.getCutOffDate()))
                .equals(Date.from(LocalDateTime.parse(String.valueOf(portfolioDetailsRequest.getCutOffDate()), DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss zzz yyyy")).atZone(ZoneId.of("Asia/Kolkata")).toInstant())))
            throw new BadRequestException("CutoffDate doesn't exist");

        if (!new SimpleDateFormat(DATE_FORMAT).parse(String.valueOf(masterPortfolio.getExecutionDate()))
                .equals(Date.from(LocalDateTime.parse(String.valueOf(portfolioDetailsRequest.getExecutionDate()), DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss zzz yyyy")).atZone(ZoneId.of("Asia/Kolkata")).toInstant())))
            throw new BadRequestException("ExecutionDate doesn't exist");

        String fileName = file.getOriginalFilename().replace(KEY_EXCEL_FILE_EXTENSION, "-" + portfolioDetailsRequest.getVersion() + "-"
                + DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").format(LocalDateTime.now()) + KEY_EXCEL_FILE_EXTENSION);

        PortfolioDetails portfolioDetails;
        PortJobDetails portJobDetails;

        if(portfolioApprovalRepository.isPendingStatusExistsByPortfolioNameNumber(portfolioDetailsRequest.getPortfolioName(),
                portfolioDetailsRequest.getPortfolioNumber()))
            throw new InvalidException(ERROR_UPLOAD_CANNOT_BE_PROCESSED);

        if (portfolioDetailsRequest.getUploadType() == PortUploadType.New.value()) {
            //NEW VERSION LOGIC
            BigDecimal maxVersion = portfolioDetailsRepository.findMaxActiveVersionByPortfolioNameAndPortfolioNumber(portfolioDetailsRequest.getPortfolioName(), portfolioDetailsRequest.getPortfolioNumber(), Boolean.TRUE);
            BigDecimal version = BigDecimal.valueOf(maxVersion != null ? Math.floor(maxVersion.doubleValue()) + 1D : 1D);

            if (portfolioDetailsRequest.getVersion().compareTo(version) != 0)
                throw new BadRequestException(ERROR_VERSION_INCORRECT);

            portfolioDetails = portfolioDetailsRepository.save(new PortfolioDetails(portfolioDetailsRequest.getPortfolioNumber(), portfolioDetailsRequest.getPortfolioName(), fileName,
                    savePortfolioFile(file, fileName, portfolioDetailsRequest.getPortfolioName(), portfolioDetailsRequest.getPortfolioNumber()), version,  portfolioDetailsRequest.getCutOffDate(), portfolioDetailsRequest.getExecutionDate(),
                    (long) countRowsWithData(sheet), PortUploadType.New, masterPortfolio.getId()));

            portJobDetails = portJobDetailsRepository.save(new PortJobDetails(portfolioDetails.getId(), portfolioDetailsRequest.getPortfolioNumber(), portfolioDetailsRequest.getPortfolioName(), JobStatus.INPROGRESS,
                    (long) countRowsWithData(sheet), fileName, portfolioDetailsRequest.getVersion(), portfolioDetailsRequest.getTemplateId(), PortUploadType.New));

            portfolioApprovalRepository.save(new PortfolioApproval(tokenResponse.getUserId().toString(), portfolioDetails.getId(), ApprovalStatus.PENDING));

            producer.uploadNewPortfolio(new SendPortfolioDataInQueue(portfolioDetails.getId(), delUniquePrefix, portJobDetails.getId(), tokenResponse));

        } else if (portfolioDetailsRequest.getUploadType() == PortUploadType.Existing.value() || portfolioDetailsRequest.getUploadType() == PortUploadType.Additional.value()) {

            lastColumnValidation(portfolioDetailsRequest.getUploadType(), sheet);
            //NEW VERSION LOGIC
            BigDecimal maxVersion = portfolioDetailsRepository.findMaxActiveVersionByPortfolioNameAndPortfolioNumber(portfolioDetailsRequest.getPortfolioName(), portfolioDetailsRequest.getPortfolioNumber(), Boolean.TRUE);
            BigDecimal version;
            if (maxVersion != null)
                version = maxVersion.add(new BigDecimal(VERSION_INCREMENT_VALUE));
            else
                throw new NotFoundException(ERROR_PORTFOLIO_NAME_AND_NUMBER_DOES_NOT_EXISTS);

            if (portfolioDetailsRequest.getVersion().compareTo(version) != 0)
                throw new BadRequestException(ERROR_VERSION_INCORRECT);

            if(portfolioDetailsRequest.getUploadType() != PortUploadType.Additional.value()) {
                portfolioDetails = portfolioDetailsRepository.save(new PortfolioDetails(portfolioDetailsRequest.getPortfolioNumber(), portfolioDetailsRequest.getPortfolioName(), fileName,
                        savePortfolioFile(file, fileName, portfolioDetailsRequest.getPortfolioName(), portfolioDetailsRequest.getPortfolioNumber()), version, portfolioDetailsRequest.getCutOffDate(), portfolioDetailsRequest.getExecutionDate(),
                        (long) countRowsWithData(sheet), PortUploadType.Existing, Boolean.TRUE, masterPortfolio.getId()));


                savePortfolioFile(file, fileName, portfolioDetailsRequest.getPortfolioName(), portfolioDetailsRequest.getPortfolioNumber());
                portJobDetails = portJobDetailsRepository.save(new PortJobDetails(portfolioDetails.getId(), portfolioDetails.getPortfolioNumber(), portfolioDetails.getPortfolioName(), JobStatus.INPROGRESS,
                        (long) countRowsWithData(sheet), file.getOriginalFilename(), portfolioDetails.getVersion(), portfolioDetailsRequest.getTemplateId(), PortUploadType.Existing));
                    producer.uploadExistingPortfolio(new SendPortfolioDataInQueue(portfolioDetails.getId(), portJobDetails.getId(), tokenResponse));
            }else{
                portfolioDetails = portfolioDetailsRepository.save(new PortfolioDetails(portfolioDetailsRequest.getPortfolioNumber(), portfolioDetailsRequest.getPortfolioName(), fileName,
                        savePortfolioFile(file, fileName, portfolioDetailsRequest.getPortfolioName(), portfolioDetailsRequest.getPortfolioNumber()), version, portfolioDetailsRequest.getCutOffDate(), portfolioDetailsRequest.getExecutionDate(),
                        (long) countRowsWithData(sheet), PortUploadType.Additional, Boolean.TRUE, masterPortfolio.getId()));


                savePortfolioFile(file, fileName, portfolioDetailsRequest.getPortfolioName(), portfolioDetailsRequest.getPortfolioNumber());
                portJobDetails = portJobDetailsRepository.save(new PortJobDetails(portfolioDetails.getId(), portfolioDetails.getPortfolioNumber(), portfolioDetails.getPortfolioName(), JobStatus.INPROGRESS,
                        (long) countRowsWithData(sheet), file.getOriginalFilename(), portfolioDetails.getVersion(), portfolioDetailsRequest.getTemplateId(), PortUploadType.Additional));
                    producer.uploadAdditionalPortfolio(new SendPortfolioDataInQueue(portfolioDetails.getId(), portJobDetails.getId(), tokenResponse));
            }

        } else
            throw new NotFoundException(ERROR_PORTFOLIO_UPLOAD_TYPE_NOT_FOUND);

        return new PortfolioUploadResponse(portfolioDetails.getId());
    }

    @Override
    public PortfolioUploadResponse uploadPortLoanDocDetails(String portfolioName, String templateId, MultipartFile file, TokenResponse tokenResponse) throws IOException {
        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);
        if (sheet == null || sheet.getLastRowNum() == 0)
            throw new NotFoundException(ERROR_INVALID_INPUT_FILE);

        if (!masterExcelTemplateRepository.existsById(Long.valueOf(templateId)) || Long.parseLong(templateId) != TemplateType.LENDER_LOAN_DOCUMENTS.value())
            throw new NotFoundException(ERROR_PAYMENT_TEMPLATE_NOT_FOUND);
        SimpleDateFormat dateFormat = new SimpleDateFormat(EXCEL_FILE_DATE_FORMAT);
        String formattedDate = dateFormat.format(new Date());
        String fileName = file.getOriginalFilename().replace(KEY_EXCEL_FILE_EXTENSION, "-" + formattedDate + KEY_EXCEL_FILE_EXTENSION);

        PortfolioDetails portfolioDetails;
        PortJobDetails portJobDetails;
        portfolioDetails = portfolioDetailsRepository.save(new PortfolioDetails( portfolioName, fileName,
                savePortLoanDocsFile(file, fileName, portfolioName),
                (long) countRowsWithData(sheet), PortUploadType.Lender_Loan_Documents));
        portJobDetails = portJobDetailsRepository.save(new PortJobDetails(portfolioDetails.getId(), portfolioName, JobStatus.INPROGRESS,
                (long) countRowsWithData(sheet), fileName, Long.valueOf(templateId), PortUploadType.Lender_Loan_Documents));

        producer.uploadFileLink(new SendFileLinkUploadDataInQueue(portfolioDetails.getId(),portJobDetails.getId(),portfolioName,tokenResponse));
        return new PortfolioUploadResponse(portfolioDetails.getId());
    }

    @Override
    public List<PortfolioNumberResponse> masterPortfolioNumberByPortfolioName(String portfolioName) {
        logger.info("PortfolioServiceImpl - Inside masterPortfolioNumberByPortfolioName method");

        List<MasterPortfolio> masterPortfolioList = masterPortfolioRepository.findAllByPortfolioName(portfolioName);

        if (masterPortfolioList.isEmpty())
            throw new NotFoundException(ERROR_PORTFOLIO_NAME_NOT_FOUND);

        return masterPortfolioList.stream().map(masterPortfolio -> new PortfolioNumberResponse(
                masterPortfolio.getId(),
                masterPortfolio.getPortfolioNumber()
        )).collect(Collectors.toList());
    }

    @Override
    public void validateExcelHeader(Long templateId, MultipartFile file, Long uploadType) throws IOException {
        logger.info("PortfolioServiceImpl - Inside validateExcelHeader method");
        if (!file.getOriginalFilename().endsWith(KEY_EXCEL_FILE_EXTENSION) || !file.getContentType().equals(KEY_EXCEL_FILE_CONTENT_TYPE))
            throw new InvalidException(ERROR_INVALID_FILE_FORMAT);
        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        Optional<MasterExcelTemplate> masterExcelTemplate = masterExcelTemplateRepository.findById(templateId);
        if (masterExcelTemplate.isEmpty()) throw new NotFoundException(ERROR_TEMPLATE_ID_NOT_FOUND);

        if (templateId == TemplateType.PORTFOLIO.value()) {
            if(uploadType == PortUploadType.New.value() || uploadType == PortUploadType.Existing.value()) {
                List<String> headers = getHeadersList(sheet);
                int headerSize = headers.size();
                List<MasterExcelHeadersTemplate> masterExcelHeadersTemplates = masterExcelHeadersTemplateRepository.findAllHeaderNameByTemplateIdOrderByExcelColumnNumber(masterExcelTemplate.get().getId());

                if (masterExcelHeadersTemplates == null)
                    throw new NotFoundException(ERROR_EXCEL_HEADER_NOT_FOUND);

                List<String> expectedHeaders = masterExcelHeadersTemplates.stream().map(header -> header.getHeaderName()).collect(Collectors.toList());

                if(uploadType == PortUploadType.New.value())
                    lastColumnValidation(uploadType, sheet);
                else if (uploadType == PortUploadType.Existing.value()) {
                    lastColumnValidation(uploadType, sheet);
                    headerSize = headerSize - 1;
                }
                if (headerSize < expectedHeaders.size()) throw new InsufficientNoOfHeadersException();

                for (int i = 0; i < expectedHeaders.size(); i++) {
                    if (!headers.get(i).equalsIgnoreCase(expectedHeaders.get(i)))
                        throw new InvalidException(ERROR_INVALID_EXCEL_HEADERS);
                }
                boolean isEmptyExceptFirstRow = IntStream.range(1, sheet.getPhysicalNumberOfRows())
                        .mapToObj(sheet::getRow)
                        .filter(Objects::nonNull)
                        .allMatch(row -> IntStream.range(0, row.getPhysicalNumberOfCells())
                                .mapToObj(row::getCell)
                                .allMatch(cell -> cell == null || cell.getCellType() == CellType.BLANK));

                if (isEmptyExceptFirstRow)
                    throw new InvalidException(ERROR_INVALID_EXCEL_DATA);

            } else if (uploadType == PortUploadType.Additional.value())
                lastColumnValidation(uploadType, sheet);
            else
                throw new NotFoundException(ERROR_PORTFOLIO_UPLOAD_TYPE_NOT_FOUND);
        } else if (templateId == TemplateType.LENDER_LOAN_DOCUMENTS.value()) {
            List<String> headers = getHeadersList(sheet);
            int headerSize = headers.size();
            List<MasterExcelHeadersTemplate> masterExcelHeadersTemplates = masterExcelHeadersTemplateRepository.findAllHeaderNameByTemplateIdOrderByExcelColumnNumber(masterExcelTemplate.get().getId());

            if (masterExcelHeadersTemplates == null)
                throw new NotFoundException(ERROR_EXCEL_HEADER_NOT_FOUND);

            List<String> expectedHeaders = masterExcelHeadersTemplates.stream().map(header -> header.getHeaderName()).collect(Collectors.toList());

            if (headerSize < expectedHeaders.size()) throw new InsufficientNoOfHeadersException();

            for (int i = 0; i < expectedHeaders.size(); i++) {
                if (!headers.get(i).equalsIgnoreCase(expectedHeaders.get(i)))
                    throw new InvalidException(ERROR_INVALID_EXCEL_HEADERS);
            }
        } else
            paymentServiceUtils.validatePaymentExcelHeader(templateId, file);
        workbook.close();
    }

    @Override
    public List<MasterExcelTemplateDTO> getAllUploadTemplate() {
        logger.info("PortfolioServiceImpl - Inside getAllUploadTemplate method");

        List<MasterExcelTemplate> masterExcelTemplates = masterExcelTemplateRepository.findAll();
        return masterExcelTemplates.stream().map(template -> new MasterExcelTemplateDTO(
                template.getId(),
                template.getTemplateName()
        )).collect(Collectors.toList());
    }

    @Override
    public List<PortUploadType> fetchAllPortfolioUploadType() {
        logger.info("PortfolioServiceImpl - Inside fetchAllPortfolioUploadType method");

        List<PortUploadType> portUploadTypeList = new LinkedList<>();
        portUploadTypeList.add(PortUploadType.New);
        portUploadTypeList.add(PortUploadType.Existing);
        portUploadTypeList.add(PortUploadType.Additional);

        return portUploadTypeList;
    }

    @Override
    public Page<PortLoanErrorDTO> fetchErrorRecords(Long portJobDetailsId, UploadErrorType uploadErrorType, Pageable pageable) throws NotFoundException {
        logger.info("PortfolioServiceImpl - Inside fetchErrorRecords method");

        Specification<PortLoanError> specification = new FilterBuilder<PortLoanError>()
                .equals("portJobDetailsId", portJobDetailsId)
                .equals("uploadErrorType", uploadErrorType)
                .build();
        Page<PortLoanError> page = portLoanErrorRepository.findAll(specification, pageable);
        return page.map(portLoanError -> portLoanError.getPortLoanErrorDTO());
    }
    @Override
    public Page<PortSuccessLoans> fetchSuccessRecords(Long portJobDetailsId, final Pageable pageable) throws NotFoundException {
        logger.info("PortfolioServiceImpl - Inside fetchSuccessRecords method");
        return portSuccessLoansRepository.findAllByPortJobDetailsIdAndLoanDetailSavedIsNullOrLoanDetailSavedIsFalse(portJobDetailsId,pageable);
    }
    @Override
    public List<PortJobDetailsResponse> fetchPortfolioUploadStatusByJobStatus(String status, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside fetchPortfolioUploadStatusByJobStatus method");

        List<PortJobDetails> portJobDetailsList = portJobDetailsRepository.findAllByCreatedByAndJobStatus(tokenResponse.getUsername(), CommonUtils.getJobStatus(status.toUpperCase()));
        return portJobDetailsList.stream().map(portJobDetail -> new PortJobDetailsResponse(portJobDetail.getId(), portJobDetail.getPortfolioDetailsId(),
                portJobDetail.getPortfolioNumber(), portJobDetail.getPortfolioName(), portJobDetail.getJobStatus(),
                portJobDetail.getNoOfAccounts(), portJobDetail.getNoOfSuccessAccounts(), portJobDetail.getNoOfErrorAccounts(),
                portfolioDetailsRepository.findById(portJobDetail.getPortfolioDetailsId()).get().getFileName(),
                portfolioDetailsRepository.findById(portJobDetail.getPortfolioDetailsId()).get().getVersion()
        )).collect(Collectors.toList());
    }

    @Override
    public Page<PortfolioDetailsResponse> managePortfolioVersionDetails(final Pageable pageable, ManagePortfolioVersionDetailsRequest request, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside managePortfolioVersionDetails method");

        List<String> portfolioNames = request.getPortfolioNames();
        List<String> portfolioNumbers = request.getPortfolioNumbers();
        List<BigDecimal> versions = request.getVersions();
        Page<PortfolioDetails> page = null;
        List<PortUploadType> uploadTypeList = List.of(PortUploadType.New,PortUploadType.Existing);

        if (request == null || (request.getPortfolioNames() == null || request.getPortfolioNames().isEmpty() || portfolioNames.stream().map(String::trim).noneMatch(s -> !s.isEmpty()))
                && (request.getPortfolioNumbers() == null || request.getPortfolioNumbers().isEmpty() || portfolioNumbers.stream().map(String::trim).noneMatch(s -> !s.isEmpty()))
                && (request.getVersions() == null || request.getVersions().isEmpty() || versions.stream().map(String::valueOf).map(String::trim).noneMatch(s -> !s.isEmpty()))) {
            page = portfolioDetailsRepository.findAllByUploadTypeInAndIsActiveOrderByLastModifiedDateDesc(uploadTypeList,Boolean.TRUE, pageable);
        }
        // PortfolioNames is only passed
        else if (!portfolioNames.stream().allMatch(Objects::isNull)
                && (portfolioNumbers == null || portfolioNumbers.stream().map(String::trim).noneMatch(s -> !s.isEmpty()) || portfolioNumbers.stream().allMatch(Objects::isNull))
                && (versions == null || versions.stream().map(String::valueOf).map(String::trim).noneMatch(s -> !s.isEmpty()) || versions.stream().allMatch(Objects::isNull))) {
            page = portfolioDetailsRepository.findAllByPortfolioNameInAndUploadTypeInAndIsActiveOrderByLastModifiedDateDesc(portfolioNames,uploadTypeList,Boolean.TRUE,pageable);
        }
        // PortfolioNames AND portfolioNumbers is passed
        else if (!portfolioNames.stream().allMatch(Objects::isNull)
                && !portfolioNumbers.stream().allMatch(Objects::isNull)
                && versions == null || versions.stream().map(String::valueOf).map(String::trim).noneMatch(s -> !s.isEmpty()) || versions.stream().allMatch(Objects::isNull)) {
            page = portfolioDetailsRepository.findAllByPortfolioNameInAndPortfolioNumberInAndUploadTypeInAndIsActiveOrderByLastModifiedDateDesc(portfolioNames, portfolioNumbers,uploadTypeList,Boolean.TRUE,pageable);
        }
        // PortfolioNames AND portfolioNumbers AND VersionsNames all are passed
        else if (!portfolioNames.stream().allMatch(Objects::isNull)
                && !portfolioNumbers.stream().allMatch(Objects::isNull)
                && !versions.stream().allMatch(Objects::isNull)) {
            page = portfolioDetailsRepository.findAllByPortfolioNameInAndPortfolioNumberInAndVersionInAndIsActiveAndUploadTypeInOrderByLastModifiedDateDesc(
                    portfolioNames, portfolioNumbers, versions, Boolean.TRUE, uploadTypeList,pageable);
        }

        if (page == null)
            throw new InvalidException(ERROR_INVALID_PARAMETERS);

        List<PortfolioDetailsResponse> content = page
                .filter(portfolioDetails ->
                        portfolioDetails.getIsActive() && masterPortfolioRepository.findById(portfolioDetails.getMasterPortfolioId()).get().getIsActive())
                .map(portfolioDetails -> new PortfolioDetailsResponse(portfolioDetails.getId(), portfolioDetails.getPortfolioName(),
                        portfolioDetails.getPortfolioNumber(), portfolioDetails.getCreationDate(), portfolioDetails.getExecutionDate(),
                        portfolioDetails.getNoOfSuccessAccounts(), portfolioDetails.getVersion(), portfolioDetails.getIsActive(), portfolioDetails.getUploadType(),
                        Optional.ofNullable(portLoanDetailsRepository.findSumOfAmountCollectedByPortfolioDetailsId(portfolioDetails.getId())).orElse(BigDecimal.ZERO),
                        portfolioDetails.getMasterPortfolioId())).toList();

        return new PageImpl<>(content, pageable, content.size());
    }

    @Override
    public List<PortfolioVersionResponse> fetchVersionsByPortfolioNamesAndNumbers(PortfolioNamesAndNumbersRequest portfolioNamesAndNumbersRequest) {
        logger.info("PortfolioServiceImpl - Inside fetchVersionsByPortfolioNamesAndNumbers method");

        List<String> portfolioNames = portfolioNamesAndNumbersRequest.getPortfolioNames();
        List<String> portfolioNumbers = portfolioNamesAndNumbersRequest.getPortfolioNumbers();
        List<BigDecimal> portfolioDetails = null;

        //Portfolio names in not passed and portfolio number is passed
        if(portfolioNames.stream().allMatch(Objects::isNull) && !portfolioNumbers.stream().allMatch(Objects::isNull))
            throw new NotFoundException(ERROR_PORTFOLIO_NAMES_NOT_FOUND);

        if (!portfolioNames.stream().allMatch(Objects::isNull) && !portfolioNumbers.stream().allMatch(Objects::isNull))
            portfolioDetails = portfolioDetailsRepository.findAllDistinctVersionByPortfolioNamesAndNumbers(portfolioNamesAndNumbersRequest.getPortfolioNames(),
                    portfolioNamesAndNumbersRequest.getPortfolioNumbers());

        if (Objects.isNull(portfolioDetails)) throw new InvalidException(ERROR_PORTFOLIO_NOT_FOUND);

        return portfolioDetails.stream().map(PortfolioVersionResponse::new).collect(Collectors.toList());
    }

    @Override
    public Page<ManagePortfolioLoansResponse> managePortfolioHistoryLoans(Pageable pageable, ManagePortfolioHistoryLoansRequest managePortfolioHistoryLoansRequest, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside managePortfolioHistoryLoans method");

        String portfolioName = managePortfolioHistoryLoansRequest.getPortfolioName();
        String portfolioNumber = managePortfolioHistoryLoansRequest.getPortfolioNumber();
        BigDecimal version = managePortfolioHistoryLoansRequest.getVersion();
        if (portfolioName == null || portfolioNumber == null || version == null) {
            throw new InvalidException(ERROR_INVALID_PARAMETERS);
        }

        Page<PortSuccessLoans> page = portSuccessLoansRepository.findAllByPortfolioNameAndPortfolioNumberAndPortfolioVersionAndIsActive(
                portfolioName, portfolioNumber, version, Boolean.TRUE, pageable
        );

        List<ManagePortfolioLoansResponse> managePortfolioLoansResponseList = page.stream().map(portSuccessLoans -> {
            Optional<PortLoanAssignee> optionalPortLoanAssignee = portLoanAssigneeRepository.findByPortLoanDetailsId(portSuccessLoans.getId());
            PortLoanEscalation portLoanEscalation = portLoanEscalationRepository.findByDelLoanId(portSuccessLoans.getDelLoanId()).get();

            return optionalPortLoanAssignee.map(portLoanAssignee -> new ManagePortfolioLoansResponse(
                    portSuccessLoans.getId(),portSuccessLoans.getBorrowersName(),portSuccessLoans.getDelLoanId(),portSuccessLoans.getLenderId(),
                    userRepository.findUsernameById(portLoanAssignee.getAssignToUserId()),userRepository.findUsernameById(portLoanAssignee.getAssignByUserId()),
                    portLoanAssignee.getLastModifiedDate(),portSuccessLoans.getZipcode(),portSuccessLoans.getIsActive(),portSuccessLoans.getRestructured(),
                    portLoanEscalation.getEscalation(),userRepository.findUsernameById(portLoanEscalation.getEscalatedBy()),portLoanEscalation.getEscalatedDate(),LoanStatus.valueOf(portSuccessLoans.getLoanStatus()),
                    portSuccessLoans.getIsSuppressed(),LoanSubStatus.valueOf(portSuccessLoans.getLoanSubStatus()),portSuccessLoans.getAmountDisbursedToLoanAccount(),portSuccessLoans.getTotalOutstandingOnTakeoverDate(),
                    portSuccessLoans.getPrincipalOutstanding(),portSuccessLoans.getAmountOutstandingOnDate(),portSuccessLoans.getLoanInterest(),portSuccessLoans.getAmountCollected(),
                    portSuccessLoans.getDateOfLastPayment(),portSuccessLoans.getAmount(),portSuccessLoans.getPortfolioName(),portSuccessLoans.getPortfolioNumber()
            )).orElseGet(() -> new ManagePortfolioLoansResponse(
                    portSuccessLoans.getId(),portSuccessLoans.getBorrowersName(),portSuccessLoans.getDelLoanId(),portSuccessLoans.getLenderId(),
                    null,null,null,portSuccessLoans.getZipcode(),portSuccessLoans.getIsActive(),portSuccessLoans.getRestructured(),
                    portLoanEscalation.getEscalation(),userRepository.findUsernameById(portLoanEscalation.getEscalatedBy()),portLoanEscalation.getEscalatedDate(),LoanStatus.valueOf(portSuccessLoans.getLoanStatus()),
                    portSuccessLoans.getIsSuppressed(),LoanSubStatus.valueOf(portSuccessLoans.getLoanSubStatus()),portSuccessLoans.getAmountDisbursedToLoanAccount(),portSuccessLoans.getTotalOutstandingOnTakeoverDate(),
                    portSuccessLoans.getPrincipalOutstanding(),portSuccessLoans.getAmountOutstandingOnDate(),portSuccessLoans.getLoanInterest(),portSuccessLoans.getAmountCollected(),
                    portSuccessLoans.getDateOfLastPayment(),portSuccessLoans.getAmount(),portSuccessLoans.getPortfolioName(),portSuccessLoans.getPortfolioNumber()
            ));
            }
        ).collect(Collectors.toList());
        return new PageImpl<>(managePortfolioLoansResponseList, pageable, page.getTotalElements());
    }

    @Override
    public PortfolioDetailsResponse fetchPortDetailsByDelRequestNumber(String delRequestNumber, TokenResponse tokenResponse) {
        PortfolioApproval portfolioApproval = portfolioApprovalRepository.findByDelRequestNumber(delRequestNumber);
        PortfolioDetails portfolioDetails = portfolioDetailsRepository.findById(portfolioApproval.getPortfolioDetailsId()).get();
        return new PortfolioDetailsResponse(portfolioDetails.getId(), portfolioDetails.getPortfolioName(),
                portfolioDetails.getPortfolioNumber(), portfolioDetails.getCreationDate(), portfolioDetails.getExecutionDate(),
                portfolioDetails.getVersion(), portfolioDetails.getIsActive(), portJobDetailsRepository.findByPortfolioDetailsId(portfolioApproval.getPortfolioDetailsId()).getId(),
                portfolioApprovalRepository.findByPortfolioDetailsId(portfolioApproval.getPortfolioDetailsId()).getId(), portfolioDetails.getNoOfSuccessAccounts()
        );
    }

    @Override
    public Page<PortfolioDetailsResponse> managePortfolio(final Pageable pageable, ManagePortfolioRequest managePortfolioRequest, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside managePortfolio method");

        List<Long> allChildUserIdList = new ArrayList<>();
        HashSet<PortfolioDetailsResponse> portfolioDetailsResponseSet = new HashSet<>();

        Page<PortfolioDetails> page = null;

        if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) || tokenResponse.getAuthority().equals(RoleType.AdminData.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name())
                || tokenResponse.getAuthority().equals(RoleType.AgentData.name()) || tokenResponse.getAuthority().equals(RoleType.AdminFinance.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadFinance.name())
                || tokenResponse.getAuthority().equals(RoleType.AgentFinance.name())) {
            List<String> portfolioNames;
            List<String> portfolioNumbers;

            // Portfolio Name & Number both are NOT Passed
            if (Objects.isNull(managePortfolioRequest) || managePortfolioRequest.getPortfolioNameAndNumbers() == null) {
                page = portfolioDetailsRepository.findPortfolioDetailsOfLatestVersion(pageable);
            } else {
                portfolioNames = managePortfolioRequest.getPortfolioNameAndNumbers()
                        .stream()
                        .map(PortfolioNameAndNumber::getPortfolioName)
                        .collect(Collectors.toList());

                portfolioNumbers = managePortfolioRequest.getPortfolioNameAndNumbers()
                        .stream()
                        .map(PortfolioNameAndNumber::getPortfolioNumber)
                        .collect(Collectors.toList());

                // Portfolio Name & Number is Passed
                if (managePortfolioRequest != null && managePortfolioRequest.getPortfolioNameAndNumbers() != null
                        && !portfolioNames.stream().allMatch(Objects::isNull) && !portfolioNumbers.stream().allMatch(Objects::isNull)) {
                    page = portfolioDetailsRepository.findPortfolioDetailsByPortfolioNameAndNumber(portfolioNames, portfolioNumbers, pageable);

                } // Portfolio Name is Passed
                else if (managePortfolioRequest != null && managePortfolioRequest.getPortfolioNameAndNumbers() != null
                        && !portfolioNames.stream().allMatch(Objects::isNull) && portfolioNumbers.stream().allMatch(Objects::isNull)) {
                    page = portfolioDetailsRepository.findPortfolioDetailsByPortfolioName(portfolioNames, pageable);
                }
            }
            List<PortfolioDetailsResponse> content = page
                    .filter(portfolioDetails ->
                            portfolioDetails.getIsActive() && masterPortfolioRepository.findById(portfolioDetails.getMasterPortfolioId()).get().getIsActive())
                    .map(portfolioDetails -> new PortfolioDetailsResponse(portfolioDetails.getId(), portfolioDetails.getPortfolioName(),
                            portfolioDetails.getPortfolioNumber(), portfolioDetails.getCreationDate(), portfolioDetails.getExecutionDate(),
                            portfolioDetailsRepository.getSumOfSuccessAccounts(portfolioDetails.getPortfolioName(), portfolioDetails.getPortfolioNumber()),
                            portLoanAssigneeRepository.countByPortfolioNameAndPortfolioNumber(portfolioDetails.getPortfolioName(), portfolioDetails.getPortfolioNumber()),
                            portfolioDetails.getVersion(), portfolioDetailsRepository.existsByIsActiveAndPortfolioNameAndPortfolioNumber(Boolean.TRUE, portfolioDetails.getPortfolioName(), portfolioDetails.getPortfolioNumber()),
                            portfolioDetails.getLastModifiedDate(), Optional.ofNullable(portLoanDetailsRepository.findSumOfAmountCollectedByPortfolioNameAndNumber(portfolioDetails.getPortfolioName(), portfolioDetails.getPortfolioNumber())).orElse(BigDecimal.ZERO),
                            portfolioDetails.getMasterPortfolioId())).toList();

            return new PageImpl<>(content, pageable, content.size());
        } else if (tokenResponse.getAuthority().equals(RoleType.AdminOps.name())) {
            allChildUserIdList.addAll(userRolesRepository.findAllChildUserIdByParentUserId(tokenResponse.getUserId()));
            allChildUserIdList.addAll(userRolesRepository.findAllDescendantChildUserIdByParentUserId(tokenResponse.getUserId()));
            allChildUserIdList.add(tokenResponse.getUserId());
            return getManagePortfolioPage(managePortfolioRequest, allChildUserIdList, portfolioDetailsResponseSet, pageable, tokenResponse);
        } else if (tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name())) {
            allChildUserIdList.addAll(userRolesRepository.findAllChildUserIdByParentUserId(tokenResponse.getUserId()));
            allChildUserIdList.add(tokenResponse.getUserId());
            return getManagePortfolioPage(managePortfolioRequest, allChildUserIdList, portfolioDetailsResponseSet, pageable,tokenResponse);
        } else {
            allChildUserIdList.add(tokenResponse.getUserId());
            return getManagePortfolioPage(managePortfolioRequest, allChildUserIdList, portfolioDetailsResponseSet, pageable, tokenResponse);
        }
    }

    @Override
    public Page<ManagePortfolioLoansResponse> managePortfolioLoans(ManagePortfolioLoanRequest managePortfolioLoanRequest, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside managePortfolioLoans method");

        List<ManagePortfolioLoansResponse> managePortfolioLoansResponseList = new ArrayList<>();
        List<String> escalationRequestList = managePortfolioLoanRequest.getEscalationList();
        Page<PortLoanDetails> page;
        List<String> escalationList;

        if (managePortfolioLoanRequest.getEscalation() != null && managePortfolioLoanRequest.getEscalation())
            escalationList = portLoanEscalationRepository.getAllDistinctEscalationCodesByPortfolioNameAndNumber(managePortfolioLoanRequest.getPortfolioName(), managePortfolioLoanRequest.getPortfolioNumber(), Escalation.Zero.value());
        else
            escalationList = portLoanEscalationRepository.getNonEscalatedAccountsByPortfolioNameAndNumber(managePortfolioLoanRequest.getPortfolioName(), managePortfolioLoanRequest.getPortfolioNumber(), Escalation.Zero.value());

        managePortfolioLoanRequest.setEscalationList(escalationList);
        if (escalationRequestList != null && !escalationRequestList.isEmpty())
            managePortfolioLoanRequest.setEscalationList(escalationRequestList);

        Set<Long> assignedToUserIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);

        if (tokenResponse.getRoleId() == RoleType.AdminData.value() || tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name())
                || tokenResponse.getAuthority().equals(RoleType.AgentData.name()) || tokenResponse.getRoleId() == RoleType.AdminFinance.value()
                || tokenResponse.getRoleId() == RoleType.TeamLeadFinance.value() || tokenResponse.getRoleId() == RoleType.AgentFinance.value()) {
            assignedToUserIdSet.addAll(userRolesRepository.findAllUserIdByRoleId((long) RoleType.AdminOps.value())
                    .stream()
                    .map(UserRoles::getId)
                    .flatMap(userRoleId -> userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoleId, null, Boolean.TRUE).stream())
                    .collect(Collectors.toSet()));
        }
        if (managePortfolioLoanRequest.getAssignTo() != null) {
            if (assignedToUserIdSet.contains(managePortfolioLoanRequest.getAssignTo())) {
                assignedToUserIdSet = new HashSet<>();
                assignedToUserIdSet.add(managePortfolioLoanRequest.getAssignTo());
            } else
                throw new NotFoundException(ERROR_USER_NOT_FOUND);
        }

        page = portLoanDetailsRepository.findAll(PortfolioSpecification.managePortfolioLoans(managePortfolioLoanRequest, assignedToUserIdSet, tokenResponse), managePortfolioLoanRequest.getPageable());
        for (PortLoanDetails portLoanDetails : page.getContent()) {
            Optional<PortLoanAssignee> portLoanAssigneeOptional = portLoanAssigneeRepository.findByPortLoanDetailsId(portLoanDetails.getId());
            Optional<PortLoanDetailsInfo> optionalPortLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()));
            Optional<PortLoanEscalation> optionalPortLoanEscalation = portLoanEscalationRepository.findByDelLoanId(portLoanDetails.getDelLoanId());
            Optional<TaskRequest> taskRequest = taskRequestRepository.findByDelLoanIdAndRequestTypeAndRequestStatus(RequestType.DECEASED_ACCOUNT_REQUEST, portLoanDetails.getDelLoanId(), ApprovalStatus.APPROVED);
            String requestedBy = null;
            String approvedBy = null;
            if (taskRequest.isPresent()) {
                if (taskRequest.get().getAssignedTo() != null)
                    requestedBy = CommonUtils.getUsername(taskRequest.get().getAssignedTo().toString());
                if (taskRequest.get().getApprovalStatusChangedBy() != null)
                    approvedBy = CommonUtils.getUsername(taskRequest.get().getApprovalStatusChangedBy().toString());
            }

            if (portLoanAssigneeOptional.isPresent()) {
                PortLoanAssignee portLoanAssignee = portLoanAssigneeOptional.get();
                managePortfolioLoansResponseList.add(new ManagePortfolioLoansResponse(portLoanDetails.getId(), optionalPortLoanDetailsInfo.get().getBorrowersName(), portLoanDetails.getDelLoanId(),
                        portLoanDetails.getLenderId(), userRepository.findUsernameById(portLoanAssignee.getAssignToUserId()), userRepository.findUsernameById(portLoanAssignee.getAssignByUserId()),
                        portLoanAssignee.getLastModifiedDate(), portLoanDetails.getZipcode(), portLoanDetails.getIsActive(), portLoanDetails.getRestructured(), optionalPortLoanEscalation.get().getEscalation(),
                        userRepository.findUsernameById(optionalPortLoanEscalation.get().getEscalatedBy()), optionalPortLoanEscalation.get().getEscalatedDate(),
                        portLoanDetails.getLoanStatus(),optionalPortLoanDetailsInfo.get().getIsSuppressed(), portLoanDetails.getLoanSubStatus(), optionalPortLoanDetailsInfo.get().getAmountDisbursedToLoanAccount(), optionalPortLoanDetailsInfo.get().getTotalOutstandingOnTakeoverDate(),
                        portLoanDetails.getPrincipalOutstanding(), optionalPortLoanDetailsInfo.get().getTotalOutstandingOnTakeoverDate(), optionalPortLoanDetailsInfo.get().getLoanInterest(),
                        portLoanDetails.getAmountCollected(), portLoanDetails.getDateOfLastPayment(), optionalPortLoanDetailsInfo.get().getAmount(), optionalPortLoanDetailsInfo.get().getPortfolioName(),
                        optionalPortLoanDetailsInfo.get().getPortfolioNumber(), requestedBy, approvedBy, CommonUtils.getUsername(portLoanDetails.getLastModifiedBy()), portLoanDetails.getLastModifiedDate()));
            }else
                managePortfolioLoansResponseList.add(new ManagePortfolioLoansResponse(portLoanDetails.getId(), optionalPortLoanDetailsInfo.get().getBorrowersName(), portLoanDetails.getDelLoanId(),
                        portLoanDetails.getLenderId(), null, null, null, portLoanDetails.getZipcode(), portLoanDetails.getIsActive(), portLoanDetails.getRestructured(),
                        optionalPortLoanEscalation.get().getEscalation(), userRepository.findUsernameById(optionalPortLoanEscalation.get().getEscalatedBy()), optionalPortLoanEscalation.get().getEscalatedDate(),
                        portLoanDetails.getLoanStatus(),optionalPortLoanDetailsInfo.get().getIsSuppressed(), portLoanDetails.getLoanSubStatus(), optionalPortLoanDetailsInfo.get().getAmountDisbursedToLoanAccount(), optionalPortLoanDetailsInfo.get().getTotalOutstandingOnTakeoverDate(),
                        portLoanDetails.getPrincipalOutstanding(), optionalPortLoanDetailsInfo.get().getTotalOutstandingOnTakeoverDate(), optionalPortLoanDetailsInfo.get().getLoanInterest(),
                        portLoanDetails.getAmountCollected(), portLoanDetails.getDateOfLastPayment(), optionalPortLoanDetailsInfo.get().getAmount(), optionalPortLoanDetailsInfo.get().getPortfolioName(),
                        optionalPortLoanDetailsInfo.get().getPortfolioNumber(), requestedBy, approvedBy, CommonUtils.getUsername(portLoanDetails.getLastModifiedBy()), portLoanDetails.getLastModifiedDate()));
        }
        return new PageImpl<>(managePortfolioLoansResponseList, managePortfolioLoanRequest.getPageable(), page.getTotalElements());
    }

    @Override
    public PortLoanAmountsResponse PortLoanAmounts(PortLoanAmountsRequest portLoanAmountsRequest, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside PortLoanAmounts method");

        ManagePortfolioLoanRequest managePortfolioLoanRequest = new ManagePortfolioLoanRequest(
                portLoanAmountsRequest.getAssignTo(), portLoanAmountsRequest.getLoanStatus(), portLoanAmountsRequest.getPortfolioName(),
                portLoanAmountsRequest.getPortfolioNumber(), portLoanAmountsRequest.getZipcodeFrom(), portLoanAmountsRequest.getZipcodeTo(),
                portLoanAmountsRequest.getBorrowersName(), portLoanAmountsRequest.getDelLoanId(), portLoanAmountsRequest.getAssignedStatus(),
                portLoanAmountsRequest.getEscalation(), portLoanAmountsRequest.getEscalationList(), portLoanAmountsRequest.getRestructured(), portLoanAmountsRequest.getLenderId(),
                portLoanAmountsRequest.getIsSuppressed(), portLoanAmountsRequest.getAmountType(), portLoanAmountsRequest.getAmountFrom(),
                portLoanAmountsRequest.getAmountTo(), portLoanAmountsRequest.getLoanSubStatus()
        );

        List<Long> portLoanDetailsIds = getPortLoanDetailsIdFromSpec(managePortfolioLoanRequest, tokenResponse);

        BigDecimal totalOutstandingAsOnDate = BigDecimal.ZERO;
        BigDecimal totalAmountCollectedAsOnDate = BigDecimal.ZERO;

        for (int i = 0; i < portLoanDetailsIds.size(); i += BATCH_SIZE) {
            int end = Math.min(i + BATCH_SIZE, portLoanDetailsIds.size());
            List<Long> batchIds = portLoanDetailsIds.subList(i, end);

            totalOutstandingAsOnDate = totalOutstandingAsOnDate.add(portLoanDetailsInfoRepository.sumOfTotalOutstandingOnTakeoverDateInPortLoanDetailsId(batchIds));
            totalAmountCollectedAsOnDate = totalAmountCollectedAsOnDate.add(portLoanDetailsRepository.sumOfAmountCollectedInPortLoanDetailsId(batchIds));
        }
        return new PortLoanAmountsResponse(totalOutstandingAsOnDate, totalAmountCollectedAsOnDate);
    }

    @Override
    public AdditionalRecordsResponse additionalRecords(String portfolioName, String portfolioNumber, BigDecimal version, Date cutOffDate, Date executionDate, MultipartFile file,TokenResponse tokenResponse) throws IOException, ExecutionException, InterruptedException {
        logger.info("PortfolioServiceImpl - Inside additionalRecords method");
        if (file == null)
            throw new NotFoundException(ERROR_MISSING_FILE);

        if (!file.getOriginalFilename().endsWith(KEY_EXCEL_FILE_EXTENSION) || !file.getContentType().equals(KEY_EXCEL_FILE_CONTENT_TYPE))
            throw new InvalidException(ERROR_INVALID_FILE_FORMAT);

        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        if (sheet == null || sheet.getLastRowNum() == 0)
            throw new NotFoundException(ERROR_INVALID_INPUT_FILE);

        PortfolioDetails portfolioDetails = portfolioDetailsRepository.findByPortfolioNameAndPortfolioNumberAndVersion(portfolioName, portfolioNumber, version);
        if (portfolioDetails == null) throw new NotFoundException(ERROR_PORTFOLIO_NOT_FOUND);

        List<String> headerList = getAllHeadersList(sheet);
        List<String> successRecord = new ArrayList<>();
        List<String> errorRecord = new ArrayList<>();
        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue;
            String delLoanId = row.getCell(0).getStringCellValue();
            PortLoanDetails portLoanDetails = null;
            Optional<PortLoanDetails> portLoanDetailsOptional = portLoanDetailsRepository.findByDelLoanId(delLoanId);
            if (portLoanDetailsOptional.isPresent()) {
                portLoanDetails = portLoanDetailsOptional.get();
            } else {
                errorRecord.add(delLoanId);
                continue;
            }
            int columnNumber = 0;
            for (int i = 0; i < row.getLastCellNum(); i++) {
                if (i == 0) {
                    Cell cell = row.getCell(i);
                    if (cell != null) {
                        columnNumber++;
                        continue;
                    }
                }
                List<AdditionalColumns> additionalColumnsList = new ArrayList<>();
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
                Optional<PortLoanAdditionalDetails> portLoanAdditionalDetailsOptional =  portLoanAdditionalDetailsRepository.findByDelLoanId(delLoanId);
                PortLoanAdditionalDetails portLoanAdditionalDetails = null;
                if(portLoanAdditionalDetailsOptional.isPresent()){
                    portLoanAdditionalDetails = portLoanAdditionalDetailsOptional.get();
                    portLoanAdditionalDetails.getAdditionalColumnsList().addAll(additionalColumnsList);
                    portLoanAdditionalDetailsRepository.save(portLoanAdditionalDetails);
                    successRecord.add(delLoanId);
                    producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_ADDITIONAL_RECORD,ACTIVITY_COMMENT_ADDITIONAL_RECORD,delLoanId,tokenResponse,null));
                }else{
                    portLoanAdditionalDetails = new PortLoanAdditionalDetails();
                    portLoanAdditionalDetails.setDelLoanId(delLoanId);
                    portLoanAdditionalDetails.setPortLoanDetailsId(portLoanDetails.getId());
                    portLoanAdditionalDetails.getAdditionalColumnsList().addAll(additionalColumnsList);
                    portLoanAdditionalDetailsRepository.save(portLoanAdditionalDetails);
                    successRecord.add(delLoanId);
                    producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_ADDITIONAL_RECORD,ACTIVITY_COMMENT_ADDITIONAL_RECORD,delLoanId,tokenResponse,null));
                }
            }
        }
        return new AdditionalRecordsResponse(successRecord, errorRecord);
    }

    @Transactional
    @Override
    public void unAssignPortfolioLoan(UnAssignedPortLoanRequest unAssignedPortLoanRequest, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside unAssignPortfolioLoan method");

        if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) || tokenResponse.getAuthority().equals(RoleType.AdminData.name()) ||
        tokenResponse.getAuthority().equals(RoleType.AdminOps.name()) ||  tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name())) {

            List<Long> unAssignedPortLoanList = unAssignedPortLoanRequest.getUnAssignedPortLoanList();

            for (Long id : unAssignedPortLoanList) {
                Optional<PortLoanDetails> portLoanDetailsOptional = portLoanDetailsRepository.findById(id);
                if (portLoanDetailsOptional.isPresent()) {
                    PortLoanDetails portLoanDetails = portLoanDetailsOptional.get();
                    if(portLoanDetails.getAssignedStatus().equals(AssignedStatus.UNASSIGNED)){
                        continue;
                    }
                    Optional<PortLoanAssignee> optionalPortLoanAssignee = portLoanAssigneeRepository.findByPortLoanDetailsId(portLoanDetails.getId());
                    if (optionalPortLoanAssignee.isPresent()) {
                        PortLoanAssignee portLoanAssignee = optionalPortLoanAssignee.get();
                        PortLoanAssigneeHistory portLoanAssigneeHistory = new PortLoanAssigneeHistory();
                        portLoanAssigneeHistory.setAssignToUserId(portLoanAssignee.getAssignToUserId());
                        portLoanAssigneeHistory.setAssignByUserId(portLoanAssignee.getAssignByUserId());
                        portLoanAssigneeHistory.setPortLoanDetailsId(portLoanAssignee.getPortLoanDetailsId());
                        portLoanAssigneeHistory.setPortfolioDetailsId(portLoanAssignee.getPortfolioDetailsId());
                        portLoanAssigneeHistory.setPortfolioName(portLoanAssignee.getPortfolioName());
                        portLoanAssigneeHistory.setPortfolioNumber(portLoanAssignee.getPortfolioNumber());
                        portLoanAssigneeHistory.setComments(portLoanAssignee.getComments());
                        portLoanAssigneeHistoryRepository.save(portLoanAssigneeHistory);
                        portLoanDetails.setAssignedStatus(AssignedStatus.UNASSIGNED);
                        portLoanDetailsRepository.save(portLoanDetails);
                        portLoanAssigneeRepository.deleteByPortLoanDetailsId(portLoanDetails.getId());
                        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_REMOVE_ASSIGNED_PORTFOLIO_OF_USER,
                                ACTIVITY_COMMENT_REMOVE_ASSIGNED_PORTFOLIO_OF_USER, tokenResponse.getUserId(), tokenResponse));
                    } else
                        throw new NotFoundException(PORTFOLIO_LOAN_ASSINEE_NOT_FOUND);
                } else
                    throw new NotFoundException(PORTFOLIO_LOAN_NOT_FOUND);
            }
        }else
            throw new InvalidException(ERROR_NOT_ALLOWED_TO_UNASSIGN_PORTLOAN);

    }

    @Override
    public Page<MasterPortfolioResponse> searchPortfolioMaster(List<String> portfolioNameList, List<String> portfolioNumberList, List<String> createdByList, Pageable pageable) {
        logger.info("PortfolioServiceImpl - Inside searchPortfolioMaster method");
        Specification<MasterPortfolio> specification = new FilterBuilder<MasterPortfolio>()
                .in(PORTFOLIO_NAME, portfolioNameList)
                .in(PORTFOLIO_NUMBER, portfolioNumberList)
                .in("createdBy", createdByList)
                .build();
        Page<MasterPortfolio> page = masterPortfolioRepository.findAll(specification, pageable);
        return page.map(masterPortfolio -> new MasterPortfolioResponse(masterPortfolio.getId(), masterPortfolio.getPortfolioName(), masterPortfolio.getLenderCode(),
                masterPortfolio.getIntermediaryCode(), masterPortfolio.getPortfolioNumber(), masterPortfolio.getIsActive(), masterPortfolio.getCreationDate(),
                CommonUtils.getUsername(masterPortfolio.getCreatedBy()), masterPortfolio.getLastModifiedDate(), CommonUtils.getUsername(masterPortfolio.getLastModifiedBy()), masterPortfolio.getCutOffDate(),
                masterPortfolio.getExecutionDate()));
    }

    //TODO : Pranit we need to delete this method in future
    @Override
    public List<PortfolioNameAndNumberResponse> fetchPortfolioNameAndNumber(TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside fetchPortfolioNameAndNumber method");

        List<PortfolioNameAndNumberResponse> portfolioNameAndNumberResponseList = new ArrayList<>();
        List<String> portfolioNameList;
        if (tokenResponse.getRoleId() == RoleType.SuperAdmin.value() || tokenResponse.getRoleId() == RoleType.AdminData.value()
                || tokenResponse.getRoleId() == RoleType.TeamLeadData.value() || tokenResponse.getRoleId() == RoleType.AgentData.value() ||
                tokenResponse.getRoleId() == RoleType.AdminFinance.value() || tokenResponse.getRoleId() == RoleType.TeamLeadFinance.value() ||
                tokenResponse.getRoleId() == RoleType.AgentFinance.value()) {
            portfolioNameList = masterPortfolioRepository.findAllPortfolioName();
            for (String portfolioName : portfolioNameList) {
                List<String> portfolioNumberList = masterPortfolioRepository.findAllPortfolioNumberByPortfolioName(portfolioName);
                portfolioNameAndNumberResponseList.add(new PortfolioNameAndNumberResponse(portfolioName, portfolioNumberList));
            }
        } else {
            Set<Long> userIdSet = new HashSet<>();
            if(tokenResponse.getRoleId() == RoleType.AgentOps.value()){
                userIdSet.add(tokenResponse.getUserId());
                portfolioNameList = portLoanAssigneeRepository.findAllDistByAssignToUserId(userIdSet);
                for (String portfolioName : portfolioNameList) {
                    List<String> portfolioNumberList = masterPortfolioRepository.findAllPortfolioNumberByPortfolioName(portfolioName, Boolean.TRUE);
                    portfolioNameAndNumberResponseList.add(new PortfolioNameAndNumberResponse(portfolioName, portfolioNumberList));
                }
            }else if(tokenResponse.getRoleId() == RoleType.TeamLeadOps.value()){
                userIdSet.add(tokenResponse.getUserId());
                userIdSet.addAll(userRolesRepository.findAllChildUserIdByParentUserId(tokenResponse.getUserId()));
                portfolioNameList = portLoanAssigneeRepository.findAllDistByAssignToUserId(userIdSet);
                for (String portfolioName : portfolioNameList) {
                    List<String> portfolioNumberList = masterPortfolioRepository.findAllPortfolioNumberByPortfolioName(portfolioName, Boolean.TRUE);
                    portfolioNameAndNumberResponseList.add(new PortfolioNameAndNumberResponse(portfolioName, portfolioNumberList));
                }
            }else if(tokenResponse.getRoleId() == RoleType.AdminOps.value()){
                userIdSet.add(tokenResponse.getUserId());
                userIdSet.addAll(userRolesRepository.findAllChildUserIdByParentUserId(tokenResponse.getUserId()));
                userIdSet.addAll(userRolesRepository.findAllDescendantChildUserIdByParentUserId(tokenResponse.getUserId()));
                portfolioNameList = portLoanAssigneeRepository.findAllDistByAssignToUserId(userIdSet);
                for (String portfolioName : portfolioNameList) {
                    List<String> portfolioNumberList = masterPortfolioRepository.findAllPortfolioNumberByPortfolioName(portfolioName, Boolean.TRUE);
                    portfolioNameAndNumberResponseList.add(new PortfolioNameAndNumberResponse(portfolioName, portfolioNumberList));
                }
            }else{
                portfolioNameList = masterPortfolioRepository.findAllPortfolioName(Boolean.TRUE);
                for (String portfolioName : portfolioNameList) {
                    List<String> portfolioNumberList = masterPortfolioRepository.findAllPortfolioNumberByPortfolioName(portfolioName, Boolean.TRUE);
                    portfolioNameAndNumberResponseList.add(new PortfolioNameAndNumberResponse(portfolioName, portfolioNumberList));
                }
            }
        }
        return portfolioNameAndNumberResponseList;
    }

    @Override
    public List<IOriginalLenderMapper> fetchPortfolioNameAndLenderCode(TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside fetchPortfolioNameAndLenderCode method");
        return masterPortfolioRepository.findPortfolioNameAndLenderCode();
    }

    @Override
    public void assignPortLoansToUser(AssignPortLoanToUserRequest assignPortLoanToUserRequest, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside assignPortLoansToUser method");

        Long tokenUserId = tokenResponse.getUserId();
        Long tokenRoleId = userRolesRepository.findRoleIdByUserId(tokenUserId);

        Long requestUserId = assignPortLoanToUserRequest.getUserId();
        Long requestRoleId = userRolesRepository.findRoleIdByUserId(requestUserId);

        if (requestRoleId == null) throw new InvalidException(ERROR_INVALID_CHILD_USER_ROLE_ID);

        if (tokenRoleId == RoleType.AdminData.value() && requestRoleId == RoleType.AdminData.value())
            throw new NotFoundException(ERROR_INVALID_CHILD_USER_ID);

        if ((tokenRoleId == RoleType.SuperAdmin.value() && requestRoleId == RoleType.SuperAdmin.value() || tokenRoleId == RoleType.SuperAdmin.value() && requestRoleId == RoleType.AdminData.value() || tokenRoleId == RoleType.SuperAdmin.value() && requestRoleId == RoleType.AdminOps.value())
                || (tokenRoleId == RoleType.AdminData.value() && requestRoleId == RoleType.AdminOps.value()) || tokenRoleId == RoleType.AdminOps.value() && requestRoleId == RoleType.AdminOps.value() || tokenRoleId == RoleType.TeamLeadOps.value() && requestRoleId == RoleType.TeamLeadOps.value()
                || (tokenRoleId == RoleType.AdminOps.value() && requestRoleId == RoleType.TeamLeadOps.value()) || (tokenRoleId == RoleType.TeamLeadOps.value() && requestRoleId == RoleType.AgentOps.value())) {

            List<Long> portLoanDetailsIdList;

            if(portLoanAssigneeJobDetailsRepository.existsByMasterPortfolioIdAndJobStatusInAndDisplayStatus(assignPortLoanToUserRequest.getMasterPortfolioId(), Arrays.asList(JobStatus.INPROGRESS, JobStatus.COMPLETED,
                    JobStatus.FAILED), Boolean.TRUE))
                throw new InvalidException(ERROR_ASSIGN_ALL_INPROGRESS);

            if(assignPortLoanToUserRequest.getAssignAll().equals(Boolean.TRUE)) {

                Optional<PortfolioDetails> portfolioDetails = Optional.ofNullable(portfolioDetailsRepository.findPortfolioDetailsOfLatestVersionByMasterPortfolioId(assignPortLoanToUserRequest.getMasterPortfolioId()));
                if(portfolioDetails.isEmpty())
                    throw new InvalidException(ERROR_PORTFOLIO_NOT_FOUND);

                ManagePortfolioLoanRequest managePortfolioLoanRequest = new ManagePortfolioLoanRequest(assignPortLoanToUserRequest.getAssignTo(),
                        assignPortLoanToUserRequest.getLoanStatus(), assignPortLoanToUserRequest.getPortfolioName(), assignPortLoanToUserRequest.getPortfolioNumber(),
                        assignPortLoanToUserRequest.getZipcodeFrom(), assignPortLoanToUserRequest.getZipcodeTo(), assignPortLoanToUserRequest.getBorrowersName(),
                        assignPortLoanToUserRequest.getDelLoanId(), assignPortLoanToUserRequest.getAssignedStatus(), assignPortLoanToUserRequest.getRestructured(),
                        Boolean.FALSE, List.of(Escalation.Zero.value()), assignPortLoanToUserRequest.getLenderId(), assignPortLoanToUserRequest.getLoanSubStatus(), Boolean.FALSE,
                        assignPortLoanToUserRequest.getAmountType(), assignPortLoanToUserRequest.getAmountFrom(), assignPortLoanToUserRequest.getAmountTo());

                portLoanDetailsIdList = getPortLoanDetailsIdFromSpec(managePortfolioLoanRequest, tokenResponse);

                if(portLoanDetailsIdList.size() != assignPortLoanToUserRequest.getTotalRowsSelected())
                    throw new InvalidException(ERROR_INCORRECT_TOTAL_ROWS);

                Long portLoanAssigneeJobDetailsId = portLoanAssigneeJobDetailsRepository.save(new PortLoanAssigneeJobDetails(JobStatus.INPROGRESS, portfolioDetails.get().getId(),
                        ZERO,assignPortLoanToUserRequest.getTotalRowsSelected(), assignPortLoanToUserRequest.getMasterPortfolioId())).getId();

                producer.assignAllPortLoans(new AssignAllPortLoansInQueue(assignPortLoanToUserRequest, portLoanDetailsIdList, requestUserId, tokenUserId, tokenResponse, portLoanAssigneeJobDetailsId));

            } else {
                portLoanDetailsIdList = assignPortLoanToUserRequest.getPortLoanDetailsIdList();
                portfolioUploadAsyncUtils.assignAllPortLoans(assignPortLoanToUserRequest, portLoanDetailsIdList, requestUserId, tokenUserId, tokenResponse, null);
            }
        } else {
            throw new InvalidException(ERROR_INVALID_CHILD_USER_ROLE_ID);
        }
    }

    public PortfolioVersionAndDateResponse fetchVersionAndDate(PortfolioVersionRequest portfolioVersionRequest) {
        logger.info("PortfolioServiceImpl - Inside fetchVersionAndDate method");

        String portfolioName = portfolioVersionRequest.getPortfolioName();
        String portfolioNumber = portfolioVersionRequest.getPortfolioNumber();

        if (Boolean.TRUE.equals(masterPortfolioRepository.existsByPortfolioNameAndPortfolioNumber(portfolioName, portfolioNumber))) {
            MasterPortfolio masterPortfolio = masterPortfolioRepository.findByPortfolioNameAndPortfolioNumber(portfolioName, portfolioNumber).get();
            BigDecimal version;

            if (portfolioVersionRequest.getUploadType() == PortUploadType.New.value()) {
                //NEW VERSION LOGIC
                BigDecimal maxVersion = portfolioDetailsRepository.findMaxActiveVersionByPortfolioNameAndPortfolioNumber(portfolioName, portfolioNumber, Boolean.TRUE);
                version = BigDecimal.valueOf(maxVersion != null ? Math.floor(maxVersion.doubleValue()) + 1D : 1D);

            } else if (portfolioVersionRequest.getUploadType() == PortUploadType.Existing.value() || portfolioVersionRequest.getUploadType() == PortUploadType.Additional.value()) {
                BigDecimal maxVersion = portfolioDetailsRepository.findMaxActiveVersionByPortfolioNameAndPortfolioNumber(portfolioName, portfolioNumber, Boolean.TRUE);
                if (maxVersion != null)
                    version = maxVersion.add(new BigDecimal(VERSION_INCREMENT_VALUE));
                else if (portfolioDetailsRepository.existsByPortfolioNameAndPortfolioNumber(portfolioName, portfolioNumber))
                    version = BigDecimal.ONE.add(new BigDecimal(VERSION_INCREMENT_VALUE));
                else
                    throw new NotFoundException(ERROR_PORTFOLIO_NAME_AND_NUMBER_DOES_NOT_EXISTS);
            } else
                throw new NotFoundException(ERROR_PORTFOLIO_UPLOAD_TYPE_NOT_FOUND);

            return new PortfolioVersionAndDateResponse(version, masterPortfolio.getCutOffDate(), masterPortfolio.getExecutionDate());
        } else
            throw new NotFoundException(ERROR_PORTFOLIO_NAME_AND_NUMBER_DOES_NOT_EXISTS);
    }

public Page<MasterPortfolioDTO> manageMasterPortfolio(final Pageable pageable, ManageMasterPortRequest manageMasterPortRequest) {
    logger.info("PortfolioServiceImpl - Inside manageMasterPortfolio method");
    List<String> userList = null;
    if(manageMasterPortRequest != null && manageMasterPortRequest.getCreatedBy() != null && !manageMasterPortRequest.getCreatedBy().isEmpty())
    {
        userList = manageMasterPortRequest.getCreatedBy().stream().map(username ->userRepository.findIdByUsername(username).toString()).collect(Collectors.toList());
    }
    if (manageMasterPortRequest == null || manageMasterPortRequest.getPortfolio() == null || manageMasterPortRequest.getPortfolio().isEmpty()) {
        Specification<MasterPortfolio> specification = new FilterBuilder<MasterPortfolio>()
                .in("createdBy", userList)
                .build();
        Page<MasterPortfolio> page = masterPortfolioRepository.findAll(specification, pageable);
        return page.map(MasterPortfolio::getMasterPortfolioDTO);
    } else {
        Specification<MasterPortfolio> specification = Specification.where(null);
        for (PortfolioNameAndNumber portfolioNameAndNumber : manageMasterPortRequest.getPortfolio()) {
            Specification<MasterPortfolio> subSpec = new FilterBuilder<MasterPortfolio>()
                    .equals("portfolioName", portfolioNameAndNumber.getPortfolioName())
                    .equals("portfolioNumber", portfolioNameAndNumber.getPortfolioNumber())
                    .in("createdBy", userList)
                    .build();
            specification = specification.or(subSpec);
        }
        Page<MasterPortfolio> page = masterPortfolioRepository.findAll(specification, pageable);
        return page.map(MasterPortfolio::getMasterPortfolioDTO);
    }
}

    public List<String> createdByNames() {
        logger.info("PortfolioServiceImpl - Inside createdByNames method");
        return masterPortfolioRepository.findDistinctCreatedBy().stream().map(userId -> userRepository.findUsernameById(Long.valueOf(userId))).collect(Collectors.toList());
    }

    @Override
    public Page<PortfolioUploadStatusResponse> getPortfolioUploadStatus(Pageable pageable, PortfolioUploadStatusRequest portfolioUploadStatusRequest, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside getPortfolioUploadStatus method");

        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
        Set<String> stringUserIdSet = userIdSet.stream()
                .map(String::valueOf)
                .collect(Collectors.toSet());
        Specification<PortJobDetails> specification = Specification.where(null);
        if (portfolioUploadStatusRequest == null || portfolioUploadStatusRequest.getPortfolioNameAndNumbers() == null || portfolioUploadStatusRequest.getPortfolioNameAndNumbers().isEmpty()) {
            Specification<PortJobDetails> subSpecification = new FilterBuilder<PortJobDetails>()
                    .in("jobStatus", portfolioUploadStatusRequest == null ?
                            null :
                            portfolioUploadStatusRequest.getJobStatusList().isEmpty() ?
                                    null :
                                    portfolioUploadStatusRequest.getJobStatusList())
                    .in("createdBy", stringUserIdSet)
                    .build();
            specification = specification.or(subSpecification);
        } else {
            for (PortfolioNameAndNumber portfolioNameAndNumber : portfolioUploadStatusRequest.getPortfolioNameAndNumbers()) {
                Specification<PortJobDetails> subSpecification = new FilterBuilder<PortJobDetails>()
                        .equals("portfolioName", portfolioNameAndNumber.getPortfolioName())
                        .equals("portfolioNumber", portfolioNameAndNumber.getPortfolioNumber())
                        .in("jobStatus", portfolioUploadStatusRequest.getJobStatusList() == null ? null : portfolioUploadStatusRequest.getJobStatusList().isEmpty() ? null : portfolioUploadStatusRequest.getJobStatusList())
                        .in("createdBy", stringUserIdSet)
                        .build();
                specification = specification.or(subSpecification);
            }
        }
        Page<PortJobDetails> page = portJobDetailsRepository.findAll(specification, pageable);
        List<PortfolioUploadStatusResponse> portfolioUploadStatusResponsePage = new ArrayList<>();
        for (PortJobDetails portJobDetails : page.getContent()) {
            if (portJobDetails.getPortfolioDetailsId() == null) {
                portfolioUploadStatusResponsePage.add(new PortfolioUploadStatusResponse(portJobDetails.getId(), portJobDetails.getPortfolioName(), portJobDetails.getPortfolioNumber()
                        , null, null, null, portJobDetails.getFileName(), portJobDetails.getVersion(), portJobDetails.getNoOfAccounts()
                        , portJobDetails.getNoOfSuccessAccounts(), portJobDetails.getNoOfErrorAccounts(), portJobDetails.getNoOfDuplicateAccounts(), portJobDetails.getJobStatus()
                        , portJobDetails.getCreationDate(), portJobDetails.getUploadType()));
            } else {
                Optional<PortfolioDetails> optionalPortfolioDetails = portfolioDetailsRepository.findById(portJobDetails.getPortfolioDetailsId());
                portfolioUploadStatusResponsePage.add(new PortfolioUploadStatusResponse(portJobDetails.getId(), portJobDetails.getPortfolioName(), portJobDetails.getPortfolioNumber()
                        , portJobDetails.getPortfolioDetailsId(), optionalPortfolioDetails.get().getCutOffDate(), optionalPortfolioDetails.get().getExecutionDate(), portJobDetails.getFileName(), portJobDetails.getVersion(), portJobDetails.getNoOfAccounts()
                        , portJobDetails.getNoOfSuccessAccounts(), portJobDetails.getNoOfErrorAccounts(), portJobDetails.getNoOfDuplicateAccounts(), portJobDetails.getJobStatus()
                        , portJobDetails.getCreationDate(), portJobDetails.getUploadType()));
            }
        }
        return new PageImpl<>(portfolioUploadStatusResponsePage, pageable, page.getTotalElements());
    }

    @Override
    public List<String> portfolioCreatedByNames() {
        logger.info("PortfolioServiceImpl - Inside portfolioCreatedByNames method");
        return portfolioDetailsRepository.findDistinctCreatedBy();
    }

    @Override
    public MasterPortfolioNumberResponse fetchPortfolioNumbers(String portfolioName) {
        logger.info("PortfolioServiceImpl - Inside fetchPortfolioNumbers method");
        Integer maxPortfolioNumber = masterPortfolioRepository.findMaxPortfolioNumberByPortfolioName(portfolioName);
        maxPortfolioNumber = (maxPortfolioNumber != null ? maxPortfolioNumber + 1 : 1);
        return new MasterPortfolioNumberResponse(String.format("%02d", maxPortfolioNumber));
    }

    @Override
    public PortfolioNameResponse fetchMasterPortfolioNames() {
        logger.info("PortfolioServiceImpl - Inside fetchMasterPortfolioNames method");
        return new PortfolioNameResponse(masterPortfolioRepository.findAllPortfolioName(Boolean.TRUE));
    }

    @Override
    public List<UserNameAndUserIdResponse> getAssignedTo(String portfolioName, String portfolioNumber, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside getAssignedTo method");
        Set<Long> userIdSet;
        if(tokenResponse.getRoleId() != (long) RoleType.SuperAdmin.value()) {
            userIdSet = userRolesRepository.findAllUserIdByRoleId(Long.valueOf(RoleType.AdminOps.value()))
                    .stream()
                    .map(UserRoles::getId)
                    .flatMap(userRoleId -> userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoleId, null, Boolean.TRUE).stream())
                    .collect(Collectors.toSet());
        }
        else
            userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
        List<Long> assignToUserIdList = portLoanAssigneeRepository.fetchAllAssignToUserIdInUserIdList(userIdSet,portfolioName,portfolioNumber);
        List<UserNameAndUserIdResponse> assignedToResponseList = new ArrayList<>();

        for (Long userId : assignToUserIdList) {
            Optional<User> optionalUser = userRepository.findById(userId);
            optionalUser.ifPresent(user -> assignedToResponseList.add(new UserNameAndUserIdResponse(user.getUsername(), user.getId())));
        }
        return assignedToResponseList;
    }

    @Override
    public IntermediaryResponse addIntermediary(IntermediaryRequest intermediaryRequest,TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside addIntermediary method");
        Integer maxIntermediaryCode = intermediaryRepository.findMaxIntermediaryCode();
        maxIntermediaryCode = (maxIntermediaryCode != null ? maxIntermediaryCode + 1 : 0);
        String intermediaryCode = String.format(NUMBER_FORMATTER, maxIntermediaryCode);
        if (maxIntermediaryCode > MAX_LIMIT)
            throw new BadRequestException(ERROR_INTERMEDIARIES_LIMIT);

        if (Boolean.TRUE.equals(intermediaryRepository.existsByIntermediaryName(intermediaryRequest.getIntermediaryName())))
            throw new InvalidException(ERROR_INVALID_INTERMEDIARY_NAME);

        if (!intermediaryRequest.getIntermediaryCode().equals(intermediaryCode))
            throw new InvalidException(ERROR_INVALID_INTERMEDIARY_CODE);

        Intermediary intermediary = intermediaryRepository.save(new Intermediary(intermediaryRequest.getIntermediaryName(), intermediaryRequest.getIntermediaryCode()));
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_ADD_INTERMEDIARY,ACTIVITY_COMMENT_ADD_INTERMEDIARY,null,tokenResponse,null));
        return new IntermediaryResponse(intermediary.getIntermediaryName(), intermediary.getIntermediaryCode());
    }

    @Override
    public IntermediariesResponse getIntermediaries() {
        logger.info("PortfolioServiceImpl - Inside getIntermediaries method");
        List<Intermediary> intermediaries = intermediaryRepository.findAll();
        List<IntermediaryResponse> responseList = intermediaries.stream().map(intermediary -> new IntermediaryResponse(intermediary.getIntermediaryCode(), intermediary.getIntermediaryName())).collect(Collectors.toList());
        return new IntermediariesResponse(responseList);
    }

    @Override
    public LenderResponse fetchLenderCode() {
        logger.info("PortfolioServiceImpl - Inside fetchLenderCode method ");
        Integer maxLenderCode = masterPortfolioRepository.findMaxLenderCode();
        maxLenderCode = (maxLenderCode != null ? maxLenderCode + 1 : 0);
        if (maxLenderCode > MAX_LIMIT)
            throw new BadRequestException(ERROR_LENDER_CODE_LIMIT);
        return new LenderResponse(String.format(NUMBER_FORMATTER, maxLenderCode), null);
    }


    @Override
    public MasterPortfolioDTO getMasterPortfolioById(Long id) {
        logger.info("PortfolioServiceImpl - Inside getMasterPortfolioById method");

        MasterPortfolio masterPortfolio = masterPortfolioRepository.findById(id)
                .orElseThrow(()->new NotFoundException(ERROR_MASTER_PORTFOLIO_NOT_FOUND));

        return masterPortfolio.getMasterPortfolioDTO();
    }

    @Override
    public IntermediaryResponse fetchIntermediaryCode() {
        logger.info("PortfolioServiceImpl - Inside fetchIntermediaryCode method");
        Integer maxIntermediaryCode = intermediaryRepository.findMaxIntermediaryCode();
        maxIntermediaryCode = (maxIntermediaryCode != null ? maxIntermediaryCode + 1 : 0);
        if (maxIntermediaryCode > MAX_LIMIT)
            throw new BadRequestException(ERROR_INTERMEDIARIES_LIMIT);
        return new IntermediaryResponse(String.format(NUMBER_FORMATTER, maxIntermediaryCode), null);
    }


    @Override
    public TemplateDownloadResponse templateDownload(Long templateId,Boolean additionalUpload, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside templateDownload method");

        MasterExcelTemplate masterExcelTemplate = masterExcelTemplateRepository.findById(templateId)
                .orElseThrow(()->new NotFoundException(ERROR_TEMPLATE_ID_NOT_FOUND));

        String templateName = masterExcelTemplate.getTemplateName();
        String fileName = masterExcelTemplate.getFileName();
        List<MasterExcelHeadersTemplate> masterExcelHeadersTemplateList = masterExcelHeadersTemplateRepository.findAllHeaderNameByTemplateIdOrderByExcelColumnNumber(masterExcelTemplate.getId());
        List<MasterExcelHeadersTemplate> mandatoryByTemplateId = masterExcelHeadersTemplateRepository.findAllIsMandatoryByTemplateIdOrderByExcelColumnNumber(masterExcelTemplate.getId());

        if (masterExcelHeadersTemplateList.isEmpty() || mandatoryByTemplateId.isEmpty())
            throw new NotFoundException(ERROR_EMPTY_LIST);

        List<String> headerList = masterExcelHeadersTemplateList.stream().map(MasterExcelHeadersTemplate::getHeaderName).collect(Collectors.toList());
        List<Boolean> mandatoryList = mandatoryByTemplateId.stream().map(MasterExcelHeadersTemplate::getIsMandatory).collect(Collectors.toList());
        Workbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            Sheet sheet = workbook.createSheet(templateName);
            Row row = sheet.createRow(0);
            for (int i = 0; i < headerList.size(); i++) {
                Cell cell = row.createCell(i);
                if(Boolean.TRUE.equals(additionalUpload)){
                    cell.setCellValue(ConstantsUtils.DEL_LOAN_ID);
                    cell.setCellStyle(boldFont(workbook));
                    sheet.autoSizeColumn(i);
                    cell.setCellStyle(yellowCellStyle(workbook));
                    break;
                }
                cell.setCellValue(headerList.get(i));
                cell.setCellStyle(boldFont(workbook));
                sheet.autoSizeColumn(i);
                Boolean b = mandatoryList.get(i);
                if (b) {
                    cell.setCellStyle(yellowCellStyle(workbook));
                }
            }
            workbook.write(outputStream);
            return new TemplateDownloadResponse(fileName, outputStream.toByteArray());
        } catch (Exception e) {
            throw new InternalServerException();
        } finally {
            try {
                if (workbook != null) {
                    workbook.close();
                }
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException e) {
                logger.error(e.getMessage());
            }
        }
    }

    @Override
    public LendersResponse getLenderCodeAndPortfolioName() {
        logger.info("PortfolioServiceImpl - Inside getLenderCodeAndLenderName method");
        List<MasterPortfolio> lenders = masterPortfolioRepository.findAll();
        List<LenderResponse> responseList = lenders.stream().map(lender -> new LenderResponse(lender.getLenderCode(), lender.getPortfolioName())).collect(Collectors.toList());
        return new LendersResponse(responseList);
    }

    @Override
    public PortfolioApprovalDTO editPortfolioApproval(Long portfolioApprovalId, EditPortfolioApprovalRequest editPortfolioApprovalRequest,
                                                      TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside editPortfolioApproval method");

        Optional<PortfolioApproval> optionalPortfolioApproval = portfolioApprovalRepository.findById(portfolioApprovalId);
        if (optionalPortfolioApproval.isEmpty())
            throw new NotFoundException(ERROR_INVALID_PORTFOLIO_APPROVAL);

        ApprovalStatus approvalStatus = getApprovalStatusType(editPortfolioApprovalRequest.getStatus().name());

        PortfolioApproval portfolioApproval = optionalPortfolioApproval.get();
        portfolioApproval.setStatus(getApprovalStatusType(editPortfolioApprovalRequest.getStatus().name()));

        PortfolioDetails portfolioDetails = portfolioDetailsRepository.findById(portfolioApproval.getPortfolioDetailsId()).get();
        Optional<MasterPortfolio> optionalMasterPortfolio = masterPortfolioRepository.findByPortfolioNameAndPortfolioNumber(
                portfolioDetails.getPortfolioName(),
                portfolioDetails.getPortfolioNumber()
        );
        MasterPortfolio masterPortfolio = optionalMasterPortfolio.get();
        if(masterPortfolio.getIsActive()) {
            if (approvalStatus.equals(ApprovalStatus.APPROVED)) {
                portfolioDetailsRepository.updateIsActiveStatus(portfolioDetails.getId(), Boolean.TRUE);
                portLoanDetailsRepository.updateIsActiveByPortfolioNameAndPortfolioNumberAndPortfolioVersion(Boolean.TRUE, portfolioDetails.getPortfolioName(),
                        portfolioDetails.getPortfolioNumber(), portfolioDetails.getVersion());
            } else if (approvalStatus.equals(ApprovalStatus.REJECTED)) {
                portfolioDetailsRepository.updateIsActiveStatus(portfolioDetails.getId(), Boolean.FALSE);
                portLoanDetailsRepository.updateIsActiveByPortfolioNameAndPortfolioNumberAndPortfolioVersion(Boolean.FALSE, portfolioDetails.getPortfolioName(),
                        portfolioDetails.getPortfolioNumber(), portfolioDetails.getVersion());
            } else
                throw new InvalidException(ERROR_INVALID_PORTFOLIO_STATUS);
        }else
            throw new InvalidException(ERROR_MASTER_PORTOLIO_INACTIVE);

        return portfolioApprovalRepository.save(portfolioApproval).getPortfolioApprovalDTO();
    }

    public Page<PortfolioApprovalDTO> fetchAllPortfolioApproval(final Pageable pageable, Long portfolioDetailsId, String verifiedBy, List<ApprovalStatus> statusList) {
        logger.info("PortfolioServiceImpl - Inside fetchAllPortfolioApproval method");
        Specification<PortfolioApproval> specification = new FilterBuilder<PortfolioApproval>()
                .equals("portfolioDetailsId", portfolioDetailsId)
                .equals("verifiedBy", verifiedBy)
                .in("status", statusList)
                .build();
        Page<PortfolioApproval> page = portfolioApprovalRepository.findAll(specification, pageable);
        return page.map(PortfolioApproval::getPortfolioApprovalDTO);
    }

    @Override
    public List<AlternateLenderDTO> getMasterPortfolioByLenderCode(String lenderCode) {
        logger.info("PortfolioServiceImpl - Inside getMasterPortfolioByLenderCode method");
        return CommonUtils.getAlternateLenderDTO(lenderCode);
    }

    @Override
    public AddCommentAndAttachmentsResponse addCommentAndAttachments(String delLoanId, String comment, List<MultipartFile> files, TokenResponse tokenResponse) throws IOException{
        logger.info("PortfolioServiceImpl - Inside addCommentAndAttachments method");

        Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId);
        if (optionalPortLoanDetails.isPresent()) {
            PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();
            List<Comments> commentsList = portLoanDetails.getComments();
            if (files != null) {
                List<LoanAttachment> loanAttachmentList = new ArrayList<>();
                for (MultipartFile file : files) {
                    if (file.isEmpty()) {
                        throw new NotFoundException(ERROR_MISSING_FILE);
                    }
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

                    String filePath = uploadDocumentServiceUtils.uploadDocuments(file, documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/" , portLoanDetails.getDelLoanId());
                    String[] parts = filePath.split("/");
                    String fileName = parts[parts.length - 1];
                    loanAttachmentList.add(new LoanAttachment(filePath, fileName, portLoanDetails.getId(),LoanAttachmentType.COMMENTS));
                    loanAttachmentRepository.saveAll(loanAttachmentList);
                }
                commentsList.add(new Comments(comment, loanAttachmentList));
                portLoanDetails.setComments(commentsList);
                portLoanDetailsRepository.save(portLoanDetails);

                producer.addNotification(new NotificationRequest(tokenResponse.getUserId(),tokenResponse.getUsername(),String.valueOf(CommonUtils.getRoleNew(String.valueOf(tokenResponse.getRoleId()))),NotificationCategory.LOAN_COMMENT_NOTIFICATION,delLoanId));

                producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_ADD_COMMENT_AND_ATTACHMENTS, comment, portLoanDetails.getDelLoanId(), tokenResponse,
                        loanAttachmentList.stream().map(attachment -> new ActivityTrackerAttachments(attachment.getId(), attachment.getFilename(),Boolean.TRUE)).collect(Collectors.toList())));
                return new AddCommentAndAttachmentsResponse(portLoanDetails.getDelLoanId());
            } else {
                commentsList.add(new Comments(comment));
                portLoanDetails.setComments(commentsList);
                portLoanDetailsRepository.save(portLoanDetails);
                producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_ADD_COMMENT_AND_ATTACHMENTS, comment, portLoanDetails.getDelLoanId(), tokenResponse));
                producer.addNotification(new NotificationRequest(tokenResponse.getUserId(),tokenResponse.getUsername(),String.valueOf(CommonUtils.getRoleNew(String.valueOf(tokenResponse.getRoleId()))),NotificationCategory.LOAN_COMMENT_NOTIFICATION,delLoanId));
                return new AddCommentAndAttachmentsResponse(portLoanDetails.getDelLoanId());
            }
        } else
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND);
    }


    @Override
    public TemplateDownloadResponse downloadAttachments(String attachmentId, Boolean isLoanRelated) throws IOException {
        logger.info("PortfolioServiceImpl - Inside downloadAttachments method");

        if (isLoanRelated.equals(Boolean.TRUE)) {
            Optional<LoanAttachment> optionalLoanAttachment = loanAttachmentRepository.findById(attachmentId);
            if (optionalLoanAttachment.isEmpty())
                throw new NotFoundException(ERROR_ATTACHMENT_NOT_FOUND);
            if (!Files.exists(Paths.get(optionalLoanAttachment.get().getFilePath())))
                throw new NotFoundException(ERROR_MISSING_FILE);
            byte[] fileByte = Files.readAllBytes(Paths.get(optionalLoanAttachment.get().getFilePath()));
            return new TemplateDownloadResponse(optionalLoanAttachment.get().getFilename(), fileByte);
        } else {
            Optional<Attachment> optionalAttachment = attachmentRepository.findById(attachmentId);
            if (optionalAttachment.isEmpty())
                throw new NotFoundException(ERROR_ATTACHMENT_NOT_FOUND);
            if (!Files.exists(Paths.get(optionalAttachment.get().getFilePath())))
                throw new NotFoundException(ERROR_MISSING_FILE);
            byte[] fileByte = Files.readAllBytes(Paths.get(optionalAttachment.get().getFilePath()));
            return new TemplateDownloadResponse(optionalAttachment.get().getFilename(), fileByte);
        }
    }

    @Override
    public String updateEscalationCode(UpdateEscalationCodeRequest updateEscalationCodeRequest, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside updateEscalationCode method");

        List<PortLoanEscalation> portLoanEscalationList = new ArrayList<>();

        if (updateEscalationCodeRequest.getDelLoanIdList() != null && !updateEscalationCodeRequest.getDelLoanIdList().isEmpty()) {
            for (String delLoanId : updateEscalationCodeRequest.getDelLoanIdList()) {

                Optional<PortLoanEscalation> optionalPortLoanEscalation = portLoanEscalationRepository.findByDelLoanId(delLoanId);
                if (optionalPortLoanEscalation.isEmpty())
                    throw new NotFoundException(ERROR_ESCALATION_LOAN_NOT_FOUND);
                PortLoanEscalation portLoanEscalation = optionalPortLoanEscalation.get();

                portLoanEscalationList.add(portLoanEscalation);
            }
            String firstEscalationCode = portLoanEscalationList.get(0).getEscalation();
            for (PortLoanEscalation portLoanEscalation : portLoanEscalationList) {
                String escalationCode = portLoanEscalation.getEscalation();
                if (!escalationCode.equals(firstEscalationCode))
                    throw new InvalidException(ERROR_ESCALATION_CODES_OF_SELECTED_LOAN_ACCOUNT_ARE_DIFFERENT);
                else {
                    if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) || tokenResponse.getAuthority().equals(RoleType.AdminOps.name())) {
                        portLoanEscalationHistoryRepository.save(new PortLoanEscalationHistory(portLoanEscalation.getPortfolioDetailsId(), portLoanEscalation.getEscalation(), portLoanEscalation.getDelLoanId(),
                                portLoanEscalation.getEscalatedBy(), portLoanEscalation.getEscalatedDate()));

                        portLoanEscalation.setEscalation(updateEscalationCodeRequest.getEscalationCode());
                        portLoanEscalation.setEscalatedBy(tokenResponse.getUserId());
                        portLoanEscalation.setEscalatedDate(new Date());
                        portLoanEscalation.setComment(updateEscalationCodeRequest.getComment());
                        portLoanEscalationRepository.save(portLoanEscalation);
                        if(escalationCode.equals(Escalation.Zero))
                            portLoanDetailsRepository.updateLoanStatusByDelLoanId(LoanStatus.OPEN, portLoanEscalation.getDelLoanId());
                        else
                            portLoanDetailsRepository.updateLoanStatusByDelLoanId(LoanStatus.ESCALATED, portLoanEscalation.getDelLoanId());

                    } else
                        throw new InvalidException(ERROR_ROLE_NOT_ALLOWED_TO_ESCALATE);
                }
                producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_UPDATE_ESCALATION_CODE,ACTIVITY_COMMENT_UPDATE_ESCALATION_CODE,portLoanEscalation.getDelLoanId(),tokenResponse,null));
            }
        }
        return updateEscalationCodeRequest.getEscalationCode();
    }

    @Override
    public EscalationCodeResponse fetchEscalationCodes(String portfolioName,String portfolioNumber) {
        logger.info("PortfolioServiceImpl - Inside fetchEscalationCodes method");
        List<String> escalationCodeList =  portLoanEscalationRepository.getAllDistinctEscalationCodesByPortfolioNameAndNumber(portfolioName,portfolioNumber,Escalation.Zero.value());
        return new EscalationCodeResponse(escalationCodeList);
    }

    public EscalationCodeResponse fetchEscalationCodesByDelLoanId(FetchEscalationByDelLoanIdRequest fetchEscalationByDelLoanIdRequest, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside fetchEscalationCodesByDelLoanId method");

        List<PortLoanEscalation> portLoanEscalationList = new ArrayList<>();
        List<String> escalationCodeList = new ArrayList<>();
        for (String delLoanId : fetchEscalationByDelLoanIdRequest.getDelLoanIdList()) {
            Optional<PortLoanEscalation> optionalPortLoanEscalation = portLoanEscalationRepository.findByDelLoanId(delLoanId);
            if (optionalPortLoanEscalation.isEmpty())
                throw new NotFoundException(ERROR_PORTFOLIO_LOAN_ESCALATION_NOT_FOUND);
            portLoanEscalationList.add(optionalPortLoanEscalation.get());
        }
        String firstEscalationCode = portLoanEscalationList.get(0).getEscalation();
        for (PortLoanEscalation portLoanEscalation : portLoanEscalationList) {
            String escalationCode = portLoanEscalation.getEscalation();
            if (!escalationCode.equals(firstEscalationCode)) {
                throw new InvalidException(ERROR_ESCALATION_CODES_OF_SELECTED_LOAN_ACCOUNT_ARE_DIFFERENT);
            }
            PortLoanEscalationHistory portLoanEscalationHistory = null;
            if (escalationCode.equals(Escalation.Zero.value())) {
                portLoanEscalationHistory = portLoanEscalationHistoryRepository.findByDelLoanIdOrderByLastModifiedDateDesc(portLoanEscalation.getDelLoanId());
            }
            long nextEscalationValue = (portLoanEscalationHistory != null) ?
                    Long.parseLong(portLoanEscalationHistory.getEscalation()) + 1 :
                    Long.parseLong(firstEscalationCode) + 1;

            if(!escalationCode.equals(Escalation.Zero.value()))
                escalationCodeList.add(CommonUtils.getSequenceFormatOfEscalationCode(ZERO));
            escalationCodeList.add(CommonUtils.getSequenceFormatOfEscalationCode(nextEscalationValue));
        }

        return new EscalationCodeResponse(escalationCodeList.stream().distinct().collect(Collectors.toList()));
    }

    @Override
    public LenderIdResponse getLenderIdByPortfolioName(String portfolioName, String lenderId) {
        logger.info("PortfolioServiceImpl - Inside getLenderIdByPortfolioName method");
        boolean existsByPortfolioName = portfolioDetailsRepository.existsByPortfolioName(portfolioName);
        if(!existsByPortfolioName){
            throw new NotFoundException(ERROR_PORTFOLIO_NOT_FOUND);
        }
        List<String> lenderIdList = portLoanDetailsRepository.findLenderIdByPortfolioNameAndLenderIdStartsWith(portfolioName, lenderId);
        return new LenderIdResponse(lenderIdList);
    }

    @Override
    public DelLoanIdResponse getDelLoanIdByLenderIdAndLenderName(String lenderId, String lenderName) {
        logger.info("PortfolioServiceImpl - Inside getDelLoanIdByLenderIdAndLenderName method");
        String delLoanId = portLoanDetailsRepository.findDelLoanIdByPortfolioNameAndLenderId(lenderName,lenderId);
        if(delLoanId==null) throw new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND_WITH_GIVEN_LENDER_NAME_AND_ID);
        return new DelLoanIdResponse(delLoanId);
    }

    @Override
    public PortLoanEscalationResponse fetchUpdatedEscalationCode(String delLoanId) {
        logger.info("PortfolioServiceImpl - Inside fetchUpdatedEscalationCode method");
        PortLoanEscalationHistory portLoanEscalationHistory = null;
        PortLoanEscalation portLoanEscalation = portLoanEscalationRepository.findByDelLoanId(delLoanId).get();
        String escalationCode = portLoanEscalation.getEscalation();
        if (escalationCode.equals(Escalation.Zero.value())) {
            portLoanEscalationHistory = portLoanEscalationHistoryRepository.findByDelLoanIdOrderByLastModifiedDateDesc(portLoanEscalation.getDelLoanId());
        }
        long nextEscalationValue = (portLoanEscalationHistory != null) ?
                Long.parseLong(portLoanEscalationHistory.getEscalation()) + 1 :
                Long.parseLong(escalationCode) + 1;
        return new PortLoanEscalationResponse(CommonUtils.getSequenceFormatOfEscalationCode(nextEscalationValue));
    }

    @Override
    public void updateEscalationCodeByDelLoanId(UpdateEscalationRequest updateEscalationRequest, TokenResponse tokenResponse){
        logger.info("PortfolioServiceImpl - Inside updateEscalationCodeByDelLoanId method");
        PortLoanEscalation portLoanEscalation = portLoanEscalationRepository.findByDelLoanId(updateEscalationRequest.getDelLoanId()).get();
        portLoanEscalationHistoryRepository.save(new PortLoanEscalationHistory(portLoanEscalation.getPortfolioDetailsId(), portLoanEscalation.getEscalation(), portLoanEscalation.getDelLoanId(),
                portLoanEscalation.getEscalatedBy(), portLoanEscalation.getEscalatedDate()));
        portLoanEscalationRepository.updateEscalationByDelLoanId(updateEscalationRequest.getComment(),
                updateEscalationRequest.getEscalation(), updateEscalationRequest.getDelLoanId(),
                tokenResponse.getUserId(), new Date());
        portLoanDetailsRepository.updateLoanStatusByDelLoanId(LoanStatus.ESCALATED, updateEscalationRequest.getDelLoanId());
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_UPDATE_ESCALATION_CODE,ACTIVITY_COMMENT_UPDATE_ESCALATION_CODE,updateEscalationRequest.getDelLoanId(),tokenResponse,null));
    }

    @Override
    public Page<PortLoanDocDetailsDTO> fetchLoanDocsSuccessRecords(Long portJobDetailsId, Pageable pageable) throws NotFoundException {
        logger.info("PortfolioServiceImpl - Inside fetchLoanDocsSuccessRecords method");
        return portLoanDocDetailsRepository.findAllByPortJobDetailsId(portJobDetailsId,pageable)
                .map(PortLoanDocDetails::getPortLoanDocDetailsDTO);
    }

    @Override
    public Page<PortLoanDocDetailsErrorDTO> fetchErrorRecordsOfPortLoanDocDetails(Long portJobDetailsId, UploadErrorType uploadErrorType, Pageable pageable) throws NotFoundException {
        logger.info("PortfolioServiceImpl - Inside fetchErrorRecordsOfPortLoanDocDetails method");

        Specification<PortLoanDocDetailsError> specification = new FilterBuilder<PortLoanDocDetailsError>()
                .equals(PORT_JOB_DETAILS_ID, portJobDetailsId)
                .equals(UPLOAD_ERROR_TYPE, uploadErrorType)
                .build();
        Page<PortLoanDocDetailsError> page = portLoanDocDetailsErrorRepository.findAll(specification, pageable);
        return page.map(PortLoanDocDetailsError::getPortLoanDocDetailsErrorDTO);
    }

    @Override
    public PortLoanAssigneeJobDetailsDTO fetchAssignPortLoansCounts(Long masterPortfolioId) {
        logger.info("PortfolioServiceImpl - Inside fetchAssignPortLoansCounts method");

        PortLoanAssigneeJobDetails portLoanAssigneeJobDetails = portLoanAssigneeJobDetailsRepository.
                findByMasterPortfolioIdAndJobStatusInAndDisplayStatus(masterPortfolioId, Arrays.asList(JobStatus.INPROGRESS, JobStatus.COMPLETED,
                        JobStatus.FAILED), Boolean.TRUE);
        if (Objects.nonNull(portLoanAssigneeJobDetails))
            return portLoanAssigneeJobDetails.getPortLoanAssigneeJobDetailsDTO();

        return null;
    }

    @Override
    public void closeAssignPortLoansStatus(Long masterPortfolioId) {
        logger.info("PortfolioServiceImpl - Inside closeAssignPortLoansStatus method");

        PortLoanAssigneeJobDetails portLoanAssigneeJobDetails = portLoanAssigneeJobDetailsRepository.
                findByMasterPortfolioIdAndJobStatusInAndDisplayStatus(masterPortfolioId, Arrays.asList(JobStatus.COMPLETED, JobStatus.FAILED),
                        Boolean.TRUE);
        portLoanAssigneeJobDetails.setDisplayStatus(Boolean.FALSE);
        portLoanAssigneeJobDetailsRepository.save(portLoanAssigneeJobDetails);
    }

    @Override
    public List<PortfolioNameNumberAndMasterPortfolioIdResponse> fetchPortfolioNameNumberAndMasterPortfolioId(TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside fetchPortfolioNameNumberAndMasterPortfolioId method");

        List<PortfolioNameNumberAndMasterPortfolioIdResponse> portfolioNameNumberAndMasterPortfolioIdResponses = new ArrayList<>();
        List<PortfolioNumberAndMasterPortfolioIdResponse> portfolioNumberAndMasterPortfolioIdResponseList= new ArrayList<>();
        List<String> portfolioNameList;
        if (tokenResponse.getRoleId() == RoleType.SuperAdmin.value() || tokenResponse.getRoleId() == RoleType.AdminData.value()
                || tokenResponse.getRoleId() == RoleType.TeamLeadData.value() || tokenResponse.getRoleId() == RoleType.AgentData.value() ||
                tokenResponse.getRoleId() == RoleType.AdminFinance.value() || tokenResponse.getRoleId() == RoleType.TeamLeadFinance.value() ||
                tokenResponse.getRoleId() == RoleType.AgentFinance.value()) {
            portfolioNameList = masterPortfolioRepository.findAllPortfolioName();
            for (String portfolioName : portfolioNameList) {
                List<String> portfolioNumberList = masterPortfolioRepository.findAllPortfolioNumberByPortfolioName(portfolioName);
                portfolioNumberAndMasterPortfolioIdResponseList = portfolioNumberList.stream()
                        .map(portfolioNumber -> new PortfolioNumberAndMasterPortfolioIdResponse(portfolioNumber,masterPortfolioRepository.findIdByPortfolioNameAndPortfolioNumber(portfolioName,portfolioNumber)))
                        .collect(Collectors.toList());
                portfolioNameNumberAndMasterPortfolioIdResponses.add(new PortfolioNameNumberAndMasterPortfolioIdResponse(portfolioName, portfolioNumberAndMasterPortfolioIdResponseList));
            }
        } else {
            Set<Long> userIdSet = new HashSet<>();
            if(tokenResponse.getRoleId() == RoleType.AgentOps.value()){
                userIdSet.add(tokenResponse.getUserId());
                portfolioNameList = portLoanAssigneeRepository.findAllDistByAssignToUserId(userIdSet);
                for (String portfolioName : portfolioNameList) {
                    List<String> portfolioNumberList = masterPortfolioRepository.findAllPortfolioNumberByPortfolioName(portfolioName, Boolean.TRUE);
                    portfolioNumberAndMasterPortfolioIdResponseList = portfolioNumberList.stream()
                            .map(portfolioNumber -> new PortfolioNumberAndMasterPortfolioIdResponse(portfolioNumber,masterPortfolioRepository.findIdByPortfolioNameAndPortfolioNumber(portfolioName,portfolioNumber)))
                            .collect(Collectors.toList());
                    portfolioNameNumberAndMasterPortfolioIdResponses.add(new PortfolioNameNumberAndMasterPortfolioIdResponse(portfolioName, portfolioNumberAndMasterPortfolioIdResponseList));
                }
            }else if(tokenResponse.getRoleId() == RoleType.TeamLeadOps.value()){
                userIdSet.add(tokenResponse.getUserId());
                userIdSet.addAll(userRolesRepository.findAllChildUserIdByParentUserId(tokenResponse.getUserId()));
                portfolioNameList = portLoanAssigneeRepository.findAllDistByAssignToUserId(userIdSet);
                for (String portfolioName : portfolioNameList) {
                    List<String> portfolioNumberList = masterPortfolioRepository.findAllPortfolioNumberByPortfolioName(portfolioName, Boolean.TRUE);
                    portfolioNumberAndMasterPortfolioIdResponseList = portfolioNumberList.stream()
                            .map(portfolioNumber -> new PortfolioNumberAndMasterPortfolioIdResponse(portfolioNumber,masterPortfolioRepository.findIdByPortfolioNameAndPortfolioNumber(portfolioName,portfolioNumber)))
                            .collect(Collectors.toList());
                    portfolioNameNumberAndMasterPortfolioIdResponses.add(new PortfolioNameNumberAndMasterPortfolioIdResponse(portfolioName, portfolioNumberAndMasterPortfolioIdResponseList));
                }
            }else if(tokenResponse.getRoleId() == RoleType.AdminOps.value()){
                userIdSet.add(tokenResponse.getUserId());
                userIdSet.addAll(userRolesRepository.findAllChildUserIdByParentUserId(tokenResponse.getUserId()));
                userIdSet.addAll(userRolesRepository.findAllDescendantChildUserIdByParentUserId(tokenResponse.getUserId()));
                portfolioNameList = portLoanAssigneeRepository.findAllDistByAssignToUserId(userIdSet);
                for (String portfolioName : portfolioNameList) {
                    List<String> portfolioNumberList = masterPortfolioRepository.findAllPortfolioNumberByPortfolioName(portfolioName, Boolean.TRUE);
                    portfolioNumberAndMasterPortfolioIdResponseList = portfolioNumberList.stream()
                            .map(portfolioNumber -> new PortfolioNumberAndMasterPortfolioIdResponse(portfolioNumber,masterPortfolioRepository.findIdByPortfolioNameAndPortfolioNumber(portfolioName,portfolioNumber)))
                            .collect(Collectors.toList());
                    portfolioNameNumberAndMasterPortfolioIdResponses.add(new PortfolioNameNumberAndMasterPortfolioIdResponse(portfolioName, portfolioNumberAndMasterPortfolioIdResponseList));
                }
            }
        }
        return portfolioNameNumberAndMasterPortfolioIdResponses;
    }

    @Override
    public AllAttachmentsResponse getAllAttachment(Long portLoanDetailsId) {
        logger.info("PortfolioServiceImpl - Inside getAllAttachment method");

        List<LoanAttachment> loanAttachments = loanAttachmentRepository.findAllByPortLoanDetailsId(portLoanDetailsId);
        List<LoanAttachmentResponse> loanAttachmentResponseList = loanAttachments.stream().map(loanAttachment ->
                        new LoanAttachmentResponse(loanAttachment.getId(), loanAttachment.getFilename(), loanAttachment.getFilePath(), loanAttachment.getLoanAttachmentType()))
                .collect(Collectors.toList());

        String delLoanId = portLoanDetailsRepository.findDelLoanIdById(portLoanDetailsId);
        List<PortLoanKycDetails> portLoanKycDetails = portLoanKycDetailsRepository.findAllByDelLoanId(delLoanId);
        List<KycDocumentResponse> kycDocumentResponseList = portLoanKycDetails.stream().map(portLoanKycDetail -> {
            String[] parts = portLoanKycDetail.getDocPath().split("/");
            String filename = parts[parts.length - 1];
            return new KycDocumentResponse(portLoanKycDetail.getId().toString(),filename, portLoanKycDetail.getDocPath(), portLoanKycDetail.getDocumentNumber(), portLoanKycDetail.getKycDocType());
        }).collect(Collectors.toList());

        return new AllAttachmentsResponse(loanAttachmentResponseList, kycDocumentResponseList);
    }

    @Override
    public void unSuppressPortLoans(UnSuppressPortLoansRequest unsuppressPortLoansRequest, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside unSuppressPortLoans method");

        for (Long portLoanDetailsId : unsuppressPortLoansRequest.getPortLoanDetailsIdList()) {
            Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findById(portLoanDetailsId);
            PortLoanDetailsInfo portLoanDetailsInfo = portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetailsId);

            if (optionalPortLoanDetails.isPresent() && portLoanDetailsInfo != null) {
                PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();

                portLoanDetailsInfo.setIsSuppressed(Boolean.FALSE);
                List<Comments> commentsList = new ArrayList<>(portLoanDetails.getComments());
                commentsList.add(new Comments(unsuppressPortLoansRequest.getComment()));
                portLoanDetails.setComments(commentsList);
                portLoanDetailsInfo.setLastModifiedBy(tokenResponse.getUserId().toString());
                portLoanDetailsInfo.setLastModifiedDate(new Date());
                portLoanDetails.setLastModifiedBy(tokenResponse.getUserId().toString());
                portLoanDetails.setLastModifiedDate(new Date());

                portLoanDetailsRepository.save(portLoanDetails);
                portLoanDetailsInfoRepository.save(portLoanDetailsInfo);

                producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_UNSUPPRESS_PORTFOLIO_LOAN, ACTIVITY_COMMENT_UNSUPPRESS_PORTFOLIO_LOAN, optionalPortLoanDetails.get().getDelLoanId(), tokenResponse, null));
            }
            else
                throw new InvalidException(PORTFOLIO_LOAN_NOT_FOUND);
        }
    }

    @Override
    public DeceasedAccountResponse setOwnershipIndicatorAsDeceased(String delLoanId, TokenResponse tokenResponse) {
        logger.info("PortfolioServiceImpl - Inside setOwnershipIndicatorAsDeceased method");

        Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId);
        if(optionalPortLoanDetails.isEmpty())
            throw new NotFoundException(ERROR_PORT_LOAN_DETAILS_NOT_FOUND);
        PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();
        Optional<PortLoanDetailsInfo> optionalPortLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()));
        if(optionalPortLoanDetailsInfo.isEmpty())
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND);
        PortLoanDetailsInfo portLoanDetailsInfo = optionalPortLoanDetailsInfo.get();
        if(portLoanDetailsInfo.getOwnershipIndicator() != null && portLoanDetailsInfo.getOwnershipIndicator().equals(OwnershipIndicator.DECEASED.value()))
            throw new AlreadyExistsException(ERROR_OWNERSHIP_INDICATOR_AS_DECEASED_ALREADY_EXIST);
        if(tokenResponse.getAuthority().equals(RoleType.AdminData.name())){
            portfolioUploadAsyncUtils.insertIntoPortLoanHistory(portLoanDetails,portLoanDetailsInfo);
            portLoanDetailsInfo.setOldOwnershipIndicator(portLoanDetailsInfo.getOwnershipIndicator());
            portLoanDetailsInfo.setOwnershipIndicator(OwnershipIndicator.DECEASED.value());
            portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
            producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_SET_OWNERSHIP_INDICATOR_AS_DECEASED, ACTIVITY_COMMENT_SET_OWNERSHIP_INDICATOR_AS_DECEASED, optionalPortLoanDetails.get().getDelLoanId(), tokenResponse, null));
            return new DeceasedAccountResponse(portLoanDetails.getDelLoanId());
        }else {
            if(portLoanDetails.getAssignedStatus().equals(AssignedStatus.UNASSIGNED))
                throw new InvalidException(ERROR_PORTFOLIO_LOAN_IS_NOT_ASSIGNED);
            Optional<PortLoanAssignee> optionalPortLoanAssignee = portLoanAssigneeRepository.findByPortLoanDetailsId(portLoanDetails.getId());
            if(optionalPortLoanAssignee.isEmpty())
                throw new NotFoundException(ERROR_PORT_LOAN_ASSIGNEE_DETAILS_NOT_FOUND);
            PortLoanAssignee portLoanAssignee = optionalPortLoanAssignee.get();
            Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
            if(userIdSet.contains(portLoanAssignee.getAssignToUserId())){
                if(portLoanDetailsInfo.getOwnershipIndicator().equals(OwnershipIndicator.DECEASED.value()))
                    throw new AlreadyExistsException(ERROR_OWNERSHIP_INDICATOR_AS_DECEASED_ALREADY_EXIST);
                portfolioUploadAsyncUtils.insertIntoPortLoanHistory(portLoanDetails,portLoanDetailsInfo);
                portLoanDetailsInfo.setOldOwnershipIndicator(portLoanDetailsInfo.getOwnershipIndicator());
                portLoanDetailsInfo.setOwnershipIndicator(OwnershipIndicator.DECEASED.value());
                portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
                producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_SET_OWNERSHIP_INDICATOR_AS_DECEASED, ACTIVITY_COMMENT_SET_OWNERSHIP_INDICATOR_AS_DECEASED, optionalPortLoanDetails.get().getDelLoanId(), tokenResponse, null));
                return new DeceasedAccountResponse(portLoanDetails.getDelLoanId());
            }else
                throw new InvalidException(ERROR_LOAN_IS_NOT_ASSIGNED_WITH_USER);
        }
    }

    @Override
    public void updateDocument(String id, String docType, MultipartFile files) {
        logger.info("PortfolioServiceImpl - Inside updateDocument method");
        if (LoanAttachmentType.getAllLoanNames().contains(docType)) {
            Optional<LoanAttachment> optionalLoanAttachment = loanAttachmentRepository.findById(id);
            if (optionalLoanAttachment.isPresent()) {
                LoanAttachment loanAttachment = optionalLoanAttachment.get();
                Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findById(loanAttachment.getPortLoanDetailsId());
                PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();
                String existingFilePath = loanAttachment.getFilePath();
                String filePath = moveFileToHistoryAndUploadDocument(existingFilePath, portLoanDetails, files);
                String[] parts = filePath.split("/");
                String fileName = parts[parts.length - 1];
                loanAttachment.setFilename(fileName);
                loanAttachment.setFilePath(filePath);
                loanAttachmentRepository.save(loanAttachment);
            }
        } else if (KycDocType.getAllKycNames().contains(docType)) {
            Optional<PortLoanKycDetails> optionalPortLoanKycDetails = portLoanKycDetailsRepository.findById(Long.valueOf(id));
            if (optionalPortLoanKycDetails.isPresent()) {
                PortLoanKycDetails portLoanKycDetails = optionalPortLoanKycDetails.get();
                String delLoanId = portLoanKycDetails.getDelLoanId();
                Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId);
                PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();
                String existingFilePath = portLoanKycDetails.getDocPath();
                String filePath = moveFileToHistoryAndUploadDocument(existingFilePath, portLoanDetails, files);
                portLoanKycDetails.setDocPath(filePath);
                portLoanKycDetailsRepository.save(portLoanKycDetails);
            }
        } else
            throw new NotFoundException(ERROR_INVALID_DOCUMENT);
    }

    @Override
    public List<UserNameAndUserIdResponse> fetchLastModifiedUserDetailsOfDeceased(String portfolioNumber, String portfolioName) {
        logger.info("PortfolioServiceImpl - Inside fetchLastModifiedUserDetailsOfDeceased method");
        if (portfolioNumber == null || portfolioName == null)
            throw new NotFoundException(ERROR_PORTFOLIO_NUMBER_OR_NAME_NOT_FOUND);

        List<User> fetchLastModifiedUserDetailsList = portLoanDetailsInfoRepository.fetchLastModifiedUserDetailsOfDeceased(portfolioNumber, portfolioName);
        if (fetchLastModifiedUserDetailsList.isEmpty())
            throw new NotFoundException(ERROR_DECEASED_ACCOUNT_NOT_FOUND);

        return fetchLastModifiedUserDetailsList.stream()
                .map(details -> new UserNameAndUserIdResponse(details.getUsername(), details.getId()))
                .collect(Collectors.toList());
    }

}



