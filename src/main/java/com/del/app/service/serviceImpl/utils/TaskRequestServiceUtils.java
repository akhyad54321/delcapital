package com.del.app.service.serviceImpl.utils;

import com.del.app.cache.NotificationTemplateCache;
import com.del.app.configuration.ThymeLeafConfiguration;
import com.del.app.dto.*;
import com.del.app.entity.*;
import com.del.app.enums.*;
import com.del.app.exception.AlreadyExistsException;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.properties.DocumentPath;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.*;
import com.del.app.request.*;
import com.del.app.response.*;
import com.del.app.service.ILoanService;
import com.del.app.service.IUserService;
import com.del.app.service.serviceImpl.utils.async.SendPortfolioDataInQueue;
import com.del.app.service.servicemapper.ILoanSettlementMapper;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.MailUtils;
import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.html2pdf.resolver.font.DefaultFontProvider;
import com.itextpdf.kernel.pdf.PdfWriter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.del.app.constants.ActivityMsgConstants.*;
import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.LoanMsgConstants.*;
import static com.del.app.constants.NotificationMsgConstants.MAIL_SUBJECT_NOC_SENT_EMAIL_ID;
import static com.del.app.constants.NotificationMsgConstants.MAIL_SUBJECT_SETTLEMENT_OFFER_SENT_EMAIL_ID;
import static com.del.app.constants.TaskRequestMsgConstants.*;

@Component
public class TaskRequestServiceUtils {
    private static final Logger logger = LogManager.getLogger(TaskRequestServiceUtils.class);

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
    private LoanSettlementHistoryRepository loanSettlementHistoryRepository;
    @Autowired
    private TaskRequestHistoryRepository taskRequestHistoryRepository;
    @Autowired
    private CustomizedSettlementHistoryRepository customizedSettlementHistoryRepository;
    @Autowired
    private CustomizedSettlementRepository customizedSettlementRepository;
    @Autowired
    private NotificationTemplateCache notificationTemplateCache;
    @Autowired
    private ThymeLeafConfiguration thymeLeafConfiguration;
    @Autowired
    private PortfolioApprovalRepository portfolioApprovalRepository;
    @Autowired
    private PortfolioDetailsRepository portfolioDetailsRepository;
    @Autowired
    private MasterPortfolioRepository masterPortfolioRepository;
    @Autowired
    private NotificationTemplateRepository notificationTemplateRepository;
    @Autowired
    private DocumentPath documentPath;

    @Autowired
    private PaymentDirectTransferRepository paymentDirectTransferRepository;
   @Autowired
    LoanServiceUtils loanServiceUtils;
    @Autowired
    private PaymentHistoryRepository paymentHistoryRepository;
    @Autowired
    private PortJobDetailsRepository portJobDetailsRepository;
    @Autowired
    private PaymentServiceUtils paymentServiceUtils;
    @Autowired
    private RequestedLoanStatusRepository requestedLoanStatusRepository;
    @Autowired
    private PortLoanEscalationRepository portLoanEscalationRepository;
    @Autowired
    private PortLoanDetailsHistoryRepository portLoanDetailsHistoryRepository;
    @Autowired
    private UserServiceUtils userServiceUtils;
    @Autowired
    private UserProfileRequestRepository userProfileRequestRepository;
    @Autowired
    private PaymentDirectTransferRequestRepository paymentDirectTransferRequestRepository;
    @Autowired
    private PaymentAccountStatementRepository paymentAccountStatementRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private IUserService userService;
    @Autowired
    private PaymentScheduleDetailsRepository paymentScheduleDetailsRepository;
    @Autowired
    private UpdateLoanDetailsRepository updateLoanDetailsRepository;
    @Autowired
    ReportsServiceUtils reportsServiceUtils;
    @Autowired
    ILoanService loanService;
    @Autowired
    private PortLoanKycDetailsTempRepository portLoanKycDetailsTempRepository;
    @Autowired
    private DelLoanServiceUtils delLoanServiceUtils;
    @Autowired
    private PortLoanKycDetailsRepository portLoanKycDetailsRepository;
    @Autowired
    private LoanAttachmentRepository loanAttachmentRepository;

    protected TaskRequestDTO portfolioApprovalRequestChange(TaskRequest taskRequest, ApprovalStatus approvalStatus, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside portfolioApprovalRequestChange method");
        String tokenUserRole = tokenResponse.getAuthority();

        if ((tokenUserRole.equals(RoleType.SuperAdmin.name()) || tokenUserRole.equals(RoleType.AdminData.name()))
                && (approvalStatus.equals(ApprovalStatus.APPROVED) || approvalStatus.equals(ApprovalStatus.REJECTED))
                || (tokenUserRole.equals(RoleType.TeamLeadData.name()) && approvalStatus.equals(ApprovalStatus.REJECTED))) {

            PortfolioApproval portfolioApproval = portfolioApprovalRepository.findByDelRequestNumber(taskRequest.getDelRequestNumber());
            if (portfolioApproval == null)
                throw new NotFoundException(ERROR_INVALID_PORTFOLIO_APPROVAL);

            Long portfolioDetailsId = portfolioApproval.getPortfolioDetailsId();

            portfolioApproval.setStatus(approvalStatus);
            if (ApprovalStatus.APPROVED.equals(approvalStatus)) {
                PortfolioDetails portfolioDetails = portfolioDetailsRepository.findById(portfolioDetailsId).get();
                Optional<MasterPortfolio> optionalMasterPortfolio = masterPortfolioRepository.findByPortfolioNameAndPortfolioNumber(
                        portfolioDetails.getPortfolioName(), portfolioDetails.getPortfolioNumber());
                MasterPortfolio masterPortfolio = optionalMasterPortfolio.get();

                if (Boolean.TRUE.equals(masterPortfolio.getIsActive())) {
                    if (approvalStatus.equals(ApprovalStatus.APPROVED)) {
                        portfolioDetailsRepository.updateIsActiveStatus(portfolioDetails.getId(), Boolean.TRUE);
                        producer.saveNewPortfolio(new SendPortfolioDataInQueue(portfolioDetails.getId(), tokenResponse));
                    }
                } else
                    throw new InvalidException(ERROR_MASTER_PORTOLIO_INACTIVE);
            }
            portfolioApprovalRepository.save(portfolioApproval).getPortfolioApprovalDTO();
            return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
        } else
            throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);
    }

    protected TaskRequestDTO changeProfileRequestStatus(TaskRequest taskRequest, ApprovalStatus approvalStatus, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside changeProfileRequestStatus method");

        String tokenUserRole = tokenResponse.getAuthority();

        if ((tokenUserRole.equals(RoleType.SuperAdmin.name()) || tokenUserRole.equals(RoleType.AdminTech.name())) && (approvalStatus.equals(ApprovalStatus.APPROVED) || approvalStatus.equals(ApprovalStatus.REJECTED))) {

            UserProfileRequest userProfileRequest = userProfileRequestRepository.findByDelRequestNumber(taskRequest.getDelRequestNumber())
                    .orElseThrow(()->new InvalidException(ERROR_USER_PROFILE_REQUEST_NOT_FOUND));

            User user = userRepository.findById(userProfileRequest.getUserId())
                    .orElseThrow(()->new NotFoundException(ERROR_USER_NOT_FOUND));

            if (approvalStatus.equals(ApprovalStatus.APPROVED)) {
                if (userProfileRequest.getMobileNumber() != null) {
                    user.setMobileNumber(userProfileRequest.getMobileNumber());
                }
                if (userProfileRequest.getLocation() != null) {
                    user.setLocation(userProfileRequest.getLocation());
                }
            }
            userRepository.save(user);
            return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
        } else
            throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);
    }

    /**
     * This Method is used to update TaskRequest -- Request Status & Approval Status
     */
    protected synchronized TaskRequestDTO updateTaskRequest(Long taskRequestId, RequestStatusType requestStatusType, ApprovalStatus approvalStatus, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside updateTaskRequest method");

        TaskRequest taskRequest = taskRequestRepository.findById(taskRequestId).get();
        if (ApprovalStatus.SEND_BACK.equals(approvalStatus)) {
            taskRequest.setIsFlaged(true);
        }
        saveTaskRequestHistory(taskRequest);
        taskRequest.setApprovalStatus(approvalStatus);
        taskRequest.setRequestStatus(requestStatusType);
        taskRequest.setApprovalStatusChangedBy(tokenResponse.getUserId());

        if (requestStatusType.equals(RequestStatusType.REOPEN))
            taskRequest.setRequestStatusChangedBy(tokenResponse.getUserId());

        taskRequestRepository.save(taskRequest);
        producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(), taskRequest.getAssignedTo(), tokenResponse.getUsername(), CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()), NotificationCategory.CHANGE_TASK_REQUEST_STATUS_NOTIFICATION));
        return taskRequest.getTaskRequestDTO();
    }

    protected synchronized RequestStatusType getRequestStatusForChange(ApprovalStatus approvalStatus, RequestType requestType) {
        logger.info("TaskRequestServiceUtils - Inside getRequestStatusForChange method");

        if (approvalStatus == ApprovalStatus.SEND_BACK)
            return RequestStatusType.PENDING;
        else if (approvalStatus == ApprovalStatus.CREATED)
            return RequestStatusType.REOPEN;
        else if (requestType == RequestType.RESEND_NOC_REQUEST ||
                requestType == RequestType.SETTLEMENT_REQUEST ||
                requestType == RequestType.NOC_REQUEST)
            return RequestStatusType.PENDING;
        else
            return RequestStatusType.CLOSED;
    }

    protected TaskRequestDTO changeRequestStatus(TaskRequest taskRequest, ApprovalStatus approvalStatus, Long creatorId, TokenResponse tokenResponse) throws IOException, MessagingException {
        logger.info("TaskRequestServiceUtils - Inside changeRequestStatusForAgent method");
        Long tokenUserRoleId = tokenResponse.getUserRoleId();
        String tokenUserRole = tokenResponse.getAuthority();
        if (taskRequest.getRequestType().equals(RequestType.PORTFOLIO_APPROVAL_REQUEST)) {
            return portfolioApprovalRequestChange(taskRequest, approvalStatus, tokenResponse);
        } else if (taskRequest.getRequestType().equals(RequestType.CHANGE_PROFILE_REQUEST)) {
            return changeProfileRequestStatus(taskRequest, approvalStatus, tokenResponse);
        } else if (taskRequest.getRequestType().equals(RequestType.ACCOUNT_CLOSURE_REQUEST) || taskRequest.getRequestType().equals(RequestType.ACCOUNT_SETTLEMENT_REQUEST)) {
            return accountClosureOrSettlementRequestChange(taskRequest, approvalStatus, tokenResponse);
        } else if (taskRequest.getRequestType().equals(RequestType.ACCOUNT_SUPPRESSED_REQUEST)) {
            return accountSuppressionRequestChange(taskRequest, approvalStatus, tokenResponse);
        } else if (taskRequest.getRequestType().equals(RequestType.FORGOT_PASSWORD_REQUEST)) {
            return forgotPasswordRequestChange(taskRequest, approvalStatus, tokenResponse);
        } else if (taskRequest.getRequestType().equals(RequestType.NOC_REQUEST)) {
            return nocRequestChange(taskRequest, approvalStatus, tokenResponse);
        } else if (taskRequest.getRequestType().equals(RequestType.PAYMENT_DIRECT_TRANSFER_REQUEST)) {
            return changePaymentDirectTransferRequest(taskRequest, approvalStatus, tokenResponse);
        } else if (taskRequest.getRequestType().equals(RequestType.DECEASED_ACCOUNT_REQUEST)) {
            return deceasedAccountRequestChangeStatus(taskRequest, approvalStatus, tokenResponse);
        } else if (taskRequest.getRequestType().equals(RequestType.SETTLEMENT_REQUEST)) {
            boolean checkApprovalStatus = approvalStatus.equals(ApprovalStatus.REJECTED) || approvalStatus.equals(ApprovalStatus.SEND_BACK) || approvalStatus.equals(ApprovalStatus.CREATED);
            if (((tokenUserRole.equals(RoleType.AdminOps.name()) || tokenUserRole.equals(RoleType.SuperAdmin.name()) || tokenUserRole.equals(RoleType.AdminData.name())) && approvalStatus.equals(ApprovalStatus.APPROVED))
                    || ((tokenUserRole.equals(RoleType.AdminOps.name()) || tokenUserRole.equals(RoleType.SuperAdmin.name()) || tokenUserRole.equals(RoleType.TeamLeadOps.name()) || tokenUserRole.equals(RoleType.AdminData.name())) && checkApprovalStatus)) {

                if (tokenUserRole.equals(RoleType.SuperAdmin.name())) {
                    return updateTaskRequest(taskRequest.getId(), getRequestStatusForChange(approvalStatus, taskRequest.getRequestType()), approvalStatus, tokenResponse);

                } else {
                    Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(creatorId);

                    if (optionalUserRoles.isEmpty())
                        throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);
                    UserRoles userRoles = optionalUserRoles.get();

                    Long creatorRoleId = userRoles.getRoleId();

                    if (creatorRoleId == RoleType.AgentOps.value()) {
                        Long agentParentUserId = userRoles.getParentUserId();
                        Optional<UserRoles> teamLeadUserRoles = userRolesRepository.findByUserId(agentParentUserId);

                        if (teamLeadUserRoles.isEmpty())
                            throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);

                        Long teamLeadRoleId = teamLeadUserRoles.get().getRoleId();
                        if (teamLeadRoleId == RoleType.TeamLeadOps.value()) {
                            if (Objects.equals(teamLeadUserRoles.get().getId(), tokenUserRoleId) && checkApprovalStatus) {
                                return updateTaskRequest(taskRequest.getId(), getRequestStatusForChange(approvalStatus, taskRequest.getRequestType()), approvalStatus, tokenResponse);
                            } else {
                                Long teamLeadParentUserId = teamLeadUserRoles.get().getParentUserId();
                                Optional<UserRoles> adminParentUserRoles = userRolesRepository.findByUserId(teamLeadParentUserId);

                                if (adminParentUserRoles.isEmpty())
                                    throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);

                                Long adminParentRoleId = adminParentUserRoles.get().getRoleId();
                                if (adminParentRoleId == RoleType.AdminOps.value()) {
                                    if (Objects.equals(adminParentUserRoles.get().getId(), tokenUserRoleId)) {
                                        return updateTaskRequest(taskRequest.getId(), getRequestStatusForChange(approvalStatus, taskRequest.getRequestType()), approvalStatus, tokenResponse);
                                    } else if (tokenUserRole.equals(RoleType.AdminData.name()) && tokenResponse.getUserId() == taskRequest.getAlternateAdminId()) {
                                        return updateTaskRequest(taskRequest.getId(), getRequestStatusForChange(approvalStatus, taskRequest.getRequestType()), approvalStatus, tokenResponse);
                                    } else throw new InvalidException(ERROR_INVALID_ROLE);
                                } else
                                    throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
                            }
                        } else throw new InvalidException(ERROR_ROLE_NOT_TEAM_LEAD);

                    } else if (creatorRoleId == RoleType.TeamLeadOps.value()) {
                        Long teamLeadParentUserId = userRoles.getParentUserId();
                        Optional<UserRoles> adminParentUserRoles = userRolesRepository.findByUserId(teamLeadParentUserId);

                        if (adminParentUserRoles.isEmpty())
                            throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);

                        Long adminParentRoleId = adminParentUserRoles.get().getRoleId();
                        if (adminParentRoleId == RoleType.AdminOps.value()) {
                            if (Objects.equals(adminParentUserRoles.get().getId(), tokenUserRoleId)) {
                                return updateTaskRequest(taskRequest.getId(), getRequestStatusForChange(approvalStatus, taskRequest.getRequestType()), approvalStatus, tokenResponse);
                            } else if (tokenUserRole.equals(RoleType.AdminData.name()) && tokenResponse.getUserId() == taskRequest.getAlternateAdminId()) {
                                return updateTaskRequest(taskRequest.getId(), getRequestStatusForChange(approvalStatus, taskRequest.getRequestType()), approvalStatus, tokenResponse);
                            } else throw new InvalidException(ERROR_INVALID_ROLE);
                        } else
                            throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
                    } else if (creatorRoleId == RoleType.AdminOps.value()) {
                        if (Objects.equals(tokenUserRole, RoleType.SuperAdmin.name())) {
                            return updateTaskRequest(taskRequest.getId(), getRequestStatusForChange(approvalStatus, taskRequest.getRequestType()), approvalStatus, tokenResponse);

                        } else throw new InvalidException(ERROR_INVALID_ROLE);
                    } else throw new InvalidException(ERROR_REQUEST_SHOULD_BE_MADE);
                }
            } else throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
        } else if (taskRequest.getRequestType().equals(RequestType.UPDATE_LOAN_DETAILS_REQUEST)) {
            return changeUpdateLoanDetailsRequest(taskRequest, approvalStatus, tokenResponse);
        } else
            throw new InvalidException(ERROR_TASK_REQUEST_NOT_FOUND);
    }

    //TODO : ADITYA NEED TO ADD COMMENTED VARIABLES IN POPUP AND UNCOMMENT THAT
    private TaskRequestDTO changeUpdateLoanDetailsRequest(TaskRequest taskRequest, ApprovalStatus approvalStatus, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside changeUpdateLoanDetailsRequest method");

        String tokenUserRole = tokenResponse.getAuthority();
        UpdateLoanDetails updateLoanDetails = updateLoanDetailsRepository.findByDelRequestNumber(taskRequest.getDelRequestNumber());
        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(taskRequest.getDelLoanId()).orElse(null);
        PortLoanDetailsInfo portLoanDetailsInfo = (portLoanDetails != null) ? portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()) : null;

        List<PortLoanKycDetailsTemp> portLoanKycDetailsTempList = portLoanKycDetailsTempRepository.findAllByDelRequestNumber(taskRequest.getDelRequestNumber());

        boolean approvalStatusFlag = approvalStatus.equals(ApprovalStatus.APPROVED) || approvalStatus.equals(ApprovalStatus.REJECTED);

        if ((tokenUserRole.equals(RoleType.SuperAdmin.name()) || tokenUserRole.equals(RoleType.AdminOps.name()))
                && approvalStatusFlag || (tokenUserRole.equals(RoleType.TeamLeadData.name()) && approvalStatus.equals(ApprovalStatus.REJECTED))) {
            /*if adminOps accessible columns is only present i.e. if all admin data parameters are null*/
            if (portLoanKycDetailsTempList == null || portLoanKycDetailsTempList.isEmpty()) {

                if (portLoanDetailsInfo != null && approvalStatus.equals(ApprovalStatus.APPROVED)) {
                    insertIntoPortLoanHistory(portLoanDetails, portLoanDetailsInfo);
                    // Update fields in portLoanDetails
                    Optional.ofNullable(updateLoanDetails.getGender()).ifPresent(portLoanDetails::setGender);
                    Optional.ofNullable(updateLoanDetails.getZipcode1()).ifPresent(portLoanDetails::setZipcode);

                    // Update fields in portLoanDetailsInfo
                    Optional.ofNullable(updateLoanDetails.getBorrowersName()).ifPresent(portLoanDetailsInfo::setBorrowersName);
                    Optional.ofNullable(updateLoanDetails.getDateOfBirth()).ifPresent(portLoanDetailsInfo::setDateOfBirth);
                    Optional.ofNullable(updateLoanDetails.getEmailId()).ifPresent(portLoanDetailsInfo::setEmailId);
                    Optional.ofNullable(updateLoanDetails.getEmailId2()).ifPresent(portLoanDetailsInfo::setEmailId2);
                    Optional.ofNullable(updateLoanDetails.getPhoneNumberAtTimeOfDisbursal()).ifPresent(portLoanDetailsInfo::setPhoneNumberAtTimeOfDisbursal);
                    Optional.ofNullable(updateLoanDetails.getCurrentPhoneNumber()).ifPresent(portLoanDetailsInfo::setCurrentPhoneNumber);
                    Optional.ofNullable(updateLoanDetails.getOfficePhoneNumber()).ifPresent(portLoanDetailsInfo::setOfficePhoneNumber);
                    Optional.ofNullable(updateLoanDetails.getOtherNumber()).ifPresent(portLoanDetailsInfo::setOtherNumber);
                    Optional.ofNullable(updateLoanDetails.getAddressKycDocument()).ifPresent(portLoanDetailsInfo::setAddressKycDocument);
                    Optional.ofNullable(updateLoanDetails.getZipcode2()).ifPresent(portLoanDetailsInfo::setZipcode2);
                    Optional.ofNullable(updateLoanDetails.getCurrentPostalAddress()).ifPresent(portLoanDetailsInfo::setCurrentPostalAddress);

                    portLoanDetailsRepository.save(portLoanDetails);
                    portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
                }
            }
        } else if ((tokenUserRole.equals(RoleType.SuperAdmin.name()) || (tokenUserRole.equals(RoleType.AdminData.name()) && Objects.equals(tokenResponse.getUserId(), taskRequest.getAssignedTo()))) && approvalStatusFlag) {

            if (portLoanDetailsInfo != null && approvalStatus.equals(ApprovalStatus.APPROVED)) {
                insertIntoPortLoanHistory(portLoanDetails, portLoanDetailsInfo);

                // Update fields in portLoanDetails
                Optional.ofNullable(updateLoanDetails.getGender()).ifPresent(portLoanDetails::setGender);
                Optional.ofNullable(updateLoanDetails.getZipcode1()).ifPresent(portLoanDetails::setZipcode);
                // Update fields in portLoanDetailsInfo
                Optional.ofNullable(updateLoanDetails.getBorrowersName()).ifPresent(portLoanDetailsInfo::setBorrowersName);
                Optional.ofNullable(updateLoanDetails.getDateOfBirth()).ifPresent(portLoanDetailsInfo::setDateOfBirth);
                Optional.ofNullable(updateLoanDetails.getEmailId()).ifPresent(portLoanDetailsInfo::setEmailId);
                Optional.ofNullable(updateLoanDetails.getEmailId2()).ifPresent(portLoanDetailsInfo::setEmailId2);
                Optional.ofNullable(updateLoanDetails.getPhoneNumberAtTimeOfDisbursal()).ifPresent(portLoanDetailsInfo::setPhoneNumberAtTimeOfDisbursal);
                Optional.ofNullable(updateLoanDetails.getCurrentPhoneNumber()).ifPresent(portLoanDetailsInfo::setCurrentPhoneNumber);
                Optional.ofNullable(updateLoanDetails.getOfficePhoneNumber()).ifPresent(portLoanDetailsInfo::setOfficePhoneNumber);
                Optional.ofNullable(updateLoanDetails.getOtherNumber()).ifPresent(portLoanDetailsInfo::setOtherNumber);
                Optional.ofNullable(updateLoanDetails.getAddressKycDocument()).ifPresent(portLoanDetailsInfo::setAddressKycDocument);
                Optional.ofNullable(updateLoanDetails.getZipcode2()).ifPresent(portLoanDetailsInfo::setZipcode2);
                Optional.ofNullable(updateLoanDetails.getCurrentPostalAddress()).ifPresent(portLoanDetailsInfo::setCurrentPostalAddress);
                List<String> docAttachmentNo = portLoanKycDetailsTempList.stream().map(PortLoanKycDetailsTemp::getDocAttachmentNo).collect(Collectors.toList());
                List<KycDocType> kycDocTypes = portLoanKycDetailsTempList.stream().map(PortLoanKycDetailsTemp::getKycDocType).collect(Collectors.toList());
                List<PortLoanKycDetails> setPortLoanKycDetails = delLoanServiceUtils.setPortLoanKycDetails(docAttachmentNo.get(0), kycDocTypes, portLoanDetails);
                portLoanKycDetailsRepository.saveAll(setPortLoanKycDetails);
                List<PortLoanKycDetails> portLoanKycDetailsList = portLoanKycDetailsRepository.findAllByDocAttachmentNo(docAttachmentNo.get(0));
                for (PortLoanKycDetails portLoanKycDetails : portLoanKycDetailsList) {
                    if (portLoanKycDetails.getKycDocType().equals(KycDocType.AADHAAR_CARD)) {
                        Optional.of(Long.valueOf(portLoanKycDetails.getDocumentNumber())).ifPresent(portLoanDetailsInfo::setAadhaarNumber);
                    }
                    if (portLoanKycDetails.getKycDocType().equals(KycDocType.PASSPORT)) {
                        Optional.ofNullable(portLoanKycDetails.getDocumentNumber()).ifPresent(portLoanDetailsInfo::setPassportNumber);
//                        Optional.ofNullable(portLoanKycDetailsTemp.getPassportIssueDate()).ifPresent(portLoanDetailsInfo::setPassportIssueDate);
                        Optional.ofNullable(portLoanKycDetails.getValidTill()).ifPresent(portLoanDetailsInfo::setPassportExpiryDate);
                    }
                    if (portLoanKycDetails.getKycDocType().equals(KycDocType.PAN_CARD)) {
                        Optional.ofNullable(portLoanKycDetails.getDocumentNumber()).ifPresent(portLoanDetailsInfo::setPanCardNumber);
                    }
                    if (portLoanKycDetails.getKycDocType().equals(KycDocType.DRIVING_LICENSE)) {
                        Optional.ofNullable(portLoanKycDetails.getDocumentNumber()).ifPresent(portLoanDetailsInfo::setDrivingLicenceNumber);
//                        Optional.ofNullable(portLoanKycDetailsTemp.getDrivingLicenseIssueDate()).ifPresent(portLoanDetailsInfo::setDrivingLicenseIssueDate);
                        Optional.ofNullable(portLoanKycDetails.getValidTill()).ifPresent(portLoanDetailsInfo::setDrivingLicenseExpiryDate);
                    }
                    if (portLoanKycDetails.getKycDocType().equals(KycDocType.VOTER_ID)) {
                        Optional.ofNullable(portLoanKycDetails.getDocumentNumber()).ifPresent(portLoanDetailsInfo::setVotersIdNumber);
                    }
                }
//                Optional.ofNullable(updateLoanDetails.getRationCardNumber()).ifPresent(portLoanDetailsInfo::setRationCardNumber);
//                Optional.ofNullable(updateLoanDetails.getOtherOvd()).ifPresent(portLoanDetailsInfo::setOtherOvd);
                portLoanDetailsRepository.save(portLoanDetails);
                portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
            }
        } else
            throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
        return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
    }

    protected synchronized String createDelRequestNumber() {
        logger.info("TaskRequestServiceUtils - Inside createDelRequestNumber method");
        String currentDate = new SimpleDateFormat("yyyyMMdd").format(new Date());
        Long sequence = 1L;
        Optional<TaskRequest> optionalTaskRequest = taskRequestRepository.findTopByOrderByIdDesc();
        if (optionalTaskRequest.isPresent()) {
            String existingDelRequestNumber = optionalTaskRequest.get().getDelRequestNumber();
            String existingDate = existingDelRequestNumber.substring(4, 12);
            Long currentSequence = Long.parseLong(existingDelRequestNumber.substring(13, 16));
            if (existingDate.equals(currentDate)) {
                return CommonUtils.getDelRequestNumberFormat(existingDate, currentSequence + 1L);
            } else return CommonUtils.getDelRequestNumberFormat(currentDate, sequence);
        } else return CommonUtils.getDelRequestNumberFormat(currentDate, sequence);
    }

    protected synchronized String generateApplicationNumber(String delLoanId) {
        logger.info("TaskRequestServiceUtils - Inside generateApplicationNumber method");
        Optional<TaskRequest> optionalTaskRequest = taskRequestRepository.findTopByDelLoanIdOrderByApplicationNoDesc(delLoanId);
        if (optionalTaskRequest.isPresent() && optionalTaskRequest.get().getApplicationNo() != null)
            return CommonUtils.getSequenceFormat(Long.parseLong(optionalTaskRequest.get().getApplicationNo()) + 1L);
        else return CommonUtils.getSequenceFormat(1L);
    }

    protected void htmlToPdfConverter(String htmlContent, String nocDocumentPath, boolean isNoc, PortLoanDetailsInfo portLoanDetailsInfo) throws IOException {
        logger.info("TaskRequestServiceUtils - Inside htmlToPdfConverter method");
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        PdfWriter pdfWriter = new PdfWriter(byteArrayOutputStream);
        DefaultFontProvider defaultFontProvider = new DefaultFontProvider(false, true, false);
        ConverterProperties converterProperties = new ConverterProperties();
        converterProperties.setFontProvider(defaultFontProvider);
        HtmlConverter.convertToPdf(htmlContent, pdfWriter, converterProperties);
        FileOutputStream fileOutputStream;
        String filePath;
        LoanAttachment loanAttachment = new LoanAttachment();

        if (isNoc) {
            String nocFileName = NOC_FILE_NAME + "-" + DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").format(LocalDateTime.now()) + PDF_EXTENSION;
            filePath = nocDocumentPath + nocFileName;
            fileOutputStream = new FileOutputStream(filePath);
            portLoanDetailsInfo.setNocFilePath(filePath);
            loanAttachment.setFilePath(filePath);
            loanAttachment.setFilename(nocFileName);
            loanAttachment.setPortLoanDetailsId(portLoanDetailsInfo.getPortLoanDetailsId());
            loanAttachment.setLoanAttachmentType(LoanAttachmentType.NOC);
            loanAttachmentRepository.save(loanAttachment);
            portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
        } else {
            String settlementFileName = SETTLEMENT_OFFER_FILE_NAME + "-" + DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").format(LocalDateTime.now()) + PDF_EXTENSION;
            filePath = nocDocumentPath + settlementFileName;
            fileOutputStream = new FileOutputStream(filePath);
            portLoanDetailsInfo.setLoanSettlementFilePath(filePath);
            loanAttachment.setFilePath(filePath);
            loanAttachment.setFilename(settlementFileName);
            loanAttachment.setPortLoanDetailsId(portLoanDetailsInfo.getPortLoanDetailsId());
            loanAttachment.setLoanAttachmentType(LoanAttachmentType.SETTLEMENT);
            loanAttachmentRepository.save(loanAttachment);
            portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
        }

        byteArrayOutputStream.writeTo(fileOutputStream);
        byteArrayOutputStream.close();
        byteArrayOutputStream.flush();
        fileOutputStream.close();
    }

    protected String updateHtmlContent(String nocDocumentPath, String delLoanId) throws IOException {
        logger.info("TaskRequestServiceUtils - Inside updateHtmlContent method");
        Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId);
        if (optionalPortLoanDetails.isPresent()) {

            LocalDate currentDate = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(NOC_GENERATE_DATE_FORMAT);
            String formattedDate = currentDate.format(formatter);

            PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();
            PortLoanDetailsInfo portLoanDetailsInfo = portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId());

            if (portLoanDetailsInfo.getBorrowersName() == null)
                throw new NotFoundException(ERROR_BORROWER_NAME_NOT_FOUND);
            if (portLoanDetailsInfo.getCurrentPhoneNumber() == null)
                throw new NotFoundException(ERROR_CURRENT_PHONE_NUMBER_NOT_FOUND);
            if (portLoanDetails.getDelId() == null) throw new NotFoundException(ERROR_DEL_ID_NOT_FOUND);
            if (portLoanDetails.getDelLoanId() == null) throw new NotFoundException(ERROR_DEL_LOAN_ID_NOT_FOUND);
            if (portLoanDetails.getInitialLoanAmount() == null)
                throw new NotFoundException(ERROR_INITIAL_LOAN_AMOUNT_NOT_FOUND);
            if (portLoanDetails.getPortfolioName() == null) throw new NotFoundException(ERROR_PORTFOLIO_NAME_NOT_FOUND);

            Map<String, Object> variables = new HashMap<>();
            variables.put(TODAY_DATE, formattedDate);
            variables.put(DEFAULTER_NAME, portLoanDetailsInfo.getBorrowersName());
            variables.put(DEFAULTER_PHONE, portLoanDetailsInfo.getCurrentPhoneNumber());
            variables.put(LOAN_NUMBER, portLoanDetails.getDelId());
            variables.put(DEL_UNIQUE_LOAN_ID, portLoanDetails.getDelLoanId());
            variables.put(LOAN_AMOUNT, portLoanDetails.getInitialLoanAmount());
            variables.put(CREDITOR, portLoanDetails.getPortfolioName());
            Context context = new Context();
            context.setVariables(variables);
            String htmlContent = thymeLeafConfiguration.emailTemplateEngine().process(notificationTemplateCache.getNotificationTemplate().get(NOC_TEMPLATE), context);
            if (!Files.exists(Paths.get(nocDocumentPath + portLoanDetails.getPortfolioName()))) {
                File newFolder = new File(nocDocumentPath + portLoanDetails.getPortfolioName());
                newFolder.mkdir();
            }
            if (!Files.exists(Paths.get(nocDocumentPath + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber()))) {
                File newFolder = new File(nocDocumentPath + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber());
                newFolder.mkdir();
            }
            if (!Files.exists(Paths.get(nocDocumentPath + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/" + delLoanId))) {
                File newFolder = new File(nocDocumentPath + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/" + delLoanId);
                newFolder.mkdir();
            }
            htmlToPdfConverter(htmlContent, nocDocumentPath + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/" + delLoanId + "/", true, portLoanDetailsInfo);
            return htmlContent;
        } else {
            throw new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND);
        }
    }

    protected Date convertDate(LocalDate localDate) {
        logger.info("TaskRequestServiceUtils - Inside convertDate method");
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    protected boolean validatePromiseDate(List<CustomizedSettlementRequest> requestSet) {
        logger.info("TaskRequestServiceUtils - Inside validatePromiseDate method");
        Set<LocalDate> uniqueDates = new HashSet<>();
        List<LocalDate> promiseDateList = requestSet.stream()
                .map(CustomizedSettlementRequest::getInstallmentDate)
                .collect(Collectors.toList());

        for (LocalDate date : promiseDateList) {
            if (uniqueDates.contains(date)) {
                return false;
            }
            uniqueDates.add(date);
        }
        return true;
    }

    protected String getDelLoanId(String delLoanId) {
        logger.info("TaskRequestServiceUtils - Inside getDelLoanId method");
        Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId);
        if (optionalPortLoanDetails.isPresent()) {
            return optionalPortLoanDetails.get().getDelLoanId();
        } else throw new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND_WITH_DEL_LOAN_ID);
    }

    protected LoanSettlementTaskResponse saveSettlement(LoanSettlement loanSettlement, LoanSettlementRequest loanSettlementRequest,
                                                        TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside saveSettlement method");

        String delLoanId = getDelLoanId(loanSettlementRequest.getDelLoanId());
        BigDecimal totalOutstandingAmount = portLoanDetailsRepository.findAmountOutstandingOnDateByDelLoanId(delLoanId);
        String delRequestNumber = createDelRequestNumber();
        String applicationNo = generateApplicationNumber(delLoanId);

        if (loanSettlementRequest.getSettlementAmountAgreed().compareTo(totalOutstandingAmount) > 0)
            throw new InvalidException(ERROR_SETTLEMENT_AMOUNT_GREATER_THAN_AMOUNT_AGREED);

        BigDecimal waiverAmount = totalOutstandingAmount.subtract(loanSettlementRequest.getSettlementAmountAgreed());

        if (waiverAmount.compareTo(loanSettlementRequest.getWaiverAmount()) != 0)
            throw new InvalidException(WAIVER_AMOUNT + waiverAmount);

        loanSettlement.setWaiverAmount(loanSettlementRequest.getWaiverAmount());

        if (loanSettlement.getSettlementAmountAgreed().compareTo(totalOutstandingAmount) == 0)
            loanSettlement.setWaiverAmount(new BigDecimal(0));

        TaskRequest taskRequest = taskRequestRepository.save(new TaskRequest(SETTLEMENT_REQUEST_TITLE, SeverityType.HIGH, delLoanId, applicationNo,
                delRequestNumber, RequestType.SETTLEMENT_REQUEST, loanSettlementRequest.getAdditionalComment(),
                RequestStatusType.PENDING, ApprovalStatus.PENDING, tokenResponse.getUserId()));

        loanSettlement.setTaskRequestId(taskRequest.getId());
        loanSettlement.setSettlementStatus(SettlementStatus.PENDING);
        loanSettlementRepository.save(loanSettlement);
        producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(), taskRequest.getAssignedTo(), tokenResponse.getUsername(), CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()), NotificationCategory.TASK_REQUEST_CREATED_NOTIFICATION));
        producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(),
                ACTIVITY_COMMENT_CREATE_LOAN_SETTLEMENT_REQUEST, delLoanId, tokenResponse));

        return new LoanSettlementTaskResponse(delRequestNumber, taskRequest.getApplicationNo());
    }

    protected LoanSettlementTaskResponse saveSettlement(String delRequestNumber, LoanSettlementHistory loanSettlementHistory, LoanSettlement loanSettlement,
                                                        LoanSettlementModifyRequest loanSettlementModifyRequest, TaskRequest taskRequest,
                                                        TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside saveSettlement method");

        String delLoanId = getDelLoanId(taskRequest.getDelLoanId());
        BigDecimal totalOutstandingAmount = portLoanDetailsRepository.findAmountOutstandingOnDateByDelLoanId(delLoanId);

        if (loanSettlementModifyRequest.getSettlementAmountAgreed().compareTo(totalOutstandingAmount) > 0)
            throw new InvalidException(ERROR_SETTLEMENT_AMOUNT_GREATER_THAN_AMOUNT_AGREED);

        BigDecimal waiverAmount = totalOutstandingAmount.subtract(loanSettlementModifyRequest.getSettlementAmountAgreed());

        if (waiverAmount.compareTo(loanSettlementModifyRequest.getWaiverAmount()) != 0)
            throw new InvalidException(WAIVER_AMOUNT + waiverAmount);

        loanSettlement.setWaiverAmount(loanSettlementModifyRequest.getWaiverAmount());

        if (loanSettlementModifyRequest.getSettlementAmountAgreed().compareTo(totalOutstandingAmount) == 0)
            loanSettlement.setWaiverAmount(new BigDecimal(0));

        loanSettlementHistoryRepository.save(loanSettlementHistory);
        loanSettlementRepository.save(loanSettlement);

        saveTaskRequestHistory(taskRequest);

        taskRequest.setReason(loanSettlementModifyRequest.getAdditionalComment());
        taskRequest.setRequestStatus(RequestStatusType.PENDING);
        taskRequest.setApprovalStatus(ApprovalStatus.MODIFIED);
        taskRequestRepository.save(taskRequest);
        producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), ACTIVITY_MODIFY_SETTLEMENT_REQUEST, delLoanId, tokenResponse));

        return new LoanSettlementTaskResponse(delRequestNumber, taskRequest.getApplicationNo());


    }

    protected boolean validateParameters(String regularExpression, String parameter) {
        logger.info("TaskRequestServiceUtils - Inside validateParameters method");
        Pattern pattern = Pattern.compile(regularExpression);
        Matcher matcher = pattern.matcher(parameter);
        return matcher.matches();
    }



    protected CustomizedSettlement createCustomizedSettlement(LoanSettlementRequest loanSettlementRequest) {
        logger.info("TaskRequestServiceUtils - Inside createCustomizedSettlement method");

        List<CustomizedSettlementRequest> customizedSettlementRequestList = loanSettlementRequest.getCustomizedSettlement();
        if (customizedSettlementRequestList.isEmpty())
            throw new InvalidException(ERROR_USER_SHOULD_ONE_CUSTOMIZED_REQUEST);

        BigDecimal totalCustomizedAmountAgreed = customizedSettlementRequestList.stream()
                .map(CustomizedSettlementRequest::getInstallmentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (loanSettlementRequest.getSettlementAmountAgreed().compareTo(totalCustomizedAmountAgreed) != 0)
            throw new InvalidException(ERROR_SUM_OF_CUSTOMIZED_AGREED_AMOUNT + loanSettlementRequest.getSettlementAmountAgreed());

        if (!validatePromiseDate(customizedSettlementRequestList))
            throw new InvalidException(ERROR_DATE_UNIQUE);

        List<LocalDate> promiseDateList = customizedSettlementRequestList.stream()
                .map(CustomizedSettlementRequest::getInstallmentDate)
                .collect(Collectors.toList());

        Boolean allDatesWithinRange = promiseDateList.stream()
                .allMatch(date -> date.isEqual(loanSettlementRequest.getSettlementStartPeriod()) || date.isAfter(loanSettlementRequest.getSettlementStartPeriod())
                        && (date.isEqual(loanSettlementRequest.getSettlementEndPeriod()) || date.isBefore(loanSettlementRequest.getSettlementEndPeriod())));

        if (Boolean.FALSE.equals(allDatesWithinRange))
            throw new InvalidException(ERROR_ALL_PROMISE_DATE_NOT_IN_RANGE);

        CustomizedSettlement customizedSettlement = new CustomizedSettlement();

        setCustomizedSettlement(customizedSettlement, customizedSettlementRequestList);
        return customizedSettlement;
    }

    protected CustomizedSettlement modifyCustomizedSettlement(LoanSettlementModifyRequest loanSettlementModifyRequest, CustomizedSettlement existingCustomizedSettlement) {
        logger.info("TaskRequestServiceUtils - Inside modifyCustomizedSettlement method");

        List<CustomizedSettlementRequest> customizedSettlementRequestList = loanSettlementModifyRequest.getCustomizedSettlement();
        if (customizedSettlementRequestList.isEmpty())
            throw new InvalidException(ERROR_USER_SHOULD_ONE_CUSTOMIZED_REQUEST);

        BigDecimal totalCustomizedAmountAgreed = customizedSettlementRequestList.stream()
                .map(CustomizedSettlementRequest::getInstallmentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (loanSettlementModifyRequest.getSettlementAmountAgreed().compareTo(totalCustomizedAmountAgreed) != 0)
            throw new InvalidException(ERROR_SUM_OF_CUSTOMIZED_AGREED_AMOUNT + loanSettlementModifyRequest.getSettlementAmountAgreed());

        if (!validatePromiseDate(customizedSettlementRequestList))
            throw new InvalidException(ERROR_DATE_UNIQUE);

        List<LocalDate> promiseDateList = customizedSettlementRequestList.stream()
                .map(CustomizedSettlementRequest::getInstallmentDate)
                .collect(Collectors.toList());

        Boolean allDatesWithinRange = promiseDateList.stream()
                .allMatch(date -> date.isEqual(loanSettlementModifyRequest.getSettlementStartPeriod()) || date.isAfter(loanSettlementModifyRequest.getSettlementStartPeriod())
                        && (date.isEqual(loanSettlementModifyRequest.getSettlementEndPeriod()) || date.isBefore(loanSettlementModifyRequest.getSettlementEndPeriod())));

        if (Boolean.FALSE.equals(allDatesWithinRange))
            throw new InvalidException(ERROR_ALL_PROMISE_DATE_NOT_IN_RANGE);

        customizedSettlementHistoryRepository.save(new CustomizedSettlementHistory(existingCustomizedSettlement.getLoanSettlementId(), existingCustomizedSettlement.getId(), existingCustomizedSettlement.getFirstAgreedAmount(), existingCustomizedSettlement.getFirstPromisedDate(),
                existingCustomizedSettlement.getSecondAgreedAmount(), existingCustomizedSettlement.getSecondPromisedDate(),
                existingCustomizedSettlement.getThirdAgreedAmount(), existingCustomizedSettlement.getThirdPromisedDate(),
                existingCustomizedSettlement.getFourthAgreedAmount(), existingCustomizedSettlement.getFourthPromisedDate(),
                existingCustomizedSettlement.getFifthAgreedAmount(), existingCustomizedSettlement.getFifthPromisedDate(),
                existingCustomizedSettlement.getSixthAgreedAmount(), existingCustomizedSettlement.getSixthPromisedDate()));

        CustomizedSettlement customizedSettlement = new CustomizedSettlement();
        customizedSettlement.setId(existingCustomizedSettlement.getId());
        customizedSettlement.setLoanSettlementId(existingCustomizedSettlement.getLoanSettlementId());

        setCustomizedSettlement(customizedSettlement, customizedSettlementRequestList);
        return customizedSettlement;
    }

    protected InstallmentValidateResponse validateInstallmentRequest(InstallmentValidateRequest installmentValidateRequest) {
        logger.info("TaskRequestServiceUtils - Inside validateInstallmentRequest method");

        BigDecimal amount = new BigDecimal(installmentValidateRequest.getAmount().toString());
        long unitBetween;
        BigDecimal installmentAmount = BigDecimal.ZERO;

        if (installmentValidateRequest.getInstallmentType().equals(InstallmentType.DAILY))
            unitBetween = ChronoUnit.DAYS.between(installmentValidateRequest.getInstallmentStartPeriod().atStartOfDay(), installmentValidateRequest.getInstallmentEndPeriod().atStartOfDay().plusDays(1));
        else if (installmentValidateRequest.getInstallmentType().equals(InstallmentType.WEEKLY))
            unitBetween = ChronoUnit.WEEKS.between(installmentValidateRequest.getInstallmentStartPeriod(), installmentValidateRequest.getInstallmentEndPeriod().plusWeeks(1));
        else if (installmentValidateRequest.getInstallmentType().equals(InstallmentType.MONTHLY))
            unitBetween = ChronoUnit.MONTHS.between(installmentValidateRequest.getInstallmentStartPeriod(), installmentValidateRequest.getInstallmentEndPeriod().plusMonths(1));
        else
            throw new InvalidException(ERROR_INVALID_REQUEST);

        if (unitBetween != 0)
            installmentAmount = amount.divide(BigDecimal.valueOf(unitBetween), 2, RoundingMode.DOWN);

        return new InstallmentValidateResponse(unitBetween, installmentAmount);
    }

    public void saveTaskRequestHistory(TaskRequest taskRequest) {
        logger.info("TaskRequestServiceUtils - Inside saveTaskRequestHistory method");

        List<CommentsHistory> commentsHistoryList = null;
        if (taskRequest.getComments() != null && !taskRequest.getComments().isEmpty()) {
            commentsHistoryList = taskRequest.getComments().stream()
                    .map(comment -> new CommentsHistory(comment.getId(), comment.getComment()))
                    .collect(Collectors.toList());
        }

        List<AttachmentHistory> attachmentHistoryList = null;
        if (taskRequest.getAttachments() != null && !taskRequest.getAttachments().isEmpty()) {
            attachmentHistoryList = taskRequest.getAttachments().stream()
                    .map(attachment -> new AttachmentHistory(attachment.getId(), attachment.getFilePath(), attachment.getFilename()))
                    .collect(Collectors.toList());
        }

        taskRequestHistoryRepository.save(new TaskRequestHistory(taskRequest.getId(), taskRequest.getDelLoanId(), taskRequest.getApplicationNo(), taskRequest.getDelRequestNumber(), taskRequest.getRequestType(),
                taskRequest.getRequestSubType(), taskRequest.getDescription(),
                commentsHistoryList,
                attachmentHistoryList, taskRequest.getRequestStatus(), taskRequest.getApprovalStatus(), taskRequest.getSeverityType(), taskRequest.getRequestTitle(), taskRequest.getAssignedTo(),
                taskRequest.getApprovalStatusChangedBy(), taskRequest.getRequestStatusChangedBy(),taskRequest.getIsCancelRequest()));
    }


    protected List<SettlementDetails> getSchedule(LoanSettlement loanSettlement) {
        logger.info("TaskRequestServiceUtils - Inside getSchedule method");

        if (Boolean.TRUE.equals(loanSettlement.getIsDelLoan()) && (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Installment) || loanSettlement.getModeOfPayment().equals(ModeOfPayment.EMI)))
            return delLoanServiceUtils.getScheduleForDelLoans(loanSettlement);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(SETTLEMENT_OFFER_GENERATE_DATE_FORMAT);
        List<SettlementDetails> settlementDetailsList = new ArrayList<>();
        if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Installment)) {
            Long noOfInstallment = loanSettlement.getNoOfInstallment();
            LocalDate installmentDate = CommonUtils.getLocalDate(loanSettlement.getInstallmentStartDate());
            for (int i = 1; i <= noOfInstallment; i++) {
                settlementDetailsList.add(new SettlementDetails((long) i, loanSettlement.getInstallmentAmount(), installmentDate.format(formatter)));
                if (loanSettlement.getInstallmentType().equals(InstallmentType.DAILY))
                    installmentDate = installmentDate.plusDays(1);
                if (loanSettlement.getInstallmentType().equals(InstallmentType.WEEKLY))
                    installmentDate = installmentDate.plusWeeks(1);
                if (loanSettlement.getInstallmentType().equals(InstallmentType.MONTHLY))
                    installmentDate = installmentDate.plusMonths(1);
            }
        }
        if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Customized))
            settlementDetailsList = getScheduleForCustomized(loanSettlement.getId(), settlementDetailsList, formatter);

        return settlementDetailsList;
    }

    public LoanSettlementResponse getLoanSettlementDetails(LoanSettlement loanSettlement) {
        logger.info("TaskRequestServiceUtils - Inside getLoanSettlementDetails method");

        ILoanSettlementMapper loanSettlementMapper = portLoanDetailsRepository.findLoanSettlementByDelLoanId(loanSettlement.getDelUniqueId());

        LoanSettlementDTO loanSettlementDTO = loanSettlement.getLoanSettlementDTO();

        Optional<CustomizedSettlement> optionalCustomizedSettlement = customizedSettlementRepository.findByLoanSettlementId(loanSettlement.getId());
        optionalCustomizedSettlement.ifPresent(customizedSettlement -> loanSettlementDTO.setCustomizedSettlementDTO(customizedSettlement.getCustomizedSettlementDTO()));

        loanSettlementDTO.setInstallmentSchedules(getSchedule(loanSettlement));

        return new LoanSettlementResponse(loanSettlementMapper.getLoanStatus(), loanSettlementMapper.getLoanSubStatus(), loanSettlementMapper.getDelLoanId(),
                loanSettlementMapper.getLenderId(), loanSettlementMapper.getPortfolioName(), loanSettlementMapper.getPortfolioNumber(),
                loanSettlementMapper.getEmailId(), loanSettlementMapper.getBorrowersName(), loanSettlementMapper.getInitialLoanAmount(),
                loanSettlementMapper.getAmountOutstandingOnDate(), loanSettlementMapper.getLoanInterest(), loanSettlementMapper.getCurrentPhoneNumber(), loanSettlementDTO, loanSettlementMapper.getPrincipalOutstanding(), loanSettlementMapper.getIntermediaryCode()
        );
    }

    protected PortfolioDetailsResponse fetchPortDetailsByDelRequestNumber(String delRequestNumber) {
        logger.info("TaskRequestServiceUtils - Inside fetchPortDetailsByDelRequestNumber method");

        PortfolioApproval portfolioApproval = portfolioApprovalRepository.findByDelRequestNumber(delRequestNumber);

        PortfolioDetails portfolioDetails = portfolioDetailsRepository.findById(portfolioApproval.getPortfolioDetailsId())
                .orElseThrow(()->new InvalidException(ERROR_PORTFOLIO_NOT_FOUND));
        Optional <PortJobDetails> optionalPortJobDetails = Optional.ofNullable(portJobDetailsRepository.findByPortfolioDetailsId(portfolioApproval.getPortfolioDetailsId()));
        if(optionalPortJobDetails.isEmpty())
            throw new NotFoundException(ERROR_PORT_JOB_DETAILS_NOT_FOUND);
        Optional<MasterPortfolio> optionalMasterPortfolio = masterPortfolioRepository.findById(portfolioDetails.getMasterPortfolioId());
        if(optionalMasterPortfolio.isEmpty())
            throw new NotFoundException(ERROR_MASTER_PORTFOLIO_NOT_FOUND);

        return new PortfolioDetailsResponse(portfolioDetails.getId(), portfolioDetails.getPortfolioName(),
                portfolioDetails.getPortfolioNumber(), portfolioDetails.getCreationDate(), portfolioDetails.getExecutionDate(),
                portfolioDetails.getVersion(), portfolioDetails.getIsActive(), portJobDetailsRepository.findByPortfolioDetailsId(portfolioApproval.getPortfolioDetailsId()).getId(),
                portfolioApprovalRepository.findByPortfolioDetailsId(portfolioApproval.getPortfolioDetailsId()).getId(), portfolioDetails.getNoOfSuccessAccounts(), portfolioDetails.getUploadType(),
                optionalPortJobDetails.get().getNoOfErrorAccounts(), optionalPortJobDetails.get().getNoOfDuplicateAccounts(), optionalMasterPortfolio.get().getIntermediaryCode()
        );
    }

    protected UserProfileRequestResponse fetchUserProfileRequestByDelRequestNumber(String delRequestNumber) {
        logger.info("TaskRequestServiceUtils - Inside fetchUserProfileRequestByDelRequestNumber method");

        UserProfileRequest userProfileRequest = userProfileRequestRepository.findByDelRequestNumber(delRequestNumber)
                .orElseThrow(()->new NotFoundException(ERROR_USER_PROFILE_REQUEST_NOT_FOUND));

        User user = userRepository.findById(userProfileRequest.getUserId())
                .orElseThrow(()->new NotFoundException(ERROR_USER_NOT_FOUND));

        return new UserProfileRequestResponse(userProfileRequest.getUserId(), userProfileRequest.getMobileNumber(), userProfileRequest.getLocation(), userProfileRequest.getDelRequestNumber(), userProfileRequest.getReason(), user.getFirstname(), user.getLastname(), CommonUtils.getRoleByUserId(userProfileRequest.getUserId()), user.getUsername());
    }

    protected PaymentDirectTransferRequestDTO fetchPaymentDirectTransferRequestByDelRequestNumber(String delRequestNumber) {
        logger.info("TaskRequestServiceUtils - Inside fetchPaymentDirectTransferRequestByDelRequestNumber method");

        PaymentDirectTransferRequest paymentDirectTransferRequest = paymentDirectTransferRequestRepository.findByDelRequestNumber(delRequestNumber)
                .orElseThrow(()->new NotFoundException(ERROR_PAYMENT_DIRECT_TRANSFER_REQUEST_NOT_FOUND));

        return paymentDirectTransferRequest.getPaymentDirectTransferRequestDTO();
    }

    protected UserDetailsResponse getUserDetail(String delLoanId) {
        logger.info("TaskRequestServiceUtils - Inside getUserDetails method");

        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId).
                orElseThrow(() -> new NotFoundException(ERROR_DETAILS_NOT_FOUND));

        PortLoanDetailsInfo portLoanDetailsInfo = portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId());
        String phoneNumber = portLoanDetailsInfo.getCurrentPhoneNumber();
        String emailId = portLoanDetailsInfo.getEmailId();
        if (phoneNumber == null)
            throw new NotFoundException(PHONE_NUMBER_NOT_FOUND);

        if (emailId == null)
            throw new NotFoundException(EMAIL_ID_NOT_FOUND);

        return new UserDetailsResponse(delLoanId, portLoanDetailsInfo.getBorrowersName(), portLoanDetails.getLenderId(), portLoanDetailsInfo.getCurrentPhoneNumber(), portLoanDetailsInfo.getEmailId());
    }


    protected SendLoanDetailsResponse sendNoc(TaskRequest taskRequest, TokenResponse tokenResponse) throws MessagingException {
        logger.info("TaskRequestServiceUtils - Inside sendNoc method");

        if (taskRequest.getRequestStatus().equals(RequestStatusType.CLOSED))
            throw new InvalidException(ERROR_REQUEST_STATUS_IS_CLOSED);
        if (!taskRequest.getApprovalStatus().equals(ApprovalStatus.APPROVED))
            throw new InvalidException(ERROR_REQUEST_IS_NOT_APPROVED);

        PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(taskRequest.getDelLoanId())
                .orElseThrow(() -> new NotFoundException(ERROR_DEL_LOAN_ID_NOT_FOUND));

        PortLoanDetailsInfo portLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()))
                .orElseThrow(() -> new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND));

        if (portLoanDetailsInfo.getNocSent())
            throw new InvalidException(ERROR_NOC_DOCUMENT_ALREADY_SENT);

        String email = sendMail(portLoanDetailsInfo, taskRequest);

        String body = ACTIVITY_COMMENT_SEND_LOAN_DOCUMENTS;
        String activityCommentSendSettlementOffer = body.replace(DELL_LOAN_ID, taskRequest.getDelLoanId()).replace(EMAILL, email);
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_SEND_LOAN_DOCUMENTS_OFFER, activityCommentSendSettlementOffer, taskRequest.getDelLoanId(), tokenResponse));

        return new SendLoanDetailsResponse(taskRequest.getDelRequestNumber(), email);
    }

    @Scheduled(cron = "0 0 6 * * ?")
    public void sendNocThroughScheduler() throws MessagingException {
        List<TaskRequest> taskRequestList = taskRequestRepository.findAllByRequestType(RequestType.NOC_REQUEST);
        for (TaskRequest taskRequest : taskRequestList) {
            if (taskRequest.getApprovalStatus().equals(ApprovalStatus.APPROVED) &&
                    !taskRequest.getRequestStatus().equals(RequestStatusType.CLOSED)) {
                Date createDate = taskRequest.getCreationDate();
                long dayDifference = ChronoUnit.DAYS.between(createDate.toInstant(), Instant.now());
                if (dayDifference == 3) {
                    PortLoanDetails portLoanDetails = portLoanDetailsRepository.findByDelLoanId(taskRequest.getDelLoanId())
                            .orElseThrow(() -> new NotFoundException(ERROR_DEL_LOAN_ID_NOT_FOUND));

                    PortLoanDetailsInfo portLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()))
                            .orElseThrow(() -> new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND));

                    if (portLoanDetailsInfo.getNocSent())
                        throw new InvalidException(ERROR_NOC_DOCUMENT_ALREADY_SENT);

                    sendMail(portLoanDetailsInfo, taskRequest);
                }
            }
        }
        logger.info("email sent successfully through scheduler");
    }

    public String sendMail(PortLoanDetailsInfo portLoanDetailsInfo, TaskRequest taskRequest) throws MessagingException {
        String nocDocumentPath = documentPath.getLoanDocs();
        String email;
        if (Files.exists(Paths.get(nocDocumentPath))) {
            if (portLoanDetailsInfo.getNocFilePath() != null && new File(portLoanDetailsInfo.getNocFilePath()).exists()) {
                UserDetailsResponse userDetails = getUserDetail(taskRequest.getDelLoanId());
                if (userDetails.getBorrowerName() == null) throw new NotFoundException(ERROR_BORROWER_NAME_NOT_FOUND);
                email = userDetails.getEmail();
                Optional<NotificationTemplate> optionalNotificationTemplate = notificationTemplateRepository.findByNameAndType("NOC", NotificationType.EMAIL);
                NotificationTemplate notificationTemplate = optionalNotificationTemplate.get();
                String mailBody = notificationTemplate.getContent();

                mailBody = mailBody.replace(NAME, userDetails.getBorrowerName()).replace(DEL_LOAN_ID, taskRequest.getDelLoanId());
                String attachmentPath = portLoanDetailsInfo.getNocFilePath();
                MailUtils.send(email, MAIL_SUBJECT_NOC_SENT_EMAIL_ID, mailBody, attachmentPath);

                portLoanDetailsInfo.setNocSent(Boolean.TRUE);
                portLoanDetailsInfo.setNocSentDate(new Date());
                portLoanDetailsInfoRepository.save(portLoanDetailsInfo);

                taskRequest.setRequestStatus(RequestStatusType.CLOSED);
                taskRequestRepository.save(taskRequest);

            } else {
                throw new AlreadyExistsException(NOC_DOCUMENT_NOT_PRESENT);
            }
        } else {
            throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);
        }
        return email;
    }

    public SendLoanDetailsResponse sendSettlementOffer(TaskRequest taskRequest, TokenResponse tokenResponse) throws IOException, MessagingException {
        logger.info("TaskRequestServiceUtils - Inside sendSettlementOffer method");

        if (taskRequest.getRequestStatus().equals(RequestStatusType.CLOSED))
            throw new InvalidException(ERROR_REQUEST_STATUS_IS_CLOSED);

        if (!taskRequest.getApprovalStatus().equals(ApprovalStatus.APPROVED))
            throw new InvalidException(ERROR_REQUEST_IS_NOT_APPROVED);

        String settlementOfferDocumentPath = documentPath.getLoanDocs();
        if (!Files.exists(Paths.get(settlementOfferDocumentPath)))
            throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

        Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(taskRequest.getDelLoanId());
        if (optionalPortLoanDetails.isEmpty())
            throw new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND);
        PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();

        if (!portLoanDetails.getLoanStatus().equals(LoanStatus.OPEN))
            throw new InvalidException(ERROR_LOAN_STATUS_NOT_OPEN);

        PortLoanDetailsInfo portLoanDetailsInfo = portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId());

        if (portLoanDetailsInfo.getLoanSettlementFilePath() != null && new File(portLoanDetailsInfo.getLoanSettlementFilePath()).exists())
            throw new AlreadyExistsException(SETTLEMENT_OFFER_DOCUMENT_ALREADY_EXIST);

        Optional<LoanSettlement> optionalLoanSettlement = loanSettlementRepository.findByTaskRequestId(taskRequest.getId());
        if (optionalLoanSettlement.isEmpty())
            throw new NotFoundException(ERROR_LOAN_SETTLEMENT_NOT_FOUND);

        updateSettlementOfferHtmlContent(optionalLoanSettlement.get(), portLoanDetails, portLoanDetailsInfo, settlementOfferDocumentPath);

        sendSettlementOfferOnEmail(portLoanDetailsInfo, taskRequest.getDelLoanId());

        saveTaskRequestHistory(taskRequest);
        taskRequest.setRequestStatus(RequestStatusType.CLOSED);
        taskRequestRepository.save(taskRequest);

        if (taskRequest.getRequestType().equals(RequestType.SETTLEMENT_REQUEST) && taskRequest.getApprovalStatus().equals(ApprovalStatus.APPROVED) && taskRequest.getRequestStatus().equals(RequestStatusType.CLOSED))
            savePaymentScheduleDetails(optionalLoanSettlement.get());

        String activityCommentSendSettlementOffer = ACTIVITY_COMMENT_SEND_LOAN_DOCUMENTS.replace(DELL_LOAN_ID, taskRequest.getDelLoanId()).replace(EMAILL, portLoanDetailsInfo.getEmailId());
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_SEND_LOAN_DOCUMENTS_OFFER, activityCommentSendSettlementOffer, taskRequest.getDelLoanId(), tokenResponse));
        return new SendLoanDetailsResponse(taskRequest.getDelRequestNumber(), portLoanDetailsInfo.getEmailId());
    }

    protected TaskRequestDTO accountClosureOrSettlementRequestChange(TaskRequest taskRequest, ApprovalStatus approvalStatus, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside accountClosureOrSettlementRequestChange method");

        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
        String tokenUserRole = tokenResponse.getAuthority();
        Long adminUserId = CommonUtils.getParentUserId(taskRequest.getAssignedTo());
        Optional<User> optionalUser = userRepository.findById(adminUserId);
        if (optionalUser.isEmpty())
            throw new NotFoundException(ERROR_USER_NOT_FOUND);
        if (tokenUserRole.equals(RoleType.SuperAdmin.name()) && approvalStatus.equals(ApprovalStatus.APPROVED)) {
            return changeLoanStatus(taskRequest, approvalStatus, tokenResponse);
        } else if ((tokenUserRole.equals(RoleType.AdminOps.name()) || tokenUserRole.equals(RoleType.AdminData.name())) && approvalStatus.equals(ApprovalStatus.APPROVED)) {
            if (tokenUserRole.equals(RoleType.AdminOps.name())) {
                if (userIdSet.contains(taskRequest.getAssignedTo()))
                    return changeLoanStatus(taskRequest, approvalStatus, tokenResponse);
                else
                    throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
            } else if (tokenUserRole.equals(RoleType.AdminData.name()) && Objects.equals(tokenResponse.getUserId(), taskRequest.getAlternateAdminId()))
                return changeLoanStatus(taskRequest, approvalStatus, tokenResponse);
            else
                throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
        } else if (!taskRequest.getRequestType().equals(RequestType.ACCOUNT_SUPPRESSED_REQUEST) && tokenUserRole.equals(RoleType.SuperAdmin.name()) && approvalStatus.equals(ApprovalStatus.REJECTED)) {
            return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
        } else if (!taskRequest.getRequestType().equals(RequestType.ACCOUNT_SUPPRESSED_REQUEST) && (tokenUserRole.equals(RoleType.TeamLeadOps.name()) || tokenUserRole.equals(RoleType.AdminOps.name()) || tokenUserRole.equals(RoleType.AdminData.name())) && approvalStatus.equals(ApprovalStatus.REJECTED)) {
            if (tokenUserRole.equals(RoleType.AdminOps.name()) || tokenUserRole.equals(RoleType.TeamLeadOps.name())) {
                if (userIdSet.contains(taskRequest.getAssignedTo()))
                    return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
                else
                    throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
            } else if (tokenUserRole.equals(RoleType.AdminData.name()) && Objects.equals(tokenResponse.getUserId(), taskRequest.getAlternateAdminId())) {
                return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
            } else
                throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
        } else
            throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
    }

    protected TaskRequestDTO accountSuppressionRequestChange(TaskRequest taskRequest, ApprovalStatus approvalStatus, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside accountSuppressionRequestChange method");
        String tokenUserRole = tokenResponse.getAuthority();
        if (taskRequest.getRequestType().equals(RequestType.ACCOUNT_SUPPRESSED_REQUEST) && approvalStatus.equals(ApprovalStatus.APPROVED) && ((tokenUserRole.equals(RoleType.AdminData.name()) && taskRequest.getAssignedTo().equals(tokenResponse.getUserId())) || tokenUserRole.equals(RoleType.SuperAdmin.name())))
            return changeToSuppressedAccount(taskRequest, approvalStatus, tokenResponse);
        else if (taskRequest.getRequestType().equals(RequestType.ACCOUNT_SUPPRESSED_REQUEST) && approvalStatus.equals(ApprovalStatus.REJECTED) && ((tokenUserRole.equals(RoleType.AdminData.name()) && taskRequest.getAssignedTo().equals(tokenResponse.getUserId())) || tokenUserRole.equals(RoleType.SuperAdmin.name())))
            return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
        else
            throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
    }

    protected TaskRequestDTO changeToSuppressedAccount(TaskRequest taskRequest, ApprovalStatus approvalStatus, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside accountSuppressionRequestChange method");
        Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(taskRequest.getDelLoanId());
        if (optionalPortLoanDetails.isEmpty())
            throw new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND);
        PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();
        Optional<PortLoanDetailsInfo> optionalPortLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()));
        if (optionalPortLoanDetailsInfo.isEmpty())
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND);
        PortLoanDetailsInfo portLoanDetailsInfo = optionalPortLoanDetailsInfo.get();
        portLoanDetailsInfo.setIsSuppressed(Boolean.TRUE);
        portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
        return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
    }

    protected TaskRequestDTO changeLoanStatus(TaskRequest taskRequest, ApprovalStatus approvalStatus, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside changeLoanStatus method");
        Optional<RequestedLoanStatus> optionalRequestedLoanStatus = requestedLoanStatusRepository.findByTaskRequestIdAndDelLoanId(taskRequest.getId(), taskRequest.getDelLoanId());
        if (optionalRequestedLoanStatus.isEmpty())
            throw new NotFoundException(ERROR_REQUESTED_LOAN_STATUS_NOT_FOUND);
        RequestedLoanStatus requestedLoanStatus = optionalRequestedLoanStatus.get();
        Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(taskRequest.getDelLoanId());
        if (optionalPortLoanDetails.isEmpty())
            throw new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND);
        PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();
        Optional<PortLoanDetailsInfo> optionalPortLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()));
        if (optionalPortLoanDetailsInfo.isEmpty())
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND);
        PortLoanDetailsInfo portLoanDetailsInfo = optionalPortLoanDetailsInfo.get();
        insertIntoPortLoanHistory(portLoanDetails, portLoanDetailsInfo);
        portLoanDetails.setLoanStatus(requestedLoanStatus.getLoanStatus());
        portLoanDetails.setLoanSubStatus(requestedLoanStatus.getLoanSubStatus());
        portLoanDetailsRepository.save(portLoanDetails);
        if(requestedLoanStatus.getLoanStatus() == LoanStatus.CLOSED || requestedLoanStatus.getLoanStatus() == LoanStatus.SETTLED) {
            portLoanDetailsInfo.setAccountClosedSettledDate(new Date());
            portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
        }
        return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
    }

    public PortLoanDetailsDTO fetchLoanByDelLoanId(String delLoanId) {
        logger.info("TaskRequestServiceUtils - Inside fetchLoanByDelLoanId method");
        Optional<PortLoanDetails> portLoanDetails = portLoanDetailsRepository.findByDelLoanId(delLoanId);
        if (portLoanDetails.isEmpty()) {
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND);
        } else {
            Optional<PortLoanDetailsInfo> optionalPortLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.get().getId()));
            if (optionalPortLoanDetailsInfo.isEmpty()) {
                throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND);
            }
            Optional<PortLoanEscalation> optionalPortLoanEscalation = portLoanEscalationRepository.findByDelLoanId(portLoanDetails.get().getDelLoanId());
            if (optionalPortLoanEscalation.isEmpty()) {
                throw new NotFoundException(ERROR_ESCALATION_LOAN_NOT_FOUND);
            }
            PortLoanDetailsDTO portLoanDetailsDTO = portLoanDetails.get().getPortLoanDetailsDTO();
            optionalPortLoanDetailsInfo.get().setDpd(loanService.getDpdForLoan(delLoanId).getDpd());
            portLoanDetailsDTO.setPortLoanDetailsInfoDTO(optionalPortLoanDetailsInfo.get().getPortLoanDetailsInfoDTO());
            portLoanDetailsDTO.setPortLoanEscalationDTO(optionalPortLoanEscalation.get().getPortLoanEscalationDTO());
            return portLoanDetailsDTO;
        }
    }

    public void insertIntoPortLoanHistory(PortLoanDetails portLoanDetails, PortLoanDetailsInfo portLoanDetailsInfo) {
        logger.info("TaskRequestServiceUtils - Inside insertIntoPortLoanHistory method");

        Long loanVersion = loanServiceUtils.createLoanVersion(portLoanDetails.getDelLoanId());

        PortLoanDetailsHistory portLoanDetailsHistory = new PortLoanDetailsHistory(portLoanDetails.getUserId(), portLoanDetails.getPortfolioDetailsId(), portLoanDetails.getDelLoanId(),
                portLoanDetails.getLenderCode(), portLoanDetails.getIntermediaryCode(), portLoanDetails.getESeqNo(),
                portLoanDetails.getAssignedStatus(), portLoanDetails.getLoanStatus(), portLoanDetails.getLoanSubStatus(), portLoanDetails.getPortfolioVersion(), portLoanDetails.getPortfolioName(),
                portLoanDetails.getPortfolioNumber(), loanVersion, portLoanDetails.getPortJobDetailsId(), portLoanDetails.getAmountCollected(), portLoanDetails.getDelId(), portLoanDetails.getLenderId(),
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

    protected TaskRequestDTO nocRequestChange(TaskRequest taskRequest, ApprovalStatus approvalStatus, TokenResponse tokenResponse) throws IOException {
        logger.info("TaskRequestServiceUtils - Inside nocRequestChange method");

        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
        String tokenUserRole = tokenResponse.getAuthority();
        Long adminUserId = CommonUtils.getParentUserId(taskRequest.getAssignedTo());
        Optional<User> optionalUser = userRepository.findById(adminUserId);
        if (optionalUser.isEmpty())
            throw new NotFoundException(ERROR_USER_NOT_FOUND);

        Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(taskRequest.getDelLoanId());
        if (optionalPortLoanDetails.isEmpty())
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND);

        Optional<PortLoanDetailsInfo> optionalPortLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(optionalPortLoanDetails.get().getId()));
        if (optionalPortLoanDetailsInfo.isEmpty())
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND);

        if (tokenUserRole.equals(RoleType.SuperAdmin.name()) && approvalStatus.equals(ApprovalStatus.APPROVED)) {
            if (!Files.exists(Paths.get(documentPath.getLoanDocs())))
                throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);

            if (optionalPortLoanDetailsInfo.get().getNocFilePath() != null && new File(optionalPortLoanDetailsInfo.get().getNocFilePath()).exists()) {
                return updateTaskRequest(taskRequest.getId(), RequestStatusType.PENDING, approvalStatus, tokenResponse);
            } else {
                generateNocDocument(taskRequest.getDelRequestNumber(), tokenResponse);
                return updateTaskRequest(taskRequest.getId(), RequestStatusType.PENDING, approvalStatus, tokenResponse);
            }
        } else if ((tokenUserRole.equals(RoleType.AdminOps.name()) || tokenUserRole.equals(RoleType.AdminData.name())) && approvalStatus.equals(ApprovalStatus.APPROVED)) {
            if (tokenUserRole.equals(RoleType.AdminOps.name())) {
                if (userIdSet.contains(taskRequest.getAssignedTo())) {
                    if (!Files.exists(Paths.get(documentPath.getLoanDocs())))
                        throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);
                    if (optionalPortLoanDetailsInfo.get().getNocFilePath() != null && new File(optionalPortLoanDetailsInfo.get().getNocFilePath()).exists())
                        return updateTaskRequest(taskRequest.getId(), RequestStatusType.PENDING, approvalStatus, tokenResponse);
                    else {
                        generateNocDocument(taskRequest.getDelRequestNumber(), tokenResponse);
                        return updateTaskRequest(taskRequest.getId(), RequestStatusType.PENDING, approvalStatus, tokenResponse);
                    }
                } else
                    throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
            } else if (tokenUserRole.equals(RoleType.AdminData.name()) && tokenResponse.getUserId() == taskRequest.getAlternateAdminId()) {
                if (!Files.exists(Paths.get(documentPath.getLoanDocs())))
                    throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);
                if (optionalPortLoanDetailsInfo.get().getNocFilePath() != null && new File(optionalPortLoanDetailsInfo.get().getNocFilePath()).exists())
                    return updateTaskRequest(taskRequest.getId(), RequestStatusType.PENDING, approvalStatus, tokenResponse);
                else {
                    generateNocDocument(taskRequest.getDelRequestNumber(), tokenResponse);
                    return updateTaskRequest(taskRequest.getId(), RequestStatusType.PENDING, approvalStatus, tokenResponse);
                }
            } else
                throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
        } else {
            boolean checkApprovalStatus = approvalStatus.equals(ApprovalStatus.REJECTED) || approvalStatus.equals(ApprovalStatus.SEND_BACK);
            if (tokenUserRole.equals(RoleType.SuperAdmin.name()) && checkApprovalStatus) {
                RequestStatusType requestStatusType = getRequestStatusForChange(approvalStatus, taskRequest.getRequestType());
                if(approvalStatus.equals(ApprovalStatus.REJECTED))
                    deleteNocIfRequestRejected(optionalPortLoanDetails.get(),optionalPortLoanDetailsInfo.get());
                return updateTaskRequest(taskRequest.getId(), requestStatusType, approvalStatus, tokenResponse);
            } else if ((tokenUserRole.equals(RoleType.TeamLeadOps.name()) || tokenUserRole.equals(RoleType.AdminOps.name()) || tokenUserRole.equals(RoleType.AdminData.name())) && checkApprovalStatus) {
                if (tokenUserRole.equals(RoleType.AdminOps.name()) || tokenUserRole.equals(RoleType.TeamLeadOps.name())) {
                    if (userIdSet.contains(taskRequest.getAssignedTo())) {
                        RequestStatusType requestStatusType = getRequestStatusForChange(approvalStatus, taskRequest.getRequestType());
                        if(approvalStatus.equals(ApprovalStatus.REJECTED))
                            deleteNocIfRequestRejected(optionalPortLoanDetails.get(),optionalPortLoanDetailsInfo.get());
                        return updateTaskRequest(taskRequest.getId(), requestStatusType, approvalStatus, tokenResponse);
                    } else
                        throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
                } else if (tokenUserRole.equals(RoleType.AdminData.name()) && tokenResponse.getUserId() == taskRequest.getAlternateAdminId()) {
                    RequestStatusType requestStatusType = getRequestStatusForChange(approvalStatus, taskRequest.getRequestType());
                    return updateTaskRequest(taskRequest.getId(), requestStatusType, approvalStatus, tokenResponse);
                } else
                    throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
            } else
                throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
        }
    }

    protected void generateNocDocument(String delRequestNumber, TokenResponse tokenResponse) throws IOException {
        logger.info("TaskRequestServiceUtils - Inside generateNocDocument method");

        Optional<TaskRequest> optionalTaskRequest = taskRequestRepository.findByDelRequestNumber(delRequestNumber);
        if (optionalTaskRequest.isPresent()) {
            TaskRequest taskRequest = optionalTaskRequest.get();
            Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(taskRequest.getDelLoanId());
            if (optionalPortLoanDetails.isEmpty())
                throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND);

            Optional<PortLoanDetailsInfo> optionalPortLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(optionalPortLoanDetails.get().getId()));
            if (optionalPortLoanDetailsInfo.isEmpty())
                throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND);

            String nocDocumentPath = documentPath.getLoanDocs();
            if (Files.exists(Paths.get(nocDocumentPath))) {
                if (optionalPortLoanDetailsInfo.get().getNocFilePath() != null && new File(optionalPortLoanDetailsInfo.get().getNocFilePath()).exists()) {
                    throw new AlreadyExistsException(NOC_DOCUMENT_ALREADY_EXIST);
                } else {
                    updateHtmlContent(nocDocumentPath, taskRequest.getDelLoanId());
                    producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_GENERATE_NOC, ACTIVITY_COMMENT_GENERATE_NOC, taskRequest.getDelLoanId(), tokenResponse));
                }
            } else {
                throw new NotFoundException(ERROR_FOLDER_PATH_NOT_FOUND);
            }
        } else {
            throw new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND);
        }
    }

    protected TemplateDownloadResponse previewNocDocument(String nocDocumentPath) throws IOException {
        logger.info("TaskRequestServiceUtils - Inside previewNocDocument method");

        byte[] fileByte = Files.readAllBytes(Paths.get(nocDocumentPath));
        String[] parts = nocDocumentPath.split("/");
        String filename = parts[parts.length - 1];
        return new TemplateDownloadResponse(filename, fileByte);
    }

    protected AccountClosureOrSettlementDetailsResponse getAccountClosureOrSettlementDetails(TaskRequest taskRequest) {
        logger.info("TaskRequestServiceUtils - Inside getAccountClosureOrSettlementDetails method");

        Optional<RequestedLoanStatus> optionalRequestedLoanStatus = requestedLoanStatusRepository.findByTaskRequestIdAndDelLoanId(taskRequest.getId(), taskRequest.getDelLoanId());
        if (optionalRequestedLoanStatus.isEmpty())
            throw new NotFoundException(ERROR_REQUESTED_LOAN_STATUS_NOT_FOUND);
        RequestedLoanStatus requestedLoanStatus = optionalRequestedLoanStatus.get();
        return new AccountClosureOrSettlementDetailsResponse(requestedLoanStatus.getLoanStatus(), requestedLoanStatus.getLoanSubStatus());
    }

    protected ClosedRequestResponse closeRequest(TaskRequest taskRequest, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside closeRequest method");

        saveTaskRequestHistory(taskRequest);
        taskRequest.setRequestStatus(RequestStatusType.CLOSED);
        taskRequest.setRequestStatusChangedBy(tokenResponse.getUserId());
        taskRequestRepository.save(taskRequest);
        producer.addActivityTracker(new ActivityTrackerDTO(ActivityName.Task_Request_Details.name(), ACTIVITY_COMMENT_CLOSED_REQUEST, tokenResponse, taskRequest.getDelRequestNumber()));
        producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(), taskRequest.getAssignedTo(), tokenResponse.getUsername(), CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()), NotificationCategory.CHANGE_TASK_REQUEST_STATUS_NOTIFICATION));

        return new ClosedRequestResponse(taskRequest.getDelRequestNumber());
    }

    protected TaskRequestDTO changePaymentDirectTransferRequest(TaskRequest taskRequest, ApprovalStatus approvalStatus, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside changePaymentDirectTransferRequest method");
        String tokenUserRole = tokenResponse.getAuthority();
        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
        Long adminUserId = CommonUtils.getParentUserId(taskRequest.getAssignedTo());
        Optional<User> optionalUser = userRepository.findById(adminUserId);
        if (optionalUser.isEmpty())
            throw new NotFoundException(ERROR_USER_NOT_FOUND);

        if (tokenUserRole.equals(RoleType.SuperAdmin.name()) || tokenUserRole.equals(RoleType.AdminOps.name()) || (tokenUserRole.equals(RoleType.AdminFinance.name()) && tokenResponse.getUserId() == taskRequest.getAlternateAdminId())) {
            if (tokenUserRole.equals(RoleType.AdminFinance.name()) || userIdSet.contains(taskRequest.getAssignedTo())) {
                Optional<PaymentDirectTransferRequest> paymentDirectTransferRequestOptional = paymentDirectTransferRequestRepository.findByDelRequestNumber(taskRequest.getDelRequestNumber());
                if (paymentDirectTransferRequestOptional.isEmpty())
                    throw new NotFoundException(ERROR_PAYMENT_DIRECT_TRANSFER_REQUEST_NOT_FOUND);
                PaymentDirectTransferRequest paymentDirectTransferRequest = paymentDirectTransferRequestOptional.get();
                if (approvalStatus.equals(ApprovalStatus.APPROVED)) {
                    approvePaymentDirectTransferRequest(paymentDirectTransferRequest, tokenResponse);
                }
                return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
            } else
                throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
        } else
            throw new InvalidException(ERROR_NOT_ALLOWED_TO_APPROVE_DIRECT_TRANSFER);
    }

    protected void approvePaymentDirectTransferRequest(PaymentDirectTransferRequest paymentDirectTransferRequest, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside approvePaymentDirectTransferRequest method");
        PaymentDirectTransfer paymentDirectTransfer = new PaymentDirectTransfer();
        paymentDirectTransfer.setUserId(tokenResponse.getUserId());
        paymentDirectTransfer.setValueDate(paymentDirectTransferRequest.getPaymentDate());
        paymentDirectTransfer.setChequeOrReferenceNumber(paymentDirectTransferRequest.getChequeOrReferenceNumber());
        paymentDirectTransfer.setDepositAmount(paymentDirectTransferRequest.getDepositAmount());
        paymentDirectTransfer.setOriginalLender(paymentDirectTransferRequest.getOriginalLender());
        paymentDirectTransfer.setLenderId(paymentDirectTransferRequest.getLenderId());
        paymentDirectTransferRepository.save(paymentDirectTransfer);

        if (Boolean.TRUE.equals(paymentAccountStatementRepository.existsByChequeOrReferenceNumberAndDepositAmountAndValueDateAndIsReconcile(paymentDirectTransferRequest.getChequeOrReferenceNumber(),paymentDirectTransferRequest.getDepositAmount(),paymentDirectTransferRequest.getPaymentDate(),Boolean.FALSE))) {
            reconcileDailyTransferRequest(paymentDirectTransfer,paymentDirectTransferRequest);
            reportsServiceUtils.updateDataInPaymentScheduleDetails();
        } else
            throw new InvalidException(ERROR_INVALID_UTR_NUMBER + paymentDirectTransferRequest.getChequeOrReferenceNumber());
    }


    protected synchronized void reconcileDailyTransferRequest(PaymentDirectTransfer paymentDirectTransfer,PaymentDirectTransferRequest paymentDirectTransferRequest){
        logger.info("TaskRequestServiceUtils - Inside reconcileDailyTransferRequest method");
        TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(paymentDirectTransferRequest.getDelRequestNumber())
                .orElseThrow(()->new NotFoundException(ERROR_TASK_REQUEST_NOT_FOUND));
       Optional<PortLoanDetails> portLoanDetails = portLoanDetailsRepository.findByLenderIdAndPortfolioNameAndLoanStatusIsOpen(paymentDirectTransfer.getLenderId(), paymentDirectTransfer.getOriginalLender());
       if (portLoanDetails.isEmpty())
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_NOT_FOUND);
        List<LoanAttachment> loanAttachmentList = new ArrayList<>(taskRequest.getLoanAttachments());
        List<PaymentRequest> paymentRequestList = new ArrayList<>();
        paymentRequestList.add(new PaymentRequest(paymentDirectTransferRequest.getOriginalLender(),paymentDirectTransferRequest.getLenderId(),paymentDirectTransferRequest.getDepositAmount(),paymentDirectTransferRequest.getChequeOrReferenceNumber(),paymentDirectTransferRequest.getPaymentDate(),(long) TemplateType.PAYMENT_DIRECT_TRANSFER.value(),null,PaymentType.DIRECT_TRANSFER,loanAttachmentList));
        Map<String, BigDecimal>  utrAmountMap = new HashMap<>();
        utrAmountMap.put(paymentDirectTransferRequest.getChequeOrReferenceNumber(),paymentDirectTransferRequest.getDepositAmount());
       if(paymentServiceUtils.reconcilePayment(paymentRequestList,utrAmountMap,PaymentStatus.PAYMENT_DIRECT_TRANSFER_MATCH)){
           paymentDirectTransferRequest.setMatchFound(Boolean.FALSE);
           paymentDirectTransfer.setIsReconciled(true);
           paymentDirectTransferRepository.save(paymentDirectTransfer);
       }
    }

    protected TaskRequestDTO forgotPasswordRequestChange(TaskRequest taskRequest, ApprovalStatus approvalStatus, TokenResponse tokenResponse) throws MessagingException {
        logger.info("TaskRequestServiceUtils - Inside forgetPasswordRequestChange method");

        User user = userRepository.findById(Long.valueOf(taskRequest.getCreatedBy()))
                .orElseThrow(()->new NotFoundException(ERROR_USER_NOT_FOUND));

        String tokenUserRole = tokenResponse.getAuthority();
        if ((tokenUserRole.equals(RoleType.SuperAdmin.name()) || tokenUserRole.equals(RoleType.AdminTech.name())) && approvalStatus == ApprovalStatus.APPROVED) {
            String password = userService.generatePassword().getPassword();
            user.setPassword(CommonUtils.encodePassword(password));
            userRepository.save(user);
            userServiceUtils.sendUsernameAndPasswordOnMail(user.getFirstname(), user.getUsername(), password, user.getEmail());
            return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
        } else if ((tokenUserRole.equals(RoleType.SuperAdmin.name()) || tokenUserRole.equals(RoleType.AdminTech.name())) && approvalStatus == ApprovalStatus.REJECTED) {
            return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
        } else
            throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
    }

    protected ForgetPasswordDetailsResponse getForgetPasswordDetailsResponse(TaskRequest taskRequest) {
        logger.info("TaskRequestServiceUtils - Inside getForgetPasswordDetailsResponse method");
        User user = userRepository.findById(Long.valueOf(taskRequest.getCreatedBy()))
                .orElseThrow(()->new NotFoundException(ERROR_USER_NOT_FOUND));
        return new ForgetPasswordDetailsResponse(taskRequest.getDelRequestNumber(), user.getFirstname(), user.getLastname(), user.getUsername(), user.getEmail(), user.getMobileNumber(), CommonUtils.getRoleByUserId(user.getId()));
    }

    public void savePaymentScheduleDetails(LoanSettlement loanSettlement) {
        logger.info("TaskRequestServiceUtils - Inside savePaymentScheduleDetails method");

        Long portLoanDetailsId = portLoanDetailsRepository.findPortLoanDetailsIdByDelLoanId(loanSettlement.getDelUniqueId());
        if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Lumpsum))
            paymentScheduleDetailsRepository.save(new PaymentScheduleDetails(loanSettlement.getId(), portLoanDetailsId, loanSettlement.getPaymentDate(), loanSettlement.getSettlementAmountAgreed()));
        else {
            List<SettlementDetails> settlementDetailsList = getSchedule(loanSettlement);
            for (SettlementDetails settlementDetails : settlementDetailsList)
                paymentScheduleDetailsRepository.save(new PaymentScheduleDetails(loanSettlement.getId(), portLoanDetailsId, CommonUtils.getDate(LocalDate.parse(settlementDetails.getInstallmentDate())), settlementDetails.getInstallmentAmount()));
        }
        loanSettlement.setSettlementStatus(SettlementStatus.OPEN);
        loanSettlementRepository.save(loanSettlement);
    }

    protected UpdateLoanDetailsDTO getUpdatedLoanDetailsResponse(String delRequestNumber) {
        logger.info("TaskRequestServiceUtils - Inside getUpdatedLoanDetailsResponse method");
        return updateLoanDetailsRepository.findByDelRequestNumber(delRequestNumber).getUpdateLoanDetailsDTO();
    }

    public void sendSettlementOfferOnEmail(PortLoanDetailsInfo portLoanDetailsInfo, String delLoanId) throws MessagingException {

        logger.info("TaskRequestServiceUtils - Inside sendSettlementOfferOnEmail method");

        File checkSettlementOfferDocumentExistence;
        checkSettlementOfferDocumentExistence = new File(portLoanDetailsInfo.getLoanSettlementFilePath());
        if (!checkSettlementOfferDocumentExistence.exists())
            throw new AlreadyExistsException(SETTLEMENT_OFFER_DOCUMENT_NOT_PRESENT);
        ILoanSettlementMapper loanSettlementMapper = portLoanDetailsRepository.findLoanSettlementByDelLoanId(delLoanId);

        String email = loanSettlementMapper.getEmailId();
        Optional<NotificationTemplate> optionalNotificationTemplate = notificationTemplateRepository.findByNameAndType(SETTLEMENT_OFFER, NotificationType.EMAIL);
        if (optionalNotificationTemplate.isEmpty())
            throw new NotFoundException(ERROR_SETTLEMENT_TEMPLATE_NOT_FOUND);
        NotificationTemplate notificationTemplate = optionalNotificationTemplate.get();
        String mailBody = notificationTemplate.getContent();

        mailBody = mailBody.replace(NAME, loanSettlementMapper.getBorrowersName()).replace(DEL_LOAN_ID, delLoanId);
        String attachmentPath = portLoanDetailsInfo.getLoanSettlementFilePath();
        MailUtils.send(email, MAIL_SUBJECT_SETTLEMENT_OFFER_SENT_EMAIL_ID, mailBody, attachmentPath);
    }

    public void updateSettlementOfferHtmlContent(LoanSettlement loanSettlement, PortLoanDetails portLoanDetails, PortLoanDetailsInfo portLoanDetailsInfo, String settlementOfferDocumentPath) throws IOException {
        logger.info("TaskRequestServiceUtils - Inside updateSettlementOfferHtmlContent method");

        List<SettlementDetails> settlementDetailsList = new ArrayList<>();
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(SETTLEMENT_OFFER_GENERATE_DATE_FORMAT);
        String formattedDate = currentDate.format(formatter);

        String dateOfLoanDisbursal = CommonUtils.getLocalDate(portLoanDetails.getDateOfLoanDisbursal()).format(formatter);

        Map<String, Object> variables = new HashMap<>();
        variables.put(DEL_UNIQUE_LOAN_ID, portLoanDetails.getDelLoanId());  //unique loan Id
        variables.put(ORIGINAL_LENDER_NAME, portLoanDetails.getPortfolioName()); //original lender name
        variables.put(LENDER_CODE, portLoanDetails.getLenderCode()); //lender code
        variables.put(LOAN_SANCTION_DATE, dateOfLoanDisbursal); //agreement date
        variables.put(TODAY_DATE, formattedDate);  //date of the letter
        variables.put(OUTSTANDING_AMOUNT, portLoanDetails.getAmountOutstandingOnDate()); //outstanding amount
        variables.put(SETTLEMENT_AMOUNT_AGREED, loanSettlement.getSettlementAmountAgreed()); //settlement amount

        if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Lumpsum)) {
            variables.put(SETTLEMENT_FIRST_PAYMENT_DATE, CommonUtils.getLocalDate(loanSettlement.getSettlementStartPeriod()));  //settlement first payment date
            settlementDetailsList.add(new SettlementDetails(1L, loanSettlement.getSettlementAmountAgreed(), CommonUtils.getLocalDate(loanSettlement.getPaymentDate()).format(formatter)));
        }

        if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Installment) || loanSettlement.getModeOfPayment().equals(ModeOfPayment.EMI)) {
            variables.put(SETTLEMENT_FIRST_PAYMENT_DATE, CommonUtils.getLocalDate(loanSettlement.getInstallmentStartDate()));  //settlement first payment date
            settlementDetailsList = getSchedule(loanSettlement);
        }
        if (loanSettlement.getModeOfPayment().equals(ModeOfPayment.Customized)) {
            variables.put(SETTLEMENT_FIRST_PAYMENT_DATE, CommonUtils.getLocalDate(loanSettlement.getSettlementStartPeriod()));  //settlement first payment date
            settlementDetailsList = getSchedule(loanSettlement);
        }

        variables.put(ALL_SETTLEMENT_DETAILS, settlementDetailsList);  //installment Details

        Context context = new Context();
        context.setVariables(variables);
        String htmlContent = thymeLeafConfiguration.emailTemplateEngine().process(notificationTemplateCache.getNotificationTemplate().get(SETTLEMENT_OFFER_TEMPLATE), context);

        if (!Files.exists(Paths.get(settlementOfferDocumentPath + portLoanDetails.getPortfolioName()))) {
            File newFolder = new File(settlementOfferDocumentPath + portLoanDetails.getPortfolioName());
            newFolder.mkdir();
        }
        if (!Files.exists(Paths.get(settlementOfferDocumentPath + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber()))) {
            File newFolder = new File(settlementOfferDocumentPath + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber());
            newFolder.mkdir();
        }
        if (!Files.exists(Paths.get(settlementOfferDocumentPath + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/" + portLoanDetails.getDelLoanId()))) {
            File newFolder = new File(settlementOfferDocumentPath + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/" + portLoanDetails.getDelLoanId());
            newFolder.mkdir();
        }
        htmlToPdfConverter(htmlContent, settlementOfferDocumentPath + portLoanDetails.getPortfolioName() + "/" + portLoanDetails.getPortfolioNumber() + "/" + portLoanDetails.getDelLoanId() + "/", false, portLoanDetailsInfo);
    }

    protected List<SettlementDetails> getScheduleForCustomized(Long loanSettlementId, List<SettlementDetails> settlementDetailsList, DateTimeFormatter formatter) {
        logger.info("TaskRequestServiceUtils - Inside getScheduleForCustomized method");
        Optional<CustomizedSettlement> optionalCustomizedSettlement = customizedSettlementRepository.findByLoanSettlementId(loanSettlementId);
        if (optionalCustomizedSettlement.isEmpty())
            throw new NotFoundException(ERROR_CUSTOMIZED_SETTLEMENT_NOT_FOUND);
        CustomizedSettlement customizedSettlement = optionalCustomizedSettlement.get();
        if (customizedSettlement.getFirstPromisedDate() != null && customizedSettlement.getFirstAgreedAmount() != null)
            settlementDetailsList.add(new SettlementDetails(1L, customizedSettlement.getFirstAgreedAmount(), CommonUtils.getLocalDate(customizedSettlement.getFirstPromisedDate()).format(formatter)));
        if (customizedSettlement.getSecondPromisedDate() != null && customizedSettlement.getSecondAgreedAmount() != null)
            settlementDetailsList.add(new SettlementDetails(2L, customizedSettlement.getSecondAgreedAmount(), CommonUtils.getLocalDate(customizedSettlement.getSecondPromisedDate()).format(formatter)));
        if (customizedSettlement.getThirdPromisedDate() != null && customizedSettlement.getThirdAgreedAmount() != null)
            settlementDetailsList.add(new SettlementDetails(3L, customizedSettlement.getThirdAgreedAmount(), CommonUtils.getLocalDate(customizedSettlement.getThirdPromisedDate()).format(formatter)));
        if (customizedSettlement.getFourthPromisedDate() != null && customizedSettlement.getFourthAgreedAmount() != null)
            settlementDetailsList.add(new SettlementDetails(4L, customizedSettlement.getFourthAgreedAmount(), CommonUtils.getLocalDate(customizedSettlement.getFourthPromisedDate()).format(formatter)));
        if (customizedSettlement.getFifthPromisedDate() != null && customizedSettlement.getFifthAgreedAmount() != null)
            settlementDetailsList.add(new SettlementDetails(5L, customizedSettlement.getFifthAgreedAmount(), CommonUtils.getLocalDate(customizedSettlement.getFifthPromisedDate()).format(formatter)));
        if (customizedSettlement.getSixthPromisedDate() != null && customizedSettlement.getSixthAgreedAmount() != null)
            settlementDetailsList.add(new SettlementDetails(6L, customizedSettlement.getSixthAgreedAmount(), CommonUtils.getLocalDate(customizedSettlement.getSixthPromisedDate()).format(formatter)));

        return settlementDetailsList;
    }

    public void setCustomizedSettlement(CustomizedSettlement customizedSettlement,List<CustomizedSettlementRequest> customizedSettlementRequestList) {
        logger.info("TaskRequestServiceUtils - Inside setCustomizedSettlement method");
        IntStream.range(0, Math.min(customizedSettlementRequestList.size(), 6))
                .forEach(i -> {
                    CustomizedSettlementRequest customizedSettlementRequest = customizedSettlementRequestList.get(i);

                    BigDecimal agreedAmount = customizedSettlementRequest.getInstallmentAmount();
                    LocalDate promisedDate = customizedSettlementRequest.getInstallmentDate();

                    if (i == 0) {
                        customizedSettlement.setFirstAgreedAmount(agreedAmount);
                        customizedSettlement.setFirstPromisedDate(convertDate(promisedDate));
                    } else if (i == 1) {
                        customizedSettlement.setSecondAgreedAmount(agreedAmount);
                        customizedSettlement.setSecondPromisedDate(convertDate(promisedDate));
                    } else if (i == 2) {
                        customizedSettlement.setThirdAgreedAmount(agreedAmount);
                        customizedSettlement.setThirdPromisedDate(convertDate(promisedDate));
                    } else if (i == 3) {
                        customizedSettlement.setFourthAgreedAmount(agreedAmount);
                        customizedSettlement.setFourthPromisedDate(convertDate(promisedDate));
                    } else if (i == 4) {
                        customizedSettlement.setFifthAgreedAmount(agreedAmount);
                        customizedSettlement.setFifthPromisedDate(convertDate(promisedDate));
                    } else if (i == 5) {
                        customizedSettlement.setSixthAgreedAmount(agreedAmount);
                        customizedSettlement.setSixthPromisedDate(convertDate(promisedDate));
                    }
                });
    }

    TaskRequestDTO deceasedAccountRequestChangeStatus(TaskRequest taskRequest, ApprovalStatus approvalStatus, TokenResponse tokenResponse){
        logger.info("TaskRequestServiceUtils - Inside deceasedAccountRequestChangeStatus method");

        Set<Long> userIdSet = userServiceUtils.fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(), null, Boolean.TRUE);
        String tokenUserRole = tokenResponse.getAuthority();
        Long adminUserId = CommonUtils.getParentUserId(taskRequest.getAssignedTo());
        Optional<User> optionalUser = userRepository.findById(adminUserId);
        if (optionalUser.isEmpty())
            throw new NotFoundException(ERROR_USER_NOT_FOUND);
        if (tokenUserRole.equals(RoleType.SuperAdmin.name()) && approvalStatus.equals(ApprovalStatus.APPROVED)) {
            return changeOwnershipIndicator(taskRequest, approvalStatus, tokenResponse);
        } else if (tokenUserRole.equals(RoleType.AdminOps.name()) && approvalStatus.equals(ApprovalStatus.APPROVED)) {
                if (userIdSet.contains(taskRequest.getAssignedTo()))
                    return changeOwnershipIndicator(taskRequest, approvalStatus, tokenResponse);
                else
                    throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
        } else if (tokenUserRole.equals(RoleType.SuperAdmin.name()) && approvalStatus.equals(ApprovalStatus.REJECTED)) {
            return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
        } else if ((tokenUserRole.equals(RoleType.TeamLeadOps.name()) || tokenUserRole.equals(RoleType.AdminOps.name())) && approvalStatus.equals(ApprovalStatus.REJECTED)) {
                if (userIdSet.contains(taskRequest.getAssignedTo()))
                    return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
                else
                    throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
        }else if (tokenUserRole.equals(RoleType.SuperAdmin.name()) && approvalStatus.equals(ApprovalStatus.SEND_BACK)) {
            return updateTaskRequest(taskRequest.getId(), RequestStatusType.PENDING, approvalStatus, tokenResponse);
        } else if ((tokenUserRole.equals(RoleType.TeamLeadOps.name()) || tokenUserRole.equals(RoleType.AdminOps.name())) && approvalStatus.equals(ApprovalStatus.SEND_BACK)) {
            if (userIdSet.contains(taskRequest.getAssignedTo()))
                return updateTaskRequest(taskRequest.getId(), RequestStatusType.PENDING, approvalStatus, tokenResponse);
            else
                throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
        }
        else
            throw new InvalidException(ERROR_ROLE_NOT_ALLOWED);
    }

    TaskRequestDTO changeOwnershipIndicator(TaskRequest taskRequest, ApprovalStatus approvalStatus, TokenResponse tokenResponse) {
        logger.info("TaskRequestServiceUtils - Inside changeOwnershipIndicator method");

        Optional<PortLoanDetails> optionalPortLoanDetails = portLoanDetailsRepository.findByDelLoanId(taskRequest.getDelLoanId());
        if (optionalPortLoanDetails.isEmpty())
            throw new NotFoundException(ERROR_LOAN_DETAILS_NOT_FOUND);
        PortLoanDetails portLoanDetails = optionalPortLoanDetails.get();
        Optional<PortLoanDetailsInfo> optionalPortLoanDetailsInfo = Optional.ofNullable(portLoanDetailsInfoRepository.findByPortLoanDetailsId(portLoanDetails.getId()));
        if (optionalPortLoanDetailsInfo.isEmpty())
            throw new NotFoundException(ERROR_PORTFOLIO_LOAN_DETAILS_INFO_NOT_FOUND);
        PortLoanDetailsInfo portLoanDetailsInfo = optionalPortLoanDetailsInfo.get();
        insertIntoPortLoanHistory(portLoanDetails, portLoanDetailsInfo);
        portLoanDetailsInfo.setOldOwnershipIndicator(portLoanDetailsInfo.getOwnershipIndicator());
        portLoanDetailsInfo.setOwnershipIndicator(OwnershipIndicator.DECEASED.value());
        portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
        return updateTaskRequest(taskRequest.getId(), RequestStatusType.CLOSED, approvalStatus, tokenResponse);
    }

    void deleteNocIfRequestRejected(PortLoanDetails portLoanDetails, PortLoanDetailsInfo portLoanDetailsInfo) throws IOException {
        logger.info("TaskRequestServiceUtils - Inside deleteNocIfRequestRejected method");

        Optional<LoanAttachment> optionalLoanAttachment = loanAttachmentRepository.findByPortLoanDetailsIdAndLoanAttachmentType(portLoanDetails.getId(), LoanAttachmentType.NOC);
        if(optionalLoanAttachment.isPresent()){
            LoanAttachment loanAttachment = optionalLoanAttachment.get();
            Path filePath = Paths.get(loanAttachment.getFilePath());
            Files.deleteIfExists(filePath);
            loanAttachmentRepository.delete(loanAttachment);
            portLoanDetailsInfo.setNocFilePath(null);
            portLoanDetailsInfoRepository.save(portLoanDetailsInfo);
        }

    }

}