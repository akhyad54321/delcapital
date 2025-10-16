package com.del.app.service.serviceImpl.utils;

import com.del.app.dto.MasterDTO;
import com.del.app.entity.*;
import com.del.app.enums.*;
import com.del.app.exception.BadRequestException;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.repository.*;
import com.del.app.request.RequestStatisticsRequest;
import com.del.app.response.*;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.ParseException;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.ValidationConstants.REGEX_OF_REQUEST_STATUS;


@Component
public class DashboardServiceUtils {

    private static final Logger logger = LogManager.getLogger(DashboardServiceUtils.class);

    @Autowired
    private TaskRequestRepository taskRequestRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserRolesRepository userRolesRepository;
    @Autowired
    private UserServiceUtils userServiceUtils;
    @Autowired
    private PaymentHistoryRepository paymentHistoryRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private MasterExcelTemplateRepository masterExcelTemplateRepository;

    protected boolean validateParameters(String regularExpression, String parameter) {
        logger.info("DashboardServiceUtils - Inside validateParameters method");
        Pattern pattern = Pattern.compile(regularExpression);
        Matcher matcher = pattern.matcher(parameter);
        return matcher.matches();
    }

    protected UserStatisticsResponse getUserStatistics(List<RoleType> roleType) {
        logger.info("DashboardServiceUtils - Inside getUserStatistics method");
        Long passwordResetRequestCount = taskRequestRepository.findCountByRequestTypeAndApprovalStatus(RequestType.FORGOT_PASSWORD_REQUEST, ApprovalStatus.PENDING);
        Long changeProfileRequestCount = taskRequestRepository.findCountByRequestTypeAndApprovalStatus(RequestType.CHANGE_PROFILE_REQUEST, ApprovalStatus.PENDING);
        Long activeUserCount = userRepository.findCountByIsActive(Boolean.TRUE);
        Long inactiveUserCount = userRepository.findCountByIsActive(Boolean.FALSE);
        Long assignedUserCount = userRepository.findCountByUserStatus(UserStatus.ASSIGNED);
        Long unassignedUserCount = userRepository.findCountByUserStatus(UserStatus.UNASSIGNED);
        getUserRoleStatisticsResponse(roleType);
        return new UserStatisticsResponse(passwordResetRequestCount, changeProfileRequestCount, activeUserCount, inactiveUserCount, assignedUserCount, unassignedUserCount, getUserRoleStatisticsResponse(roleType));
    }

    protected List<UserRoleStatisticsResponse> getUserRoleStatisticsResponse(List<RoleType> roleType) {
        logger.info("DashboardServiceUtils - Inside getUserRoleStatisticsResponse method");
        List<UserRoleStatisticsResponse> userRoleStatisticsResponseList = new ArrayList<>();
        for (RoleType userRoles : roleType) {
            Long count = userRolesRepository.findCountByRoleIdAndIsActive((long) userRoles.value(), Boolean.TRUE);
            userRoleStatisticsResponseList.add(new UserRoleStatisticsResponse(userRoles.name(), count));
        }
        return userRoleStatisticsResponseList;
    }

    protected RequestStatisticsResponse getRequestStatistics(RequestStatisticsRequest requestStatisticsRequest, TokenResponse tokenResponse) throws ParseException {
        logger.info("DashboardServiceUtils - Inside getRequestStatistics method");

        Optional<UserRoles> optionalUserRoles = userRolesRepository.findById(tokenResponse.getUserRoleId());
        if (optionalUserRoles.isEmpty())
            throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);

        RequestStatusType requestStatus = null;
        Date startDate = requestStatisticsRequest.getFromDate();
        Date endDate = requestStatisticsRequest.getToDate();
        if (requestStatisticsRequest.getRequestStatus() != null) {
            if (validateParameters(REGEX_OF_REQUEST_STATUS, requestStatisticsRequest.getRequestStatus()))
                requestStatus = CommonUtils.getRequestStatusType(requestStatisticsRequest.getRequestStatus());
            else throw new InvalidException(ERROR_INVALID_REQUEST_STATUS);
        }
        if (startDate != null) {
            startDate = CommonUtils.getFormattedDate(startDate);
            if (!CommonUtils.isCorrectDateFormat(startDate, null))
                throw new InvalidException(ERROR_INVALID_DATE);

            if (endDate != null) {
                endDate = CommonUtils.getFormattedDate(endDate);

                if (!CommonUtils.isCorrectDateFormat(endDate, null))
                    throw new InvalidException(ERROR_INVALID_DATE);

                if (!CommonUtils.isToDateAfterFromDate(startDate, endDate))
                    throw new InvalidException(ERROR_INCORRECT_END_DATE);
            }
        }
        if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name())) {
            if (requestStatisticsRequest.getUserId() == null) {
                return new RequestStatisticsResponse(taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriod(RequestType.SETTLEMENT_REQUEST, requestStatus, null, startDate, endDate)
                        , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriod(RequestType.NOC_REQUEST, requestStatus, null, startDate, endDate)
                        , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriod(RequestType.ACCOUNT_SETTLEMENT_REQUEST, requestStatus, null, startDate, endDate)
                        , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriod(RequestType.ACCOUNT_CLOSURE_REQUEST, requestStatus, null, startDate, endDate)
                        , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriod(RequestType.CHANGE_PROFILE_REQUEST, requestStatus, null, startDate, endDate)
                        , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriod(RequestType.FORGOT_PASSWORD_REQUEST, requestStatus, null, startDate, endDate)
                        , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriod(RequestType.PORTFOLIO_APPROVAL_REQUEST, requestStatus, null, startDate, endDate)
                        , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriod(RequestType.PAYMENT_DIRECT_TRANSFER_REQUEST, requestStatus, null, startDate, endDate)
                        , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriod(RequestType.ACCOUNT_SUPPRESSED_REQUEST, requestStatus, null, startDate, endDate)
                        , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriod(RequestType.UPDATE_LOAN_DETAILS_REQUEST, requestStatus, null, startDate, endDate));
            } else {
                Set<Long> userIdSet = userServiceUtils.fetchUserId(requestStatisticsRequest.getUserId(), tokenResponse);

                if (userRolesRepository.findRoleIdByUserId(requestStatisticsRequest.getUserId()) == RoleType.AdminTech.value()) {
                    return new RequestStatisticsResponse(null, null, null, null,
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.CHANGE_PROFILE_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.FORGOT_PASSWORD_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            null, null, null, null);
                } else if (userRolesRepository.findRoleIdByUserId(requestStatisticsRequest.getUserId()) == RoleType.AdminData.value()) {
                    return new RequestStatisticsResponse(null, null, null, null,
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.CHANGE_PROFILE_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.FORGOT_PASSWORD_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.PORTFOLIO_APPROVAL_REQUEST, requestStatus, startDate, endDate, userIdSet), null,
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.ACCOUNT_SUPPRESSED_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.UPDATE_LOAN_DETAILS_REQUEST, requestStatus, startDate, endDate, userIdSet));
                } else if (userRolesRepository.findRoleIdByUserId(requestStatisticsRequest.getUserId()) == RoleType.AdminOps.value()) {
                    return new RequestStatisticsResponse(taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.SETTLEMENT_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.NOC_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.ACCOUNT_SETTLEMENT_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.ACCOUNT_CLOSURE_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.CHANGE_PROFILE_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.FORGOT_PASSWORD_REQUEST, requestStatus, startDate, endDate, userIdSet), null,
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.PAYMENT_DIRECT_TRANSFER_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.ACCOUNT_SUPPRESSED_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.UPDATE_LOAN_DETAILS_REQUEST, requestStatus, startDate, endDate, userIdSet));
                } else {
                    return new RequestStatisticsResponse(null, null, null, null,
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.CHANGE_PROFILE_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.FORGOT_PASSWORD_REQUEST, requestStatus, startDate, endDate, userIdSet),
                            null, null, null, null);
                }
            }
        } else if (tokenResponse.getAuthority().equals(RoleType.AdminOps.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name())) {
            Set<Long> userIdSet = userServiceUtils.fetchUserId(requestStatisticsRequest.getUserId(), tokenResponse);
            return new RequestStatisticsResponse(taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.SETTLEMENT_REQUEST, requestStatus, startDate, endDate, userIdSet)
                    , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.NOC_REQUEST, requestStatus, startDate, endDate, userIdSet)
                    , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.ACCOUNT_SETTLEMENT_REQUEST, requestStatus, startDate, endDate, userIdSet)
                    , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.ACCOUNT_CLOSURE_REQUEST, requestStatus, startDate, endDate, userIdSet)
                    , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.CHANGE_PROFILE_REQUEST, requestStatus, startDate, endDate, userIdSet)
                    , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.FORGOT_PASSWORD_REQUEST, requestStatus, startDate, endDate, userIdSet), null
                    , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.PAYMENT_DIRECT_TRANSFER_REQUEST, requestStatus, startDate, endDate, userIdSet)
                    , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.ACCOUNT_SUPPRESSED_REQUEST, requestStatus, startDate, endDate, userIdSet)
                    , taskRequestRepository.findCountOfTaskByRequestTypeAndRequestStatusAndPeriodAndUserIds(RequestType.UPDATE_LOAN_DETAILS_REQUEST, requestStatus, startDate, endDate, userIdSet));
        } else {
            throw new NotFoundException(ERROR_ROLE_IS_NOT_TEAM_LEAD_OR_ADMIN_OR_SUPER_ADMIN);
        }
    }

    protected void monthsSetter(Map<String,BigDecimal> amountCollected,Map<String,BigDecimal> totalAmountOutstanding,Map<String,BigDecimal> principleAmountOutstanding){
        Month[] months = Month.values();
        for (Month monthName : months) {
            amountCollected.put(monthName.getDisplayName(TextStyle.FULL, Locale.ENGLISH),BigDecimal.ZERO);
            totalAmountOutstanding.put(monthName.getDisplayName(TextStyle.FULL, Locale.ENGLISH),BigDecimal.ZERO);
            principleAmountOutstanding.put(monthName.getDisplayName(TextStyle.FULL, Locale.ENGLISH),BigDecimal.ZERO);
        }
    }

    protected List<MasterDTO> fetchRoleMasterType(TokenResponse tokenResponse) {
        logger.info("DashboardServiceUtils - Inside fetchRoleMasterType method");

        List<MasterDTO> masterDTOList = new ArrayList<>();

        if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) || tokenResponse.getAuthority().equals(RoleType.AdminTech.name()))
            return roleRepository.findAll().stream().map(Role::getMasterDTO).collect(Collectors.toList());

        else if (tokenResponse.getAuthority().equals(RoleType.AdminOps.name())) {
            masterDTOList.add(new MasterDTO((long) RoleType.TeamLeadOps.value(), RoleType.TeamLeadOps.name()));
            masterDTOList.add(new MasterDTO((long) RoleType.AgentOps.value(), RoleType.AgentOps.name()));
            return masterDTOList;

        } else if (tokenResponse.getAuthority().equals(RoleType.AdminData.name())) {
            masterDTOList.add(new MasterDTO((long) RoleType.TeamLeadData.value(), RoleType.TeamLeadData.name()));
            masterDTOList.add(new MasterDTO((long) RoleType.AgentData.value(), RoleType.AgentData.name()));
            return masterDTOList;

        } else if (tokenResponse.getAuthority().equals(RoleType.AdminFinance.name())) {
            masterDTOList.add(new MasterDTO((long) RoleType.TeamLeadFinance.value(), RoleType.TeamLeadFinance.name()));
            masterDTOList.add(new MasterDTO((long) RoleType.AgentFinance.value(), RoleType.AgentFinance.name()));
            return masterDTOList;

        } else if (tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name())) {
            masterDTOList.add(new MasterDTO((long) RoleType.AgentOps.value(), RoleType.AgentOps.name()));
            return masterDTOList;

        } else if (tokenResponse.getAuthority().equals(RoleType.TeamLeadFinance.name())) {
            masterDTOList.add(new MasterDTO((long) RoleType.AgentFinance.value(), RoleType.AgentFinance.name()));
            return masterDTOList;

        } else if (tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name())) {
            masterDTOList.add(new MasterDTO((long) RoleType.AgentData.value(), RoleType.AgentData.name()));
            return masterDTOList;

        } else
            throw new BadRequestException(ERROR_INVALID_MASTER_TYPE);
    }

    protected List<MasterDTO> fetchTemplateMasterType(TokenResponse tokenResponse) {
        logger.info("DashboardServiceUtils - Inside fetchTemplateMasterType method");

        List<MasterDTO> masterDTOList = new ArrayList<>();

        if (tokenResponse.getAuthority().equals(RoleType.AgentData.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name()) || tokenResponse.getAuthority().equals(RoleType.AdminData.name())) {
            return masterExcelTemplateRepository.findById((long) TemplateType.PORTFOLIO.value()).stream().map(MasterExcelTemplate::getMasterDTO).collect(Collectors.toList());
        }
        if (tokenResponse.getAuthority().equals(RoleType.AdminFinance.name()) || tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name())) {
            masterDTOList.add(new MasterDTO((long) TemplateType.PAYMENT_ACCOUNT_STATEMENT.value(), TemplateType.PAYMENT_ACCOUNT_STATEMENT.name()));
            return masterDTOList;
        }
        if (tokenResponse.getAuthority().equals(RoleType.AgentFinance.name()) || tokenResponse.getAuthority().equals(RoleType.TeamLeadFinance.name())) {
            masterDTOList.add(new MasterDTO((long) TemplateType.PAYMENT_GATEWAY.value(), TemplateType.PAYMENT_GATEWAY.name()));
            masterDTOList.add(new MasterDTO((long) TemplateType.PAYMENT_ORIGINAL_LENDER_SETTLEMENT.value(), TemplateType.PAYMENT_ORIGINAL_LENDER_SETTLEMENT.name()));
            return masterDTOList;
        }
        return masterExcelTemplateRepository.findAll().stream().map(MasterExcelTemplate::getMasterDTO).collect(Collectors.toList());
    }

    protected List<MasterDTO> fetchPaymentTemplateMasterType(TokenResponse tokenResponse) {
        logger.info("DashboardServiceUtils - Inside fetchPaymentTemplateMasterType method");

        List<MasterDTO> masterDTOList = new ArrayList<>();
        if (!tokenResponse.getAuthority().equals(RoleType.AgentFinance.name()) && !tokenResponse.getAuthority().equals(RoleType.TeamLeadFinance.name()))
            masterDTOList.add(new MasterDTO((long) TemplateType.PAYMENT_ACCOUNT_STATEMENT.value(), TemplateType.PAYMENT_ACCOUNT_STATEMENT.name()));

        masterDTOList.add(new MasterDTO((long) TemplateType.PAYMENT_GATEWAY.value(), TemplateType.PAYMENT_GATEWAY.name()));
        masterDTOList.add(new MasterDTO((long) TemplateType.PAYMENT_ORIGINAL_LENDER_SETTLEMENT.value(), TemplateType.PAYMENT_ORIGINAL_LENDER_SETTLEMENT.name()));
        return masterDTOList;
    }


}
