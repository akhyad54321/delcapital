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
import com.del.app.request.AccountSuppressionRequest;
import com.del.app.request.ChangeLoanStatusRequest;
import com.del.app.request.NotificationRequest;
import com.del.app.response.*;
import com.del.app.service.ILoanService;
import com.del.app.service.ITaskRequestService;
import com.del.app.service.serviceImpl.utils.LoanServiceUtils;
import com.del.app.service.serviceImpl.utils.UploadDocumentServiceUtils;
import com.del.app.service.serviceImpl.utils.UserServiceUtils;
import com.del.app.service.serviceImpl.utils.async.PortfolioUploadAsyncUtils;
import com.del.app.service.servicemapper.ILoanSettlementMapper;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ActivityMsgConstants.ACTIVITY_ADD_COMMENT_AND_ATTACHMENTS;
import static com.del.app.constants.ActivityMsgConstants.ACTIVITY_CHANGE_ACCOUNT_STATUS_SUPPRESS;
import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.PaginationConstants.PORT_LOAN_DETAILS_ID;
import static com.del.app.constants.TaskRequestMsgConstants.ACCOUNT_SUPPRESS_REQUEST_TITLE;

@Service
public class LoanServiceImpl extends LoanServiceUtils implements ILoanService {

    private static final Logger logger = LogManager.getLogger(LoanServiceImpl.class);

    @Autowired
    PortLoanDetailsRepository portLoanDetailsRepository;

    @Autowired
    PortfolioDetailsRepository portfolioDetailsRepository;

    @Autowired
    PortLoanDetailsInfoRepository portLoanDetailsInfoRepository;

    @Autowired
    ActivityTrackerRepository activityTrackerRepository;
    @Autowired
    PortLoanAssigneeRepository portLoanAssigneeRepository;

    @Autowired
    private PortLoanDetailsHistoryRepository loanDetailsHistoryRepository;

    @Autowired
    private JMSProducer producer;

    @Autowired
    private ITaskRequestService taskRequestService;

    @Autowired
    private TaskRequestRepository taskRequestRepository;

    @Autowired
    private LoanSettlementRepository loanSettlementRepository;
    @Autowired
    private PortLoanEscalationRepository portLoanEscalationRepository;
    @Autowired
    private CustomizedSettlementRepository customizedSettlementRepository;
    @Autowired
    private UserServiceUtils userServiceUtils;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    PaymentHistoryRepository paymentHistoryRepository;
    @Autowired
    PaymentScheduleDetailsRepository paymentScheduleDetailsRepository;
    @Autowired
    private UploadDocumentServiceUtils uploadDocumentServiceUtils;
    @Autowired
    private DocumentPath documentPath;
    @Autowired
    private AttachmentRepository attachmentRepository;
    @Autowired
    private PortfolioUploadAsyncUtils portfolioUploadAsyncUtils;
    @Autowired
    private PortLoanAdditionalDetailsRepository portLoanAdditionalDetailsRepository;

    @Override
    public PortLoanDetailsDTO fetchLoanByDelLoanId(String delLoanId, TokenResponse tokenResponse) {
        logger.info("LoanServiceImpl - Inside fetchLoanByDelLoanId method");

        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId)
                .orElseThrow(() -> new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND));

        if (tokenResponse.getAuthority().equals(RoleType.AdminOps.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name()) ||
        tokenResponse.getAuthority().equals(RoleType.AgentOps.name())){
           Optional<PortLoanAssignee> optionalPortLoanAssignee = portLoanAssigneeRepository.findByPortLoanDetailsId(portLoanDetails.getId());
           if(optionalPortLoanAssignee.isPresent()){
               Long assignToUserId = optionalPortLoanAssignee.get().getAssignToUserId();
               Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(),null,Boolean.TRUE);
               if (!userIdSet.contains(assignToUserId)){
                   throw new NotFoundException(ERROR_LOAN_IS_NOT_ASSIGNED_TO_THIS_USER);
               }
           }else throw new NotFoundException(ERROR_PORTFOLIO_LOAN_IS_NOT_ASSIGNED);
        }

        PortLoanEscalation portLoanEscalation = portLoanEscalationRepository.findByDelLoanId(portLoanDetails.getDelLoanId())
                .orElseThrow(() -> new NotFoundException(ERROR_ESCALATION_LOAN_NOT_FOUND));

        if ((tokenResponse.getAuthority().equals(RoleType.AgentOps.name()) || tokenResponse.getAuthority().equals(RoleType.AgentData.name()) || tokenResponse.getAuthority().equals(RoleType.AgentFinance.name())) &&
                (!portLoanEscalation.getEscalation().equals(Escalation.Zero.value())))
            throw new NotFoundException(ERROR_AGENT_CAN_NOT_FETCH_ESCALATED_LOAN);

        PortLoanDetailsInfo portLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()))
                .orElseThrow(() -> new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND));

        PortLoanDetailsDTO portLoanDetailsDTO = portLoanDetails.getPortLoanDetailsDTO();
        portLoanDetailsInfo.setDpd(getDpdForLoan(delLoanId).getDpd());
        portLoanDetailsDTO.setPortLoanEscalationDTO(portLoanEscalation.getPortLoanEscalationDTO());

        if (Boolean.TRUE.equals(taskRequestRepository.existsByDelLoanIdAndRequestTypeAndApprovalStatusAndRequestStatus(delLoanId, RequestType.SETTLEMENT_REQUEST, ApprovalStatus.APPROVED, RequestStatusType.CLOSED)) ||
                (taskRequestRepository.existsByDelLoanIdAndRequestTypeAndApprovalStatusAndRequestStatus(delLoanId, RequestType.NOC_REQUEST, ApprovalStatus.APPROVED, RequestStatusType.CLOSED) ||
                        portLoanDetailsInfo.getNocSent().equals(Boolean.TRUE)))
            portLoanDetailsDTO.setIsMailAttachmentSent(Boolean.TRUE);

        if (tokenResponse.getRoleId() == RoleType.AgentOps.value() ||
                tokenResponse.getRoleId() == RoleType.AgentData.value() ||
                tokenResponse.getRoleId() == RoleType.AgentFinance.value())
            portLoanDetailsDTO.setPortLoanDetailsInfoDTO(portLoanDetailsInfo.getMaskedPortLoanDetailsInfoDTO());
        else
            portLoanDetailsDTO.setPortLoanDetailsInfoDTO(portLoanDetailsInfo.getPortLoanDetailsInfoDTO());

        return portLoanDetailsDTO;
    }

    @Override
    public List<PortLoanDetailsDTO> fetchLoanByPortNameAndNumber(String portName, String portNum) {
        logger.info("LoanServiceImpl - Inside fetchLoanByPortNameAndNumber method");

        PortfolioDetails portfolioDetails = portfolioDetailsRepository.findByPortfolioNameAndPortfolioNumber(portName, portNum);
        if (portfolioDetails == null)
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND);

        if (Boolean.FALSE.equals(portfolioDetails.getIsActive()))
            throw new NotFoundException(PORTFOLIO_IS_NOT_ACTIVE);

        List<PortLoanDetails> portLoanDetailsList = portLoanDetailsRepository.findByPortNameAndPortNum(portName, portNum);
        if (portLoanDetailsList.isEmpty())
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND);

        return portLoanDetailsList.stream().map(PortLoanDetails::getPortLoanDetailsDTO).collect(Collectors.toList());
    }

    @Override
    public List<ActivityTrackerResponse> fetchActivityByLoanId(String delLoanId) {
        logger.info("LoanServiceImpl - Inside fetchActivityByLoanId method");

        List<ActivityTracker> activityTrackerList = activityTrackerRepository.findByDelLoanId(delLoanId);
        if (activityTrackerList.isEmpty())
            throw new NotFoundException(ERROR_NO_ACTIVITY_FOUND);

        return activityTrackerList.stream().map(activityTracker -> new ActivityTrackerResponse(activityTracker.getActivityName(), activityTracker.getCreationDate(), activityTracker.getComment(),
                activityTracker.getActivityTrackerAttachments(), userRepository.findUsernameById(activityTracker.getCreatorId()))).collect(Collectors.toList());
    }

    @Override
    public PortLoanDetailsHistoryDTO fetchLoanHistory(String delLoanId) {
        logger.info("LoanServiceImpl - Inside fetchLoanHistory method");

        PortLoanDetailsHistory portLoanDetailsHistory = loanDetailsHistoryRepository.findByDelLoanId(delLoanId)
                .orElseThrow(() -> new NotFoundException(ERROR_LOAN_HISTORY_NOT_FOUND));

        return portLoanDetailsHistory.getPortLoanDetailsHistoryDTO();
    }

    @Override
    public ViewTaskResponse getLoanSettlement(String delRequestNumber, String applicationNo) {
        logger.info("LoanServiceImpl - Inside getLoanSettlement method");

        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumberAndApplicationNo(delRequestNumber, applicationNo)
                .orElseThrow(() -> new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));

        ViewTaskResponse viewTaskResponse = new ViewTaskResponse();
        viewTaskResponse.setTaskRequestDTO(taskRequest.getTaskRequestDTO());

        if (!taskRequest.getRequestType().equals(RequestType.SETTLEMENT_REQUEST))
            throw new InvalidException(ERROR_REQUEST_IS_NOT_SETTLEMENT_REQUEST);

        LoanSettlement loanSettlement = loanSettlementRepository.findByTaskRequestId(taskRequest.getId())
                .orElseThrow(() -> new NotFoundException(ERROR_LOAN_SETTLEMENT_NOT_FOUND));

        ILoanSettlementMapper loanSettlementMapper = portLoanDetailsRepository.findLoanSettlementByDelLoanId(taskRequest.getDelLoanId());

        LoanSettlementDTO loanSettlementDTO = loanSettlement.getLoanSettlementDTO();

        Optional<CustomizedSettlement> optionalCustomizedSettlement = customizedSettlementRepository.findByLoanSettlementId(loanSettlement.getId());
        optionalCustomizedSettlement.ifPresent(customizedSettlement -> loanSettlementDTO.setCustomizedSettlementDTO(customizedSettlement.getCustomizedSettlementDTO()));

        loanSettlementDTO.setInstallmentSchedules(taskRequestService.getScheduleForLoanSettlement(loanSettlement));

        viewTaskResponse.setLoanSettlementResponse(new LoanSettlementResponse(loanSettlementMapper.getLoanStatus(), loanSettlementMapper.getLoanSubStatus(), loanSettlementMapper.getDelLoanId(),
                loanSettlementMapper.getLenderId(), loanSettlementMapper.getPortfolioName(), loanSettlementMapper.getPortfolioNumber(),
                loanSettlementMapper.getEmailId(), loanSettlementMapper.getBorrowersName(), loanSettlementMapper.getInitialLoanAmount(),
                loanSettlementMapper.getAmountOutstandingOnDate(), loanSettlementMapper.getLoanInterest(), loanSettlementMapper.getCurrentPhoneNumber(), loanSettlementDTO, loanSettlementMapper.getPrincipalOutstanding(), loanSettlementMapper.getIntermediaryCode()
        ));

        return viewTaskResponse;
    }

    @Override
    public ChangeLoanStatusResponse changeLoanStatus(String comments, String delLoanId, String requestedLoanStatus, String requestedLoanSubStatus, TokenResponse tokenResponse, MultipartFile[] files) {
        logger.info("LoanServiceImpl - Inside changeLoanStatus method");

        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId)
                .orElseThrow(()->new NotFoundException(ERROR_PORTFOLIO_NOT_FOUND));

        Optional<PortLoanDetailsInfo> optionalPortLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()));
        if(optionalPortLoanDetailsInfo.isEmpty())
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND);

        PortLoanDetailsInfo portLoanDetailsInfo = optionalPortLoanDetailsInfo.get();

        if(portLoanDetailsInfo.getIsSuppressed().equals(Boolean.TRUE))
            throw new AlreadyExistsException(ERROR_LOAN_ALREADY_SUPPRESSED);

        if(portLoanDetails.getAssignedStatus().equals(AssignedStatus.UNASSIGNED))
            throw new InvalidException(ERROR_PORTFOLIO_LOAN_IS_NOT_ASSIGNED);

        PortLoanAssignee portLoanAssignee = portLoanAssigneeRepository.findByPortLoanDetailsId(portLoanDetails.getId())
                .orElseThrow(()->new NotFoundException(ERROR_PORT_LOAN_ASSIGNEE_DETAILS_NOT_FOUND));

        LoanStatus loanStatus = CommonUtils.getLoanStatus(requestedLoanStatus);
        LoanSubStatus loanSubStatus = CommonUtils.getLoanSubstatus(requestedLoanSubStatus);
        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(),null,Boolean.TRUE);

        if(!userIdSet.contains(portLoanAssignee.getAssignToUserId()))
            throw new InvalidException(ERROR_LOAN_IS_NOT_ASSIGNED_WITH_USER);

        if (loanStatus == LoanStatus.SETTLED && loanSubStatus == null) {
            if(loanStatus == portLoanDetails.getLoanStatus())
                throw new AlreadyExistsException(ERROR_LOAN_STATUS_AND_SUB_STATUS_ALREADY_EXIST);
            if (Boolean.TRUE.equals(paymentScheduleDetailsRepository.existsByPortLoanDetailsIdAndIsSettled(portLoanDetails.getId(), Boolean.FALSE)))
                throw new InvalidException(ERROR_PAYMENT_NOT_RECEIVED_AS_EXPECTED);
            if(tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()))
                return changeLoanStatusForSuperAdmin(portLoanDetails, portLoanDetailsInfo,loanStatus, null, comments, tokenResponse, files);
            else if (tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name()) || tokenResponse.getAuthority().equals(RoleType.AgentOps.name())) {
                return changeLoanStatusForTeamLeadOpsOrAgentOps(portLoanDetails,loanStatus, null, comments
                        ,tokenResponse,RequestType.ACCOUNT_SETTLEMENT_REQUEST,files);
            }
            else
                throw new InvalidException(ERROR_ROLE_NOT_ALLOWED_TO_CHANGE_LOAN_STATUS);
        }else if (loanStatus == LoanStatus.OPEN && loanSubStatus == LoanSubStatus.NIL_NO_PAYMENT) {
            if (loanStatus == portLoanDetails.getLoanStatus() && loanSubStatus == portLoanDetails.getLoanSubStatus())
                throw new AlreadyExistsException(ERROR_LOAN_STATUS_AND_SUB_STATUS_ALREADY_EXIST);
            if (portLoanDetailsInfo.getNoOfPayments() == null || portLoanDetailsInfo.getNoOfPayments() == 0) {
                if(tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()))
                    return changeLoanStatusForSuperAdmin(portLoanDetails, portLoanDetailsInfo,loanStatus,loanSubStatus, comments, tokenResponse, files);
                else if (tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name()) || tokenResponse.getAuthority().equals(RoleType.AgentOps.name()))
                    return changeLoanStatusForSuperAdmin(portLoanDetails, portLoanDetailsInfo,loanStatus,loanSubStatus, comments, tokenResponse, files);
                else
                    throw new InvalidException(ERROR_ROLE_NOT_ALLOWED_TO_CHANGE_LOAN_STATUS);
            } else
                throw new InvalidException(ERROR_NUMBER_OF_PAYMENTS_SHOULD_BE_ZERO);
        } else if (loanStatus == LoanStatus.OPEN && loanSubStatus == LoanSubStatus.PARTIALLY_PAID) {
            if (loanStatus == portLoanDetails.getLoanStatus() && loanSubStatus == portLoanDetails.getLoanSubStatus())
                throw new AlreadyExistsException(ERROR_LOAN_STATUS_AND_SUB_STATUS_ALREADY_EXIST);
            if (portLoanDetailsInfo.getNoOfPayments() != null && portLoanDetailsInfo.getNoOfPayments() > 0) {
                if(tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()))
                    return changeLoanStatusForSuperAdmin(portLoanDetails, portLoanDetailsInfo,loanStatus,loanSubStatus, comments, tokenResponse, files);
                else if (tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name()) || tokenResponse.getAuthority().equals(RoleType.AgentOps.name()))
                    return changeLoanStatusForSuperAdmin(portLoanDetails, portLoanDetailsInfo,loanStatus,loanSubStatus, comments, tokenResponse, files);
                else
                    throw new InvalidException(ERROR_ROLE_NOT_ALLOWED_TO_CHANGE_LOAN_STATUS);
            } else
                throw new InvalidException(ERROR_NUMBER_OF_PAYMENTS_SHOULD_BE_GREATER_THAN_ZERO);
        } else if (loanStatus == LoanStatus.CLOSED && loanSubStatus == LoanSubStatus.PARTIALLY_PAID_AND_CLOSED) {
            if (loanStatus == portLoanDetails.getLoanStatus() && loanSubStatus == portLoanDetails.getLoanSubStatus())
                throw new AlreadyExistsException(ERROR_LOAN_STATUS_AND_SUB_STATUS_ALREADY_EXIST);
            if (portLoanDetailsInfo.getAmount().compareTo(portLoanDetails.getAmountOutstandingOnDate()) < 0) {
                if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()))
                    return changeLoanStatusForSuperAdmin(portLoanDetails, portLoanDetailsInfo,loanStatus,loanSubStatus, comments, tokenResponse, files);
                else if (tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name()) || tokenResponse.getAuthority().equals(RoleType.AgentOps.name()))
                    return changeLoanStatusForTeamLeadOpsOrAgentOps(portLoanDetails,loanStatus,loanSubStatus, comments
                            ,tokenResponse, RequestType.ACCOUNT_CLOSURE_REQUEST, files);
                else
                    throw new InvalidException(ERROR_ROLE_NOT_ALLOWED_TO_CHANGE_LOAN_STATUS);
            } else
                throw new InvalidException(ERROR_AMOUNT_SHOULD_BE_LESS_THAN_OUTSTANDING_AMOUNT);
        } else if (loanStatus == LoanStatus.CLOSED && loanSubStatus == LoanSubStatus.FULL_PAID_AND_CLOSED) {
            if (loanStatus == portLoanDetails.getLoanStatus() && loanSubStatus == portLoanDetails.getLoanSubStatus())
                throw new AlreadyExistsException(ERROR_LOAN_STATUS_AND_SUB_STATUS_ALREADY_EXIST);
            if (portLoanDetailsInfo.getAmount().compareTo(portLoanDetails.getAmountOutstandingOnDate()) == 0) {
                if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()))
                    return changeLoanStatusForSuperAdmin(portLoanDetails, portLoanDetailsInfo,loanStatus,loanSubStatus, comments, tokenResponse, files);
                else if (tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name()) || tokenResponse.getAuthority().equals(RoleType.AgentOps.name()))
                    return changeLoanStatusForTeamLeadOpsOrAgentOps(portLoanDetails,loanStatus,loanSubStatus, comments
                            ,tokenResponse, RequestType.ACCOUNT_CLOSURE_REQUEST, files);
                else
                    throw new InvalidException(ERROR_ROLE_NOT_ALLOWED_TO_CHANGE_LOAN_STATUS);
            } else
                throw new InvalidException(ERROR_AMOUNT_SHOULD_BE_EQUAL_TO_OUTSTANDING_AMOUNT);
        } else if (loanStatus == LoanStatus.CLOSED && loanSubStatus == LoanSubStatus.NIL_PAYMENT_AND_CLOSED) {
            if (loanStatus == portLoanDetails.getLoanStatus() && loanSubStatus == portLoanDetails.getLoanSubStatus())
                throw new AlreadyExistsException(ERROR_LOAN_STATUS_AND_SUB_STATUS_ALREADY_EXIST);
            if (portLoanDetailsInfo.getNoOfPayments() == null || portLoanDetailsInfo.getNoOfPayments() == 0) {
                if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()))
                    return changeLoanStatusForSuperAdmin(portLoanDetails, portLoanDetailsInfo,loanStatus,loanSubStatus, comments, tokenResponse, files);
                else if (tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name()) || tokenResponse.getAuthority().equals(RoleType.AgentOps.name()))
                    return changeLoanStatusForTeamLeadOpsOrAgentOps(portLoanDetails,loanStatus,loanSubStatus, comments
                            ,tokenResponse, RequestType.ACCOUNT_CLOSURE_REQUEST, files);
                else
                    throw new InvalidException(ERROR_ROLE_NOT_ALLOWED_TO_CHANGE_LOAN_STATUS);
            }
            else
                throw new InvalidException(ERROR_NUMBER_OF_PAYMENTS_SHOULD_BE_ZERO);
        } else
            throw new InvalidException(ERROR_INVALID_LOAN_STATUS_AND_SUB_STATUS);
    }

    @Override
    public ChangeLoanStatusResponse changeLoanStatusToSuppressed(AccountSuppressionRequest accountSuppressionRequest, TokenResponse tokenResponse, RequestType requestType) {
        logger.info("LoanServiceImpl - Inside changeLoanStatusToSuppressed method");

        if (Boolean.TRUE.equals(taskRequestRepository.existsByDelLoanIdAndRequestTypeAndRequestStatusNot(accountSuppressionRequest.getDelLoanId(), RequestType.ACCOUNT_SUPPRESSED_REQUEST, RequestStatusType.CLOSED)))
            throw new AlreadyExistsException(ERROR_TASK_REQUEST_WITH_DEL_LOAN_ID_ALREADY_EXIST);

        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(accountSuppressionRequest.getDelLoanId())
                .orElseThrow(() -> new NotFoundException(ERROR_PORTFOLIO_NOT_FOUND));

        Optional<PortLoanDetailsInfo> optionalPortLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()));
        if (optionalPortLoanDetailsInfo.isEmpty())
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND);

        PortLoanDetailsInfo portLoanDetailsInfo = optionalPortLoanDetailsInfo.get();

        if (portLoanDetails.getAssignedStatus().equals(AssignedStatus.UNASSIGNED))
            throw new InvalidException(ERROR_PORTFOLIO_LOAN_IS_NOT_ASSIGNED);

        PortLoanAssignee portLoanAssignee = portLoanAssigneeRepository.findByPortLoanDetailsId(portLoanDetails.getId())
                .orElseThrow(() -> new NotFoundException(ERROR_PORT_LOAN_ASSIGNEE_DETAILS_NOT_FOUND));

        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);

        if (!userIdSet.contains(portLoanAssignee.getAssignToUserId()))
            throw new InvalidException(ERROR_LOAN_IS_NOT_ASSIGNED_WITH_USER);

        if (portLoanDetailsInfo.getIsSuppressed() == Boolean.TRUE)
            throw new AlreadyExistsException(ERROR_LOAN_ALREADY_SUPPRESSED);

        if (accountSuppressionRequest.getIsSuppressed() != Boolean.TRUE)
            throw new InvalidException(ERROR_INVALID_LOAN_STATUS_AND_SUB_STATUS);

        if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name())) {
            List<Comments> commentsList = new ArrayList<>();
            portfolioUploadAsyncUtils.insertIntoPortLoanHistory(portLoanDetails, portLoanDetailsInfo);

            List<Attachment> attachmentListForSuperAdmin = new ArrayList<>();
            if (accountSuppressionRequest.getFiles() != null) {
                for (MultipartFile file : accountSuppressionRequest.getFiles()) {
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

                    String filePath = uploadDocumentServiceUtils.uploadDocuments(file, documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/", portLoanDetails.getDelLoanId());
                    String[] parts = filePath.split("/");
                    String fileName = parts[parts.length - 1];
                    attachmentListForSuperAdmin.add(new Attachment(filePath, fileName));
                }
                attachmentRepository.saveAll(attachmentListForSuperAdmin);
            }

            commentsList.add(new Comments(accountSuppressionRequest.getComment()));
            portLoanDetails.setComments(commentsList);
            portLoanDetailsInfo.setIsSuppressed(Boolean.TRUE);
            portLoanDetailsRepository.save(portLoanDetails);
            portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
            producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_ADD_COMMENT_AND_ATTACHMENTS, accountSuppressionRequest.getComment(), portLoanDetails.getDelLoanId(), tokenResponse,
                    attachmentListForSuperAdmin.stream().map(attachment -> new ActivityTrackerAttachments(attachment.getId(), attachment.getFilename(), Boolean.TRUE)).collect(Collectors.toList())));
            return new ChangeLoanStatusResponse(null);

        } else if (tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name()) || tokenResponse.getAuthority().equals(RoleType.AgentOps.name())) {
            if (Boolean.TRUE.equals(taskRequestRepository.existsByDelLoanIdAndRequestTypeInAndRequestStatusNot(portLoanDetails.getDelLoanId(), List.of(RequestType.ACCOUNT_SUPPRESSED_REQUEST), RequestStatusType.CLOSED)))
                throw new AlreadyExistsException(ERROR_TASK_REQUEST_WITH_DEL_LOAN_ID_ALREADY_EXIST);
            String applicationNo = taskRequestService.createApplicationNumber(portLoanDetails.getDelLoanId());
            TaskRequest taskRequest = new TaskRequest(ACCOUNT_SUPPRESS_REQUEST_TITLE, SeverityType.HIGH, portLoanDetails.getDelLoanId(), applicationNo,
                    taskRequestService.getDelRequestNumber(), requestType, accountSuppressionRequest.getComment(), RequestStatusType.PENDING,
                    ApprovalStatus.PENDING, tokenResponse.getUserId());

            List<Attachment> attachmentList = new ArrayList<>();
            if (accountSuppressionRequest.getFiles() != null) {
                for (MultipartFile file : accountSuppressionRequest.getFiles()) {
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

                producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(), taskRequest.getAssignedTo(), tokenResponse.getUsername(), CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()), NotificationCategory.TASK_REQUEST_CREATED_NOTIFICATION));
                producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_CHANGE_ACCOUNT_STATUS_SUPPRESS, accountSuppressionRequest.getComment(), portLoanDetails.getDelLoanId(), tokenResponse));
                return new ChangeLoanStatusResponse(taskRequest.getDelRequestNumber());
            } else
                throw new NotFoundException(ERROR_MISSING_FILE);

        } else
            throw new InvalidException(ERROR_INVALID_USER_ROLE_ID);
    }

    @Override
    public Page<PaymentHistoryDTO> fetchPaymentHistoryByDelLoanId(String delLoanId, Pageable pageable, TokenResponse tokenResponse) {
        logger.info("LoanServiceImpl - Inside fetchPaymentHistoryByDelLoanId method");
        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId).get();

        Specification<PaymentHistory> specification = new FilterBuilder<PaymentHistory>()
                .equals(PORT_LOAN_DETAILS_ID, portLoanDetails.getId())
                .build();
        Page<PaymentHistory> paymentHistoryPage =paymentHistoryRepository.findAll(specification, pageable);
        return paymentHistoryPage.map(PaymentHistory::getPaymentHistoryDTO);
    }

    @Override
    public DpdResponse getDpdForLoan(String delUniqueId) {
        logger.info("LoanServiceImpl - Inside getDpdForLoan method");
        return new DpdResponse(delUniqueId,getDpd(delUniqueId));
    }

    @Override
    public AdditionalRecordsDTO fetchLoanAdditionalDetails(String delLoanId) {
        logger.info("LoanServiceImpl - Inside fetchAdditionalRecords method");
        PortLoanAdditionalDetails portLoanAdditionalDetails = portLoanAdditionalDetailsRepository.fetchAdditionalColumnsByDelLoanId(delLoanId);
        if(portLoanAdditionalDetails!=null) {
            Set<AdditionalColumns> additionalColumnsList = portLoanAdditionalDetails.getAdditionalColumnsList();
            return new AdditionalRecordsDTO(additionalColumnsList);
        }
        return new AdditionalRecordsDTO(new HashSet<>());
    }
}