package com.del.app.service.serviceImpl.utils;

import com.del.app.dto.UserDTO;
import com.del.app.dto.UserRolesDTO;
import com.del.app.entity.*;
import com.del.app.enums.RoleType;
import com.del.app.enums.UserStatus;
import com.del.app.exception.BadRequestException;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.repository.*;
import com.del.app.response.*;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.MailUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.mail.MessagingException;
import java.security.SecureRandom;
import java.util.*;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.stream.Collectors;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.NotificationMsgConstants.MAIL_BODY_USERNAME_PASSWORD_SENT_EMAIL_ID;
import static com.del.app.constants.NotificationMsgConstants.MAIL_SUBJECT_USERNAME_AND_PASSWORD_SENT_EMAIL_ID;

@Component
public class UserServiceUtils {
    private static final Logger logger = LogManager.getLogger(UserServiceUtils.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRolesRepository userRolesRepository;

    @Autowired
    private TaskRequestServiceUtils taskRequestServiceUtils;

    @Autowired
    private TaskRequestRepository taskRequestRepository;

    @Autowired
    private PortLoanAssigneeRepository portLoanAssigneeRepository;
    @Autowired
    private AccessTokenRepository accessTokenRepository;
    @Autowired
    private PortLoanAssigneeHistoryRepository portLoanAssigneeHistoryRepository;

    // Method to fetch UserId of Team Members - upto one Hierarchary
    public Set<Long> fetchUserId(Long userId, TokenResponse tokenResponse) {
        logger.info("UserServiceUtils - Inside fetchUserId method");

        if (userId == null)
            return fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(),null,Boolean.TRUE);
        else {
            Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(userId);

            if (optionalUserRoles.isPresent()) {
                UserRoles userRoles = optionalUserRoles.get();

                if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name()) || userRoles.getRoleId() == RoleType.AdminTech.value())
                    return fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoles.getId(),null,Boolean.TRUE);

                else if ((tokenResponse.getAuthority().equals(RoleType.AdminFinance.name()) && userRoles.getRoleId() == RoleType.TeamLeadFinance.value() ||
                        tokenResponse.getAuthority().equals(RoleType.AdminData.name()) && userRoles.getRoleId() == RoleType.TeamLeadData.value() ||
                        tokenResponse.getAuthority().equals(RoleType.AdminOps.name()) && userRoles.getRoleId() == RoleType.TeamLeadOps.value())
                        && Objects.equals(userRoles.getParentUserId(), tokenResponse.getUserId()))
                    return fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoles.getId(),null,Boolean.TRUE);

                else if ((tokenResponse.getAuthority().equals(RoleType.TeamLeadFinance.name()) && userRoles.getRoleId() == RoleType.AgentFinance.value() ||
                        tokenResponse.getAuthority().equals(RoleType.TeamLeadData.name()) && userRoles.getRoleId() == RoleType.AgentData.value() ||
                        tokenResponse.getAuthority().equals(RoleType.TeamLeadOps.name()) && userRoles.getRoleId() == RoleType.AgentOps.value())
                        && Objects.equals(userRoles.getParentUserId(), tokenResponse.getUserId()))
                    return fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoles.getId(),null,Boolean.TRUE);

                else throw new BadRequestException(ERROR_INVALID_PARENT_USER_ROLE_ID);

            } else throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);
        }
    }
   //Method to check whether userId which we are passing to get his childs is under LoginUser or not
    public Set<Long>  checkUserIsChildOfRequestingUser(Long userId ,TokenResponse tokenResponse,List<RoleType> roleTypeList){
        logger.info("UserServiceUtils - Inside checkUserIsChildOfRequestingUser method");
        isUserValid(tokenResponse.getUserId());
        isUserValid(userId);
        Set<Long> childUserIdSet = fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(),null,Boolean.TRUE);
        if(!childUserIdSet.contains(userId))
            throw new InvalidException(ERROR_USER_IS_NOT_CHILD);

        return fetchUserIdSetByUserRoleIdAndRoleTypeList(userRolesRepository.findByUserId(userId).get().getId(), roleTypeList,Boolean.TRUE);
    }

    // Method to fetch UserId of Team Members - User Hierarchary
    public Set<Long> fetchUserIdSetByUserRoleIdAndRoleTypeList(Long paramUserRoleId, List<RoleType> roleTypeList, Boolean includeTokenUserRoleId) {

        logger.info("UserServiceUtils - Inside fetchUserIdSetByUserRoleIdAndRoleTypeList method");

        Optional<UserRoles> optionalUserRoles = userRolesRepository.findById(paramUserRoleId);

        if (optionalUserRoles.isEmpty()) {
            throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);
        }

        UserRoles paramUserRoles = optionalUserRoles.get();

        Set<UserRoles> userRolesSet = new CopyOnWriteArraySet<>();
        if (Boolean.TRUE.equals(includeTokenUserRoleId)) {
            userRolesSet.add(paramUserRoles);
        }


        if (paramUserRoles.getRoleId() == RoleType.SuperAdmin.value() || paramUserRoles.getRoleId() == RoleType.AdminTech.value() )
            userRolesSet.addAll(userRolesRepository.findAll());

        else if (paramUserRoles.getRoleId() == RoleType.AdminFinance.value() || paramUserRoles.getRoleId() == RoleType.AdminOps.value() || paramUserRoles.getRoleId() == RoleType.AdminData.value()) {

            userRolesSet.addAll(userRolesRepository.findAllByParentUserId(paramUserRoles.getUserId()));

            for (UserRoles userRoles : userRolesSet)
                userRolesSet.addAll(userRolesRepository.findAllByParentUserId(userRoles.getUserId()));

        } else if (paramUserRoles.getRoleId() == RoleType.TeamLeadFinance.value() || paramUserRoles.getRoleId() == RoleType.TeamLeadData.value() || paramUserRoles.getRoleId() == RoleType.TeamLeadOps.value())
            userRolesSet.addAll(userRolesRepository.findAllByParentUserId(paramUserRoles.getUserId()));

        if (Objects.isNull(roleTypeList) || roleTypeList.isEmpty())
            return userRolesSet.stream().map(UserRoles::getUserId).collect(Collectors.toSet());
        else
            return roleTypeList.stream()
                    .flatMap(roleType -> userRolesSet.stream()
                            .filter(userRole -> userRole.getRoleId() == roleType.value())
                            .map(UserRoles::getUserId))
                    .collect(Collectors.toSet());
    }

    public Set<Long> getManageUserList(Long paramUserRoleId, List<RoleType> roleTypeList) {
        logger.info("UserServiceUtils - Inside getManageUserList method");

        Optional<UserRoles> optionalUserRoles = userRolesRepository.findById(paramUserRoleId);

        if (optionalUserRoles.isEmpty())
            throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);

        UserRoles paramUserRoles = optionalUserRoles.get();
        Set<UserRoles> userRolesSet = new CopyOnWriteArraySet<>();

        if (paramUserRoles.getRoleId() == RoleType.SuperAdmin.value()  || paramUserRoles.getRoleId() == RoleType.AdminTech.value()){
            userRolesSet.addAll(userRolesRepository.findAll());
            userRolesSet.removeIf(userRoles -> Objects.equals(userRoles.getId(), paramUserRoleId));
        }
        else if (paramUserRoles.getRoleId() == RoleType.AdminFinance.value() || paramUserRoles.getRoleId() == RoleType.AdminData.value() || paramUserRoles.getRoleId() == RoleType.AdminOps.value()) {

            userRolesSet.addAll(userRolesRepository.findAllByParentUserId(paramUserRoles.getUserId()));

            for (UserRoles userRoles : userRolesSet)
                userRolesSet.addAll(userRolesRepository.findAllByParentUserId(userRoles.getUserId()));

        } else if (paramUserRoles.getRoleId() == RoleType.TeamLeadData.value() || paramUserRoles.getRoleId() == RoleType.TeamLeadFinance.value() || paramUserRoles.getRoleId() == RoleType.TeamLeadOps.value())
            userRolesSet.addAll(userRolesRepository.findAllByParentUserId(paramUserRoles.getUserId()));

        if (Objects.isNull(roleTypeList) || roleTypeList.isEmpty())
            return userRolesSet.stream().map(UserRoles::getUserId).collect(Collectors.toSet());
        else
            return roleTypeList.stream()
                    .flatMap(roleType -> userRolesSet.stream()
                            .filter(userRole -> userRole.getRoleId() == roleType.value())
                            .map(UserRoles::getUserId))
                    .collect(Collectors.toSet());
    }

    protected Map<String, AssignedUsersResponse> getUserHierarchyDetails(Long userId, UserDTO userDTO) {

        logger.info("UserServiceUtils - Inside getUserHierarchyDetails method");

        List<UserRoles> teamLeadUserRoleList = userRolesRepository.findAllByParentUserId(userId);

        List<TeamLeadUserResponse> teamLeadList = new LinkedList<>();

        for (UserRoles teamLeadRole : teamLeadUserRoleList) {
            User teamLead = isUserValid(teamLeadRole.getUserId());
            List<UserRoles> agentUserRoleList = userRolesRepository.findAllByParentUserId(teamLeadRole.getUserId());

            List<AgentUserResponse> agentList = new LinkedList<>();

            for (UserRoles agentRole : agentUserRoleList) {
                User agent = isUserValid(agentRole.getUserId());

                AgentUserResponse agentUserResponse = new AgentUserResponse(agent.getId(),
                        CommonUtils.getName(agent.getFirstname(), agent.getLastname()), agent.getUsername(), agent.getLocation());
                agentList.add(agentUserResponse);
            }

            TeamLeadUserResponse teamLeadUserResponse = new TeamLeadUserResponse(teamLead.getId(),
                    CommonUtils.getName(teamLead.getFirstname(), teamLead.getLastname()), teamLead.getUsername(), teamLead.getLocation(),
                    agentList);
            teamLeadList.add(teamLeadUserResponse);
        }

        Map<String, AssignedUsersResponse> assignedUsersResponseMap = new LinkedHashMap<>();
        AssignedUsersResponse assignedUsersResponse = new AssignedUsersResponse(userDTO.getId(), userDTO.getRoleId(), userDTO.getRole(),
                CommonUtils.getName(userDTO.getFirstname(), userDTO.getLastname()), userDTO.getUsername(), userDTO.getLocation(),
                teamLeadList);

        assignedUsersResponseMap.put("userList", assignedUsersResponse);

        return assignedUsersResponseMap;
    }

    protected User isUserValid(Long userId) {
        logger.info("UserServiceUtils - Inside isUserValid method");
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty())
            throw new NotFoundException(ERROR_USER_NOT_FOUND);

        Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(userId);
        if (optionalUserRoles.isEmpty())
            throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);
        return optionalUser.get();
    }

    protected void sendUsernameAndPasswordOnMail(String firstname, String username, String password, String email) throws MessagingException {
        logger.info("UserServiceUtils - Inside sendUsernameAndPasswordOnMail method");
        String mailBody = MAIL_BODY_USERNAME_PASSWORD_SENT_EMAIL_ID;
        mailBody = mailBody.replace("$Name$", firstname).replace("$USERNAME$", username).replace("$PASSWORD$", password);
        MailUtils.send(email, MAIL_SUBJECT_USERNAME_AND_PASSWORD_SENT_EMAIL_ID, mailBody, null);
    }

    protected static char getRandomChar(String charSet) {
        SecureRandom random = new SecureRandom();
        int randomIndex = random.nextInt(charSet.length());
        return charSet.charAt(randomIndex);
    }

    protected List<AssignParentResponse> assignParentResponse(List<UserRoles> userRolesList) {
        logger.info("UserServiceUtils - Inside assignParentResponse method");
        List<AssignParentResponse> assignParentResponseList = new ArrayList<>();
        for (UserRoles userRoles : userRolesList) {
            User user = userRepository.findById(userRoles.getUserId()).get();
            if ((userRoles.getRoleId() == RoleType.TeamLeadOps.value() || userRoles.getRoleId() == RoleType.TeamLeadFinance.value() || userRoles.getRoleId() == RoleType.TeamLeadData.value()) && user.getStatus().equals(UserStatus.UNASSIGNED)) {
                continue;
            }

            if (userRoles.getRoleId() == RoleType.TeamLeadOps.value() || userRoles.getRoleId() == RoleType.TeamLeadFinance.value() || userRoles.getRoleId() == RoleType.TeamLeadData.value()) {
                Long parentUserId = userRolesRepository.findParentUserIdById(userRoles.getId());
                String parentUsername = userRepository.findUsernameById(parentUserId);
                assignParentResponseList.add(new AssignParentResponse(userRoles.getId(), userRoles.getUserId(), userRoles.getRoleId(), user.getFirstname(), user.getUsername(), user.getIsActive(), user.getLocation(), parentUserId, parentUsername));
            } else {
                assignParentResponseList.add(new AssignParentResponse(userRoles.getId(), userRoles.getUserId(), userRoles.getRoleId(), user.getFirstname(), user.getUsername(), user.getIsActive(), user.getLocation()));
            }
        }
        return assignParentResponseList;
    }

    @Modifying
    @Transactional
    protected void unAssignAgentUser(Long userId) {
        UserRoles userRoles = userRolesRepository.findByUserId(userId).get();
        userRoles.setParentUserId(null);

        User user = userRepository.findById(userId).get();
        user.setStatus(UserStatus.UNASSIGNED);

        userRepository.save(user);
        userRolesRepository.save(userRoles);
    }

    @Modifying
    @Transactional
    protected void unAssignTeamLeadUser(Long userId) {
        List<UserRoles> agentUserRolesList = userRolesRepository.findAllByParentUserId(userId);
        for(UserRoles agentUserRoles : agentUserRolesList){
            agentUserRoles.setParentUserId(null);
            User agentUser = userRepository.findById(agentUserRoles.getUserId()).get();
            agentUser.setStatus(UserStatus.UNASSIGNED);
            userRepository.save(agentUser);
            userRolesRepository.save(agentUserRoles);
        }

        UserRoles userRoles = userRolesRepository.findByUserId(userId).get();
        userRoles.setParentUserId(null);

        User user = userRepository.findById(userId).get();
        user.setStatus(UserStatus.UNASSIGNED);

        userRepository.save(user);
        userRolesRepository.save(userRoles);
    }

    @Modifying
    @Transactional
    protected void unAssignTasks(Long userId) {
        List<TaskRequest> taskRequestList = taskRequestRepository.findAllDelRequestNumberByAssignedTo(userId);
        List<PortLoanAssignee> portLoanAssigneeList = portLoanAssigneeRepository.findByAssignToUserId(userId);
        if (!taskRequestList.isEmpty()){
            for (TaskRequest taskRequest : taskRequestList) {
                taskRequestServiceUtils.saveTaskRequestHistory(taskRequest);
                taskRequest.setAssignedTo(userRolesRepository.findParentUserIdByUserId(userId));
                taskRequestRepository.save(taskRequest);
            }
        }

        if (!portLoanAssigneeList.isEmpty()){
            PortLoanAssigneeHistory portLoanAssigneeHistory = new PortLoanAssigneeHistory();
            for (PortLoanAssignee portLoanAssignee : portLoanAssigneeList){
                portLoanAssigneeHistory.setAssignToUserId(portLoanAssignee.getAssignToUserId());
                portLoanAssigneeHistory.setAssignByUserId(portLoanAssignee.getAssignByUserId());
                portLoanAssigneeHistory.setPortLoanDetailsId(portLoanAssignee.getPortLoanDetailsId());
                portLoanAssigneeHistory.setPortfolioDetailsId(portLoanAssignee.getPortfolioDetailsId());
                portLoanAssigneeHistory.setPortfolioName(portLoanAssignee.getPortfolioName());
                portLoanAssigneeHistory.setPortfolioNumber(portLoanAssignee.getPortfolioNumber());
                portLoanAssigneeHistory.setComments(portLoanAssignee.getComments());
                portLoanAssigneeHistoryRepository.save(portLoanAssigneeHistory);
                portLoanAssigneeRepository.save(portLoanAssignee);
            }
        }
    }

    @Modifying
    @Transactional
    protected void reAssignToAdmin(Long userId, Long mappingAdminId, TokenResponse tokenResponse){
        isUserValid(userId);
        List<UserRoles> childList = userRolesRepository.findAllByParentUserId(userId);
        List<TaskRequest> taskRequestList = taskRequestRepository.findAllDelRequestNumberByAssignedTo(userId);
        List<PortLoanAssignee> portLoanAssigneeList = portLoanAssigneeRepository.findByAssignToUserId(userId);
        Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(userId);
        Long editUserRoleId = optionalUserRoles.get().getRoleId();
        if (tokenResponse.getRoleId() == RoleType.SuperAdmin.value() || tokenResponse.getRoleId() == RoleType.AdminTech.value()) {
            if (editUserRoleId == (RoleType.AdminOps.value()) || editUserRoleId == (RoleType.AdminFinance.value()) || editUserRoleId == (RoleType.AdminData.value())) {
                if (!childList.isEmpty()){
                    for (UserRoles userRoles : childList) {
                        userRoles.setParentUserId(mappingAdminId);
                        userRolesRepository.save(userRoles);
                    }
                }
                if (!taskRequestList.isEmpty()){
                    for (TaskRequest taskRequest : taskRequestList) {
                        taskRequestServiceUtils.saveTaskRequestHistory(taskRequest);
                        taskRequest.setAssignedTo(mappingAdminId);
                        taskRequestRepository.save(taskRequest);
                    }
                }
                if (!portLoanAssigneeList.isEmpty()){
                    PortLoanAssigneeHistory portLoanAssigneeHistory = new PortLoanAssigneeHistory();
                    for (PortLoanAssignee portLoanAssignee : portLoanAssigneeList) {
                        portLoanAssigneeHistory.setAssignToUserId(portLoanAssignee.getAssignToUserId());
                        portLoanAssigneeHistory.setAssignByUserId(portLoanAssignee.getAssignByUserId());
                        portLoanAssigneeHistory.setPortLoanDetailsId(portLoanAssignee.getPortLoanDetailsId());
                        portLoanAssigneeHistory.setPortfolioDetailsId(portLoanAssignee.getPortfolioDetailsId());
                        portLoanAssigneeHistory.setPortfolioName(portLoanAssignee.getPortfolioName());
                        portLoanAssigneeHistory.setPortfolioNumber(portLoanAssignee.getPortfolioNumber());
                        portLoanAssigneeHistory.setComments(portLoanAssignee.getComments());
                        portLoanAssigneeHistoryRepository.save(portLoanAssigneeHistory);
                        portLoanAssignee.setAssignToUserId(mappingAdminId);
                        portLoanAssigneeRepository.save(portLoanAssignee);
                    }
                }
            } else
                throw new InvalidException(ERROR_INVALID_ROLE_TYPE);
        } else
            throw new InvalidException(ERROR_INVALID_ROLE_TYPE);
    }

    @Modifying
    @Transactional
    protected void updateUserRole(Long userId, Long mappingAdminId, RoleType updatedRoleType, Long parentUserId,  TokenResponse tokenResponse) {
        User user = userRepository.findById(userId).get();
        UserRoles userRoles = userRolesRepository.findByUserId(userId).get();

        boolean isAdmin = updatedRoleType.equals(RoleType.SuperAdmin) || updatedRoleType.equals(RoleType.AdminTech) || updatedRoleType.equals(RoleType.AdminOps) ||
                updatedRoleType.equals(RoleType.AdminData) || updatedRoleType.equals(RoleType.AdminFinance);

        if (updatedRoleType.equals(RoleType.SuperAdmin))
            throw new InvalidException(ERROR_INVALID_ROLE_TYPE);

        if (tokenResponse.getRoleId() == RoleType.SuperAdmin.value() || tokenResponse.getRoleId() == RoleType.AdminTech.value()) {
            if (userRoles.getRoleId() == RoleType.AgentFinance.value() || userRoles.getRoleId() == RoleType.AgentOps.value() || userRoles.getRoleId() == RoleType.AgentData.value()) {
                if (userRoles.getRoleId() != updatedRoleType.value()) {
                    unAssignTasks(userId);
                    unAssignAgentUser(userId);
                    userRoles.setRoleId((long) updatedRoleType.value());
                } else {
                    unAssignTasks(userId);
                    unAssignAgentUser(userId);
                }
                if(isAdmin){
                    userRoles.setParentUserId(null);
                    user.setStatus(UserStatus.UNASSIGNED);
                    userRolesRepository.save(userRoles);
                } else {
                    userRoles.setParentUserId(parentUserId);
                    user.setStatus(UserStatus.ASSIGNED);
                    userRolesRepository.save(userRoles);
                }
            } else if (userRoles.getRoleId() == RoleType.TeamLeadFinance.value() || userRoles.getRoleId() == RoleType.TeamLeadData.value() || userRoles.getRoleId() == RoleType.TeamLeadOps.value()) {
                if (userRoles.getRoleId() != updatedRoleType.value()) {
                    unAssignTasks(userId);
                    unAssignTeamLeadUser(userId);
                    userRoles.setRoleId((long) updatedRoleType.value());
                } else {
                    unAssignTasks(userId);
                    unAssignTeamLeadUser(userId);
                }
                if(isAdmin){
                    userRoles.setParentUserId(null);
                    user.setStatus(UserStatus.UNASSIGNED);
                    userRolesRepository.save(userRoles);
                } else {
                    userRoles.setParentUserId(parentUserId);
                    user.setStatus(UserStatus.ASSIGNED);
                    userRolesRepository.save(userRoles);
                }
            } else if (userRoles.getRoleId() == RoleType.AdminOps.value() || userRoles.getRoleId() == RoleType.AdminFinance.value() || userRoles.getRoleId() == RoleType.AdminData.value() || userRoles.getRoleId() == RoleType.AdminTech.value()) {
                if (userRoles.getRoleId() != updatedRoleType.value()) {
                    reAssignToAdmin(userId, mappingAdminId, tokenResponse);
                    userRoles.setRoleId((long) updatedRoleType.value());
                } else
                    reAssignToAdmin(userId, mappingAdminId, tokenResponse);
                if(isAdmin){
                    userRoles.setParentUserId(null);
                    user.setStatus(UserStatus.UNASSIGNED);
                    userRolesRepository.save(userRoles);
                } else {
                    userRoles.setParentUserId(parentUserId);
                    user.setStatus(UserStatus.ASSIGNED);
                    userRolesRepository.save(userRoles);
                }
            } else
                throw new InvalidException(ERROR_INVALID_ROLE_TYPE);
        } else
            throw new InvalidException(ERROR_INVALID_ROLE_TYPE);
    }

    protected Boolean isParentRoleExist(Long roleId, Long parentUserRoleId) {
        if (roleId == RoleType.AgentData.value() && parentUserRoleId == RoleType.TeamLeadData.value())
            return Boolean.TRUE;
        else if (roleId == RoleType.TeamLeadData.value() && parentUserRoleId == RoleType.AdminData.value())
            return Boolean.TRUE;

        else if (roleId == RoleType.AgentFinance.value() && parentUserRoleId == RoleType.TeamLeadFinance.value())
            return Boolean.TRUE;
        else if (roleId == RoleType.TeamLeadFinance.value() && parentUserRoleId == RoleType.AdminFinance.value())
            return Boolean.TRUE;

        else if (roleId == RoleType.AgentOps.value() && parentUserRoleId == RoleType.TeamLeadOps.value())
            return Boolean.TRUE;
        else if (roleId == RoleType.TeamLeadOps.value() && parentUserRoleId == RoleType.AdminOps.value())
            return Boolean.TRUE;
        else
            return Boolean.FALSE;
    }

    protected UserRolesDTO assignTeamMember(Long userId, Long parentUserId) {
        Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(userId);
        if(optionalUserRoles.isEmpty())
            throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);

        UserRoles userRoles = optionalUserRoles.get();
        if (userRoles.getParentUserId() != null && userRoles.getParentUserId().equals(parentUserId))
            return userRoles.getUserRolesDTO();

        Long editUserRoleId = userRoles.getRoleId();

        if (editUserRoleId == (RoleType.AdminTech.value()) || editUserRoleId == (RoleType.AdminData.value()) || editUserRoleId == (RoleType.AdminOps.value())
                || editUserRoleId == (RoleType.AdminFinance.value()) || editUserRoleId == (RoleType.SuperAdmin.value()))
            throw new InvalidException(ERROR_PARENT_USER_NOT_ALLOWED);

        Long parentUserRoleId = userRolesRepository.findRoleIdByUserId(parentUserId);

        if (Objects.isNull(parentUserRoleId))
            throw new NotFoundException(ERROR_INVALID_PARENT_USER_ID);

        if (editUserRoleId == RoleType.TeamLeadFinance.value()) {
            if (parentUserRoleId != RoleType.AdminFinance.value())
                throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);
        } else if (editUserRoleId == RoleType.TeamLeadOps.value()) {
            if (parentUserRoleId != RoleType.AdminOps.value())
                throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);
        } else if (editUserRoleId == RoleType.TeamLeadData.value()) {
            if (parentUserRoleId != RoleType.AdminData.value())
                throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);

        } else if (editUserRoleId == RoleType.AgentFinance.value()) {
            if (parentUserRoleId != RoleType.TeamLeadFinance.value())
                throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);
        } else if (editUserRoleId == RoleType.AgentOps.value()) {
            if (parentUserRoleId != RoleType.TeamLeadOps.value())
                throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);
        } else if (editUserRoleId == RoleType.AgentData.value()) {
            if (parentUserRoleId != RoleType.TeamLeadData.value())
                throw new InvalidException(ERROR_USER_ROLE_NOT_FOUND);
        }

        userRoles.setParentUserId(parentUserId);
        userRolesRepository.save(userRoles);

        User user = isUserValid(userId);
        user.setStatus(UserStatus.ASSIGNED);
        userRepository.save(user);

        return userRoles.getUserRolesDTO();
    }
    protected List<TeamMemberResponse> fetchMemberByRoleType(List<Long> roleIds){
        List<UserRoles> roleIdList = userRolesRepository.findByRoleIdIn(roleIds);
        List<Long> userIdList = roleIdList.stream().map(userRoles -> userRoles.getUserId()).collect(Collectors.toList());
        List<User> userList = userRepository.findByIdIn(userIdList);
        return userList.stream().map(user -> new TeamMemberResponse(userRepository.findUsernameById(user.getId()), user.getId())).collect(Collectors.toList());
    }

    public void updateAccessToken(Long userId){
        List<AccessToken> accessTokenList = accessTokenRepository.findByUserIdAndIsValidTrue(userId);
        if (accessTokenList !=null && !accessTokenList.isEmpty()){
            for (AccessToken accessToken : accessTokenList) {
                accessToken.setIsValid(Boolean.FALSE);
                accessTokenRepository.save(accessToken);
            }
        }
    }
}
