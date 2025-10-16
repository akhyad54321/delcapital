package com.del.app.service.serviceImpl.utils;

import com.del.app.dto.ActivityTrackerDTO;
import com.del.app.entity.*;
import com.del.app.enums.*;
import com.del.app.exception.AlreadyExistsException;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.properties.DocumentPath;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.*;
import com.del.app.request.NotificationRequest;
import com.del.app.response.ChangeLoanStatusResponse;
import com.del.app.response.TokenResponse;
import com.del.app.service.ITaskRequestService;
import com.del.app.service.serviceImpl.utils.async.PortfolioUploadAsyncUtils;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ActivityMsgConstants.*;
import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.TaskRequestMsgConstants.*;

@Component
public class LoanServiceUtils {
    private static final Logger logger = LogManager.getLogger(LoanServiceUtils.class);

    @Autowired
    private PortLoanDetailsHistoryRepository loanDetailsHistoryRepository;
    @Autowired
    private PortLoanDetailsRepository portLoanDetailsRepository;
    @Autowired
    private RequestedLoanStatusRepository requestedLoanStatusRepository;
    @Autowired
    private TaskRequestRepository taskRequestRepository;
    @Autowired
    private ITaskRequestService taskRequestService;
    @Autowired
    private JMSProducer producer;
    @Autowired
    private PortfolioUploadAsyncUtils portfolioUploadAsyncUtils;
    @Autowired
    private PortLoanDetailsInfoRepository portLoanDetailsInfoRepository;
    @Autowired
    private PaymentScheduleDetailsRepository paymentScheduleDetailsRepository;
    @Autowired
    private UploadDocumentServiceUtils uploadDocumentServiceUtils;
    @Autowired
    private DocumentPath documentPath;
    @Autowired
    private AttachmentRepository attachmentRepository;

    public synchronized Long createLoanVersion(String delLoanId) {
        logger.info("LoanServiceUtils - Inside createLoanVersion method");
        Optional<PortLoanDetailsHistory> optionalPortLoanDetailsHistory = loanDetailsHistoryRepository.findTopByDelLoanIdOrderByLoanVersionDesc(delLoanId);
        return optionalPortLoanDetailsHistory.map(portLoanDetailsHistory -> portLoanDetailsHistory.getLoanVersion() + 1L).orElse(1L);
    }

    protected ChangeLoanStatusResponse changeLoanStatusForSuperAdmin(PortLoanDetails portLoanDetails, PortLoanDetailsInfo portLoanDetailsInfo, LoanStatus loanStatus, LoanSubStatus loanSubStatus, String comment, TokenResponse tokenResponse, MultipartFile[] files){
        logger.info("LoanServiceUtils - Inside changeLoanStatusForSuperAdmin method");

        portfolioUploadAsyncUtils.insertIntoPortLoanHistory(portLoanDetails,portLoanDetailsInfo);
        if (files != null) {
            List<Attachment> attachmentListForSuperAdmin = new ArrayList<>();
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

                String filePath = uploadDocumentServiceUtils.uploadDocuments(file, documentPath.getLoanDocs() + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/", portLoanDetails.getDelLoanId());
                String[] parts = filePath.split("/");
                String fileName = parts[parts.length - 1];
                attachmentListForSuperAdmin.add(new Attachment(filePath, fileName));
            }
            attachmentRepository.saveAll(attachmentListForSuperAdmin);
            List<Comments> commentsList = new ArrayList<>();
            portLoanDetails.setLoanStatus(loanStatus);
            portLoanDetails.setLoanSubStatus(loanSubStatus);
            commentsList.add(new Comments(comment));
            portLoanDetails.setComments(commentsList);
            portLoanDetailsRepository.save(portLoanDetails);
            if(loanStatus == LoanStatus.CLOSED || loanStatus == LoanStatus.SETTLED) {
                portLoanDetailsInfo.setAccountClosedSettledDate(new Date());
                portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
            }
            producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_CHANGE_LOAN_STATUS, comment, portLoanDetails.getDelLoanId(), tokenResponse,
                    attachmentListForSuperAdmin.stream().map(attachment -> new ActivityTrackerAttachments(attachment.getId(), attachment.getFilename(), Boolean.TRUE)).collect(Collectors.toList())));
            return new ChangeLoanStatusResponse(null);
        }
        else {
            List<Comments> commentsList = new ArrayList<>();
            portLoanDetails.setLoanStatus(loanStatus);
            portLoanDetails.setLoanSubStatus(loanSubStatus);
            commentsList.add(new Comments(comment));
            portLoanDetails.setComments(commentsList);
            portLoanDetailsRepository.save(portLoanDetails);
            if(loanStatus == LoanStatus.CLOSED || loanStatus == LoanStatus.SETTLED) {
                portLoanDetailsInfo.setAccountClosedSettledDate(new Date());
                portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
            }
            producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_CHANGE_LOAN_STATUS, comment, portLoanDetails.getDelLoanId(), tokenResponse));
            return new ChangeLoanStatusResponse(null);
        }
    }

    protected ChangeLoanStatusResponse changeLoanStatusForTeamLeadOpsOrAgentOps(PortLoanDetails portLoanDetails, LoanStatus loanStatus, LoanSubStatus loanSubStatus, String comment, TokenResponse tokenResponse, RequestType requestType, MultipartFile[] files) {
        logger.info("LoanServiceUtils - Inside changeLoanStatusForTeamLeadOpsOrAgentOps method");

        if (Boolean.TRUE.equals(taskRequestRepository.existsByDelLoanIdAndRequestTypeInAndRequestStatusNot(portLoanDetails.getDelLoanId(), Arrays.asList(RequestType.ACCOUNT_SETTLEMENT_REQUEST,RequestType.ACCOUNT_CLOSURE_REQUEST,RequestType.ACCOUNT_SUPPRESSED_REQUEST), RequestStatusType.CLOSED)))
            throw new AlreadyExistsException(ERROR_TASK_REQUEST_WITH_DEL_LOAN_ID_ALREADY_EXIST);
        String applicationNo = taskRequestService.createApplicationNumber(portLoanDetails.getDelLoanId());
        RequestedLoanStatus requestedLoanStatus = new RequestedLoanStatus(portLoanDetails.getDelLoanId(),applicationNo,loanStatus,loanSubStatus);
        TaskRequest taskRequest = new TaskRequest(requestType == RequestType.ACCOUNT_SETTLEMENT_REQUEST ? ACCOUNT_SETTLEMENT_REQUEST_TITLE : requestType == RequestType.ACCOUNT_CLOSURE_REQUEST ? ACCOUNT_CLOSURE_REQUEST_TITLE : ACCOUNT_SUPPRESS_REQUEST_TITLE, SeverityType.HIGH,portLoanDetails.getDelLoanId(),applicationNo,
                taskRequestService.getDelRequestNumber(),requestType,comment,RequestStatusType.PENDING,
                ApprovalStatus.PENDING,tokenResponse.getUserId());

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
        requestedLoanStatus.setTaskRequestId(taskRequest.getId());
        requestedLoanStatusRepository.save(requestedLoanStatus);
        producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(),taskRequest.getAssignedTo(),tokenResponse.getUsername(),CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()),NotificationCategory.TASK_REQUEST_CREATED_NOTIFICATION));
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_CREATE_ACCOUNT_CLOSURE_OR_SETTLEMENT_REQUEST, ACTIVITY_COMMENT_CREATE_ACCOUNT_CLOSURE_OR_SETTLEMENT_REQUEST, portLoanDetails.getDelLoanId(), tokenResponse));
        return new ChangeLoanStatusResponse(taskRequest.getDelRequestNumber());
    }

    protected synchronized Long getDpd(String delUniqueId) {
        logger.info("LoanServiceUtils- Inside getDpd method");

        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(delUniqueId)
                .orElseThrow(()->new InvalidException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND));

        Long portLoanDetailsId = portLoanDetails.getId();
        Long currentDpd = portLoanDetailsInfoRepository.findDpdByPortLoanDetailsId(portLoanDetailsId);
        Long initialDpd = currentDpd;
        Date firstNotSettledScheduleDate = paymentScheduleDetailsRepository.findFirstExpectedDateIsSettledFalse(portLoanDetailsId);
        List<PaymentScheduleDetails> paymentScheduleDetailsList = paymentScheduleDetailsRepository.findAllByPortLoanDetailsId(portLoanDetailsId);

        if ((paymentScheduleDetailsRepository.countAllPaymentScheduleDetailsNotSettledByPortLoanDetailsId(portLoanDetailsId) == 0 &&
                Boolean.TRUE.equals(paymentScheduleDetailsRepository.existsByPortLoanDetailsId(portLoanDetailsId))) ||
            (portLoanDetails.getLoanStatus().equals(LoanStatus.SETTLED) || portLoanDetails.getLoanStatus().equals(LoanStatus.CLOSED)))
            return 0L;

        if (paymentScheduleDetailsList.isEmpty()) //settlement offer is not created then return current dpd plus days between uploaded loan date and today's date
            return currentDpd + ChronoUnit.DAYS.between(CommonUtils.getLocalDate(portLoanDetails.getCreationDate()), LocalDate.now());
        else {
            for (PaymentScheduleDetails paymentScheduleDetails : paymentScheduleDetailsList) {

                if (CommonUtils.getLocalDate(paymentScheduleDetails.getExpectedDate()).isAfter(LocalDate.now())) //if expected date in future
                    return currentDpd;

                if (Boolean.FALSE.equals(paymentScheduleDetails.getIsSettled()) ||
                        paymentScheduleDetails.getIsSettled() == null ||
                        paymentScheduleDetailsRepository.countAllPaymentScheduleDetailsNotSettledBeforeExpectedDateByPortLoanDetailsId(portLoanDetailsId,paymentScheduleDetails.getExpectedDate()) > 0){
                    currentDpd = initialDpd + ChronoUnit.DAYS.between(CommonUtils.getLocalDate(firstNotSettledScheduleDate), LocalDate.now());
                }
            }
        }
        return currentDpd;
    }
}
