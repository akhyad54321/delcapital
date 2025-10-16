package com.del.app.service.serviceImpl;


import com.del.app.dto.ActivityTrackerDTO;
import com.del.app.dto.UserDTO;
import com.del.app.dto.UserRolesDTO;
import com.del.app.entity.*;
import com.del.app.enums.*;
import com.del.app.exception.AlreadyExistsException;
import com.del.app.exception.BadRequestException;
import com.del.app.exception.InvalidException;
import com.del.app.exception.NotFoundException;
import com.del.app.queue.JMSProducer;
import com.del.app.repository.*;
import com.del.app.request.*;
import com.del.app.response.*;
import com.del.app.service.INotificationService;
import com.del.app.service.ITaskRequestService;
import com.del.app.service.IUserService;
import com.del.app.service.serviceImpl.specification.UserSpecification;
import com.del.app.service.serviceImpl.utils.UserServiceUtils;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.security.SecureRandom;
import java.util.*;
import java.util.stream.Collectors;

import static com.del.app.constants.ActivityMsgConstants.*;
import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.GeneralMsgConstants.PASSWORD_TASK_REQUEST_EXISTS;
import static com.del.app.constants.TaskRequestMsgConstants.FORGOT_PASSWORD_REQUEST_DESCRIPTION;
import static com.del.app.constants.TaskRequestMsgConstants.PASSWORD_RESET_REQUEST_TITLE;
import static com.del.app.constants.UserNotificationConstant.USER_MOBILE_COUNTRY_CODE;
import static com.del.app.constants.ValidationConstants.*;


@Service
public class UserServiceImpl extends UserServiceUtils implements IUserService {

    private static final Logger logger = LogManager.getLogger(UserServiceImpl.class);

    @Autowired
    private ActivityTrackerRepository activityTrackerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserPermissionsRepository userPermissionsRepository;

    @Autowired
    private UserRolesRepository userRolesRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private JMSProducer producer;

    @Autowired
    private TaskRequestRepository taskRequestRepository;

    @Autowired
    private INotificationService notificationService;

    @Autowired
    private ITaskRequestService taskRequestService;

    @Override
    public UserDTO addUser(UserRequest userRequest, TokenResponse tokenResponse) throws MessagingException {
        logger.info("UserServiceImpl - Inside addUser method");

        Optional<User> optionalUser = userRepository.findByEmail(userRequest.getEmail());
        if (optionalUser.isPresent() && (optionalUser.get().getEmail().equals(userRequest.getEmail())))
            throw new AlreadyExistsException(ERROR_USER_WITH_SAME_EMAIL_ALREADY_EXISTS);

        Long roleId = userRequest.getRoleId();

        if (!roleRepository.existsById(roleId))
            throw new InvalidException(ERROR_INVALID_ROLE_ID);

        UserStatus userStatus = UserStatus.ASSIGNED;
        if (roleId == RoleType.AdminData.value() || roleId == RoleType.AdminFinance.value() || roleId == RoleType.AdminOps.value() || roleId == RoleType.AdminTech.value()
                || roleId == RoleType.SuperAdmin.value())
            userStatus = UserStatus.UNASSIGNED;

        if (tokenResponse.getAuthority().equals(RoleType.AdminTech.name()) && (userRequest.getRoleId() == RoleType.SuperAdmin.value()))
            throw new BadRequestException(ERROR_INVALID_PERMISSION_AUTHORITY);

        User user = userRepository.save(new User(userRequest.getFirstname(), userRequest.getLastname(), CommonUtils.getGender(userRequest.getGender()), Long.parseLong(userRequest.getMobileNumber()),USER_MOBILE_COUNTRY_CODE,
                userRequest.getEmail(), userRequest.getLocation(), userRequest.getUsername(), CommonUtils.encodePassword(userRequest.getPassword()), userStatus,Boolean.TRUE));

        List<UserPermissionRequest> permissionIdList = new ArrayList<>();
        List<Long> userRoleIdList = new ArrayList<>();

        try {
            for (UserPermissionRequest userPermissionRequest : userRequest.getPermissionIdList()) {
                if (!permissionRepository.existsById(userPermissionRequest.getPermissionId()))
                    throw new InvalidException(ERROR_INVALID_PERMISSION_ID);

                permissionIdList.add(userPermissionRequest);
                userPermissionsRepository.save(new UserPermissions(user.getId(), userPermissionRequest.getPermissionId(), userPermissionRequest.getEditAccess()));
            }

            Long parentUserRoleId = null;

            if (roleId == RoleType.AdminData.value() || roleId == RoleType.AdminFinance.value() || roleId == RoleType.AdminOps.value() || roleId == RoleType.AdminTech.value()
                    || roleId == RoleType.SuperAdmin.value())
                userRoleIdList.add(userRolesRepository.save(new UserRoles(user.getId(), roleId, null)).getId());
            else {
                if (Objects.isNull(userRequest.getParentUserId()) || (!userRepository.existsById(userRequest.getParentUserId())))
                    throw new BadRequestException(ERROR_INVALID_PARENT_USER_ID);

                Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(userRequest.getParentUserId());

                if (optionalUserRoles.isPresent() && !(isParentRoleExist(roleId, optionalUserRoles.get().getRoleId())))
                    throw new BadRequestException(ERROR_INVALID_PARENT_USER_ROLE_ID);

                parentUserRoleId = optionalUserRoles.get().getRoleId();

                userRoleIdList.add(userRolesRepository.save(new UserRoles(user.getId(), roleId, userRequest.getParentUserId())).getId());
                user.setStatus(UserStatus.ASSIGNED);
                userRepository.save(user);
            }

            producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_ADDED_USER, ACTIVITY_COMMENT_ADDED_USER, user.getId(), tokenResponse));
            sendUsernameAndPasswordOnMail(user.getFirstname(), user.getUsername(), userRequest.getPassword(), user.getEmail());
            producer.addNotification(new NotificationRequest(user.getId(), userRequest.getUsername(), tokenResponse.getUsername(),
                    String.valueOf(CommonUtils.getRoleNew(String.valueOf(userRequest.getRoleId()))), NotificationCategory.USER_CREATION_NOTIFICATION));
            return user.getUserDTO();
        } catch (Exception ex) {
            userPermissionsRepository.deleteByUserId(user.getId());
            userRolesRepository.deleteAllById(userRoleIdList);
            userRepository.deleteById(user.getId());
            throw ex;
        }
    }

    @Override
    public List<UserDTO> getAllUser() {
        logger.info("UserServiceImpl - Inside getAllUser method");

        List<User> userList = userRepository.findAll();

        if (!userList.isEmpty())
            return userList.stream().map(User::getUserDTO).collect(Collectors.toList());
        return Collections.emptyList();
    }

    @Override
    public GenerateUsernameResponse generateUsername(GenerateUsernameRequest generateUsernameRequest, TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside generateUsername method");

        List<User> userList = userRepository.findByFirstnameAndLastname(generateUsernameRequest.getFirstname(), generateUsernameRequest.getLastname());

        GenerateUsernameResponse generateUsernameResponse = new GenerateUsernameResponse();

        if (userList.isEmpty()) {
            String username = generateUsernameRequest.getFirstname() + "." + generateUsernameRequest.getLastname();
            generateUsernameResponse.setUsername(username);

        } else {
            Long count = (long) (userList.size() + 1);
            String userName = generateUsernameRequest.getFirstname() + "." + generateUsernameRequest.getLastname() + count;
            generateUsernameResponse.setUsername(userName);
        }
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_GENERATE_USERNAME,
                ACTIVITY_COMMENT_GENERATE_USERNAME + CommonUtils.getName(generateUsernameRequest.getFirstname(),
                        generateUsernameRequest.getLastname()), (Long) null, tokenResponse));
        return generateUsernameResponse;
    }

    @Override
    public UserDTO editUser(Long userId, UpdateUserRequest updateUserRequest, TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside editUser method");

        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty())
            throw new NotFoundException(ERROR_USER_NOT_FOUND);
        User user = optionalUser.get();
        List<UserPermissionRequest> permissionIdList = new ArrayList<>();

        if(!user.getEmail().equals(updateUserRequest.getEmail()) && Boolean.TRUE.equals(userRepository.existsByEmail(updateUserRequest.getEmail())))
            throw new AlreadyExistsException(ERROR_USER_WITH_SAME_EMAIL_ALREADY_EXISTS);

        Boolean userIsActive = user.getIsActive();
        Boolean updateUserIsActive = updateUserRequest.getIsActive();
        try {
            userPermissionsRepository.deleteByUserId(userId);
            for (UserPermissionRequest userPermissionRequest : updateUserRequest.getPermissionIdList()) {
                if (!permissionRepository.existsById(userPermissionRequest.getPermissionId()))
                    throw new InvalidException(ERROR_INVALID_PERMISSION_ID);

                permissionIdList.add(userPermissionRequest);
                userPermissionsRepository.save(new UserPermissions(userId, userPermissionRequest.getPermissionId(), userPermissionRequest.getEditAccess()));
            }
            if (updateUserRequest.getUpdatedRoleType() != null)
                updateUserRole(userId, updateUserRequest.getMappingAdminId(), updateUserRequest.getUpdatedRoleType(), updateUserRequest.getParentUserId(), tokenResponse);
            user.setFirstname(updateUserRequest.getFirstname());
            user.setLastname(updateUserRequest.getLastname());
            user.setGender(CommonUtils.getGender(updateUserRequest.getGender()));
            user.setMobileNumber(Long.parseLong(updateUserRequest.getMobileNumber()));
            user.setEmail(updateUserRequest.getEmail());
            user.setLocation(updateUserRequest.getLocation());
            user.setUsername(updateUserRequest.getUsername());
            user.setIsActive(updateUserRequest.getIsActive());
            user = userRepository.save(user);
            if (Boolean.FALSE.equals(user.getIsActive()))
                updateAccessToken(user.getId());

            producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_EDITED_USER, ACTIVITY_COMMENT_EDITED_USER, userId, tokenResponse));
            if (!Objects.equals(userIsActive, updateUserIsActive)) {
                producer.addNotification(new NotificationRequest(userId, tokenResponse.getUsername(), user.getUsername(), NotificationCategory.USER_STATUS_CHANGED_NOTIFICATION));
            }
            producer.addNotification(new NotificationRequest(userId, tokenResponse.getUsername(), user.getUsername(), NotificationCategory.PROFILE_UPDATED_NOTIFICATION));
            return user.getUserDTO();
        } catch (Exception ex) {
            userPermissionsRepository.deleteByUserId(userId);
            throw ex;
        }
    }

    @Override
    public GeneratePasswordResponse generatePassword() {
        logger.info("UserServiceImpl - inside generatePassword method");

        SecureRandom random = new SecureRandom();

        StringBuilder passwordBuilder = new StringBuilder();
        passwordBuilder.append(getRandomChar(UPPER_CHARACTERS));
        passwordBuilder.append(getRandomChar(LOWER_CHARACTERS));
        passwordBuilder.append(getRandomChar(NUMERIC_CHARACTERS));
        passwordBuilder.append(getRandomChar(SPECIAL_CHARACTERS));

        String allCharacters = UPPER_CHARACTERS + LOWER_CHARACTERS + NUMERIC_CHARACTERS + SPECIAL_CHARACTERS;
        int passwordLength = MIN_LENGTH + random.nextInt(MAX_LENGTH - MIN_LENGTH + 1);

        for (int i = 4; i < passwordLength; i++) {
            passwordBuilder.append(getRandomChar(allCharacters));
        }
        return new GeneratePasswordResponse(passwordBuilder.toString());
    }

    @Override
    public UserDTO viewUser(Long userId) {
        logger.info("UserServiceImpl - Inside viewUser method");
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty())
            throw new NotFoundException(ERROR_USER_NOT_FOUND);
        UserDTO userDTO = optionalUser.get().getUserDTO();
        if (userDTO.getStatus() == UserStatus.ASSIGNED) {
            if (userDTO.getRole().equals(RoleType.AgentData.name()) || userDTO.getRole().equals(RoleType.AgentOps.name()) || userDTO.getRole().equals(RoleType.AgentFinance.name())) {
                userDTO.setTeamLeadUsername(userRepository.findUsernameById(userDTO.getParentUserId()));
                userDTO.setAdminUsername(userRepository.findUsernameById(CommonUtils.getParentUserId(userId)));
                Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(userDTO.getParentUserId());
                optionalUserRoles.ifPresent(userRoles -> userDTO.setAdminUsername(userRepository.findUsernameById(userRoles.getParentUserId())));
            } else if (userDTO.getRole().equals(RoleType.TeamLeadData.name()) || userDTO.getRole().equals(RoleType.TeamLeadOps.name()) || userDTO.getRole().equals(RoleType.TeamLeadFinance.name())) {
                userDTO.setAdminUsername(userRepository.findUsernameById(userDTO.getParentUserId()));
            }
        }
        userDTO.setPermissionResponse(CommonUtils.getPermissionDTOByUserId(userId).stream().map(permissionDTO -> new PermissionResponse(permissionDTO.getId(), permissionDTO.getPermission(), permissionDTO.getEditAccess())).collect(Collectors.toList()));
        return userDTO;
    }

    @Override
    public UserDTO viewMyProfile(TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside viewUser method");
        UserDTO userDTO = isUserValid(tokenResponse.getUserId()).getUserDTO();
        if(userDTO.getRole().equals(RoleType.AgentData.name())||userDTO.getRole().equals(RoleType.AgentFinance.name())||userDTO.getRole().equals(RoleType.AgentOps.name())){
            userDTO.setTeamLeadUsername(userRepository.findUsernameById(userDTO.getParentUserId()));
            Optional<UserRoles> optionalUserRoles = userRolesRepository.findByUserId(userDTO.getParentUserId());
            optionalUserRoles.ifPresent(userRoles -> userDTO.setAdminUsername(userRepository.findUsernameById(userRoles.getParentUserId())));
        } else if (userDTO.getRole().equals(RoleType.TeamLeadData.name())||userDTO.getRole().equals(RoleType.TeamLeadFinance.name())||userDTO.getRole().equals(RoleType.TeamLeadOps.name()))
            userDTO.setAdminUsername(userRepository.findUsernameById(userDTO.getParentUserId()));

        return userDTO;
    }

    @Override
    public Boolean resetPassword(ResetPasswordRequest resetPasswordRequest, TokenResponse tokenResponse) throws MessagingException {
        logger.info("UserServiceImpl - Inside resetPassword method");

        User user = isUserValid(resetPasswordRequest.getUserId());
        user.setPassword(CommonUtils.encodePassword(resetPasswordRequest.getNewPassword()));
        userRepository.save(user);

        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_RESET_PASSWORD, ACTIVITY_COMMENT_RESET_PASSWORD, user.getId(), tokenResponse));

        if (resetPasswordRequest.getFlag().equals(true))
            sendUsernameAndPasswordOnMail(user.getFirstname(), user.getUsername(), resetPasswordRequest.getNewPassword(), user.getEmail());

        return Boolean.TRUE;
    }

    @Override
    public Boolean removeUser(Long userId, TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside removeUser method");

        User user = isUserValid(userId);
        if (Boolean.FALSE.equals(user.getIsActive()))
            throw new InvalidException(ERROR_USER_ALREADY_DEACTIVATED);

        user.setIsActive(Boolean.FALSE);
        userRepository.save(user);

        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_REMOVE_USER, ACTIVITY_COMMENT_REMOVE_USER, user.getId(), tokenResponse));
        return Boolean.TRUE;
    }

    @Override
    public FetchUsersProfileByUserIdResponse fetchUserProfileById(Long userId) {
        logger.info("UserServiceImpl - Inside fetchUserProfileById method");
        User user = isUserValid(userId);
        String fullName = user.getFirstname() + " " + user.getLastname();
        List<ActivityTracker> activityTrackerList = activityTrackerRepository.findTop5ByCreatorIdOrderByCreationDateDesc(userId);
        List<ActivityTrackerResponse> activityTrackerResponseList = activityTrackerList.stream().map(activityTracker -> new ActivityTrackerResponse(activityTracker.getActivityName(), activityTracker.getCreationDate())).collect(Collectors.toList());
        return new FetchUsersProfileByUserIdResponse(fullName, user.getUsername(), user.getEmail(), user.getMobileNumber(), CommonUtils.getUserRolesDTOByUserId(userId), activityTrackerResponseList);
    }

    @Override
    public UpdateUserDetailsResponse updateUserDetails(UpdateUserDetailsRequest updateUserDetailsRequest, TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside updateUserDetails method");

        User user = isUserValid(tokenResponse.getUserId());

        if (updateUserDetailsRequest.getFirstname() != null) {
            if (!user.getFirstname().equals(updateUserDetailsRequest.getFirstname()))
                user.setFirstname(updateUserDetailsRequest.getFirstname());
            else
                throw new AlreadyExistsException(ERROR_FIRST_NAME_ALREADY_EXISTS);
        }

        if (updateUserDetailsRequest.getLastname() != null) {
            if (!user.getLastname().equals(updateUserDetailsRequest.getLastname()))
                user.setLastname(updateUserDetailsRequest.getLastname());
            else
                throw new AlreadyExistsException(ERROR_LAST_NAME_ALREADY_EXISTS);
        }

        if (updateUserDetailsRequest.getMobileNumber() != null) {
            if (!user.getMobileNumber().equals(updateUserDetailsRequest.getMobileNumber()))
                user.setMobileNumber(Long.parseLong(updateUserDetailsRequest.getMobileNumber()));
            else
                throw new AlreadyExistsException(ERROR_MOBILE_NUMBER_ALREADY_EXISTS);
        }

        if (updateUserDetailsRequest.getEmailId() != null) {
            if (!user.getEmail().equals(updateUserDetailsRequest.getEmailId()))
                user.setEmail(updateUserDetailsRequest.getEmailId());
            else
                throw new AlreadyExistsException(ERROR_EMAIL_ID_ALREADY_EXISTS);
        }

        user = userRepository.save(user);
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_UPDATE_USER_DETAILS, ACTIVITY_COMMENT_UPDATE_USER_DETAILS, user.getId(), tokenResponse));
        return new UpdateUserDetailsResponse(user.getFirstname(), user.getLastname(), user.getMobileNumber(), user.getEmail());
    }

    @Override
    public Map<String, AssignedUsersResponse> viewAssignedUsers(Long userId) {
        logger.info("UserServiceImpl - Inside viewAssignedUsers method");
        Optional<User> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty())
            throw new NotFoundException(ERROR_USER_NOT_FOUND);
        return getUserHierarchyDetails(userId, optionalUser.get().getUserDTO());
    }

    @Override
    public Map<String, AssignedUsersResponse> viewMyTeam(TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside viewMyTeam method");

        User user = isUserValid(tokenResponse.getUserId());
        return getUserHierarchyDetails(tokenResponse.getUserId(), user.getUserDTO());
    }

    @Override
    public Page<UserDTO> manageUsersList(ManageUserRequest manageUserRequest, TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside manageUsersList method");
        List<UserDTO> userDTOList = new ArrayList<>();
        Long parentUserId = null;
        if (manageUserRequest.getParentUsername() != null)
            parentUserId = userRepository.findIdByUsername(manageUserRequest.getParentUsername());

        if (Objects.isNull(parentUserId))
            parentUserId = 0L;

        Set<Long> userIdSet = getManageUserList(tokenResponse.getUserRoleId(),manageUserRequest.getRoleType());

        Page<User> page = userRepository.findAll(UserSpecification.manageUserList(manageUserRequest, parentUserId, userIdSet), manageUserRequest.getPageable());

        Page<UserDTO> userDTOPage = page.map(User::getUserDTO);
        for (UserDTO userDTO : userDTOPage.getContent()) {
            if (userDTO.getParentUserId() == null)
                userDTOList.add(userDTO);
            else {
                userDTO.setParentUsername(userRepository.findUsernameById(userDTO.getParentUserId()));
                userDTOList.add(userDTO);
            }
        }
        return new PageImpl<>(userDTOList, manageUserRequest.getPageable(), page.getTotalElements());
    }

    @Override
    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest forgotPasswordRequest) throws MessagingException {
        logger.info("UserServiceImpl - Inside forgotPassword method");

        User user = userRepository.findByEmail(forgotPasswordRequest.getEmailId())
                .orElseThrow(()->new NotFoundException(ERROR_USER_NOT_FOUND));

        UserRoles userRoles = userRolesRepository.findByUserId(user.getId())
                .orElseThrow(()->new NotFoundException(ERROR_USER_ROLE_NOT_FOUND));

        if (userRoles.getRoleId() == RoleType.SuperAdmin.value()) {
            String mobileNumber = user.getMobileNumber().toString();
            String emailId = user.getEmail();
            String emailUuid = notificationService.sendOtpOnEmail(new OtpOnEmailRequest(forgotPasswordRequest.getEmailId()));
            String SMSUuid  = notificationService.sendOtpOnNumber(new OtpOnMobileNoRequest(user.getId(), userRoles.getRoleId(), user.getMobileNumber(), user.getEmail())).getUuid();
            return new ForgotPasswordResponse(emailUuid, SMSUuid, null,CommonUtils.getRoleNew(userRoles.getRoleId().toString()),
                    "*".repeat(mobileNumber.length() - 3) + mobileNumber.substring(mobileNumber.length() - 3),
                    emailId.substring(0, 3) + "*".repeat(emailId.length() - 3));
        }

        if (Boolean.FALSE.equals(taskRequestRepository.existsByAssignedToAndRequestTypeAndRequestStatus(user.getId(), RequestType.FORGOT_PASSWORD_REQUEST,RequestStatusType.PENDING))) {
            String delRequestNumber = taskRequestService.getDelRequestNumber();
            TaskRequest taskRequest = new TaskRequest(delRequestNumber, RequestType.FORGOT_PASSWORD_REQUEST,FORGOT_PASSWORD_REQUEST_DESCRIPTION ,
                    RequestStatusType.PENDING, ApprovalStatus.PENDING,SeverityType.LOW, PASSWORD_RESET_REQUEST_TITLE, userRoles.getUserId());
            taskRequest.setCreatedBy(String.valueOf(user.getId()));
            taskRequestRepository.save(taskRequest);
            producer.addNotification(new NotificationRequest(taskRequest.getDelRequestNumber(),taskRequest.getAssignedTo(),user.getUsername(),CommonUtils.getRoleByUserId(taskRequest.getAssignedTo()),NotificationCategory.TASK_REQUEST_CREATED_NOTIFICATION));
            return new ForgotPasswordResponse(null, null, delRequestNumber, CommonUtils.getRoleNew(userRoles.getRoleId().toString()));

        } else
            throw new AlreadyExistsException(PASSWORD_TASK_REQUEST_EXISTS);
    }

    @Override
    public List<AssignParentResponse> assignParent(RoleType role, TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside assignParent method");

        UserRoles userRoles = userRolesRepository.findById(tokenResponse.getUserRoleId())
                .orElseThrow(() -> new NotFoundException(ERROR_USER_ROLE_NOT_FOUND));

        if (userRoles.getRoleId() == RoleType.SuperAdmin.value() || userRoles.getRoleId() == RoleType.AdminTech.value()) {
            if (role.value() == RoleType.TeamLeadFinance.value()) {
                List<UserRoles> adminList = userRolesRepository.findAllByRoleId((long) RoleType.AdminFinance.value());
                adminList.removeIf(inactiveAdmin -> !userRepository.existByIsActiveById(inactiveAdmin.getUserId()));
                return assignParentResponse(adminList);
            } else if (role.value() == RoleType.TeamLeadData.value()) {
                List<UserRoles> adminList = userRolesRepository.findAllByRoleId((long) RoleType.AdminData.value());
                adminList.removeIf(inactiveAdmin -> !userRepository.existByIsActiveById(inactiveAdmin.getUserId()));
                return assignParentResponse(adminList);
            } else if (role.value() == RoleType.TeamLeadOps.value()) {
                List<UserRoles> adminList = userRolesRepository.findAllByRoleId((long) RoleType.AdminOps.value());
                adminList.removeIf(inactiveAdmin -> !userRepository.existByIsActiveById(inactiveAdmin.getUserId()));
                return assignParentResponse(adminList);

            } else if (role.value() == RoleType.AgentFinance.value()) {
                List<UserRoles> teamLeadList = userRolesRepository.findAllByRoleId((long) RoleType.TeamLeadFinance.value());
                teamLeadList.removeIf(inactiveTeamLead -> !userRepository.existByIsActiveById(inactiveTeamLead.getUserId()));
                return assignParentResponse(teamLeadList);
            } else if (role.value() == RoleType.AgentData.value()) {
                List<UserRoles> teamLeadList = userRolesRepository.findAllByRoleId((long) RoleType.TeamLeadData.value());
                teamLeadList.removeIf(inactiveTeamLead -> !userRepository.existByIsActiveById(inactiveTeamLead.getUserId()));
                return assignParentResponse(teamLeadList);
            } else if (role.value() == RoleType.AgentOps.value()) {
                List<UserRoles> teamLeadList = userRolesRepository.findAllByRoleId((long) RoleType.TeamLeadOps.value());
                teamLeadList.removeIf(inactiveTeamLead -> !userRepository.existByIsActiveById(inactiveTeamLead.getUserId()));
                return assignParentResponse(teamLeadList);
            } else
                throw new InvalidException(ERROR_PARENT_USER_NOT_ALLOWED);

        } else throw new InvalidException(ERROR_INVALID_USER_ROLE_ID);

    }

    @Override
    public List<TeamMemberResponse> fetchAllMember(TokenResponse tokenResponse,Long roleId) {
        logger.info("UserServiceImpl - Inside fetchAllMember method");

        if (tokenResponse.getAuthority().equals(RoleType.SuperAdmin.name())) {
            List<Long> adminRoleIdList  = roleId != null ? List.of(roleId) : List.of((long) RoleType.AdminOps.value(),(long) RoleType.AdminData.value(),(long) RoleType.AdminFinance.value(), (long) RoleType.AdminTech.value());
            List<UserRoles> adminList = userRolesRepository.findByRoleIdIn(adminRoleIdList);
            return adminList.stream().map(userRoles -> new TeamMemberResponse(userRepository.findUsernameById(userRoles.getUserId()), userRoles.getUserId())).collect(Collectors.toList());
        } else if (tokenResponse.getAuthority().equals(RoleType.AdminTech.name())) {
            List<Long> adminRoleIdList  = roleId != null ? List.of(roleId) : List.of((long) RoleType.AdminOps.value(),(long) RoleType.AdminData.value(),(long) RoleType.AdminFinance.value());
            List<UserRoles> adminList = userRolesRepository.findByRoleIdIn(adminRoleIdList);
            return adminList.stream().map(userRoles -> new TeamMemberResponse(userRepository.findUsernameById(userRoles.getUserId()), userRoles.getUserId())).collect(Collectors.toList());
        }else if (tokenResponse.getAuthority().equals(RoleType.AdminData.name())) {
            List<UserRoles> adminList = userRolesRepository.findAllByRoleId((long) RoleType.AdminOps.value());
            return adminList.stream().map(userRoles -> new TeamMemberResponse(userRepository.findUsernameById(userRoles.getUserId()), userRoles.getUserId())).collect(Collectors.toList());
        }else {
            List<UserRoles> userRoleList = userRolesRepository.findAllByParentUserId(tokenResponse.getUserId());
            return userRoleList.stream().map(userRoles -> new TeamMemberResponse(userRepository.findUsernameById(userRoles.getUserId()), userRoles.getUserId())).collect(Collectors.toList());
        }
    }

    @Override
    public List<TeamMemberResponse> fetchAllMemberByRequestType(RequestType requestType, TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside fetchAllMemberByRoleType method");
        if (requestType.equals(RequestType.SETTLEMENT_REQUEST) || requestType.equals(RequestType.NOC_REQUEST) || requestType.equals(RequestType.ACCOUNT_SETTLEMENT_REQUEST)
                || requestType.equals(RequestType.ACCOUNT_CLOSURE_REQUEST) || requestType.equals(RequestType.UPDATE_LOAN_DETAILS_REQUEST) || requestType.equals(RequestType.ACCOUNT_SUPPRESSED_REQUEST))
            return fetchMemberByRoleType(Arrays.asList((long) RoleType.AdminData.value()));
        else if (requestType.equals(RequestType.PAYMENT_DIRECT_TRANSFER_REQUEST) || requestType.equals(RequestType.CHANGE_TRANSACTION_REQUEST))
            return fetchMemberByRoleType(Arrays.asList((long) RoleType.AdminFinance.value()));
        else if (requestType.equals(RequestType.CHANGE_PROFILE_REQUEST) || requestType.equals(RequestType.FORGOT_PASSWORD_REQUEST))
            return fetchMemberByRoleType(Arrays.asList((long) RoleType.AdminTech.value()));
        else if (requestType.equals(RequestType.PORTFOLIO_APPROVAL_REQUEST))
            return fetchMemberByRoleType(Arrays.asList((long) RoleType.AdminData.value()));
        else
            throw new NotFoundException(ERROR_REQUEST_TYPE);
    }

    @Override
    public UserRolesDTO changeReportingManager(ChangeReportingManagerRequest changeReportingManagerRequest, TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside changeReportingManager method");

        isUserValid(changeReportingManagerRequest.getUserId());
        isUserValid(changeReportingManagerRequest.getParentUserId());

        UserRolesDTO userRolesDTO = assignTeamMember(changeReportingManagerRequest.getUserId(), changeReportingManagerRequest.getParentUserId());
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_CHANGE_REPORTING_MANAGER, ACTIVITY_COMMENT_CHANGE_REPORTING_MANAGER, changeReportingManagerRequest.getUserId(), tokenResponse));

        return userRolesDTO;
    }

    @Override
    public UserRolesDTO assignTeamMember(AddTeamMemberRequest addTeamMemberRequest, TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside assignTeamMember method");

        isUserValid(addTeamMemberRequest.getUserId());
        isUserValid(addTeamMemberRequest.getParentUserId());

        if (userRepository.findUserStatusById(addTeamMemberRequest.getUserId()) != UserStatus.UNASSIGNED)
            throw new InvalidException(ERROR_USER_ALREADY_ASSIGNED);

        UserRolesDTO userRolesDTO = assignTeamMember(addTeamMemberRequest.getUserId(), addTeamMemberRequest.getParentUserId());
        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_ASSIGNED_TEAM_MEMBER, ACTIVITY_COMMENT_ASSIGNED_TEAM_MEMBER, addTeamMemberRequest.getUserId(), tokenResponse));

        producer.addNotification(new NotificationRequest(addTeamMemberRequest.getUserId(), tokenResponse.getUsername(), NotificationCategory.USER_ASSIGNED_NOTIFICATION));
        return userRolesDTO;
    }

    @Override
    public List<UserDTO> getUnassignedUsersByRole(RoleType roleType) {
        logger.info("UserServiceImpl - Inside getUnassignedUsersByRole method");
        List<User> unassignedUsers = userRepository.findUnassignedUsersByRole((long) roleType.value(),Boolean.TRUE);
        return unassignedUsers.stream().map(User::getUserDTO).collect(Collectors.toList());
    }

    @Override
    public Boolean unAssignTeamMember(Long userId, TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside unAssignTeamMember method");

        isUserValid(userId);

        UserRoles userRoles = userRolesRepository.findByUserId(userId)
                .orElseThrow(()-> new NotFoundException(ERROR_USER_ROLE_NOT_FOUND));

        Long editUserRoleId = userRoles.getRoleId();

        if (editUserRoleId == (RoleType.AdminData.value()) || editUserRoleId == (RoleType.AdminOps.value())
                || editUserRoleId == (RoleType.SuperAdmin.value()) || editUserRoleId == RoleType.AdminFinance.value() || editUserRoleId == (RoleType.AdminTech.value()))
            throw new InvalidException(ERROR_INVALID_CANNOT_UNASSIGN_USER);

        producer.addNotification(new NotificationRequest(userId, tokenResponse.getUsername(), NotificationCategory.USER_UNASSIGNED_NOTIFICATION));
        if (tokenResponse.getRoleId() == (RoleType.AdminTech.value()) || tokenResponse.getRoleId() == (RoleType.SuperAdmin.value())) {
            if (editUserRoleId == (RoleType.AgentData.value()) || editUserRoleId == (RoleType.AgentOps.value()) || editUserRoleId == (RoleType.AgentFinance.value())) {
                    unAssignTasks(userId);
                    unAssignAgentUser(userId);

            } else if (editUserRoleId == (RoleType.TeamLeadData.value()) || editUserRoleId == (RoleType.TeamLeadOps.value()) || editUserRoleId == (RoleType.TeamLeadFinance.value())) {
                    unAssignTasks(userId);
                    unAssignTeamLeadUser(userId);

            } else
                throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);

        } else
            throw new InvalidException(ERROR_INVALID_ROLE_TYPE);

        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_UNASSIGNED_TEAM_MEMBER, ACTIVITY_COMMENT_UNASSIGNED_TEAM_MEMBER, userId, tokenResponse));

        return Boolean.TRUE;
    }

    @Override
    public Boolean changePassword(ChangePasswordRequest changePasswordRequest, TokenResponse tokenResponse) throws MessagingException {
        logger.info("UserServiceImpl - Inside changePassword method");

        User user = userRepository.findById(tokenResponse.getUserId())
                .orElseThrow(() -> new NotFoundException(ERROR_USER_NOT_FOUND));

        if (Boolean.FALSE.equals(user.getIsFirstTime())) {
            if (changePasswordRequest.getOldPassword()==null)
                throw new InvalidException(ERROR_ENTER_VALID_PASSWORD);

            if (CommonUtils.checkPassword(changePasswordRequest.getNewPassword(), user.getPassword()))
                throw new InvalidException(ERROR_OLD_PASSWORD_AND_NEW_PASSWORD_CANNOT_BE_THE_SAME);

            if (!CommonUtils.checkPassword(changePasswordRequest.getOldPassword(), user.getPassword()))
                throw new InvalidException(ERROR_INCORRECT_PASSWORD);
        }

        if (changePasswordRequest.getNewPassword().toLowerCase().contains(user.getFirstname().toLowerCase() + user.getLastname().toLowerCase()) ||
                changePasswordRequest.getNewPassword().contains(user.getMobileNumber().toString()) ||
                changePasswordRequest.getNewPassword().toLowerCase().contains(user.getEmail().toLowerCase()))
            throw new InvalidException(ERROR_PASSWORD_SHOULD_NOT_CONTAINS_DEFINED_CONDITIONS);

        user.setPassword(CommonUtils.encodePassword(changePasswordRequest.getNewPassword()));
        if (Boolean.TRUE.equals(user.getIsFirstTime()))
            user.setIsFirstTime(Boolean.FALSE);
        userRepository.save(user);

        sendUsernameAndPasswordOnMail(user.getFirstname(), user.getUsername(), changePasswordRequest.getNewPassword(), user.getEmail());

        producer.addActivityTracker(new ActivityTrackerDTO(ACTIVITY_CHANGE_PASSWORD, ACTIVITY_COMMENT_CHANGE_PASSWORD, user.getId(), tokenResponse));
        return Boolean.TRUE;
    }

    @Override
    public List<AssignParentResponse> fetchAdminList(Long userId){
        logger.info("UserServiceImpl - Inside fetchAdminList method");

        isUserValid(userId);
        Long roleId = userRolesRepository.findRoleIdByUserId(userId);
        List<UserRoles> userRolesList = userRolesRepository.findAllByRoleId(roleId);
        userRolesList.removeIf(userRoles -> Objects.equals(userRoles.getUserId(), userId));
        return assignParentResponse(userRolesList);
    }

    @Override
    public User findDistinctUser(String firstname){
        logger.info("UserServiceImpl - Inside findDistinctUser method");

        User optionalUser = userRepository.findDistinctByFirstname(firstname);
        if (optionalUser == null)
            throw new NotFoundException("DISTINCT USER NOT FOUND");
        return optionalUser;
    }

    @Override
    public List<TeamLeadersResponse> fetchTeamLeaders(TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside fetchTeamLeaders method");

        List<TeamLeadersResponse> teamLeadersResponseList = new ArrayList<>();
        List<RoleType> roleTypeList = new ArrayList<>();
        Set<Long> teamLeadersUserIdSet = new HashSet<>();
        if(tokenResponse.getAuthority().equals(RoleType.AdminOps.name())){
            roleTypeList.add(RoleType.TeamLeadOps);
            teamLeadersUserIdSet = fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(),roleTypeList,Boolean.FALSE);
            teamLeadersResponseList = teamLeadersUserIdSet.stream().map(userId -> new TeamLeadersResponse(userId,userRepository.findUsernameById(userId))).collect(Collectors.toList());
            return teamLeadersResponseList;
        }
        if(tokenResponse.getAuthority().equals(RoleType.AdminFinance.name())){
            roleTypeList.add(RoleType.TeamLeadFinance);
            teamLeadersUserIdSet = fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(),roleTypeList,Boolean.FALSE);
            teamLeadersResponseList = teamLeadersUserIdSet.stream().map(userId -> new TeamLeadersResponse(userId,userRepository.findUsernameById(userId))).collect(Collectors.toList());
            return teamLeadersResponseList;
        }
        if(tokenResponse.getAuthority().equals(RoleType.AdminData.name())){
            roleTypeList.add(RoleType.TeamLeadData);
            teamLeadersUserIdSet = fetchUserIdSetByUserRoleIdAndRoleTypeList(tokenResponse.getUserRoleId(),roleTypeList,Boolean.FALSE);
            logger.info(teamLeadersUserIdSet);
            teamLeadersResponseList = teamLeadersUserIdSet.stream().map(userId -> new TeamLeadersResponse(userId,userRepository.findUsernameById(userId))).collect(Collectors.toList());
            logger.info(teamLeadersResponseList);
            return teamLeadersResponseList;
        }
         throw new NotFoundException(ERROR_USER_ROLE_NOT_FOUND);
    }

    @Override
    public List<AgentResponse> fetchAgents(FetchAgentsRequest fetchAgentsRequest) {
        logger.info("UserServiceImpl - Inside fetchAgents method");

        if(fetchAgentsRequest.getTeamLeadUserIdList() == null || fetchAgentsRequest.getTeamLeadUserIdList().isEmpty())
            throw new InvalidException(ERROR_EMPTY_LIST);

        List<AgentResponse> agentResponseList = new ArrayList<>();
        for(Long teamLeadUserId : fetchAgentsRequest.getTeamLeadUserIdList()){
            List<RoleType> roleTypeList = new ArrayList<>();
            Set<Long> agentUserIdSet = new HashSet<>();
            Long userRoleId = userRolesRepository.findIdByUserId(teamLeadUserId);
            String roleType = CommonUtils.getRoleByUserId(teamLeadUserId);

            if(roleType.equals(RoleType.TeamLeadOps.name())){
                roleTypeList.add(RoleType.AgentOps);
                agentUserIdSet = fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoleId,roleTypeList,Boolean.FALSE);
                agentResponseList.addAll(agentUserIdSet.stream().map(userId -> new AgentResponse(userId,userRepository.findUsernameById(userId))).collect(Collectors.toList()));
            }
            if(roleType.equals(RoleType.TeamLeadFinance.name())){
                roleTypeList.add(RoleType.AgentFinance);
                agentUserIdSet = fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoleId,roleTypeList,Boolean.FALSE);
                agentResponseList.addAll(agentUserIdSet.stream().map(userId -> new AgentResponse(userId,userRepository.findUsernameById(userId))).collect(Collectors.toList()));
            }
            if(roleType.equals(RoleType.TeamLeadData.name())){
                roleTypeList.add(RoleType.AgentData);
                agentUserIdSet = fetchUserIdSetByUserRoleIdAndRoleTypeList(userRoleId,roleTypeList,Boolean.FALSE);
                agentResponseList.addAll(agentUserIdSet.stream().map(userId -> new AgentResponse(userId,userRepository.findUsernameById(userId))).collect(Collectors.toList()));
            }
        }
        return agentResponseList;
    }

    @Override
    public List<TeamMemberResponse> fetchAllUsers(TokenResponse tokenResponse) {
        logger.info("UserServiceImpl - Inside fetchAllUsers method");
        List<User> userList = userRepository.findAll();
        userList.removeIf(user -> user == userRepository.findById(tokenResponse.getUserId()).get());
        return userList.stream().map(u->new TeamMemberResponse(u.getUsername(),u.getId())).collect(Collectors.toList());
    }

    @Override
    public Boolean setIsFirstTime(Long userId) {
        logger.info("UserServiceImpl - Inside setIsFirstTime method");

        User user = userRepository.findById(userId)
                .orElseThrow(()->new NotFoundException(ERROR_USER_NOT_FOUND));

        if (Boolean.TRUE.equals(user.getIsFirstTime()))
            user.setIsFirstTime(Boolean.FALSE);
        userRepository.save(user);
        return Boolean.TRUE;
    }

}
