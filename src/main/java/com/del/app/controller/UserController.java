package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.dto.UserDTO;
import com.del.app.enums.RequestType;
import com.del.app.enums.RoleType;
import com.del.app.enums.UserStatus;
import com.del.app.request.*;
import com.del.app.service.IUserService;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.ResponseEntityUtils;
import io.swagger.annotations.ApiOperation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

import static com.del.app.constants.GeneralMsgConstants.*;
import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;

@RestController
@RequestMapping("/v1/user")
public class UserController {

    private static final Logger logger = LogManager.getLogger(UserController.class);

    @Autowired
    IUserService userService;

    @PostMapping("/add")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminTech ONLY")
    public ResponseEntity<ResponseDTO> addUser(@RequestBody @Valid UserRequest userRequest,HttpServletRequest request) throws MessagingException {
        logger.info("UserController- inside addUser method");
        return ResponseEntityUtils.get(userService.addUser(userRequest,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_USER_ADDED);
    }

    @PostMapping("/edit-user/{userId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminTech ONLY")
    public ResponseEntity<ResponseDTO> editUser(@PathVariable long userId, @RequestBody @Valid UpdateUserRequest updateUserRequest, HttpServletRequest request){
        logger.info("UserController- inside editUser method");
        return ResponseEntityUtils.get(userService.editUser(userId,updateUserRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_USER_UPDATED);
    }

    @GetMapping("/get-all-user")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminTech ONLY")
    public List<UserDTO> getAllUser() {
        logger.info("UserController- inside getAllUser method");
        return userService.getAllUser();
    }

    @PostMapping("/generate-username")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminTech ONLY")
    public ResponseEntity<ResponseDTO> generateUsername(@RequestBody @Valid GenerateUsernameRequest usernameRequest,HttpServletRequest request) {
        logger.info("UserController- inside generateUsername method");
        return ResponseEntityUtils.get(userService.generateUsername(usernameRequest,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_USERNAME_SUCCESS);
    }

    @GetMapping("/generate-password")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminTech ONLY")
    public ResponseEntity<ResponseDTO> generatePassword() {
        logger.info("UserController- inside generatePassword method");
        return ResponseEntityUtils.get(userService.generatePassword(), MSG_PASSWORD_SUCCESS);
    }

    @GetMapping("/view-user/{userId}")
    @ApiOperation(value = "This api can be access to all users")
    public ResponseEntity<ResponseDTO> viewUser(@PathVariable Long userId){
        logger.info("UserController - Inside viewUser method");
        return ResponseEntityUtils.get(userService.viewUser(userId),MSG_SUCCESS);
    }

    @GetMapping("/view-my-profile")
    @ApiOperation(value = "This api can be access to all users")
    public ResponseEntity<ResponseDTO> viewMyProfile(HttpServletRequest request){
        logger.info("UserController - Inside viewMyProfile method");
        return ResponseEntityUtils.get(userService.viewMyProfile(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))),MSG_SUCCESS);
    }

    @PostMapping("/reset-password")
    @ApiOperation(value = "This Activity is been Tracked. This api can be access to all users")
    public ResponseEntity<ResponseDTO> resetPassword(@RequestBody @Valid ResetPasswordRequest resetPasswordRequest, HttpServletRequest request) throws MessagingException {
        logger.info("UserController - Inside resetPassword method");
        return ResponseEntityUtils.get(userService.resetPassword(resetPasswordRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PASSWORD_CHANGE);
    }

    @DeleteMapping("/remove-user/{userId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminTech ONLY")
    public ResponseEntity<ResponseDTO> removeUser(@PathVariable Long userId,HttpServletRequest request){
        logger.info("UseController - Inside removeUser method");
        return ResponseEntityUtils.get(userService.removeUser(userId, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_REMOVE_USER);
    }

    @GetMapping("/fetch-user-profile-by-id")
    @ApiOperation(value = "This api can be access to all users")
    public ResponseEntity<ResponseDTO> fetchUserProfileById(HttpServletRequest request){
        logger.info("UserController - Inside fetchUserProfileById method");
        return ResponseEntityUtils.get(userService.fetchUserProfileById(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)).getUserId()), MSG_USER_PROFILE_FETCH_SUCCESSFULLY);
    }

    @PutMapping("/update-user-details")
    @ApiOperation(value = "This Activity is been Tracked. This api can be access to all users")
    public ResponseEntity<ResponseDTO> updateUserDetails(@RequestBody @Valid UpdateUserDetailsRequest updateUserDetailsRequest, HttpServletRequest request){
        logger.info("UserController- inside updateUserDetails method");
        return ResponseEntityUtils.get(userService.updateUserDetails(updateUserDetailsRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_USER_UPDATED);
    }

    @GetMapping("/view-assigned-users/{userId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance')" +
            "or hasRole('TeamLeadData') or hasRole('TeamLeadOps') or hasRole('TeamLeadFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminTech ONLY")
    public ResponseEntity<ResponseDTO> viewAssignedUsers(@PathVariable Long userId){
        logger.info("UserController - Inside viewAssignedUsers method");
        return ResponseEntityUtils.get(userService.viewAssignedUsers(userId), MSG_USERS_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/view-my-team")
    public ResponseEntity<ResponseDTO> viewMyTeam(HttpServletRequest request){
        logger.info("UserController - Inside viewMyTeam method");
        return ResponseEntityUtils.get(userService.viewMyTeam(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_SUCCESS);
    }

    @GetMapping
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance') ")
    @ApiOperation(value = "Auth - SuperAdmin, AdminTech, AdminData, AdminOps, AdminFinance ONLY")
    public ResponseEntity<ResponseDTO> manageUsersList(final Pageable pageable, @RequestParam(required = false,name="username") String username,
                                                       @RequestParam(required = false, name = "userStatus") List<Boolean> userStatusList,
                                                       @RequestParam(required = false, name = "roleType") List<RoleType> roleType ,
                                                       @RequestParam(required = false,name = "assignStatus")List<UserStatus> assignedStatusList,
                                                       HttpServletRequest request,
                                                       @RequestParam(required = false, name = "firstname") String firstname,
                                                       @RequestParam(required = false, name = "lastname") String lastname,
                                                       @RequestParam(required = false, name = "email") String email,
                                                       @RequestParam(required = false, name = "mobileNumber") Long mobileNumber,
                                                       @RequestParam(required = false, name = "parentUsername") String parentUsername) {
        logger.info("UserController - Inside manageUsersList method");
        return ResponseEntityUtils.get(userService.manageUsersList(new ManageUserRequest(pageable,username,userStatusList,roleType,assignedStatusList,firstname,lastname,email,mobileNumber,parentUsername),CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_USERS_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/forgot-password")
    @ApiOperation("This api can be access to all users")
    public ResponseEntity<ResponseDTO> forgotPassword(@RequestBody @Valid ForgotPasswordRequest forgotPasswordRequest) throws MessagingException {
        logger.info("UserController - Inside forgotPassword method");
        return ResponseEntityUtils.get(userService.forgotPassword(forgotPasswordRequest), MSG_TASK_REQUEST_CREATED);
    }

    //This api will give list of user which can be assigned as parent to particular role type
    @GetMapping("/assign-parent")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminTech ONLY")
    public ResponseEntity<ResponseDTO> assignParent(@RequestParam(name = "role") RoleType role, HttpServletRequest request ){
        logger.info("UserController - Inside assignParent method");
        return  ResponseEntityUtils.get(userService.assignParent(role,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))),MSG_USERS_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/fetch-all-member")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech') or hasRole('AdminData') or hasRole('AdminOps') or hasRole('AdminFinance')" +
            "or hasRole('TeamLeadData') or hasRole('TeamLeadOps') or hasRole('TeamLeadFinance')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminTech, AdminData, AdminOps, AdminFinance, TeamLeadData, TeamLeadOps, TeamLeadFinance ONLY")
    public ResponseEntity<ResponseDTO> fetchAllMember(@RequestParam(name = "roleId",required = false)Long roleId,HttpServletRequest request) {
        logger.info("UserController - Inside fetchAllMember method");
        return ResponseEntityUtils.get(userService.fetchAllMember(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)),roleId), MSG_ALL_MEMBERS_FETCHED);
    }

    @GetMapping("/fetch-all-member-by-requestType")
    public ResponseEntity<ResponseDTO> fetchAllMemberByRequestType(@RequestParam(name = "requestType")RequestType requestType, HttpServletRequest request){
        logger.info("UserController - Inside fetchAllMemberByRoleType method");
        return ResponseEntityUtils.get(userService.fetchAllMemberByRequestType(requestType, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_ALL_MEMBERS_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/change-reporting-manager")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminTech ONLY")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    public ResponseEntity<ResponseDTO> changeReportingManager(@RequestBody @Valid ChangeReportingManagerRequest changeReportingManagerRequest, HttpServletRequest request){
        logger.info("UserController- Inside changeReportingManager method");
        return ResponseEntityUtils.get(userService.changeReportingManager(changeReportingManagerRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_USER_UPDATED);
    }

    @GetMapping("/get-unassigned-team-members/{role}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminTech ONLY")
    public ResponseEntity<ResponseDTO> getUnassignedUsersByRole(@PathVariable("role") RoleType role){
        logger.info("UserController- Inside getUnassignedUsersByRole method");
        return ResponseEntityUtils.get(userService.getUnassignedUsersByRole(role), MSG_ALL_UNASSIGNED_MEMBERS_FETCHED);
    }

    @PostMapping("/assign-team-member")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminTech ONLY")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    public ResponseEntity<ResponseDTO> assignTeamMember(@RequestBody @Valid AddTeamMemberRequest addTeamMemberRequest, HttpServletRequest request){
        logger.info("UserController- Inside assignTeamMember method");
        return ResponseEntityUtils.get(userService.assignTeamMember(addTeamMemberRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_ASSIGNED_MEMBERS_SUCCESS);
    }

    @PostMapping("/unassign-team-member/{userId}")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminTech ONLY")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    public ResponseEntity<ResponseDTO> unAssignTeamMember(@PathVariable("userId") Long userId, HttpServletRequest request){
        logger.info("UserController- Inside unAssignTeamMember method");
        return ResponseEntityUtils.get(userService.unAssignTeamMember(userId, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_UNASSIGNED_MEMBERS_SUCCESS);
    }

    @PostMapping("/change-password")
    @ApiOperation(value = "This Activity is been Tracked. This api can be access to all users")
    public ResponseEntity<ResponseDTO> changePassword(@RequestBody @Valid ChangePasswordRequest changePasswordRequest, HttpServletRequest request) throws MessagingException {
        logger.info("UserController - Inside changePassword method");
        return ResponseEntityUtils.get(userService.changePassword(changePasswordRequest, CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_PASSWORD_CHANGED);
    }

    @GetMapping("/fetch-admin-list/{userId}")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminTech')")
    @ApiOperation(value = "Auth - SuperAdmin, AdminTech ONLY")
    public ResponseEntity<ResponseDTO> fetchAdminList(@PathVariable("userId") Long userId){
        logger.info("UserController - Inside fetchAdminList method");
        return ResponseEntityUtils.get(userService.fetchAdminList(userId), MSG_ADMIN_LIST_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/distinct/user")
    public ResponseEntity<ResponseDTO> findDistinctUser(@RequestParam(name = "firstname") String firstname){
        logger.info("UserController - Inside findDistinctUser method");
        return ResponseEntityUtils.get(userService.findDistinctUser(firstname), "Distinct user fetch Successfully");
    }

    @GetMapping("/fetch-team-leaders")
    public ResponseEntity<ResponseDTO> fetchTeamLeaders(HttpServletRequest request){
        logger.info("UserController - Inside fetchTeamLeaders method");
        return ResponseEntityUtils.get(userService.fetchTeamLeaders(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), TEAM_MEMBERS_FETCHED_SUCCESSFULLY);
    }

    @PostMapping("/fetch-agents")
    public ResponseEntity<ResponseDTO> fetchAgents(@RequestBody FetchAgentsRequest fetchAgentsRequest){
        logger.info("UserController - Inside fetchAgents method");
        return ResponseEntityUtils.get(userService.fetchAgents(fetchAgentsRequest), TEAM_MEMBERS_FETCHED_SUCCESSFULLY);
    }

    //Api to get all users except the loggedIn user
    @GetMapping("/fetch-all-user")
    @PreAuthorize("hasRole('SuperAdmin') or hasRole('AdminData') or hasRole('AdminFinance') or hasRole('AdminOps') or hasRole('AdminTech')")
    @ApiOperation(value = "This Activity is been Tracked. Auth - SuperAdmin, AdminData, AdminTech, AdminFinance, AdminOps ONLY")
    public ResponseEntity<ResponseDTO> fetchAllUsers(HttpServletRequest request){
        logger.info("UserController - Inside fetchAllUsers method");
        return ResponseEntityUtils.get(userService.fetchAllUsers(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))),MSG_ALL_MEMBERS_FETCHED);
    }

    @PostMapping("/first-time-skip")
    public ResponseEntity<ResponseDTO> setIsFirstTime(HttpServletRequest request) {
        logger.info("UserController - Inside setIsFirstTime method");
        return ResponseEntityUtils.get(userService.setIsFirstTime(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION)).getUserId()), MSG_FIRST_TIME_SKIPPED_SUCCESSFULLY);
    }
}
