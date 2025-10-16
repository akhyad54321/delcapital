package com.del.app.service.serviceImpl;

import com.del.app.dto.UserDTO;
import com.del.app.dto.UserNotificationDTO;
import com.del.app.entity.*;
import com.del.app.enums.NotificationType;
import com.del.app.enums.OTPStatusType;
import com.del.app.exception.AlreadyExistsException;
import com.del.app.exception.InvalidException;
import com.del.app.exception.InvalidPasswordContentException;
import com.del.app.exception.NotFoundException;
import com.del.app.filters.FilterBuilder;
import com.del.app.properties.OTP;
import com.del.app.repository.*;
import com.del.app.request.*;
import com.del.app.response.OtpResponse;
import com.del.app.response.SMSGatewayResponse;
import com.del.app.response.TokenResponse;
import com.del.app.response.UserNotificationResponse;
import com.del.app.security.JwtUtils;
import com.del.app.service.INotificationService;
import com.del.app.service.serviceImpl.utils.NotificationServiceUtils;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.MailUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import javax.mail.MessagingException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.del.app.constants.ErrorMsgConstants.*;
import static com.del.app.constants.GeneralMsgConstants.*;
import static com.del.app.constants.NotificationMsgConstants.*;
import static com.del.app.constants.SecurityMsgConstants.BEARER;
import static com.del.app.constants.SecurityMsgConstants.CLAIM_USERID;

@Service
public class NotificationServiceImpl extends NotificationServiceUtils implements INotificationService {

    private static final Logger logger = LogManager.getLogger(NotificationServiceImpl.class);

    @Autowired
    private OtpTraceRepository otpTraceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OTP otpPath;

    @Autowired
    private NotificationTemplateRepository notificationTemplateRepository;

    @Autowired
    private UserRolesRepository userRolesRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserNotificationRepository userNotificationRepository;

    @Autowired
    private AccessTokenRepository accessTokenRepository;

    @Override
    public String sendOtpOnEmail(OtpOnEmailRequest otpOnEmailRequest) throws MessagingException {
        logger.info("NotificationServiceImpl - Inside sendOtpOnEmail method");

        User user = userRepository.findByEmail(otpOnEmailRequest.getEmailId())
                .orElseThrow(() -> new NotFoundException(ERROR_USER_NOT_FOUND));

        UserDTO userDTO = user.getUserDTO();
        Long otp = generateOTP();
        String mailBody = MAIL_BODY_SECURITY_CODE_SENT_EMAIL_ID;
        mailBody = mailBody.replace(TARGET_NAME, userDTO.getFirstname()).replace(TARGET_OTP, otp.toString());
        MailUtils.send(otpOnEmailRequest.getEmailId(), MAIL_SUBJECT_SECURITY_CODE_SENT_EMAIL_ID, mailBody, null);
        OtpTrace otpTrace = new OtpTrace(userDTO.getId(), otp, null, NotificationType.EMAIL);
        otpTraceRepository.save(otpTrace);
        return otpTrace.getUuid();
    }

    @Override
    public OtpResponse sendOtpOnNumber(OtpOnMobileNoRequest otpOnMobileNoRequest) {
        logger.info("NotificationServiceImpl - Inside sendOtpOnNumber method");

        SMSGatewayResponse smsGatewayResponse = null;
        ResponseEntity<SMSGatewayResponse> responseEntity = null;
        long expiryTime = new Date().getTime() - otpPath.getOtpExpiry();
        Long otp;
        List<OtpTrace> otpTraceList = otpTraceRepository.findByUserIdAndRoleIdAndTypeAndCreationDateGreaterThanEqualOrderByIdDesc(otpOnMobileNoRequest.getUserId(), otpOnMobileNoRequest.getRoleId(),
                NotificationType.SMS, new Timestamp(expiryTime));
        LocalDateTime lastCreationDate;
        Optional<OtpTrace> optionalOtpTrace;
        OtpTrace otpTrace = new OtpTrace();
        if (otpTraceList.size() >= otpPath.getNoOfAttempt()) {
            optionalOtpTrace = otpTraceList.stream().findFirst();
            lastCreationDate = CommonUtils.getLocalDateTime(optionalOtpTrace.get().getCreationDate());
            throw new AlreadyExistsException(TRY_AFTER + (TimeUnit.MILLISECONDS.toMinutes(otpPath.getOtpExpiry()) - ChronoUnit.MINUTES.between(lastCreationDate, LocalDateTime.now())) + MINUTES);
        }

        if (!otpTraceList.isEmpty() && otpTraceList.size() < otpPath.getNoOfAttempt() && !otpTraceList.stream().findFirst().get().getIsValidated())
            otp = otpTraceList.stream().findFirst().get().getOtp();
        else
            otp = generateOTPSMS();

        otpTrace.setUserId(otpOnMobileNoRequest.getUserId());
        otpTrace.setOtp(otp);
        otpTrace.setRoleId(otpOnMobileNoRequest.getRoleId());
        otpTrace.setType(NotificationType.SMS);

        NotificationTemplate notificationTemplate = notificationTemplateRepository.findByNameAndType(OTP, NotificationType.SMS)
                .orElseThrow(() -> new NotFoundException(ERROR_OTP_TEMPLATE_NOT_FOUND));

        String smsBody = notificationTemplate.getContent();
        smsBody = smsBody.replace(TARGET_NAME, otpOnMobileNoRequest.getEmail()).replace(TARGET_OTP, otp.toString());
        try {
            responseEntity = sendSMS(String.valueOf(otpOnMobileNoRequest.getMobileNumber()), smsBody);
            smsGatewayResponse = responseEntity.getBody();
            otpTrace.setOtpStatusType(OTPStatusType.SUCCESS);
            otpTrace.setSMSResponse(smsGatewayResponse);
            otpTraceRepository.save(otpTrace);
            return new OtpResponse(otpTrace.getUuid(), (long) otpTraceList.size()+1);
        } catch (HttpClientErrorException exception) {
            logger.error("Exception while sending OTP : ", exception);
            otpTrace.setOtpStatusType(OTPStatusType.FAILURE);
            otpTraceRepository.save(otpTrace);
            return new OtpResponse(otpTrace.getUuid(), (long) otpTraceList.size()+1);
        } catch (Exception exception) {
            exception.printStackTrace();
            otpTrace.setOtpStatusType(OTPStatusType.FAILURE);
            otpTraceRepository.save(otpTrace);
            return new OtpResponse(otpTrace.getUuid(), (long) otpTraceList.size()+1);
        }
    }

    @Override
    public String validateOtp(ValidateOtpRequest validateOtpRequest) {
        logger.info("NotificationServiceImpl - Inside validateOtp method");

        if (validateOtpRequest.getNotificationType().equals(NotificationType.SMS.name())) {

            OtpTrace otpTrace1 = otpTraceRepository.findByUuidAndIsValidated(validateOtpRequest.getUuid(), Boolean.FALSE);
            if (otpTrace1 == null)
                throw new InvalidException(ERROR_INVALID_SECURITY_CODE);

            if (otpTrace1.getBlockedUntil() != null && otpTrace1.getBlockedUntil().isAfter(LocalDateTime.now())) // it won't go inside while 1st and 2nd attempt
                throw new InvalidException(TRY_AFTER + (ChronoUnit.MINUTES.between(LocalDateTime.now(), otpTrace1.getBlockedUntil()) + MINUTES));

            if (Boolean.FALSE.equals(CommonUtils.validateOtp(validateOtpRequest))) {
                if (otpTrace1.getOtpAttempts() == null || otpTrace1.getOtpAttempts() < otpPath.getWrongOtpAttempt()) {
                    otpTrace1.setOtpAttempts(otpTrace1.getOtpAttempts() == null ? 1 : otpTrace1.getOtpAttempts() + 1);
                    if (Objects.equals(otpTrace1.getOtpAttempts(), otpPath.getWrongOtpAttempt())) {
                        otpTrace1.setBlockedUntil(LocalDateTime.now().plusMinutes(TimeUnit.MILLISECONDS.toMinutes(otpPath.getBlockTime())));
                    }
                    otpTraceRepository.save(otpTrace1);
                }
                throw new InvalidException(ERROR_INVALID_SECURITY_CODE);
            } else {
                otpTrace1.setOtpAttempts(Math.toIntExact(ZERO));
                otpTrace1.setBlockedUntil(null);
                otpTraceRepository.save(otpTrace1);
            }

            OtpTrace otpTrace = otpTraceRepository.findByUuidAndOtpAndIsValidated(validateOtpRequest.getUuid(), validateOtpRequest.getOtp(), Boolean.TRUE);
            UserRoles userRoles = userRolesRepository.findByUserIdAndRoleId(otpTrace.getUserId(), otpTrace.getRoleId());
            User user = userRepository.findById(otpTrace.getUserId())
                    .orElseThrow(() -> new NotFoundException(ERROR_USER_NOT_FOUND));

            //TODO This line is commented to allow multi login user
            //userServiceUtils.updateAccessToken(user.getId());
            String jwtToken = jwtUtils.generateToken(new TokenRequest(otpTrace.getUserId(), userRoles.getId(), user.getEmail(), String.valueOf(CommonUtils.getRoleNew(String.valueOf(otpTrace.getRoleId()))),
                    CommonUtils.getName(user.getFirstname(), user.getLastname()), user.getUsername(), userRoles.getRoleId()));
            accessTokenRepository.save(new AccessToken(jwtToken.replace(BEARER, ""), user.getId()));
            return jwtToken;
        } else if (validateOtpRequest.getNotificationType().equals(NotificationType.EMAIL.name())) {
            if (Boolean.FALSE.equals(CommonUtils.validateOtp(validateOtpRequest)))
                throw new InvalidException(ERROR_INVALID_SECURITY_CODE);
            return null;
        } else throw new InvalidException(ERROR_INVALID_NOTIFICATION_TYPE);
    }

    public String validateOtpForSuperAdmin(ValidateOtpRequestForSuperAdmin validateOtpRequestForSuperAdmin) {
        logger.info("NotificationServiceImpl - Inside validateOtpForSuperAdmin method");

        Optional<OtpTrace> optionalOtpTrace = otpTraceRepository.findUserIdByUuid(validateOtpRequestForSuperAdmin.getEmailUuid());
        Optional<User> optionalUser = userRepository.findById(optionalOtpTrace.get().getUserId());
        User user = optionalUser.get();

        if(validateOtpRequestForSuperAdmin.getPassword().contains(user.getFirstname()) || validateOtpRequestForSuperAdmin.getPassword().contains(user.getLastname())
                || validateOtpRequestForSuperAdmin.getPassword().contains(user.getMobileNumber().toString()) || validateOtpRequestForSuperAdmin.getPassword().contains(user.getEmail()))
            throw new InvalidPasswordContentException(ERROR_INVALID_PASSWORD_CONTENT);

        if (Boolean.FALSE.equals(CommonUtils.validateOtp(new ValidateOtpRequest(validateOtpRequestForSuperAdmin.getEmailUuid(), validateOtpRequestForSuperAdmin.getEmailOtp(), "EMAIL"))))
            throw new InvalidException(ERROR_INVALID_SECURITY_CODE);

        if (Boolean.FALSE.equals(CommonUtils.validateOtp(new ValidateOtpRequest(validateOtpRequestForSuperAdmin.getSMSUuid(), validateOtpRequestForSuperAdmin.getSMSOtp(), "SMS"))))
            throw new InvalidException(ERROR_INVALID_SECURITY_CODE);

        user.setPassword(CommonUtils.encodePassword(validateOtpRequestForSuperAdmin.getPassword()));
        userRepository.save(user);
        return null;
    }

    public OtpResponse resendOtpOnNumber(String uuid) {
        logger.info("NotificationServiceImpl - Inside resendOtpOnNumber method");

        OtpTrace optionalOtpTrace = otpTraceRepository.findByUuid(uuid)
                .orElseThrow(() -> new NotFoundException(ERROR_OTP_TRACE_NOT_FOUND));

        User user = userRepository.findById(optionalOtpTrace.getUserId())
                .orElseThrow(() -> new NotFoundException(ERROR_USER_NOT_FOUND));

        long oneMinuteAgo = new Date().getTime() - otpPath.getOtpResend();
        Optional<OtpTrace> otpTrace = otpTraceRepository.findByUserIdAndRoleIdAndTypeAndCreationDateGreaterThanEqual(optionalOtpTrace.getUserId(), optionalOtpTrace.getRoleId(), NotificationType.SMS, new Timestamp(oneMinuteAgo));
        if (otpTrace.isEmpty()) {
            UserDTO userDTO = user.getUserDTO();
            return sendOtpOnNumber(new OtpOnMobileNoRequest(userDTO.getId(), userDTO.getRoleId(), userDTO.getMobileNumber(), userDTO.getEmail()));
        } else
            throw new InvalidException(MSG_WAIT_FOR + TimeUnit.MILLISECONDS.toSeconds(otpPath.getOtpResend()) + MSG_SECOND);
    }

    @Override
    public Page<UserNotificationDTO> fetchNotifications(Pageable pageable, TokenResponse tokenResponse) {
        logger.info("NotificationServiceImpl - Inside fetchNotifications method");

        Specification<UserNotification> specification = new FilterBuilder<UserNotification>()
                .equals(CLAIM_USERID, tokenResponse.getUserId())
                .build();
        Page<UserNotification> page = userNotificationRepository.findAll(specification, pageable);
        List<String> idList = page.stream().map(UserNotification::getId).collect(Collectors.toList());
        if(userNotificationRepository.findCountOfNotificationByUserId(tokenResponse.getUserId(),Boolean.FALSE) != 0)
            userNotificationRepository.updateSeenByIds(idList,pageable.getPageSize());
        return page.map(UserNotification::getUserNotificationDTO);
    }

    @Override
    public UserNotificationResponse countOfNotification(TokenResponse tokenResponse) {
        logger.info("NotificationServiceImpl - Inside countOfNotification method");
        return new UserNotificationResponse(userNotificationRepository.findCountOfNotificationByUserId(tokenResponse.getUserId(),Boolean.FALSE));
    }
}
