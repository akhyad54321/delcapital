package com.del.app.service.serviceImpl;

import com.del.app.constants.ErrorMsgConstants;
import com.del.app.constants.LoanMsgConstants;
import com.del.app.dto.*;
import com.del.app.entity.*;
import com.del.app.enums.*;
import com.del.app.exception.AlreadyExistsException;
import com.del.app.exception.BadRequestException;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.properties.DocumentPath;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.*;
import com.del.app.request.*;
import com.del.app.response.*;
import com.del.app.service.ITaskRequestService;
import com.del.app.service.serviceImpl.specification.TaskRequestSpecification;
import com.del.app.service.serviceImpl.utils.TaskRequestServiceUtils;
import com.del.app.service.serviceImpl.utils.UploadDocumentServiceUtils;
import com.del.app.service.serviceImpl.utils.UserServiceUtils;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.MailUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.mail.MessagingException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.stream.Stream;

import static com.del.app.constants.ActivityMsgConstants.*;
import static com.del.app.constants.ErrorMsgConstants.TASK_REQUEST_EXISTS;
import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.ExcelMsgConstants.*;
import static com.del.app.constants.GeneralMsgConstants.*;
import static com.del.app.constants.LoanMsgConstants.*;
import static com.del.app.constants.NotificationMsgConstants.MAIL_SUBJECT_NOC_SENT_EMAIL_ID;
import static com.del.app.constants.TaskRequestMsgConstants.*;
import static com.del.app.constants.ValidationConstants.*;
import static com.del.app.utils.CommonUtils.validateAndThrowException;
import static com.del.app.utils.ConstantsUtils.*;

@Service
public class TaskRequestServiceImpl extends TaskRequestServiceUtils implements ITaskRequestService {

    private static final Logger logger = LogManager.getLogger(TaskRequestServiceImpl.class);

    @Autowired
    private TaskRequestRepository taskRequestRepository;

    @Autowired
    private UserRolesRepository userRolesRepository;

    @Autowired
    private PortLoanDetailsRepository portLoanDetailsRepository;
    @Autowired
    private PortLoanDetailsInfoRepository portLoanDetailsInfoRepository;

    @Autowired
    private LoanSettlementRepository loanSettlementRepository;

    @Autowired
    private JMSProducer producer;

    @Autowired
    private DocumentPath documentPath;

    @Autowired
    private UploadDocumentServiceUtils uploadDocumentServiceUtils;

    @Autowired
    private NotificationTemplateRepository notificationTemplateRepository;

    @Autowired
    private UserServiceUtils userServiceUtils;

    @Autowired
    private AttachmentRepository attachmentRepository;

    @Autowired
    private LoanAttachmentRepository loanAttachmentRepository;

    @Autowired
    private SuspenseEntryHistoryRepository suspenseEntryHistoryRepository;

    @Autowired
    private EditSuspenseEntryRepository editSuspenseEntryRepository;

    @Autowired
    private CustomizedSettlementRepository customizedSettlementRepository;

    @Autowired
    private PortLoanAssigneeRepository portLoanAssigneeRepository;

    @Autowired
    private PortLoanEscalationRepository portLoanEscalationRepository;

    @Autowired
    private UserProfileRequestRepository userProfileRequestRepository;

    @Autowired
    private  UserRepository userRepository;

    @Autowired
    private PaymentDirectTransferRequestRepository paymentDirectTransferRequestRepository;

    @Autowired
    private PaymentAccountStatementRepository paymentAccountStatementRepository;

    @Autowired
    private UpdateLoanDetailsRepository updateLoanDetailsRepository;

    @Autowired
    private PortLoanKycDetailsTempRepository portLoanKycDetailsTempRepository;
    @Autowired
    private PaymentLedgerTransferRequestRepository paymentLedgerTransferRequestRepository;


    // need to remove this method not used
    @Override
    public TaskResponseDTO createRequest(TaskRequestParameter taskRequestParameter, TokenResponse tokenResponse, List<MultipartFile> files) throws IOException {
        logger.info("TaskRequestServiceImpl - Inside createRequest method");
        List<Comments> comments = new ArrayList<>();
        TaskRequest taskRequest = new TaskRequest();
        List<Attachment> attachmentList = new ArrayList<>();
        if (taskRequestParameter.getRequestTitle() == null) {
            throw new NotFoundException(ERROR_NULL_REQUEST_TITLE);
        }
        taskRequest.setRequestTitle(taskRequestParameter.getRequestTitle());
        if (taskRequestParameter.getDescription() == null) {
            throw new NotFoundException(ERROR_NULL_DESCRIPTION);
        }
        taskRequest.setDescription(taskRequestParameter.getDescription());
        if (taskRequestParameter.getComments() == null || taskRequestParameter.getComments().isEmpty()) {
            throw new NotFoundException(ERROR_NULL_COMMENTS);
        }
        comments.add(new Comments(taskRequestParameter.getComments()));
        taskRequest.setComments(comments);
        if (taskRequestParameter.getRequestType() != null) {
            String regularExpression = REGEX_OF_REQUEST_TYPE;
            if (validateParameters(regularExpression, taskRequestParameter.getRequestType())) {
                taskRequest.setRequestType(CommonUtils.getRequestType(taskRequestParameter.getRequestType()));
            } else {
                throw new InvalidException(ERROR_INVALID_REQUEST_TYPE);
            }
        } else {
            throw new NotFoundException(ERROR_NULL_REQUEST_TYPE);
        }
        if (taskRequestParameter.getSeverityType() != null) {
            String regularExpression = REGEX_OF_SEVERITY_TYPE;
            if (validateParameters(regularExpression, taskRequestParameter.getSeverityType())) {
                taskRequest.setSeverityType(CommonUtils.getSeverityType(taskRequestParameter.getSeverityType()));
            } else {
                throw new InvalidException(ERROR_INVALID_SEVERITY_TYPE);
            }
        } else {
            throw new NotFoundException(ERROR_NULL_SEVERITY_TYPE);
        }
        taskRequest.setDelRequestNumber(createDelRequestNumber());
        taskRequest.setApplicationNo(generateApplicationNumber(taskRequest.getDelLoanId()));
        taskRequest.setAssignedTo(tokenResponse.getUserId());
        taskRequest.setRequestStatus(RequestStatusType.PENDING);
        taskRequest.setApprovalStatus(ApprovalStatus.PENDING);

        if (files != null) {
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    String filePath = uploadDocumentServiceUtils.uploadDocuments(file, documentPath.getRequestQueuesDocs(), taskRequest.getDelRequestNumber());
                    attachmentList.add(new Attachment(filePath, file.getOriginalFilename()));
                    taskRequest.setAttachments(attachmentList);
                }
            }
        }
        taskRequestRepository.save(taskRequest);
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_CREATE_NEW_REQUEST, ACTIVITY_COMMENT_CREATE_NEW_REQUEST, taskRequest.getDelLoanId(), tokenResponse));
        return taskRequest.getTaskResponseDTO();
    }

    @Override
    public TaskRequestDTO updateRequest(UpdateTaskRequest updateTaskRequest, String delRequestNumber, TokenResponse tokenResponse, List<MultipartFile> files) {
        logger.info("TaskRequestServiceImpl - Inside updateRequest method");

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(delRequestNumber)
                .orElseThrow(()->new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));

        saveTaskRequestHistory(taskRequest);

        List<Attachment> attachmentList = taskRequest.getAttachments();

        //agent and teamLead users cannot update RequestTitle
        if (!(tokenResponse.getAuthority().equals(RoleType.AgentOps.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name()) ||
                tokenResponse.getAuthority().equals(RoleType.AgentData.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name()) ||
                tokenResponse.getAuthority().equals(RoleType.AgentFinance.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadFinance.name())) && (updateTaskRequest.getRequestTitle() != null)) {
            taskRequest.setRequestTitle(updateTaskRequest.getRequestTitle());
        }

        if (updateTaskRequest.getRequestTitle() != null)
            taskRequest.setRequestTitle(updateTaskRequest.getRequestTitle());

        if (updateTaskRequest.getRequestStatus() != null) {
            if (validateParameters(REGEX_OF_REQUEST_STATUS, updateTaskRequest.getRequestStatus())) {
                taskRequest.setRequestStatus(CommonUtils.getRequestStatusType(updateTaskRequest.getRequestStatus()));
            } else {
                throw new InvalidException(ERROR_INVALID_REQUEST_STATUS);
            }
        }

        if (updateTaskRequest.getSeverityType() != null) {
            if (validateParameters(REGEX_OF_SEVERITY_TYPE, updateTaskRequest.getSeverityType())) {
                taskRequest.setSeverityType(CommonUtils.getSeverityType(updateTaskRequest.getSeverityType()));
            } else {
                throw new InvalidException(ERROR_INVALID_SEVERITY_TYPE);
            }
        }

        if (updateTaskRequest.getDescription() != null)
            taskRequest.setDescription(updateTaskRequest.getDescription());

        if (files != null) {
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    String filePath = uploadDocumentServiceUtils.uploadDocuments(file, documentPath.getRequestQueuesDocs(), taskRequest.getDelRequestNumber());
                    String[] parts = filePath.split("/");
                    String fileName = parts[parts.length - 1];
                    attachmentList.add(new Attachment(filePath, fileName));
                    taskRequest.setAttachments(attachmentList);
                }
            }
        }

        if (taskRequest.getRequestType().equals(RequestType.SETTLEMENT_REQUEST) && (taskRequest.getApprovalStatus().equals(ApprovalStatus.MODIFIED) || taskRequest.getApprovalStatus().equals(ApprovalStatus.SEND_BACK)))
            taskRequest.setApprovalStatus(ApprovalStatus.PENDING);

        if (taskRequest.getRequestType().equals(RequestType.NOC_REQUEST) && taskRequest.getApprovalStatus().equals(ApprovalStatus.SEND_BACK))
            taskRequest.setApprovalStatus(ApprovalStatus.PENDING);

        taskRequest.setRequestStatusChangedBy(tokenResponse.getUserId());
        taskRequestRepository.save(taskRequest);
        producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), ACTIVITY_COMMENT_UPDATE_REQUEST, taskRequest.getDelLoanId(), tokenResponse));
        producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(),taskRequest.getAssignedTo(),tokenResponse.getUsername(),CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()),NotificationCategory.TASK_REQUEST_UPDATED_NOTIFICATION));
        return taskRequest.getTaskRequestDTO();
    }

    @Override
    public List<CommentsDTO> addCommentToTaskRequest(String delRequestNumber, TokenResponse tokenResponse, AddCommentRequest addCommentRequest) {
        logger.info("TaskRequestServiceImpl - Inside addCommentToTaskRequest method");

        if (addCommentRequest.getComments().isEmpty())
            throw new BadRequestException(ERROR_COMMENT_MUST_NOT_BE_EMPTY);

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(delRequestNumber)
                .orElseThrow(()->new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));

        saveTaskRequestHistory(taskRequest);

        List<Comments> comments = taskRequest.getComments();
        comments.add(new Comments(addCommentRequest.getComments()));

        if (addCommentRequest.getComments() != null)
            taskRequest.setComments(comments);

        taskRequestRepository.save(taskRequest);
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_ADD_COMMENT_TO_TASK_REQUEST, addCommentRequest.getComments(), tokenResponse, taskRequest.getDelRequestNumber()));
        producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(),tokenResponse.getUserId(),tokenResponse.getUsername(),tokenResponse.getAuthority(),NotificationCategory.TASK_REQUEST_COMMENT_NOTIFICATION));

        return taskRequest.getTaskRequestDTO().getCommentsDTO();
    }

    @Override
    public TaskRequestDTO getTaskRequest(String delRequestNumber) {
        logger.info("TaskRequestServiceImpl - Inside getTaskRequest method");

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(delRequestNumber)
                .orElseThrow(() -> new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));

        return taskRequest.getTaskRequestDTO();
    }

    @Override
    public TaskRequestDTO approveTask(String delRequestNumber, TokenResponse tokenResponse) throws IOException, MessagingException {
        logger.info("TaskRequestServiceImpl - Inside approveTask method");

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(delRequestNumber)
                .orElseThrow(()->new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));

        if(taskRequest.getIsCancelRequest() == Boolean.TRUE)
            throw new InvalidException(ERROR_REQUEST_ALREADY_CANCELLED);

        if (taskRequest.getApprovalStatus() == ApprovalStatus.APPROVED)
            throw new AlreadyExistsException(ERROR_TASK_REQUEST_WITH_DEL_REQUEST_ID_ALREADY_HAVE_APPROVAL_STATUS_WITH_APPROVED);
        else if (taskRequest.getRequestStatus() == RequestStatusType.PENDING && taskRequest.getApprovalStatus() != ApprovalStatus.SEND_BACK && taskRequest.getApprovalStatus() != ApprovalStatus.REJECTED) {
            TaskRequestDTO taskRequestDTO = changeRequestStatus(taskRequest, ApprovalStatus.APPROVED, taskRequest.getAssignedTo(), tokenResponse);
            producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), TASK_REQUEST_STATUS_CHANGES_TO_APPROVED, tokenResponse, taskRequestDTO.getDelRequestNumber()));
            return taskRequestDTO;
        } else
            throw new InvalidException(ERROR_TASK_REQUEST_STATUS_CLOSED_APPROVAL_STATUS_REJECTED_OR_SEND_BACK);
    }

    @Override
    public TaskRequestDTO rejectTask(RejectTaskRequest rejectTaskRequest, TokenResponse tokenResponse) throws IOException, MessagingException {
        logger.info("TaskRequestServiceImpl - Inside rejectTask method");

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(rejectTaskRequest.getDelRequestNumber())
                .orElseThrow(()->new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));

        if (taskRequest.getApprovalStatus() == ApprovalStatus.REJECTED)
            throw new AlreadyExistsException(ERROR_TASK_REQUEST_WITH_DEL_REQUEST_ID_ALREADY_HAVE_APPROVAL_STATUS_WITH_REJECTED);

        if(taskRequest.getIsCancelRequest() == Boolean.TRUE)
            throw new InvalidException(ERROR_REQUEST_ALREADY_CANCELLED);

        else if (taskRequest.getRequestStatus() == RequestStatusType.PENDING && taskRequest.getApprovalStatus() != ApprovalStatus.SEND_BACK && taskRequest.getApprovalStatus() != ApprovalStatus.APPROVED) {
            taskRequest.setReason(rejectTaskRequest.getRejectReason());
            if (taskRequest.getRequestType().equals(RequestType.SETTLEMENT_REQUEST)) {
                Optional<LoanSettlement> loanSettlementOptional = loanSettlementRepository.findByTaskRequestId(taskRequest.getId());
                if (loanSettlementOptional.isEmpty())
                    throw new NotFoundException(ERROR_LOAN_SETTLEMENT_NOT_FOUND);
                LoanSettlement loanSettlement = loanSettlementOptional.get();
                loanSettlement.setReason(rejectTaskRequest.getRejectReason());
                loanSettlement.setSettlementStatus(SettlementStatus.REJECTED);
                loanSettlementRepository.save(loanSettlement);
            }
            TaskRequestDTO taskRequestDTO = changeRequestStatus(taskRequest, ApprovalStatus.REJECTED, taskRequest.getAssignedTo(), tokenResponse);
            producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), TASK_REQUEST_STATUS_CHANGES_TO_REJECTED, tokenResponse, taskRequestDTO.getDelRequestNumber()));
            return taskRequestDTO;
        } else
            throw new InvalidException(ERROR_TASK_REQUEST_STATUS_CLOSED_APPROVAL_STATUS_APPROVED_OR_SEND_BACK);
    }

    @Override
    public TaskRequestDTO sendBackTask(SendBackTaskRequest sendBackTaskRequest, TokenResponse tokenResponse) throws IOException, MessagingException {
        logger.info("TaskRequestServiceImpl - Inside sendBackTask method");

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(sendBackTaskRequest.getDelRequestNumber())
                .orElseThrow(()->new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));

        if(taskRequest.getIsCancelRequest() == Boolean.TRUE)
            throw new InvalidException(ERROR_REQUEST_ALREADY_CANCELLED);

        if (taskRequest.getApprovalStatus() == ApprovalStatus.SEND_BACK)
            throw new AlreadyExistsException(ERROR_TASK_REQUEST_WITH_DEL_REQUEST_ID_ALREADY_HAVE_APPROVAL_STATUS_WITH_SEND_BACK);

        else {
            if (taskRequest.getRequestStatus() == RequestStatusType.PENDING && taskRequest.getApprovalStatus() != ApprovalStatus.APPROVED && taskRequest.getApprovalStatus() != ApprovalStatus.REJECTED) {
                taskRequest.setReason(sendBackTaskRequest.getReason());
                TaskRequestDTO taskRequestDTO = changeRequestStatus(taskRequest, ApprovalStatus.SEND_BACK, taskRequest.getAssignedTo(), tokenResponse);
                producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), TASK_REQUEST_STATUS_CHANGES_TO_SEND_BACK, tokenResponse, taskRequestDTO.getDelRequestNumber()));
                return taskRequestDTO;
            } else
                throw new InvalidException(ERROR_TASK_REQUEST_STATUS_CLOSED_APPROVAL_STATUS_APPROVED_OR_REJECTED);
        }
    }

    @Override
    public NocResponse requestNoc(String comments, String delLoanId, TokenResponse tokenResponse, MultipartFile[] files) {
        logger.info("TaskRequestServiceImpl - Inside requestNoc method");


        if (Boolean.TRUE.equals(taskRequestRepository.existsByDelLoanIdAndRequestTypeAndRequestStatusNot(delLoanId, RequestType.NOC_REQUEST, RequestStatusType.CLOSED)))
            throw new AlreadyExistsException(ERROR_TASK_REQUEST_WITH_DEL_LOAN_ID_ALREADY_EXIST);
        else {
            PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId)
                    .orElseThrow(() -> new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND));

            Optional<PortLoanDetailsInfo> OptionalPortLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()));

            PortLoanDetailsInfo portLoanDetailsInfo = OptionalPortLoanDetailsInfo.get();

            if (portLoanDetailsInfo.getIsSuppressed().equals(Boolean.TRUE))
                throw new AlreadyExistsException(ERROR_LOAN_ALREADY_SUPPRESSED);

            if (portLoanDetails.getLoanStatus().equals(LoanStatus.OPEN))
                throw new InvalidException(ERROR_LOAN_STATUS_IS_NOT_CLOSED_OR_SETTLED);

            Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);

            if (!tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) &&
                    (!userIdSet.contains(portLoanAssigneeRepository.findAssignToUserIdByPortLoanDetailsId(portLoanDetails.getId()))))
                throw new InvalidException(ERROR_LOAN_IS_NOT_ASSIGNED_TO_THIS_USER);

            TaskRequest taskRequest = new TaskRequest(NOC_REQUEST_TITLE, SeverityType.HIGH, portLoanDetails.getDelLoanId(),
                    generateApplicationNumber(portLoanDetails.getDelLoanId()), createDelRequestNumber(),
                    RequestType.NOC_REQUEST, comments, RequestStatusType.PENDING, ApprovalStatus.PENDING,
                    tokenResponse.getUserId());
            taskRequestRepository.save(taskRequest);

            List<Attachment> attachmentList = new ArrayList<>();
            if (files != null) {
                for (MultipartFile file : files) {
                    if (!file.isEmpty()) {
                        String filePath = uploadDocumentServiceUtils.uploadDocuments(file, documentPath.getRequestQueuesDocs(), taskRequest.getDelRequestNumber());
                        String[] parts = filePath.split("/");
                        String fileName = parts[parts.length - 1];
                        attachmentList.add(new Attachment(filePath, fileName));
                        taskRequest.setAttachments(attachmentList);
                    }
                }
                taskRequest.setAttachments(attachmentList);
                attachmentRepository.saveAll(attachmentList);
                taskRequestRepository.save(taskRequest);
            }

            producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(), taskRequest.getAssignedTo(), tokenResponse.getUsername(), CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()), NotificationCategory.TASK_REQUEST_CREATED_NOTIFICATION));
            producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), ACTIVITY_COMMENT_REQUEST_NOC, delLoanId, tokenResponse));
            return new NocResponse(taskRequest.getDelRequestNumber());
        }
    }

    @Override
    public LoanSettlementTaskResponse createLoanSettlementRequest(LoanSettlementRequest loanSettlementRequest, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceImpl - Inside createLoanSettlementRequest method");

        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(loanSettlementRequest.getDelLoanId())
                .orElseThrow(() -> new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND));

        if (Boolean.TRUE.equals(portLoanDetails.getIsDelLoan()))
            throw new InvalidException(ERROR_NOT_ALLOWED_TO_CREATE_REQUEST_FOR_DEL_LOANS);

        PortLoanDetailsInfo portLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()))
                .orElseThrow(() -> new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND));

        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);

        if (Boolean.TRUE.equals(portLoanDetailsInfo.getIsSuppressed()))
            throw new AlreadyExistsException(ERROR_LOAN_ALREADY_SUPPRESSED);

        if (!tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) &&
                (!userIdSet.contains(portLoanAssigneeRepository.findAssignToUserIdByPortLoanDetailsId(portLoanDetails.getId()))))
            throw new InvalidException(ERROR_LOAN_IS_NOT_ASSIGNED_TO_THIS_USER);

        if (Stream.of(LoanStatus.CLOSED, LoanStatus.SETTLED).anyMatch(loanStatus -> loanStatus.equals(portLoanDetails.getLoanStatus())))
            throw new InvalidException(ERROR_LOAN_STATUS_IS_CLOSED_OR_SETTLED);

        String escalationCode = portLoanEscalationRepository.findEscalationCodeByDelLoanId(loanSettlementRequest.getDelLoanId());
        if (!escalationCode.equals(Escalation.Zero.value())) throw new InvalidException(ERROR_LOAN_IS_ESCALATED);

        taskRequestRepository.findByDelLoanIdAndRequestTypeAndRequestStatus(RequestType.SETTLEMENT_REQUEST, loanSettlementRequest.getDelLoanId())
                .ifPresent(taskRequest -> {
                    throw new AlreadyExistsException(taskRequest.getDelRequestNumber() + ERROR_REQUEST_ALREADY_BEEN_CREATED);
                });

        LocalDate startDate;
        LocalDate endDate;

        if (Objects.equals(CommonUtils.getModeOfPayment(loanSettlementRequest.getModeOfPayment()), ModeOfPayment.Lumpsum)) {

            if (!(loanSettlementRequest.getPaymentDate().isBefore(LocalDate.now().plusYears(1)) ||
                    loanSettlementRequest.getPaymentDate().isEqual(LocalDate.now().plusYears(1))))
                throw new InvalidException(ERROR_PAYMENT_DATE_SHOULD_BEFORE_SETTLEMENT_END_DATE);

            if (loanSettlementRequest.getSettlementAmountAgreed().compareTo(new BigDecimal(0)) <= 0)
                throw new InvalidException(ERROR_AMOUNT_AGREED_SHOULD_NOT_BE_LESS_THAN_ONE_RUPEES);

            LoanSettlement loanSettlement = new LoanSettlement();
            loanSettlement.setModeOfPayment(CommonUtils.getModeOfPayment(loanSettlementRequest.getModeOfPayment()));
            loanSettlement.setSettlementAmountAgreed(loanSettlementRequest.getSettlementAmountAgreed());
            loanSettlement.setPaymentDate(convertDate(loanSettlementRequest.getPaymentDate()));
            loanSettlement.setDelUniqueId(portLoanDetails.getDelLoanId());
            loanSettlement.setInterestRate(BigDecimal.valueOf(0));
            loanSettlement.setIsDelLoan(Boolean.FALSE);

            return saveSettlement(loanSettlement, loanSettlementRequest, tokenResponse);
        } else if (Objects.equals(CommonUtils.getModeOfPayment(loanSettlementRequest.getModeOfPayment()), ModeOfPayment.Installment)) {

            if (!(loanSettlementRequest.getInstallmentType().equals(InstallmentType.DAILY) || loanSettlementRequest.getInstallmentType().equals(InstallmentType.WEEKLY) || loanSettlementRequest.getInstallmentType().equals(InstallmentType.MONTHLY)))
                throw new InvalidException(ERROR_INVALID_INSTALLMENT_TYPE);

            startDate = loanSettlementRequest.getInstallmentStartDate();
            endDate = loanSettlementRequest.getInstallmentEndDate();
            long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);

            if (daysBetween > DAYS_IN_YEAR)
                throw new InvalidException(ERROR_INCORRECT_END_DATE);

            if (startDate.isEqual(endDate))
                throw new InvalidException(ERROR_INSTALLMENT_START_AND_END_DATE_SAME);

            if (loanSettlementRequest.getSettlementAmountAgreed().compareTo(new BigDecimal(0)) <= 0)
                throw new InvalidException(ERROR_AMOUNT_AGREED_SHOULD_NOT_BE_LESS_THAN_ONE_RUPEES);

            if (loanSettlementRequest.getInstallmentType().equals(InstallmentType.MONTHLY)) {
                if (startDate.getDayOfMonth() == TWENTY_NINE || startDate.getDayOfMonth() == THIRTY || startDate.getDayOfMonth() == THIRTY_ONE)
                    throw new InvalidException(ERROR_NOT_ALLOWED_INSTALLMENT_START_DATE);
                if (endDate.getDayOfMonth() == TWENTY_NINE || endDate.getDayOfMonth() == THIRTY || endDate.getDayOfMonth() == THIRTY_ONE)
                    throw new InvalidException(ERROR_NOT_ALLOWED_INSTALLMENT_END_DATE);
                if (endDate.getDayOfMonth() != startDate.getDayOfMonth())
                    throw new InvalidException(ERROR_DAY_OF_START_AND_END_MUST_BE_SAME);
            }

            LoanSettlement loanSettlement = new LoanSettlement();

            loanSettlement.setModeOfPayment(CommonUtils.getModeOfPayment(loanSettlementRequest.getModeOfPayment()));
            loanSettlement.setInstallmentType(loanSettlementRequest.getInstallmentType());
            loanSettlement.setInstallmentStartDate(convertDate(startDate));
            loanSettlement.setInstallmentEndDate(convertDate(endDate));
            loanSettlement.setSettlementAmountAgreed(loanSettlementRequest.getSettlementAmountAgreed());
            loanSettlement.setDelUniqueId(portLoanDetails.getDelLoanId());
            loanSettlement.setInterestRate(BigDecimal.valueOf(0));
            loanSettlement.setIsDelLoan(Boolean.FALSE);

            if (loanSettlementRequest.getInstallmentType().equals(InstallmentType.WEEKLY)) {
                if (!loanSettlementRequest.getInstallmentDay().name().equals(startDate.getDayOfWeek().name()))
                    throw new InvalidException(ERROR_SETTLEMENT_START_DATE_AND_INSTALLMENT_DAY_MISMATCHED);

                if (!loanSettlementRequest.getInstallmentDay().name().equals(endDate.getDayOfWeek().name()))
                    throw new InvalidException(ERROR_SETTLEMENT_END_DATE_AND_INSTALLMENT_DAY_MISMATCHED);

                loanSettlement.setInstallmentDay(loanSettlementRequest.getInstallmentDay());
            }

            InstallmentValidateResponse installmentValidateResponse = validateInstallmentRequest(new InstallmentValidateRequest(
                    loanSettlementRequest.getInstallmentType(), loanSettlementRequest.getSettlementAmountAgreed(),
                    startDate, endDate));

            if (!Objects.equals(installmentValidateResponse.getNoOfInstallment(), loanSettlementRequest.getNoOfInstallment())
                    || installmentValidateResponse.getInstallmentAmount().compareTo(loanSettlementRequest.getInstallmentAmount()) != 0)
                throw new InvalidException(ERROR_INSTALLMENT_AMOUNT + installmentValidateResponse.getInstallmentAmount() + AND_NO_OF_INSTALLMENT + installmentValidateResponse.getNoOfInstallment());

            loanSettlement.setInstallmentAmount(loanSettlementRequest.getInstallmentAmount());

            loanSettlement.setNoOfInstallment(loanSettlementRequest.getNoOfInstallment());

            return saveSettlement(loanSettlement, loanSettlementRequest, tokenResponse);
        } else if (Objects.equals(CommonUtils.getModeOfPayment(loanSettlementRequest.getModeOfPayment()), ModeOfPayment.Customized)) {

            startDate = loanSettlementRequest.getSettlementStartPeriod();
            endDate = loanSettlementRequest.getSettlementEndPeriod();
            long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);

            if (daysBetween > DAYS_IN_YEAR)
                throw new InvalidException(ERROR_INVALID_START_AND_END_DATE);

            if (loanSettlementRequest.getSettlementAmountAgreed().compareTo(new BigDecimal(0)) <= 0)
                throw new InvalidException(ERROR_AMOUNT_AGREED_SHOULD_NOT_BE_LESS_THAN_ONE_RUPEES);

            LoanSettlement loanSettlement = new LoanSettlement();
            loanSettlement.setModeOfPayment(CommonUtils.getModeOfPayment(loanSettlementRequest.getModeOfPayment()));
            loanSettlement.setSettlementAmountAgreed(loanSettlementRequest.getSettlementAmountAgreed());
            loanSettlement.setSettlementStartPeriod(convertDate(startDate));
            loanSettlement.setSettlementEndPeriod(convertDate(endDate));
            loanSettlement.setDelUniqueId(portLoanDetails.getDelLoanId());
            loanSettlement.setInterestRate(BigDecimal.valueOf(0));
            loanSettlement.setIsDelLoan(Boolean.FALSE);

            CustomizedSettlement customizedSettlement = createCustomizedSettlement(loanSettlementRequest);

            LoanSettlementTaskResponse loanSettlementTaskResponse = saveSettlement(loanSettlement, loanSettlementRequest, tokenResponse);

            customizedSettlement.setLoanSettlementId(loanSettlement.getId());

            customizedSettlementRepository.save(customizedSettlement);

            return loanSettlementTaskResponse;

        } else throw new InvalidException(ERROR_INVALID_MODE_OF_PAYMENT);
    }

    @Override
    public LoanSettlementTaskResponse modifyLoanSettlementRequest(String delRequestNumber, LoanSettlementModifyRequest loanSettlementModifyRequest,
                                                                  TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceImpl - Inside modifyLoanSettlementRequest method");

        LocalDate startDate;
        LocalDate endDate;

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumberAndRequestType(delRequestNumber, RequestType.SETTLEMENT_REQUEST)
                .orElseThrow(()->new NotFoundException(ERROR_DEL_REQUEST_NUMBER_OR_TYPE_NOT_FOUND));

        if (!(taskRequest.getRequestStatus().equals(RequestStatusType.PENDING) || taskRequest.getRequestStatus().equals(RequestStatusType.REOPEN)))
            throw new InvalidException(REQUEST_IS_CLOSED);

        if(taskRequest.getIsCancelRequest() == Boolean.TRUE)
            throw new InvalidException(ERROR_REQUEST_ALREADY_CANCELLED);

        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(taskRequest.getDelLoanId())
                .orElseThrow(()->new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND));

        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);

        if (tokenResponse.getAuthority().equals(RoleType.AdminOps.name()) && (!userIdSet.contains(taskRequest.getAssignedTo())))
            throw new InvalidException(ERROR_ADMIN_CAN_ONLY_MODIFY_REQUEST_CREATED_BY_HIM_OR_UNDER_HIS_CHILD);

        if (!tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) &&
                (!userIdSet.contains(portLoanAssigneeRepository.findAssignToUserIdByPortLoanDetailsId(portLoanDetails.getId()))))
            throw new InvalidException(ERROR_LOAN_IS_NOT_ASSIGNED_TO_THIS_USER);

        if (portLoanDetails.getLoanStatus().equals(LoanStatus.CLOSED) || portLoanDetails.getLoanStatus().equals(LoanStatus.SETTLED))
            throw new InvalidException(ERROR_LOAN_STATUS_IS_CLOSED_OR_SETTLED);

        String escalationCode = portLoanEscalationRepository.findEscalationCodeByDelLoanId(taskRequest.getDelLoanId());
        if (!escalationCode.equals(Escalation.Zero.value())) throw new InvalidException(ERROR_LOAN_IS_ESCALATED);

        LoanSettlement loanSettlement = loanSettlementRepository.findByTaskRequestId(taskRequest.getId())
                .orElseThrow(()->new NotFoundException(ERROR_LOAN_SETTLEMENT_NOT_FOUND));

        LoanSettlementHistory loanSettlementHistory = new LoanSettlementHistory(loanSettlement.getId(), loanSettlement.getModeOfPayment(),
                loanSettlement.getSettlementAmountAgreed(), loanSettlement.getSettlementStartPeriod(),
                loanSettlement.getSettlementEndPeriod(), loanSettlement.getPaymentDate(), loanSettlement.getWaiverAmount(),
                loanSettlement.getInstallmentType(), loanSettlement.getInstallmentStartDate(),
                loanSettlement.getInstallmentEndDate(), loanSettlement.getInstallmentDay(), loanSettlement.getNoOfInstallment(),
                loanSettlement.getInstallmentAmount(), loanSettlement.getInterestRate(), loanSettlement.getIsDelLoan(), taskRequest.getId());

        if (!loanSettlement.getModeOfPayment().name().equals(loanSettlementModifyRequest.getModeOfPayment()))
            throw new InvalidException(ERROR_MODE_OF_PAYMENT);

        if (Objects.equals(CommonUtils.getModeOfPayment(loanSettlementModifyRequest.getModeOfPayment()), ModeOfPayment.Lumpsum)) {

            if (!(loanSettlementModifyRequest.getPaymentDate().isBefore(LocalDate.now().plusYears(1)) ||
                    loanSettlementModifyRequest.getPaymentDate().isEqual(LocalDate.now().plusYears(1))))
                throw new InvalidException(ERROR_PAYMENT_DATE_SHOULD_BEFORE_SETTLEMENT_END_DATE);

            if (loanSettlementModifyRequest.getSettlementAmountAgreed().compareTo(new BigDecimal(0)) <= 0)
                throw new InvalidException(ERROR_AMOUNT_AGREED_SHOULD_NOT_BE_LESS_THAN_ONE_RUPEES);

            loanSettlement.setSettlementAmountAgreed(loanSettlementModifyRequest.getSettlementAmountAgreed());
            loanSettlement.setPaymentDate(convertDate(loanSettlementModifyRequest.getPaymentDate()));

            return saveSettlement(delRequestNumber, loanSettlementHistory, loanSettlement, loanSettlementModifyRequest,
                    taskRequest, tokenResponse);

        } else if (Objects.equals(CommonUtils.getModeOfPayment(loanSettlementModifyRequest.getModeOfPayment()), ModeOfPayment.Installment)) {

            if (!(loanSettlementModifyRequest.getInstallmentType().equals(InstallmentType.DAILY) || loanSettlementModifyRequest.getInstallmentType().equals(InstallmentType.WEEKLY) || loanSettlementModifyRequest.getInstallmentType().equals(InstallmentType.MONTHLY)))
                throw new InvalidException(ERROR_INVALID_INSTALLMENT_TYPE);

            startDate = loanSettlementModifyRequest.getInstallmentStartDate();
            endDate = loanSettlementModifyRequest.getInstallmentEndDate();
            long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);

            if (daysBetween > DAYS_IN_YEAR)
                throw new InvalidException(ERROR_INCORRECT_END_DATE);

            if (startDate.isEqual(endDate))
                throw new InvalidException(ERROR_INSTALLMENT_START_AND_END_DATE_SAME);

            if (loanSettlementModifyRequest.getSettlementAmountAgreed().compareTo(new BigDecimal(0)) <= 0)
                throw new InvalidException(ERROR_AMOUNT_AGREED_SHOULD_NOT_BE_LESS_THAN_ONE_RUPEES);

            if (loanSettlementModifyRequest.getInstallmentType().equals(InstallmentType.MONTHLY)) {
                if (startDate.getDayOfMonth() == TWENTY_NINE || startDate.getDayOfMonth() == THIRTY || startDate.getDayOfMonth() == THIRTY_ONE)
                    throw new InvalidException(ERROR_NOT_ALLOWED_INSTALLMENT_START_DATE);
                if (endDate.getDayOfMonth() == TWENTY_NINE || endDate.getDayOfMonth() == THIRTY || endDate.getDayOfMonth() == THIRTY_ONE)
                    throw new InvalidException(ERROR_NOT_ALLOWED_INSTALLMENT_END_DATE);
                if (endDate.getDayOfMonth() != startDate.getDayOfMonth())
                    throw new InvalidException(ERROR_DAY_OF_START_AND_END_MUST_BE_SAME);
            }

            loanSettlement.setInstallmentType(loanSettlementModifyRequest.getInstallmentType());
            loanSettlement.setInstallmentStartDate(convertDate(startDate));
            loanSettlement.setInstallmentEndDate(convertDate(endDate));
            loanSettlement.setSettlementAmountAgreed(loanSettlementModifyRequest.getSettlementAmountAgreed());

            if (loanSettlementModifyRequest.getInstallmentType().equals(InstallmentType.WEEKLY)) {
                if (!loanSettlementModifyRequest.getInstallmentDay().name().equals(startDate.getDayOfWeek().name()))
                    throw new InvalidException(ERROR_SETTLEMENT_START_DATE_AND_INSTALLMENT_DAY_MISMATCHED);

                if (!loanSettlementModifyRequest.getInstallmentDay().name().equals(endDate.getDayOfWeek().name()))
                    throw new InvalidException(ERROR_SETTLEMENT_END_DATE_AND_INSTALLMENT_DAY_MISMATCHED);

                loanSettlement.setInstallmentDay(loanSettlementModifyRequest.getInstallmentDay());
            }

            InstallmentValidateResponse installmentValidateResponse = validateInstallmentRequest(new InstallmentValidateRequest(
                    loanSettlementModifyRequest.getInstallmentType(), loanSettlementModifyRequest.getSettlementAmountAgreed(),
                    loanSettlementModifyRequest.getInstallmentStartDate(), loanSettlementModifyRequest.getInstallmentEndDate()));

            if (!Objects.equals(installmentValidateResponse.getNoOfInstallment(), loanSettlementModifyRequest.getNoOfInstallment())
                    || installmentValidateResponse.getInstallmentAmount().compareTo(loanSettlementModifyRequest.getInstallmentAmount()) != 0)
                throw new InvalidException(ERROR_INSTALLMENT_AMOUNT + installmentValidateResponse.getInstallmentAmount() + AND_NO_OF_INSTALLMENT + installmentValidateResponse.getNoOfInstallment());

            loanSettlement.setInstallmentAmount(loanSettlementModifyRequest.getInstallmentAmount());
            loanSettlement.setNoOfInstallment(loanSettlementModifyRequest.getNoOfInstallment());

            return saveSettlement(delRequestNumber, loanSettlementHistory, loanSettlement, loanSettlementModifyRequest,
                    taskRequest, tokenResponse);

        } else if (Objects.equals(CommonUtils.getModeOfPayment(loanSettlementModifyRequest.getModeOfPayment()), ModeOfPayment.Customized)) {

            startDate = loanSettlementModifyRequest.getSettlementStartPeriod();
            endDate = loanSettlementModifyRequest.getSettlementEndPeriod();
            long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);

            if (daysBetween > DAYS_IN_YEAR)
                throw new InvalidException(ERROR_INVALID_START_AND_END_DATE);

            if (loanSettlementModifyRequest.getSettlementAmountAgreed().compareTo(new BigDecimal(0)) <= 0)
                throw new InvalidException(ERROR_AMOUNT_AGREED_SHOULD_NOT_BE_LESS_THAN_ONE_RUPEES);

            loanSettlement.setSettlementAmountAgreed(loanSettlementModifyRequest.getSettlementAmountAgreed());
            loanSettlement.setSettlementStartPeriod(convertDate(loanSettlementModifyRequest.getSettlementStartPeriod()));
            loanSettlement.setSettlementEndPeriod(convertDate(loanSettlementModifyRequest.getSettlementEndPeriod()));

            Optional<CustomizedSettlement> existingCustomizedSettlement = customizedSettlementRepository.findByLoanSettlementId(loanSettlement.getId());
            if (existingCustomizedSettlement.isEmpty())
                throw new NotFoundException(ERROR_CUSTOMIZED_SETTLEMENT_NOT_FOUND);

            CustomizedSettlement customizedSettlement = modifyCustomizedSettlement(loanSettlementModifyRequest, existingCustomizedSettlement.get());

            LoanSettlementTaskResponse loanSettlementTaskResponse = saveSettlement(delRequestNumber, loanSettlementHistory, loanSettlement, loanSettlementModifyRequest,
                    taskRequest, tokenResponse);

            customizedSettlementRepository.save(customizedSettlement);

            return loanSettlementTaskResponse;
        } else throw new InvalidException(ErrorMsgConstants.INVALID_MODE_OF_PAYMENT);
    }

    @Override
    public void generateNoc(String delRequestNumber, TokenResponse tokenResponse) throws IOException {
        logger.info("TaskRequestServiceImpl - Inside generateNoc method");

        generateNocDocument(delRequestNumber,tokenResponse);
    }

    // need to remove this method not used
    @Override
    public String refreshNoc(String delRequestNumber, TokenResponse tokenResponse) throws IOException {
        logger.info("TaskRequestServiceImpl - Inside refreshNoc method");

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(delRequestNumber)
                .orElseThrow(() -> new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));

        if (!(taskRequest.getApprovalStatus() == ApprovalStatus.APPROVED && taskRequest.getRequestType() == RequestType.NOC_REQUEST))
            throw new InvalidException(ERROR_NOT_NOC_REQUEST_NOT_APPROVED);

        String nocDocumentPath = documentPath.getMyTaskDocs();

        if (!Files.exists(Paths.get(nocDocumentPath)))
            throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

        File checkNocDocumentExistence = new File(documentPath.getMyTaskDocs() + taskRequest.getDelLoanId() + "/" + NOC_FILE_NAME);
        if (!checkNocDocumentExistence.exists())
            throw new NotFoundException(ERROR_NOC_DOCUMENT_NOT_FOUND);

        String htmlContent = updateHtmlContent(nocDocumentPath, taskRequest.getDelLoanId());
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_REFRESH_NOC, ACTIVITY_COMMENT_REFRESH_NOC, taskRequest.getDelLoanId(), tokenResponse));
        return htmlContent;
    }

    @Override
    public AssignTaskToUserResponse assignTask(AssignTaskToUserRequest assignTaskToUserRequest, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceImpl - Inside assignTask method");
        Set<String> delRequestNumbers = assignTaskToUserRequest.getDelRequestNo();
        Set<TaskRequest> taskRequestSet = taskRequestRepository.findByDelRequestNumberIn(delRequestNumbers);
        List<Long> adminRoleIdList  =List.of((long) RoleType.AdminOps.value(),(long) RoleType.AdminData.value(),(long) RoleType.AdminFinance.value());
        if (taskRequestSet.isEmpty())
            throw new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND);
        if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name())) {
            List<String> successdelRequestNumberList = new ArrayList<>();
            List<String> errordelRequestNumberList = new ArrayList<>();
            for (TaskRequest taskRequest : taskRequestSet) {
                if (taskRequest.getAssignedTo().equals(assignTaskToUserRequest.getUserId()) || taskRequest.getRequestStatus().equals(RequestStatusType.CLOSED) || taskRequest.getRequestStatus().equals(RequestStatusType.PENDING)) {
                    errordelRequestNumberList.add(taskRequest.getDelRequestNumber());
                    continue;
                }
                if (Boolean.TRUE.equals(userRolesRepository.existsByUserIdAndRoleIdIn(assignTaskToUserRequest.getUserId(), adminRoleIdList))) {
                    saveTaskRequestHistory(taskRequest);
                    List<Comments> commentsList = new ArrayList<>(Arrays.asList(new Comments(assignTaskToUserRequest.getComment())));
                    taskRequest.setComments(commentsList);
                    taskRequestRepository.save(taskRequest);
                } else throw new InvalidException(ERROR_NOT_ALLOWED_TO_ASSIGN_TASK_TO_USER);

            }
            producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_ASSIGN_TASK_TO_USER, ACTIVITY_COMMENT_ASSIGN_TASK_TO_USER, (Long) null, tokenResponse));
            return new AssignTaskToUserResponse(successdelRequestNumberList, errordelRequestNumberList);
        } else if (tokenResponse.getAuthority().equals(RoleType.AdminOps.name()) || tokenResponse.getAuthority().equals(RoleType.AdminData.name()) ||tokenResponse.getAuthority().equals(RoleType.AdminFinance.name())) {
            List<String> successdelRequestNumberList = new ArrayList<>();
            List<String> errordelRequestNumberList = new ArrayList<>();
            Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(),null,Boolean.TRUE);
            for (TaskRequest taskRequest : taskRequestSet) {
                if (taskRequest.getAssignedTo().equals(assignTaskToUserRequest.getUserId()) || taskRequest.getRequestStatus().equals(RequestStatusType.CLOSED) || taskRequest.getRequestStatus().equals(RequestStatusType.PENDING)) {
                    errordelRequestNumberList.add(taskRequest.getDelRequestNumber());
                    continue;
                }
                if (userIdSet.contains(taskRequest.getAssignedTo())) {
                    if (Boolean.TRUE.equals(userRolesRepository.existsByUserIdAndRoleIdIn(assignTaskToUserRequest.getUserId(), adminRoleIdList))) {
                        saveTaskRequestHistory(taskRequest);
                        taskRequest.setAssignedTo(assignTaskToUserRequest.getUserId());
                        List<Comments> commentsList = new ArrayList<>(Arrays.asList(new Comments(assignTaskToUserRequest.getComment())));
                        taskRequest.setComments(commentsList);
                        taskRequestRepository.save(taskRequest);
                    } else throw new InvalidException(ERROR_NOT_ALLOWED_TO_ASSIGN_TASK_TO_USER);

                } else throw new InvalidException(ERROR_USER_NOT_ALLOWED_TO_ASSIGN_PARTICULAR_TASK);
            }
            producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_ASSIGN_TASK_TO_USER, ACTIVITY_COMMENT_ASSIGN_TASK_TO_USER, assignTaskToUserRequest.getUserId(), tokenResponse));
            return new AssignTaskToUserResponse(successdelRequestNumberList, errordelRequestNumberList);
        }
        throw new BadRequestException(ERROR_NOT_ALLOWED_TO_ASSIGN_TASK);
    }

    @Override
    public void assignAlternateAdmin(AlternateAdminRequest alternateAdminRequest, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceImpl - Inside assignAlternateAdmin method");
        Set<TaskRequest> taskRequestSet = taskRequestRepository.findByDelRequestNumberIn(alternateAdminRequest.getDelRequestNo());
        if (taskRequestSet.isEmpty())
            throw new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND);
        if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name())) {
            for (TaskRequest taskRequest : taskRequestSet) {
                if (taskRequest.getApprovalStatus().equals(ApprovalStatus.PENDING)) {
                    List<Comments> commentsList = new ArrayList<>(Arrays.asList(new Comments(alternateAdminRequest.getComment())));
                    taskRequest.setComments(commentsList);
                    taskRequest.setAlternateAdminId(alternateAdminRequest.getAlternateAdmin());
                    taskRequestRepository.save(taskRequest);
                    producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), ACTIVITY_ASSIGN_REQUEST_TO_ALTERNATE_ADMIN, tokenResponse, taskRequest.getDelRequestNumber()));
                    producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(), tokenResponse.getUserId(), tokenResponse.getUsername(), null, NotificationCategory.TASK_ASSIGNED_NOTIFICATION));
                } else
                    throw new InvalidException(ERROR_INVALID_REQUEST_NUMBER + taskRequest.getDelRequestNumber());

            }
        } else
            throw new InvalidException(ERROR_INVALID_ROLE_TYPE);
    }

    @Override
    public byte[] downloadAttachment(String delRequestNumber, String id) throws IOException {
        logger.info("TaskRequestServiceImpl - Inside downloadAttachment method");
        if (Boolean.FALSE.equals(taskRequestRepository.existsByDelRequestNumber(delRequestNumber))) {
            throw new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND);
        }
        Optional<Attachment> optionalAttachment = attachmentRepository.findById(id);
        if (optionalAttachment.isEmpty())
            throw new NotFoundException(DOCUMENT_NOT_FOUND);
        Attachment attachment = optionalAttachment.get();
        String filePath = attachment.getFilePath();
        byte[] images = null;
        if (filePath == null)
            throw new NotFoundException(DOCUMENT_NOT_FOUND);
        try (InputStream inputStream = new FileInputStream(filePath)) {
            images = inputStream.readAllBytes();
        }

        return images;
    }

    @Override
    public Page<TaskRequestDTO> fetchMyTaskRequests(ManageTaskRequest manageTaskRequest, TokenResponse tokenResponse) throws ParseException {
        logger.info("TaskRequestServiceImpl - Inside fetchMyTaskRequests method");

        Set<Long> userIdSet = new CopyOnWriteArraySet<>();

        if(manageTaskRequest.getUserId() != null){
            Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(manageTaskRequest.getUserId());
            if (optionalUserRoles.isEmpty())
                throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);
            userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(optionalUserRoles.get().getId(),null,Boolean.TRUE);
        }else {
            userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
        }
        if (manageTaskRequest.getStartDate() != null) {
            Date startDate = CommonUtils.getFormattedDate(manageTaskRequest.getStartDate());
            if (!CommonUtils.isCorrectDateFormat(startDate, null))
                throw new InvalidException(ERROR_INVALID_DATE);
            manageTaskRequest.setStartDate(startDate);

            if (manageTaskRequest.getEndDate() != null) {
                Date endDate = CommonUtils.getFormattedDate(manageTaskRequest.getEndDate());

                if (!CommonUtils.isCorrectDateFormat(endDate, null))
                    throw new InvalidException(ERROR_INVALID_DATE);
                manageTaskRequest.setEndDate(endDate);

                if (!CommonUtils.isToDateAfterFromDate(startDate, endDate))
                    throw new InvalidException(ERROR_INCORRECT_END_DATE);
            }
        }
        Page<TaskRequest> page = taskRequestRepository.findAll(TaskRequestSpecification.fetchMyTaskRequests(manageTaskRequest, userIdSet,tokenResponse), manageTaskRequest.getPageable());
        return page.map(TaskRequest::getTaskRequestDTO);
    }

    @Override
    public ChangeProfileDetailsResponse createChangeProfileDetailsRequest(ChangeProfileDetailsRequest changeProfileDetailsRequest, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceImpl - Inside createChangeProfileDetailsRequest method");
        if(tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name())) throw new BadRequestException(ERROR_SUPER_ADMIN_CANNOT_CREATE_CHANGE_REQUEST);
        if (changeProfileDetailsRequest.getMobileNumber() == null && changeProfileDetailsRequest.getLocation() == null) throw new InvalidException(ERROR_INVALID_REQUEST);
        if (Boolean.TRUE.equals(taskRequestRepository.existsByAssignedToAndRequestTypeAndRequestStatus(tokenResponse.getUserId(), RequestType.CHANGE_PROFILE_REQUEST, RequestStatusType.PENDING))) throw new AlreadyExistsException(TASK_REQUEST_EXISTS);
        Optional<User> userOptional = userRepository.findById(tokenResponse.getUserId());
        if (userOptional.isEmpty()) throw new NotFoundException(ERROR_USER_NOT_FOUND);
        User user = userOptional.get();
        boolean changesMade = false;
        UserProfileRequest userProfileRequest = new UserProfileRequest();
        if (changeProfileDetailsRequest.getMobileNumber() != null && !changeProfileDetailsRequest.getMobileNumber().isEmpty() && !changeProfileDetailsRequest.getMobileNumber().equals(String.valueOf(user.getMobileNumber()))) {
            userProfileRequest.setMobileNumber(Long.parseLong(changeProfileDetailsRequest.getMobileNumber()));
            changesMade = true;
        }
        if (changeProfileDetailsRequest.getLocation() != null && !changeProfileDetailsRequest.getLocation().equalsIgnoreCase(user.getLocation())) {
            userProfileRequest.setLocation(changeProfileDetailsRequest.getLocation());
            changesMade = true;
        }
        if (!changesMade) throw new InvalidException(ERROR_INVALID_REQUEST);
        TaskRequest taskRequest = new TaskRequest(CHANGE_PROFILE_REQUEST_TITLE, SeverityType.LOW, createDelRequestNumber(), RequestType.CHANGE_PROFILE_REQUEST, changeProfileDetailsRequest.getReason(), RequestStatusType.PENDING, ApprovalStatus.PENDING, tokenResponse.getUserId());
        userProfileRequest.setUserId(tokenResponse.getUserId());
        userProfileRequest.setDelRequestNumber(taskRequest.getDelRequestNumber());
        userProfileRequest.setReason(changeProfileDetailsRequest.getReason());
        taskRequestRepository.save(taskRequest);
        userProfileRequestRepository.save(userProfileRequest);
        producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), ACTIVITY_CREATE_CHANGE_PROFILE_REQUEST, tokenResponse, taskRequest.getDelRequestNumber()));
        producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(),taskRequest.getAssignedTo(),tokenResponse.getUsername(),CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()),NotificationCategory.TASK_REQUEST_CREATED_NOTIFICATION));
        return new ChangeProfileDetailsResponse(taskRequest.getDelRequestNumber());
    }

    // need to remove this method not used
    @Override
    public TaskResponse resendNoc(ResendNocRequest resendNocRequest,TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceImpl - Inside resendNoc method");
        Optional<PortLoanDetails> portLoanDetailsOptional = portLoanDetailsRepository.findByDelLoanId(resendNocRequest.getDelLoanId());
        if(portLoanDetailsOptional.isPresent()){
            Optional<TaskRequest> optionalTaskRequest = taskRequestRepository.findByDelLoanIdAndRequestType(RequestType.RESEND_NOC_REQUEST, resendNocRequest.getDelLoanId());
            if (optionalTaskRequest.isPresent()) {
                throw new AlreadyExistsException(ERROR_TASK_REQUEST_WITH_DEL_LOAN_ID_ALREADY_EXIST);
            }
            PortLoanDetails portLoanDetails = portLoanDetailsOptional.get();
            if(portLoanDetails.getLoanStatus().equals(LoanStatus.CLOSED) || portLoanDetails.getLoanStatus().equals(LoanStatus.SETTLED)){
                TaskRequest taskRequest = new TaskRequest(RESEND_NOC_REQUEST_TITLE, SeverityType.HIGH, resendNocRequest.getDelLoanId(),
                        generateApplicationNumber(resendNocRequest.getDelLoanId()), createDelRequestNumber(),
                        RequestType.RESEND_NOC_REQUEST, resendNocRequest.getReason(), RequestStatusType.PENDING, ApprovalStatus.PENDING,
                        tokenResponse.getUserId());
                taskRequestRepository.save(taskRequest);
                producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(),taskRequest.getAssignedTo(),tokenResponse.getUsername(),CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()),NotificationCategory.TASK_REQUEST_CREATED_NOTIFICATION));
                return new TaskResponse(taskRequest.getDelRequestNumber());
            }else{
                throw new BadRequestException(ERROR_LOAN_STATUS_IS_NOT_CLOSED_OR_SETTLED);
            }
        }else {
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND_FOR_DEL_LOAN_ID);
        }
    }

    public synchronized String getDelRequestNumber() {
        logger.info("TaskRequestServiceImpl - Inside getDelRequestNumber method");
        return createDelRequestNumber();
    }

    public synchronized String createApplicationNumber(String delLoanId) {
        logger.info("TaskRequestServiceImpl - Inside createApplicationNumber method");
        return generateApplicationNumber(delLoanId);
    }

    @Override
    public Boolean deleteAttachment(String delRequestNumber, String id, TokenResponse tokenResponse) throws IOException {
        logger.info("TaskRequestServiceImpl - Inside deleteAttachment method");
        Boolean booleanValue;
        Optional<TaskRequest> optionalTaskRequest = taskRequestRepository.findByDelRequestNumber(delRequestNumber);
        if (optionalTaskRequest.isEmpty()) {
            throw new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND);
        }
        Optional<Attachment> optionalAttachment = attachmentRepository.findById(id);
        if (optionalAttachment.isEmpty()) {
            throw new NotFoundException(DOCUMENT_NOT_FOUND);
        }
        Attachment attachment = optionalAttachment.get();
        String filePath = attachment.getFilePath();

        TaskRequest taskRequest = optionalTaskRequest.get();
        List<Attachment> attachments = taskRequest.getAttachments();
        Optional<Attachment> attachmentOptional = attachments.stream().filter(document1 -> document1.getId().equals(id)).findFirst();
        if (attachmentOptional.isEmpty()) {
            throw new NotFoundException(TASK_REQUEST_DOCUMENT_NOT_FOUND);
        }
        File file = new File(filePath);
        if (filePath == null) {
            throw new NotFoundException(DOCUMENT_NOT_FOUND);
        } else if (file.exists()) {
            file.delete();
            Attachment mappedAttachment = attachmentOptional.get();
            attachments.remove(mappedAttachment);
            attachmentRepository.delete(mappedAttachment);
            booleanValue = Boolean.TRUE;
        } else {
            throw new NotFoundException(ERROR_ATTACHMENT_NOT_FOUND);
        }
        producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), ACTIVITY_COMMENT_DELETE_ATTACHMENTS_REQUEST, tokenResponse.getUserId(), tokenResponse));
        return booleanValue;
    }

    @Override
    public ClosedRequestResponse closeRequest(String delRequestNumber, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceImpl - Inside closedRequest method");

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(delRequestNumber)
                .orElseThrow(() -> new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));

        if(taskRequest.getIsCancelRequest() == Boolean.TRUE)
            throw new InvalidException(ERROR_REQUEST_ALREADY_CANCELLED);

        if (taskRequest.getApprovalStatus() != ApprovalStatus.REJECTED)
            throw new InvalidException(ERROR_APPROVAL_STATUS_IS_NOT_REJECTED);

        if (taskRequest.getRequestStatus() == RequestStatusType.CLOSED)
            throw new AlreadyExistsException(ERROR_REQUEST_STATUS_ALREADY_CLOSED);

        if (taskRequest.getRequestType() == RequestType.SETTLEMENT_REQUEST) {

            if (tokenResponse.getAuthority().equals(RoleType.AgentOps.name())) {
                if (!Objects.equals(taskRequest.getAssignedTo(), tokenResponse.getUserId()))
                    throw new InvalidException(ERROR_REQUEST_IS_NOT_CREATED_WITH_GIVEN_USER);
                return closeRequest(taskRequest, tokenResponse);
            }
            if (tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name())) {

                if (CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()).equals(RoleType.AgentOps.name())) {
                    Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(),null,Boolean.TRUE);
                    if (!userIdSet.contains(taskRequest.getAssignedTo()))
                        throw new InvalidException(ERROR_TEAM_LEAD_CAN_ONLY_CLOSE_REQUEST_CREATED_BY_HIM_OR_UNDER_HIS_CHILD);
                    return closeRequest(taskRequest, tokenResponse);
                }
                if (!Objects.equals(taskRequest.getAssignedTo(), tokenResponse.getUserId()))
                    throw new InvalidException(ERROR_REQUEST_IS_NOT_CREATED_WITH_GIVEN_USER);
                return closeRequest(taskRequest, tokenResponse);
            }
        }
        if (taskRequest.getRequestType() == RequestType.NOC_REQUEST) {
            if (!Objects.equals(taskRequest.getAssignedTo(), tokenResponse.getUserId()))
                throw new InvalidException(ERROR_REQUEST_IS_NOT_CREATED_WITH_GIVEN_USER);
            return closeRequest(taskRequest, tokenResponse);
        } else
            throw new InvalidException(ERROR_REQUEST_TYPE_IS_NOT_NOC_REQUEST_OR_SETTLEMENT_REQUEST);
    }

    public List<SettlementDetails> getScheduleForLoanSettlement(LoanSettlement loanSettlement){
        logger.info("TaskRequestServiceImpl - Inside getScheduleForLoanSettlement method");
        return getSchedule(loanSettlement);
    }

    @Override
    public ViewTaskResponse viewTaskDetails(String delRequestNumber, String applicationNo) {
        logger.info("TaskRequestServiceImpl - Inside viewTaskDetails method");

        Optional<TaskRequest> optionalTaskRequest;

        if(Objects.nonNull(delRequestNumber) && Objects.isNull(applicationNo))
            optionalTaskRequest = taskRequestRepository.findByDelRequestNumber(delRequestNumber);
        else
            optionalTaskRequest = taskRequestRepository.findByDelRequestNumberAndApplicationNo(delRequestNumber, applicationNo);

        if (optionalTaskRequest.isEmpty())
            throw new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND);

        TaskRequest taskRequest = optionalTaskRequest.get();
        ViewTaskResponse viewTaskResponse = new ViewTaskResponse();
        viewTaskResponse.setTaskRequestDTO(taskRequest.getTaskRequestDTO());

        if (taskRequest.getRequestType().equals(RequestType.SETTLEMENT_REQUEST)){

            Optional<LoanSettlement> optionalLoanSettlement = loanSettlementRepository.findByTaskRequestId(taskRequest.getId());
            if (optionalLoanSettlement.isEmpty())
                throw new NotFoundException(ERROR_LOAN_SETTLEMENT_NOT_FOUND);
            LoanSettlement loanSettlement = optionalLoanSettlement.get();
            viewTaskResponse.setLoanSettlementResponse(getLoanSettlementDetails(loanSettlement));
        }
        else if(taskRequest.getRequestType().equals(RequestType.PORTFOLIO_APPROVAL_REQUEST)){
            viewTaskResponse.setPortfolioDetailsResponse(fetchPortDetailsByDelRequestNumber(delRequestNumber));
        }else if(taskRequest.getRequestType().equals(RequestType.NOC_REQUEST)) {
            viewTaskResponse.setPortLoanDetailsDTO(fetchLoanByDelLoanId(taskRequest.getDelLoanId()));
        } else if (taskRequest.getRequestType().equals(RequestType.CHANGE_PROFILE_REQUEST)) {
            viewTaskResponse.setUserProfileRequestResponse(fetchUserProfileRequestByDelRequestNumber(delRequestNumber));
        }else if (taskRequest.getRequestType().equals(RequestType.PAYMENT_DIRECT_TRANSFER_REQUEST)) {
            viewTaskResponse.setPaymentDirectTransferRequestDTO(fetchPaymentDirectTransferRequestByDelRequestNumber(delRequestNumber));
        } else if (taskRequest.getRequestType().equals(RequestType.FORGOT_PASSWORD_REQUEST)){
            viewTaskResponse.setForgetPasswordDetailsResponse(getForgetPasswordDetailsResponse(taskRequest));
        } else if (taskRequest.getRequestType().equals(RequestType.ACCOUNT_CLOSURE_REQUEST) || taskRequest.getRequestType().equals(RequestType.ACCOUNT_SETTLEMENT_REQUEST)) {
            viewTaskResponse.setPortLoanDetailsDTO(fetchLoanByDelLoanId(taskRequest.getDelLoanId()));
            viewTaskResponse.setAccountClosureOrSettlementDetailsResponse(getAccountClosureOrSettlementDetails(taskRequest));
        } else if (taskRequest.getRequestType().equals(RequestType.ACCOUNT_SUPPRESSED_REQUEST)) {
            viewTaskResponse.setPortLoanDetailsDTO(fetchLoanByDelLoanId(taskRequest.getDelLoanId()));
        } else if (taskRequest.getRequestType().equals(RequestType.UPDATE_LOAN_DETAILS_REQUEST)){
            viewTaskResponse.setUpdateLoanDetailsDTO(getUpdatedLoanDetailsResponse(taskRequest.getDelRequestNumber()));
        }
        return viewTaskResponse;
    }

    @Override
    public TaskRequestDTO reOpenTask(ReOpenTaskRequest reOpenTaskRequest, TokenResponse tokenResponse) throws IOException, MessagingException {
        logger.info("TaskRequestServiceImpl - Inside reOpenTask method");

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(reOpenTaskRequest.getDelRequestNumber())
                .orElseThrow(() -> new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));

        if (taskRequest.getRequestStatus() == RequestStatusType.REOPEN)
            throw new AlreadyExistsException(ERROR_TASK_REQUEST_WITH_DEL_REQUEST_ID_ALREADY_HAVE_REQUEST_STATUS_WITH_REOPEN);

        if(taskRequest.getIsCancelRequest() == Boolean.TRUE)
            throw new InvalidException(ERROR_REQUEST_ALREADY_CANCELLED);

        else {
            if (taskRequest.getRequestStatus() == RequestStatusType.CLOSED) {
                taskRequest.setReason(reOpenTaskRequest.getReason());
                producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), ACTIVITY_COMMENT_REOPEN_REQUEST, tokenResponse, taskRequest.getDelRequestNumber()));
                return changeRequestStatus(taskRequest, ApprovalStatus.CREATED, taskRequest.getAssignedTo(), tokenResponse);
            } else
                throw new InvalidException(ERROR_TASK_REQUEST_STATUS_IS_NOT_CLOSED);
        }
    }

    @Override
    public SendLoanDetailsResponse sendLoanDetails(SendLoanDetailsRequest sendLoanDetailsRequest, TokenResponse tokenResponse) throws MessagingException, IOException {
        logger.info("TaskRequestServiceImpl - Inside sendLoanDetails method");

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(sendLoanDetailsRequest.getDelRequestNumber())
                .orElseThrow(() -> new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));

        if(taskRequest.getRequestType() == RequestType.NOC_REQUEST){
            return sendNoc(taskRequest, tokenResponse);
        } else if(taskRequest.getRequestType() == RequestType.SETTLEMENT_REQUEST){
            return sendSettlementOffer(taskRequest,tokenResponse);
        }
        else
            throw new InvalidException(ERROR_INVALID_REQUEST_TYPE);
    }

    @Override
    public TemplateDownloadResponse previewNoc(String delRequestNumber, TokenResponse tokenResponse) throws IOException {
        logger.info("TaskRequestServiceImpl - Inside previewNoc method");

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(delRequestNumber)
                .orElseThrow(() -> new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));

        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(taskRequest.getDelLoanId())
                .orElseThrow(()->new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND));

        PortLoanDetailsInfo portLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()))
                .orElseThrow(()->new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND));

        if(!Files.exists(Paths.get(documentPath.getLoanDocs())))
            throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

        if (portLoanDetailsInfo.getNocFilePath() == null || !new File(portLoanDetailsInfo.getNocFilePath()).exists())
            generateNoc(delRequestNumber, tokenResponse);

        return previewNocDocument(portLoanDetailsInfo.getNocFilePath());
    }

    @Override
    public PaymentDirectTransferResponse createPaymentDirectTransferRequest(List<MultipartFile> files,String referenceNumber,String paymentDate,String depositAmt,String originalLender,String lenderId, TokenResponse tokenResponse) throws ParseException {
        logger.info("TaskRequestServiceImpl - Inside createPaymentDirectTransferRequest method");

        if (paymentDate == null)
            throw new NotFoundException(ERROR_INVALID_DATE);
        Date date;
        try {
            date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(paymentDate);
        } catch (ParseException e) {
            throw new InvalidException(ERROR_INVALID_DATE_FORMAT);
        }

        if (depositAmt == null)
            throw new NotFoundException(ERROR_DEPOSIT_AMOUNT_CANNOT_BE_NULL);
        BigDecimal depositAmount;
        try {
            depositAmount = new BigDecimal(depositAmt);
        } catch (NumberFormatException e) {
            throw new InvalidException(ERROR_INVALID_DEPOSIT_AMOUNT);
        }

        if (originalLender == null)
            throw new NotFoundException(ERROR_NULL_ORIGINAL_LENDER);
        originalLender = originalLender.toUpperCase();

        if (lenderId == null)
            throw new NotFoundException(ERROR_LENDER_ID_CANNOT_BE_NULL);

        PortLoanDetails portLoanDetails = Optional.ofNullable(portLoanDetailsRepository.findByPortfolioNameAndLenderId(originalLender, lenderId))
                .orElseThrow(() -> new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND));

        PortLoanDetailsInfo portLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()))
                .orElseThrow(() -> new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND));

        if (portLoanDetailsInfo.getIsSuppressed().equals(Boolean.TRUE))
            throw new AlreadyExistsException(ERROR_LOAN_ALREADY_SUPPRESSED);

        List<LoanAttachment> attachmentList = new ArrayList<>();
        if (files == null)
            throw new NotFoundException(ERROR_MISSING_FILE);

        for (MultipartFile file : files) {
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

        List<PaymentDirectTransferRequest> paymentDirectTransferRequestList = paymentDirectTransferRequestRepository.findByChequeOrReferenceNumber(referenceNumber);
        if (!paymentDirectTransferRequestList.isEmpty()) {
            for (PaymentDirectTransferRequest paymentDirectTransferRequest : paymentDirectTransferRequestList) {
                List<ApprovalStatus> approvalStatusList = List.of(ApprovalStatus.APPROVED, ApprovalStatus.PENDING);
                if (Boolean.TRUE.equals(taskRequestRepository.existsByDelRequestNumberAndApprovalStatusIn(paymentDirectTransferRequest.getDelRequestNumber(), approvalStatusList)))
                    throw new AlreadyExistsException(TASK_REQUEST_EXISTS_FOR_CHEQUE_OR_REFERENCE_NUMBER + referenceNumber);
            }
        }
        TaskRequest taskRequest = new TaskRequest(portLoanDetails.getDelLoanId(), PAYMENT_DIRECT_TRANSFER_REQUEST_TITLE, SeverityType.HIGH, createDelRequestNumber(), RequestType.PAYMENT_DIRECT_TRANSFER_REQUEST, RequestStatusType.PENDING, ApprovalStatus.PENDING, PAYMENT_DIRECT_TRANSFER_REQUEST_DESCRIPTION, tokenResponse.getUserId());
        PaymentDirectTransferRequest paymentDirectTransferRequest = new PaymentDirectTransferRequest(tokenResponse.getUserId(), taskRequest.getDelRequestNumber(), date, referenceNumber, depositAmount, originalLender, lenderId);
        if (Boolean.TRUE.equals(paymentAccountStatementRepository.existsByChequeOrReferenceNumberAndDepositAmountAndValueDateAndIsReconcile(referenceNumber, depositAmount,date,Boolean.FALSE)))
            paymentDirectTransferRequest.setMatchFound(Boolean.TRUE);
        taskRequest.setLoanAttachments(attachmentList);
        loanAttachmentRepository.saveAll(attachmentList);
        paymentDirectTransferRequestRepository.save(paymentDirectTransferRequest);
        taskRequestRepository.save(taskRequest);
        producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(), taskRequest.getAssignedTo(), tokenResponse.getUsername(), CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()), NotificationCategory.TASK_REQUEST_CREATED_NOTIFICATION));
        producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), ACTIVITY_COMMENT_CREATE_PAYMENT_DIRECT_TRANSFER_REQUEST, portLoanDetails.getDelLoanId(), tokenResponse));
        return new PaymentDirectTransferResponse(taskRequest.getDelRequestNumber());
    }

    @Override
    public LedgerTransferRequestResponse createLedgerTransferRequest(LedgerTransferRequest ledgerTransferRequest, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceImpl - Inside createLedgerTransferRequest method");
        Optional<PaymentAccountStatement> paymentAccountStatementOptional = paymentAccountStatementRepository.findById(ledgerTransferRequest.getAccountStatementId());
        if (paymentAccountStatementOptional.isEmpty())
            throw new NotFoundException(ERROR_ACCOUNT_STATEMENT_NOT_FOUND);

        List<PaymentLedgerTransferRequest> paymentLedgerTransferRequestList = paymentLedgerTransferRequestRepository.findByAccountStatementId(ledgerTransferRequest.getAccountStatementId());
        if (!paymentLedgerTransferRequestList.isEmpty()) {
            for (PaymentLedgerTransferRequest paymentLedgerTransferRequest : paymentLedgerTransferRequestList) {
                List<ApprovalStatus> approvalStatusList = List.of(ApprovalStatus.APPROVED, ApprovalStatus.PENDING);
                if (Boolean.TRUE.equals(taskRequestRepository.existsByDelRequestNumberAndApprovalStatusIn(paymentLedgerTransferRequest.getDelRequestNumber(), approvalStatusList)))
                    throw new AlreadyExistsException(TASK_REQUEST_EXISTS_FOR_CHEQUE_OR_REFERENCE_NUMBER );
            }
        }

        TaskRequest taskRequest = new TaskRequest(PAYMENT_LEDGER_TRANSFER_REQUEST_TITLE,SeverityType.HIGH,createDelRequestNumber(),RequestType.LEDGER_TRANSFER_REQUEST,RequestStatusType.PENDING,ApprovalStatus.PENDING,PAYMENT_LEDGER_TRANSFER_REQUEST_DESCRIPTION,tokenResponse.getUserId());
        List<Attachment> attachmentList = new ArrayList<>();
        if (ledgerTransferRequest.getFiles() != null) {
            for (MultipartFile file : ledgerTransferRequest.getFiles()) {
                if (!file.isEmpty()) {
                    String filePath = uploadDocumentServiceUtils.uploadDocuments(file, documentPath.getRequestQueuesDocs(), taskRequest.getDelRequestNumber());
                    String[] parts = filePath.split("/");
                    String fileName = parts[parts.length - 1];
                    attachmentList.add(new Attachment(filePath, fileName));
                    taskRequest.setAttachments(attachmentList);
                    attachmentRepository.saveAll(attachmentList);
                }
            }
        }
        taskRequestRepository.save(taskRequest);
        PaymentLedgerTransferRequest paymentLedgerTransferRequest = new PaymentLedgerTransferRequest(ledgerTransferRequest.getAccountStatementId(),paymentAccountStatementOptional.get().getChequeOrReferenceNumber(),paymentAccountStatementOptional.get().getDepositAmount(),paymentAccountStatementOptional.get().getValueDate(),ledgerTransferRequest.getCreditTo(),ledgerTransferRequest.getDebitFrom(),ledgerTransferRequest.getRemarks(),taskRequest.getDelRequestNumber());
        paymentLedgerTransferRequestRepository.save(paymentLedgerTransferRequest);
        producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(), taskRequest.getAssignedTo(), tokenResponse.getUsername(), CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()), NotificationCategory.TASK_REQUEST_CREATED_NOTIFICATION));
        producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), ACTIVITY_COMMENT_CREATE_PAYMENT_DIRECT_TRANSFER_REQUEST,tokenResponse));
        return new LedgerTransferRequestResponse(taskRequest.getDelRequestNumber());
    }

    @Override
    public ResendNocDetailsResponse resendNocDetails(ResendNocDetailsRequest resendNocDetailsRequest, TokenResponse tokenResponse) throws MessagingException {
        logger.info("TaskRequestServiceImpl - Inside resendNocDetails method");

        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(resendNocDetailsRequest.getDelLoanId())
                .orElseThrow(() -> new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND));

        PortLoanDetailsInfo portLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()))
                .orElseThrow(() -> new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND));

        if (portLoanDetailsInfo.getIsSuppressed().equals(Boolean.TRUE))
            throw new AlreadyExistsException(ERROR_LOAN_ALREADY_SUPPRESSED);

        String nocDocumentPath = documentPath.getLoanDocs();

        if (!Files.exists(Paths.get(nocDocumentPath)))
            throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

        if (portLoanDetailsInfo.getNocFilePath() != null && new File(portLoanDetailsInfo.getNocFilePath()).exists()) {
            UserDetailsResponse userDetails = getUserDetail(portLoanDetails.getDelLoanId());
            if (userDetails.getBorrowerName() == null) throw new NotFoundException(ERROR_BORROWER_NAME_NOT_FOUND);
            Optional<NotificationTemplate> optionalNotificationTemplate = notificationTemplateRepository.findByNameAndType("NOC", NotificationType.EMAIL);
            NotificationTemplate notificationTemplate = optionalNotificationTemplate.get();
            String mailBody = notificationTemplate.getContent();

            mailBody = mailBody.replace(NAME, userDetails.getBorrowerName()).replace(LoanMsgConstants.DEL_LOAN_ID, portLoanDetails.getDelLoanId());
            String attachmentPath = portLoanDetailsInfo.getNocFilePath();
            MailUtils.send(resendNocDetailsRequest.getEmailId(), MAIL_SUBJECT_NOC_SENT_EMAIL_ID, mailBody, attachmentPath);


            String body = ACTIVITY_COMMENT_SEND_LOAN_DOCUMENTS;
            String activityCommentSendSettlementOffer = body.replace(DELL_LOAN_ID, portLoanDetails.getDelLoanId()).replace(EMAILL, resendNocDetailsRequest.getEmailId());
            producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_SEND_LOAN_DOCUMENTS_OFFER, activityCommentSendSettlementOffer, portLoanDetails.getDelLoanId(), tokenResponse));
        } else {
            throw new AlreadyExistsException(NOC_DOCUMENT_NOT_PRESENT);
        }
        return new ResendNocDetailsResponse(portLoanDetails.getDelLoanId(), resendNocDetailsRequest.getEmailId());
    }

    @Override
    public PaymentDirectTransferRequestDTO  editDirectTransferRequest(EditDirectTransferRequest editDirectTransferRequest, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceImpl - Inside editDirectTransferRequest method");

        PaymentDirectTransferRequest paymentDirectTransferRequest = paymentDirectTransferRequestRepository.findById(editDirectTransferRequest.getDirectTransferId())
                .orElseThrow(()->new NotFoundException(ERROR_PAYMENT_DIRECT_TRANSFER_NOT_FOUND));

        if (editDirectTransferRequest.getChequeOrReferenceNumber() == null && editDirectTransferRequest.getDepositAmount().compareTo(BigDecimal.ZERO) == 0)
            return paymentDirectTransferRequest.getPaymentDirectTransferRequestDTO();

        if (editDirectTransferRequest.getDepositAmount() == null || editDirectTransferRequest.getDepositAmount().compareTo(BigDecimal.ZERO) == 0) {
            if (!paymentDirectTransferRequest.getChequeOrReferenceNumber().equals(editDirectTransferRequest.getChequeOrReferenceNumber())){
                List<PaymentDirectTransferRequest> paymentDirectTransferRequestList = paymentDirectTransferRequestRepository.findByChequeOrReferenceNumber(editDirectTransferRequest.getChequeOrReferenceNumber());
                if (!paymentDirectTransferRequestList.isEmpty()) {
                    for (PaymentDirectTransferRequest directTransferRequest : paymentDirectTransferRequestList) {
                        List<ApprovalStatus> approvalStatusList = List.of(ApprovalStatus.APPROVED, ApprovalStatus.PENDING);
                        if (Boolean.TRUE.equals(taskRequestRepository.existsByDelRequestNumberAndApprovalStatusIn(directTransferRequest.getDelRequestNumber(), approvalStatusList)))
                            throw new AlreadyExistsException(TASK_REQUEST_EXISTS_FOR_CHEQUE_OR_REFERENCE_NUMBER + editDirectTransferRequest.getChequeOrReferenceNumber());
                    }
                }
            }
            paymentDirectTransferRequest.setChequeOrReferenceNumber(editDirectTransferRequest.getChequeOrReferenceNumber());
            if(Boolean.TRUE.equals(paymentAccountStatementRepository.existsByChequeOrReferenceNumberAndDepositAmountAndValueDateAndIsReconcile(paymentDirectTransferRequest.getChequeOrReferenceNumber(),paymentDirectTransferRequest.getDepositAmount(),paymentDirectTransferRequest.getPaymentDate(),Boolean.FALSE))){
                paymentDirectTransferRequest.setMatchFound(Boolean.TRUE);
            }else {
                paymentDirectTransferRequest.setMatchFound(Boolean.FALSE);
            }
            paymentDirectTransferRequestRepository.save(paymentDirectTransferRequest);
            return paymentDirectTransferRequest.getPaymentDirectTransferRequestDTO();
        } else if (editDirectTransferRequest.getChequeOrReferenceNumber() == null) {
            paymentDirectTransferRequest.setDepositAmount(editDirectTransferRequest.getDepositAmount());
            if(Boolean.TRUE.equals(paymentAccountStatementRepository.existsByChequeOrReferenceNumberAndDepositAmountAndValueDateAndIsReconcile(paymentDirectTransferRequest.getChequeOrReferenceNumber(),paymentDirectTransferRequest.getDepositAmount(),paymentDirectTransferRequest.getPaymentDate(),Boolean.FALSE))){
                paymentDirectTransferRequest.setMatchFound(Boolean.TRUE);
            }else {
                paymentDirectTransferRequest.setMatchFound(Boolean.FALSE);
            }
            paymentDirectTransferRequestRepository.save(paymentDirectTransferRequest);
            return paymentDirectTransferRequest.getPaymentDirectTransferRequestDTO();
        } else {
            if (!paymentDirectTransferRequest.getChequeOrReferenceNumber().equals(editDirectTransferRequest.getChequeOrReferenceNumber())){
                List<PaymentDirectTransferRequest> paymentDirectTransferRequestList = paymentDirectTransferRequestRepository.findByChequeOrReferenceNumber(editDirectTransferRequest.getChequeOrReferenceNumber());
                if (!paymentDirectTransferRequestList.isEmpty()) {
                    for (PaymentDirectTransferRequest directTransferRequest : paymentDirectTransferRequestList) {
                        List<ApprovalStatus> approvalStatusList = List.of(ApprovalStatus.APPROVED, ApprovalStatus.PENDING);
                        if (Boolean.TRUE.equals(taskRequestRepository.existsByDelRequestNumberAndApprovalStatusIn(directTransferRequest.getDelRequestNumber(), approvalStatusList)))
                            throw new AlreadyExistsException(TASK_REQUEST_EXISTS_FOR_CHEQUE_OR_REFERENCE_NUMBER + editDirectTransferRequest.getChequeOrReferenceNumber());
                    }
                }
            }
            paymentDirectTransferRequest.setChequeOrReferenceNumber(editDirectTransferRequest.getChequeOrReferenceNumber());
            paymentDirectTransferRequest.setDepositAmount(editDirectTransferRequest.getDepositAmount());
            if(Boolean.TRUE.equals(paymentAccountStatementRepository.existsByChequeOrReferenceNumberAndDepositAmountAndValueDateAndIsReconcile(paymentDirectTransferRequest.getChequeOrReferenceNumber(),paymentDirectTransferRequest.getDepositAmount(),paymentDirectTransferRequest.getPaymentDate(),Boolean.FALSE))){
                paymentDirectTransferRequest.setMatchFound(Boolean.TRUE);
            }else {
                paymentDirectTransferRequest.setMatchFound(Boolean.FALSE);
            }
            paymentDirectTransferRequestRepository.save(paymentDirectTransferRequest);
            return paymentDirectTransferRequest.getPaymentDirectTransferRequestDTO();
        }
    }

    @Override
    public UpdateLoanDetailsResponse updateLoanDetails(UpdateLoanDetailsRequest updateLoanDetailsRequest, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceImpl - Inside updateLoanDetails method");

        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(updateLoanDetailsRequest.getDelLoanId())
                .orElseThrow(() -> new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND));

        PortLoanDetailsInfo portLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()))
                .orElseThrow(() -> new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND));

        if (portLoanDetailsInfo.getIsSuppressed().equals(Boolean.TRUE))
            throw new AlreadyExistsException(ERROR_LOAN_ALREADY_SUPPRESSED);

        validateAndThrowException(updateLoanDetailsRequest.getBorrowersName(), CUSTOM_NAME_REGEX, INVALID_BORROWERS_NAME);
        validateAndThrowException(updateLoanDetailsRequest.getDateOfBirth(), DATE_REGEX, INVALID_DATE_OF_BIRTH);
        validateAndThrowException(updateLoanDetailsRequest.getGender(), GENDER_REGEX, INVALID_GENDER);
        validateAndThrowException(updateLoanDetailsRequest.getEmailId(), MAIL_ID_REGEX, INVALID_EMAIL_ID);
        validateAndThrowException(updateLoanDetailsRequest.getEmailId2(), MAIL_ID_REGEX, INVALID_EMAIL_ID_2);
        validateAndThrowException(updateLoanDetailsRequest.getPhoneNumberAtTimeOfDisbursal(), PHONE_NUMBER_REGEX, INVALID_PHONE_AT_TIME_OF_DISBURSAL);
        validateAndThrowException(updateLoanDetailsRequest.getCurrentPhoneNumber(), PHONE_NUMBER_REGEX, INVALID_CURRENT_PHONE_NUMBER);
        validateAndThrowException(updateLoanDetailsRequest.getOfficePhoneNumber(), PHONE_NUMBER_REGEX, INVALID_OFFICE_PHONE_NUMBER);
        validateAndThrowException(updateLoanDetailsRequest.getOtherNumber(), PHONE_NUMBER_REGEX, INVALID_OTHER_NUMBER);
        validateAndThrowException(updateLoanDetailsRequest.getAddressKycDocument(), CUSTOM_ADDRESS_REGEX, INVALID_ADDRESS_AS_PER_KYC_DOCUMENT);
        validateAndThrowException(updateLoanDetailsRequest.getZipcode1(), ZIPCODE_REGEX, INVALID_ZIPCODE);
        validateAndThrowException(updateLoanDetailsRequest.getZipcode2(), ZIPCODE_REGEX, INVALID_ZIP_CODE_2);
        validateAndThrowException(updateLoanDetailsRequest.getCurrentPostalAddress(), CUSTOM_ADDRESS_REGEX, INVALID_CURRENT_POSTAL_ADDRESS);

        if (Boolean.TRUE.equals(taskRequestRepository.existsByDelLoanIdAndRequestTypeAndRequestStatusNot(updateLoanDetailsRequest.getDelLoanId(), RequestType.UPDATE_LOAN_DETAILS_REQUEST, RequestStatusType.CLOSED)))
            throw new AlreadyExistsException(ERROR_TASK_REQUEST_WITH_DEL_LOAN_ID_ALREADY_EXIST);

        String delRequestNumber = createDelRequestNumber();

        UpdateLoanDetails updateLoanDetails = updateLoanDetailsRepository.save(new UpdateLoanDetails(delRequestNumber, updateLoanDetailsRequest.getBorrowersName(), CommonUtils.getDate(updateLoanDetailsRequest.getDateOfBirth()), updateLoanDetailsRequest.getGender(),
                updateLoanDetailsRequest.getEmailId(), updateLoanDetailsRequest.getEmailId2(), updateLoanDetailsRequest.getPhoneNumberAtTimeOfDisbursal(), updateLoanDetailsRequest.getCurrentPhoneNumber(),
                updateLoanDetailsRequest.getOfficePhoneNumber(), updateLoanDetailsRequest.getOtherNumber(), updateLoanDetailsRequest.getAddressKycDocument(), updateLoanDetailsRequest.getZipcode1(), updateLoanDetailsRequest.getZipcode2(), updateLoanDetailsRequest.getCurrentPostalAddress()));

        List<PortLoanKycDetailsTemp> portLoanKycDetailsTempList = portLoanKycDetailsTempRepository.findByDocAttachmentNo(updateLoanDetailsRequest.getDocAttachmentNo());
        if (!portLoanKycDetailsTempList.isEmpty()) {
            for (PortLoanKycDetailsTemp portLoanKycDetailsTemp : portLoanKycDetailsTempList) {
                portLoanKycDetailsTemp.setDelRequestNumber(delRequestNumber);
                portLoanKycDetailsTempRepository.save(portLoanKycDetailsTemp);
            }
            updateLoanDetails.setMoveRequest(Boolean.TRUE);
            updateLoanDetailsRepository.save(updateLoanDetails);
        }

        taskRequestRepository.save(new TaskRequest(updateLoanDetailsRequest.getDelLoanId(), UPDATE_LOAN_DETAILS_REQUEST_TITLE, SeverityType.HIGH,
                createDelRequestNumber(), RequestType.UPDATE_LOAN_DETAILS_REQUEST, RequestStatusType.PENDING, ApprovalStatus.PENDING, UPDATE_LOAN_DETAILS_REQUEST_DESCRIPTION,
                tokenResponse.getUserId()));

        return new UpdateLoanDetailsResponse(delRequestNumber);
    }

    @Override
    public void moveTaskRequest(MoveTaskRequest moveTaskRequest, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceImpl - Inside moveTaskRequest method");

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(moveTaskRequest.getDelRequestNumber()).orElse(null);
        if(Objects.isNull(taskRequest))
            throw new InvalidException(ERROR_TASK_REQUEST_NOT_FOUND);

        if(taskRequest.getIsCancelRequest() == Boolean.TRUE)
            throw new InvalidException(ERROR_REQUEST_ALREADY_CANCELLED);

        taskRequest.setAssignedTo(moveTaskRequest.getUserId());
        Optional<UpdateLoanDetails> optionalUpdateLoanDetails = Optional.ofNullable(updateLoanDetailsRepository.findByDelRequestNumber(taskRequest.getDelRequestNumber()));
        if(optionalUpdateLoanDetails.isPresent()) {
            UpdateLoanDetails updateLoanDetails = optionalUpdateLoanDetails.get();
            updateLoanDetails.setMoveRequest(Boolean.FALSE);
            updateLoanDetailsRepository.save(updateLoanDetails);
        }
        taskRequestRepository.save(taskRequest);
    }

    @Override
    public void cancelRequest(String delRequestNumber, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceImpl - Inside moveTaskRequest method");
        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(delRequestNumber)
                .orElseThrow(() -> new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));

        if(taskRequest.getAssignedTo() != tokenResponse.getUserId() )
            throw new InvalidException(ERROR_ROLE_NOT_ALLOWED_TO_CANCEL);

        if(taskRequest.getApprovalStatus()==ApprovalStatus.PENDING && taskRequest.getRequestStatus()==RequestStatusType.PENDING)
            taskRequest.setIsCancelRequest(Boolean.TRUE);

        else
            throw new InvalidException(ERROR_CANCEL_REQUEST_NOT_ALLOWED);

        taskRequestRepository.save(taskRequest);

    }

    @Override
    public DeceasedAccountRequestResponse createDeceasedAccountRequest(String deceasedRemark, String delLoanId, MultipartFile[] files, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceImpl - Inside createDeceasedAccountRequest method");

        if (Boolean.TRUE.equals(taskRequestRepository.existsByDelLoanIdAndRequestTypeAndRequestStatusNot(delLoanId, RequestType.DECEASED_ACCOUNT_REQUEST, RequestStatusType.CLOSED)))
            throw new AlreadyExistsException(ERROR_TASK_REQUEST_WITH_DEL_LOAN_ID_ALREADY_EXIST);
        else {
            PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId)
                    .orElseThrow(() -> new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND));

            Optional<PortLoanDetailsInfo> optionalPortLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()));
            if(optionalPortLoanDetailsInfo.isEmpty())
                throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND);
            PortLoanDetailsInfo portLoanDetailsInfo = optionalPortLoanDetailsInfo.get();

            Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);

            if(portLoanDetailsInfo.getOwnershipIndicator() != null && portLoanDetailsInfo.getOwnershipIndicator().equals(OwnershipIndicator.DECEASED.value()))
                throw new AlreadyExistsException(ERROR_OWNERSHIP_INDICATOR_AS_DECEASED_ALREADY_EXIST);

            if (!tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) &&
                    (!userIdSet.contains(portLoanAssigneeRepository.findAssignToUserIdByPortLoanDetailsId(portLoanDetails.getId()))))
                throw new InvalidException(ERROR_LOAN_IS_NOT_ASSIGNED_TO_THIS_USER);

            TaskRequest taskRequest = new TaskRequest(DECEASED_ACCOUNT_REQUEST_TITLE, SeverityType.HIGH, portLoanDetails.getDelLoanId(),
                    generateApplicationNumber(portLoanDetails.getDelLoanId()), createDelRequestNumber(),
                    RequestType.DECEASED_ACCOUNT_REQUEST, deceasedRemark, RequestStatusType.PENDING, ApprovalStatus.PENDING,
                    tokenResponse.getUserId());
            taskRequestRepository.save(taskRequest);

            List<Attachment> attachmentList = new ArrayList<>();
            if (files != null) {
                for (MultipartFile file : files) {
                    if (!file.isEmpty()) {
                        String filePath = uploadDocumentServiceUtils.uploadDocuments(file, documentPath.getRequestQueuesDocs(), taskRequest.getDelRequestNumber());
                        String[] parts = filePath.split("/");
                        String fileName = parts[parts.length - 1];
                        attachmentList.add(new Attachment(filePath, fileName));
                        taskRequest.setAttachments(attachmentList);
                    }
                }
                taskRequest.setAttachments(attachmentList);
                attachmentRepository.saveAll(attachmentList);
                taskRequestRepository.save(taskRequest);
            }

            producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(), taskRequest.getAssignedTo(), tokenResponse.getUsername(), CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()), NotificationCategory.TASK_REQUEST_CREATED_NOTIFICATION));
            producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), ACTIVITY_COMMENT_DECEASED_ACCOUNT_REQUEST, delLoanId, tokenResponse));
            return new DeceasedAccountRequestResponse(taskRequest.getDelRequestNumber());
        }
    }



}
