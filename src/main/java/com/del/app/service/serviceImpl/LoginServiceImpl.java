package com.del.app.service.serviceImpl;


import com.del.app.entity.AccessToken;
import com.del.app.entity.User;
import com.del.app.entity.UserRoles;
import com.del.app.exception.*;
import com.del.app.repository.AccessTokenRepository;
import com.del.app.repository.UserRepository;
import com.del.app.repository.UserRolesRepository;
import com.del.app.request.LoginRequest;
import com.del.app.request.OtpOnMobileNoRequest;
import com.del.app.request.TokenRequest;
import com.del.app.response.LoginResponse;
import com.del.app.security.JwtUtils;
import com.del.app.service.ILoginService;
import com.del.app.service.INotificationService;
import com.del.app.utils.CommonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Optional;

import static com.del.app.constants.ErrorMsgConstants.ERROR_USER_IS_NOT_ACTIVE;
import static com.del.app.constants.ErrorMsgConstants.ERROR_USER_ROLE_NOT_FOUND;
import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;
import static com.del.app.constants.SecurityMsgConstants.BEARER;

@Service
public class LoginServiceImpl implements ILoginService {

    private static final Logger logger = LogManager.getLogger(LoginServiceImpl.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRolesRepository userRolesRepository;

    @Autowired
    private INotificationService notificationService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private AccessTokenRepository accessTokenRepository;


    public LoginResponse login(LoginRequest loginRequest) {
        logger.info("LoginServiceImpl - Inside login method");

        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(IncorrectEmailIdException::new);

        if (!CommonUtils.checkPassword(loginRequest.getPassword(), user.getPassword()))
            throw new IncorrectPasswordException();

        if (Boolean.FALSE.equals(user.getIsActive()))
            throw new InvalidException(ERROR_USER_IS_NOT_ACTIVE);

        UserRoles userRoles = userRolesRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NotFoundException(ERROR_USER_ROLE_NOT_FOUND));

        if (loginRequest.isSkipSms()) {
            //TODO This line is commented to allow multi login user
            //userServiceUtils.updateAccessToken(user.getId());
            LoginResponse loginResponse = new LoginResponse(user.getUserDTO(), null, jwtUtils.generateToken(new TokenRequest(user.getId(),
                    userRoles.getId(), user.getEmail(), String.valueOf(CommonUtils.getRoleNew(String.valueOf(userRoles.getRoleId()))),
                    CommonUtils.getName(user.getFirstname(), user.getLastname()), user.getUsername(), userRoles.getRoleId())));
            accessTokenRepository.save(new AccessToken(loginResponse.getToken().replace(BEARER, ""), user.getId()));
            return loginResponse;
        } else
            return new LoginResponse(user.getUserDTO(), notificationService.sendOtpOnNumber(new OtpOnMobileNoRequest(user.getId(), userRoles.getRoleId(), user.getMobileNumber(), user.getEmail())), null);
    }

    @Override
    public void logout(HttpServletRequest request) {
        logger.info("LoginServiceImpl - Inside logout method");
        String token;
        token = request.getHeader(AUTHORIZATION).replace(BEARER, "");
        Optional<AccessToken> optionalAccessToken = accessTokenRepository.findByTokenAndIsValid(token, Boolean.TRUE);
        if (optionalAccessToken.isPresent()) {
            AccessToken accessToken = optionalAccessToken.get();
            accessToken.setLogoutAt(LocalDateTime.now());
            accessToken.setIsValid(Boolean.FALSE);
            accessTokenRepository.save(accessToken);
        }
        throw new UnAuthorizedException();
    }
}
