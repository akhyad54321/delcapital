package com.del.app.service.serviceImpl.utils;

import com.del.app.entity.*;
import com.del.app.entity.UserNotification;
import com.del.app.entity.UserRoles;
import com.del.app.enums.NotificationCategory;
import com.del.app.enums.RequestType;
import com.del.app.enums.RoleType;
import com.del.app.enums.TemplateType;
import com.del.app.repository.*;
import com.del.app.request.NotificationRequest;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.del.app.constants.UserNotificationConstant.*;

@Component
public class UserNotificationServiceUtils {
    private static final Logger logger = LogManager.getLogger(UserNotificationServiceUtils.class);

    @Autowired
    private UserNotificationRepository userNotificationRepository;

    @Autowired
    private UserRolesRepository userRolesRepository;

    @Autowired
    private PortLoanAssigneeRepository portLoanAssigneeRepository;

    @Autowired
    private PortLoanDetailsRepository portLoanDetailsRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRequestRepository taskRequestRepository;

    @Autowired
    private UserServiceUtils userServiceUtils;

    public void addNotification(NotificationRequest notificationRequest) {
        logger.info("UserNotificationServiceUtils - Inside addNotification method");
        if (notificationRequest.getNotificationCategory().equals(NotificationCategory.USER_CREATION_NOTIFICATION)) {
            Set<Long> userIdSet = userRolesRepository.findUserIdByRoleIdIn(Set.of((long) RoleType.SuperAdmin.value()));
            UserRoles parentUserIdSet = userRolesRepository.getParentUserId(notificationRequest.getUserId());
            if (parentUserIdSet != null){
                if (parentUserIdSet.getUserId() != null){
                    userIdSet.add(parentUserIdSet.getUserId());
                }
                if (parentUserIdSet.getParentUserId() != null){
                    userIdSet.add(parentUserIdSet.getParentUserId());
                }
            }
            for (Long userId : userIdSet) {
                UserNotification userNotification = new UserNotification();
                userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
                userNotification.setDescription(ADD_USER.replace(USERNAME1, notificationRequest.getNewUsername()).replace(ROLE_NAME1, notificationRequest.getRoleName()).replace(CREATOR_USERNAME, notificationRequest.getCreatedByUsername()));
                userNotification.setUserId(userId);
                userNotificationRepository.save(userNotification);
            }
        } else if (notificationRequest.getNotificationCategory().equals(NotificationCategory.PROFILE_UPDATED_NOTIFICATION)) {
            Set<Long> userIdSet = userRolesRepository.findUserIdByRoleIdIn(Set.of((long) RoleType.SuperAdmin.value()));
            userIdSet.add(notificationRequest.getUserId());
            for (Long userId : userIdSet){
                UserNotification userNotification = new UserNotification();
                userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
                userNotification.setDescription(UPDATE_USER.replace(USER_NAME, notificationRequest.getCreatedByUsername()).replace(USERNAME1,notificationRequest.getNewUsername()));
                userNotification.setUserId(userId);
                userNotificationRepository.save(userNotification);
            }
        } else if (notificationRequest.getNotificationCategory().equals(NotificationCategory.USER_STATUS_CHANGED_NOTIFICATION)) {
            Set<Long> userIdSet = userRolesRepository.findUserIdByRoleIdIn(Set.of((long) RoleType.SuperAdmin.value()));
            UserRoles parentUserIdSet = userRolesRepository.getParentUserId(notificationRequest.getUserId());
            if (parentUserIdSet.getUserId() != null){
                userIdSet.add(parentUserIdSet.getUserId());
            }
            if (parentUserIdSet.getParentUserId() != null){
                userIdSet.add(parentUserIdSet.getParentUserId());
            }
            for (Long userId : userIdSet){
                UserNotification userNotification = new UserNotification();
                userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
                userNotification.setDescription(USER_STATUS.replace(USER_NAME,notificationRequest.getCreatedByUsername()).replace(USERNAME1,notificationRequest.getNewUsername()));
                userNotification.setUserId(userId);
                userNotificationRepository.save(userNotification);
            }
        } else if (notificationRequest.getNotificationCategory().equals(NotificationCategory.LOAN_COMMENT_NOTIFICATION)) {
                Set<Long> userIdSet = new HashSet<>();
                String roleName = notificationRequest.getRoleName();
                if(!(roleName.equals(RoleType.AdminData.name()) || roleName.equals(RoleType.AdminOps.name()) ||  roleName.equals(RoleType.AdminFinance.name()) || roleName.equals(RoleType.SuperAdmin.name()))){
                    UserRoles parentUserRoles = userRolesRepository.getParentUserId(notificationRequest.getUserId());
                    userIdSet.add(parentUserRoles.getUserId());
                    userIdSet.add(parentUserRoles.getParentUserId());
                }

                if (roleName.equals(RoleType.AgentOps.name()) || roleName.equals(RoleType.TeamLeadOps.name())) {
                    userIdSet.addAll(userRolesRepository.findUserIdByRoleId((long) RoleType.AdminData.value()));
                    userIdSet.addAll(userRolesRepository.findUserIdByRoleId((long) RoleType.AdminFinance.value()));
                }
                if (roleName.equals(RoleType.AdminData.name())) {
                    userIdSet.addAll(userRolesRepository.findUserIdByRoleId((long) RoleType.AdminFinance.value()));
                    userIdSet.add(portLoanAssigneeRepository.findAssignToUserIdByPortLoanDetailsId(portLoanDetailsRepository.findPortLoanDetailsIdByDelLoanId(notificationRequest.getDelLoanId())));
                }
                if (roleName.equals(RoleType.AdminFinance.name())) {
                    userIdSet.addAll(userRolesRepository.findUserIdByRoleId((long) RoleType.AdminData.value()));
                    userIdSet.add(portLoanAssigneeRepository.findAssignToUserIdByPortLoanDetailsId(portLoanDetailsRepository.findPortLoanDetailsIdByDelLoanId(notificationRequest.getDelLoanId())));
                }
                if (roleName.equals(RoleType.AdminOps.name())) {
                    userIdSet.addAll(userRolesRepository.findUserIdByRoleId((long) RoleType.AdminFinance.value()));
                    userIdSet.addAll(userRolesRepository.findUserIdByRoleId((long) RoleType.AdminData.value()));
                }
                userIdSet.addAll(userRolesRepository.findUserIdByRoleId((long) RoleType.SuperAdmin.value()));

                for (Long userId : userIdSet) {
                    if(userId==null) continue;
                    UserNotification userNotification = new UserNotification();
                    userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
                    userNotification.setDescription(ADD_COMMENT.replace(CREATOR_USERNAME, notificationRequest.getCreatedByUsername()).replace(DEL_LOAN_ID,notificationRequest.getDelLoanId()));
                    userNotification.setUserId(userId);
                    userNotificationRepository.save(userNotification);
                }
        } else if (notificationRequest.getNotificationCategory().equals(NotificationCategory.TASK_ASSIGNED_NOTIFICATION)) {
            TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(notificationRequest.getDelRequestNumber()).get();
            UserNotification userNotification = new UserNotification();
            userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
            userNotification.setUserId(taskRequest.getAlternateAdminId());
            userNotification.setDescription(REQUEST_ASSIGN.replace(DEL_REQUEST_NUMBER, notificationRequest.getDelRequestNumber()).replace(USER_NAME, CommonUtils.getUsername(String.valueOf(taskRequest.getAlternateAdminId()))).replace(USERNAME1, notificationRequest.getCreatedByUsername()));
            userNotificationRepository.save(userNotification);

        } else if (notificationRequest.getNotificationCategory().equals(NotificationCategory.CHANGE_TASK_REQUEST_STATUS_NOTIFICATION)) {
            Set<Long> userIdSet = new HashSet<>();
            userIdSet.add(notificationRequest.getUserId());
            TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(notificationRequest.getDelRequestNumber()).get();
            userIdSet.addAll(userRolesRepository.findUserIdByRoleId((long) RoleType.SuperAdmin.value()));

            for (Long userId : userIdSet) {
                if(userId==null) continue;
                UserNotification userNotification = new UserNotification();
                userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
                userNotification.setDescription(CHANGE_TASK_REQUEST_STATUS.replace(REQUEST_TYPE,taskRequest.getRequestType().name()).replace(STATUS,taskRequest.getApprovalStatus().name()).replace(APPROVED_BY_USERNAME, notificationRequest.getCreatedByUsername()).replace(DEL_REQUEST_NUMBER, notificationRequest.getDelRequestNumber()));
                userNotification.setUserId(userId);
                userNotificationRepository.save(userNotification);
            }

        } else if (notificationRequest.getNotificationCategory().equals(NotificationCategory.TASK_REQUEST_CREATED_NOTIFICATION)) {
            Set<Long> userIdSet = new HashSet<>();
            userIdSet.add(notificationRequest.getUserId());
            TaskRequest taskRequest = taskRequestRepository.findByDelRequestNumber(notificationRequest.getDelRequestNumber()).get();
            String roleName = notificationRequest.getRoleName();
            if(!(taskRequest.getRequestType().equals(RequestType.FORGOT_PASSWORD_REQUEST) || taskRequest.getRequestType().equals(RequestType.CHANGE_PROFILE_REQUEST))){
                if ((roleName.equals(RoleType.AgentOps.name()) || roleName.equals(RoleType.AgentData.name()))){
                    UserRoles parentUserRoles = userRolesRepository.getParentUserId(notificationRequest.getUserId());
                    userIdSet.add(parentUserRoles.getParentUserId());
                }
                if (roleName.equals(RoleType.TeamLeadOps.name()) || roleName.equals(RoleType.TeamLeadData.name())) {
                    UserRoles parentUserRoles = userRolesRepository.getParentUserId(notificationRequest.getUserId());
                    userIdSet.add(parentUserRoles.getUserId());
                }
            } else {
                userIdSet.addAll(userRolesRepository.findUserIdByRoleId((long)RoleType.AdminTech.value()));
            }
            userIdSet.addAll(userRolesRepository.findUserIdByRoleId((long) RoleType.SuperAdmin.value()));
            for (Long userId : userIdSet) {
                if(userId==null) continue;
                UserNotification userNotification = new UserNotification();
                userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
                String requestType = taskRequest.getRequestType().name();
                String createdByUsername = notificationRequest.getCreatedByUsername();
                String delRequestNumber = notificationRequest.getDelRequestNumber();
                userNotification.setDescription(TASK_REQUEST_CREATED.replace(REQUEST_TYPE,requestType).replace(CREATOR_USERNAME,createdByUsername).replace(DEL_REQUEST_NUMBER,delRequestNumber));
                userNotification.setUserId(userId);
                userNotificationRepository.save(userNotification);
            }

        } else if (notificationRequest.getNotificationCategory().equals(NotificationCategory.USER_ASSIGNED_NOTIFICATION) || notificationRequest.getNotificationCategory().equals(NotificationCategory.USER_UNASSIGNED_NOTIFICATION)) {
            Set<Long> userIdSet = userRolesRepository.findUserIdByRoleIdIn(Set.of((long) RoleType.SuperAdmin.value()));
            Long userId = notificationRequest.getUserId();
            userIdSet.add(userId);
            UserRoles parentUserIdList = userRolesRepository.getParentUserId(userId);
            if (parentUserIdList.getUserId() != null){
                userIdSet.add(parentUserIdList.getUserId());
            }
            if (parentUserIdList.getParentUserId() != null){
                userIdSet.add(parentUserIdList.getParentUserId());
            }
            for (Long userIdd : userIdSet){
                UserNotification userNotification = new UserNotification();
                userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
                userNotification.setDescription(USER_ASSIGN_STATUS.replace(USER_NAME, notificationRequest.getCreatedByUsername()));
                userNotification.setUserId(userIdd);
                userNotificationRepository.save(userNotification);
            }

        } else if (notificationRequest.getNotificationCategory().equals(NotificationCategory.PAYMENT_FILE_UPLOADED_NOTIFICATION)) {
            Set<Long> userIdSet = new HashSet<>();
            if(notificationRequest.getTemplateType().name().equals(TemplateType.PAYMENT_ACCOUNT_STATEMENT.name()) && notificationRequest.getRoleName().equals(RoleType.AdminFinance.name())){
                userIdSet.addAll(userRolesRepository.findUserIdByRoleId((long) RoleType.SuperAdmin.value()));
                List<Long> teamLeadList = userRolesRepository.findAllChildUserIdByParentUserId(notificationRequest.getUserId());
                List<Long> agentList = new ArrayList<>();
                for(Long userId : teamLeadList){
                    agentList.addAll(userRolesRepository.findAllChildUserIdByParentUserId(userId));
                    userIdSet.add(userId);
                }
                userIdSet.addAll(agentList);
            }
            if(notificationRequest.getRoleName().equals(RoleType.TeamLeadFinance.name())){
                userIdSet.add(userRolesRepository.getParentUserId(notificationRequest.getUserId()).getUserId());
            }
            if(notificationRequest.getRoleName().equals(RoleType.AgentFinance.name())){
                userIdSet.add(userRolesRepository.getParentUserId(notificationRequest.getUserId()).getParentUserId());
            }
            userIdSet.addAll(userRolesRepository.findUserIdByRoleId((long) RoleType.SuperAdmin.value()));
            for (Long userId : userIdSet) {
                if(userId==null) continue;
                UserNotification userNotification = new UserNotification();
                userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
                userNotification.setDescription(PAYMENT_FILE_UPLOADED.replace(TEMPLATE_TYPE,notificationRequest.getTemplateType().name()).replace(CREATOR_USERNAME,notificationRequest.getCreatedByUsername()));
                userNotification.setUserId(userId);
                userNotificationRepository.save(userNotification);
            }
        } else if (notificationRequest.getNotificationCategory().equals(NotificationCategory.TASK_REQUEST_COMMENT_NOTIFICATION)) {
            Set<Long> userIdSet = new HashSet<>();
            if(notificationRequest.getRoleName().equals(RoleType.AdminOps.name()) || notificationRequest.getRoleName().equals(RoleType.AdminData.name()) || notificationRequest.getRoleName().equals(RoleType.AdminFinance.name())){
                userIdSet.addAll(userRolesRepository.findAllChildUserIdByParentUserId(notificationRequest.getUserId()));
            } else if (notificationRequest.getRoleName().equals(RoleType.TeamLeadOps.name()) || notificationRequest.getRoleName().equals(RoleType.TeamLeadData.name()) || notificationRequest.getRoleName().equals(RoleType.TeamLeadFinance.name())) {
                userIdSet.addAll(userRolesRepository.findAllChildUserIdByParentUserId(notificationRequest.getUserId()));
                userIdSet.add(userRolesRepository.getParentUserId(notificationRequest.getUserId()).getUserId());
            }else if (notificationRequest.getRoleName().equals(RoleType.AgentOps.name()) || notificationRequest.getRoleName().equals(RoleType.AgentData.name()) || notificationRequest.getRoleName().equals(RoleType.AgentFinance.name())) {
                userIdSet.add(userRolesRepository.getParentUserId(notificationRequest.getUserId()).getUserId());
                userIdSet.add(userRolesRepository.getParentUserId(notificationRequest.getUserId()).getParentUserId());
            }
            userIdSet.addAll(userRolesRepository.findUserIdByRoleId((long) RoleType.SuperAdmin.value()));
            for (Long userId : userIdSet) {
                if(userId==null) continue;
                UserNotification userNotification = new UserNotification();
                userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
                userNotification.setDescription(TASK_REQUEST_ADD_COMMENT.replace(CREATOR_USERNAME,notificationRequest.getCreatedByUsername()).replace(DEL_REQUEST_NUMBER,notificationRequest.getDelRequestNumber()));
                userNotification.setUserId(userId);
                userNotificationRepository.save(userNotification);
            }
        } else if (notificationRequest.getNotificationCategory().equals(NotificationCategory.LOAN_ASSIGNED_NOTIFICATION)) {
            Set<Long> userIdSet = userRolesRepository.findUserIdByRoleIdIn(Set.of((long) RoleType.SuperAdmin.value()));
            userIdSet.add(notificationRequest.getUserId());
            for (Long userId : userIdSet){
                UserNotification userNotification = new UserNotification();
                userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
                userNotification.setDescription(LOAN_ASSIGNED_STATUS.replace(LOAN_ID, notificationRequest.getDelLoanId()).replace(USERNAME1,notificationRequest.getNewUsername()).replace(CREATOR_USERNAME, notificationRequest.getCreatedByUsername()));
                userNotification.setUserId(userId);
                userNotificationRepository.save(userNotification);
            }
        } else if (notificationRequest.getNotificationCategory().equals(NotificationCategory.EXPORT_USER_NOTIFICATION)) {
            Set<Long> userIdSet = userRolesRepository.findUserIdByRoleIdIn(Set.of((long) RoleType.SuperAdmin.value(), (long) RoleType.AdminTech.value()));
            userIdSet.remove(notificationRequest.getUserId());
            for (Long userId : userIdSet){
                UserNotification userNotification = new UserNotification();
                userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
                userNotification.setDescription(ADD_NOTIFICATION.replace(FILE_NAME,notificationRequest.getFileName()).replace(USER_NAME,notificationRequest.getCreatedByUsername()));
                userNotification.setUserId(userId);
                userNotificationRepository.save(userNotification);
            }
        }else if (notificationRequest.getNotificationCategory().equals(NotificationCategory.EXPORT_EXCEL_NOTIFICATION)){
            Set<Long> userIdSet = userRolesRepository.findUserIdByRoleIdIn(Set.of((long) RoleType.SuperAdmin.value(), (long) RoleType.AdminData.value(), (long) RoleType.AdminFinance.value(), (long) RoleType.AdminOps.value()));
            userIdSet.remove(notificationRequest.getUserId());
            for (Long userId : userIdSet){
                UserNotification userNotification = new UserNotification();
                userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
                userNotification.setDescription(ADD_NOTIFICATION.replace(FILE_NAME,notificationRequest.getFileName()).replace(USER_NAME,notificationRequest.getCreatedByUsername()));
                userNotification.setUserId(userId);
                userNotificationRepository.save(userNotification);
            }
        } else if (notificationRequest.getNotificationCategory().equals(NotificationCategory.ALL_LOAN_ASSIGNED_NOTIFICATION)) {
            UserNotification userNotification = new UserNotification();
            userNotification.setNotificationCategory(notificationRequest.getNotificationCategory());
            userNotification.setDescription(ALL_LOAN_ASSIGNED_STATUS.replace(NO_OF_ACCOUNTS, notificationRequest.getTotalLoanAssigned().toString()).replace(PORTFOLIO_NAME,notificationRequest.getPortfolioName()).replace(CREATOR_USERNAME, notificationRequest.getCreatedByUsername()));
            userNotification.setUserId(notificationRequest.getUserId());
            userNotificationRepository.save(userNotification);
        }
    }
}
