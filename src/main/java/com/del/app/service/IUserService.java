package com.del.app.service;

import com.del.app.dto.UserDTO;
import com.del.app.dto.UserRolesDTO;
import com.del.app.enums.RequestType;
import com.del.app.entity.User;
import com.del.app.enums.RoleType;
import com.del.app.request.*;
import com.del.app.response.*;
import org.springframework.data.domain.Page;

import javax.mail.MessagingException;
import java.util.List;
import java.util.Map;

public interface IUserService {
    UserDTO addUser(UserRequest userRequest,TokenResponse tokenResponse) throws MessagingException;

    List<UserDTO> getAllUser();

    UserDTO editUser(Long userId, UpdateUserRequest updateUserRequest, TokenResponse tokenResponse);

    GenerateUsernameResponse generateUsername(GenerateUsernameRequest usernameRequest,TokenResponse tokenResponse);

    GeneratePasswordResponse generatePassword();

    UserDTO viewUser(Long userId);
    UserDTO viewMyProfile(TokenResponse tokenResponse);

    Boolean resetPassword(ResetPasswordRequest resetPasswordRequest,TokenResponse tokenResponse) throws MessagingException;

    Boolean removeUser(Long userId, TokenResponse tokenResponse);

    FetchUsersProfileByUserIdResponse fetchUserProfileById(Long userId);

    UpdateUserDetailsResponse updateUserDetails(UpdateUserDetailsRequest updateUserDetailsRequest, TokenResponse tokenResponse);

    Map<String, AssignedUsersResponse> viewAssignedUsers(Long userId);

    Map<String, AssignedUsersResponse> viewMyTeam(TokenResponse tokenResponse);

    Page<UserDTO> manageUsersList(ManageUserRequest manageUserRequest,TokenResponse tokenResponse);

    ForgotPasswordResponse forgotPassword(ForgotPasswordRequest forgotPasswordRequest) throws MessagingException;

    List<AssignParentResponse> assignParent(RoleType role, TokenResponse tokenResponse);

    List<TeamMemberResponse> fetchAllMember(TokenResponse tokenResponse,Long roleId);
    List<TeamMemberResponse> fetchAllMemberByRequestType(RequestType requestType , TokenResponse tokenResponse);

    UserRolesDTO changeReportingManager(ChangeReportingManagerRequest changeReportingManagerRequest, TokenResponse tokenResponse);

    List<UserDTO> getUnassignedUsersByRole(RoleType roleId);

    UserRolesDTO assignTeamMember(AddTeamMemberRequest addTeamMemberRequest,TokenResponse tokenResponse);

    Boolean unAssignTeamMember(Long userId, TokenResponse tokenResponse);

    Boolean changePassword(ChangePasswordRequest changePasswordRequest,TokenResponse tokenResponse) throws MessagingException;

    List<AssignParentResponse> fetchAdminList(Long userId);

    User findDistinctUser(String firstname);

    List<TeamLeadersResponse> fetchTeamLeaders(TokenResponse tokenResponse);
    List<AgentResponse> fetchAgents(FetchAgentsRequest fetchAgentsRequest);
    List<TeamMemberResponse> fetchAllUsers(TokenResponse tokenResponse);
    Boolean setIsFirstTime(Long userId);
}
