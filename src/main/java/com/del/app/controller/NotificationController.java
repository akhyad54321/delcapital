package com.del.app.controller;

import com.del.app.dto.ResponseDTO;
import com.del.app.request.OtpOnEmailRequest;
import com.del.app.request.ValidateOtpRequest;
import com.del.app.request.ValidateOtpRequestForSuperAdmin;
import com.del.app.service.INotificationService;
import com.del.app.utils.CommonUtils;
import com.del.app.utils.ResponseEntityUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import static com.del.app.constants.GeneralMsgConstants.*;
import static com.del.app.constants.SecurityMsgConstants.AUTHORIZATION;

@RestController
@RequestMapping("/v1/notification")
public class NotificationController {

    private static final Logger logger = LogManager.getLogger(NotificationController.class);

    @Autowired
    private INotificationService notificationService;

    @PostMapping("/mail/otp/send")
    public ResponseEntity<ResponseDTO> sendOtpOnEmail(@RequestBody @Valid OtpOnEmailRequest otpOnEmailRequest) throws MessagingException {
        logger.info("NotificationController - Inside sendOtpOnEmail method");
        return ResponseEntityUtils.get(notificationService.sendOtpOnEmail(otpOnEmailRequest), MSG_SECURITY_CODE_SENT_EMAIL_ID);
    }

    @PostMapping("/otp/validate")
    public ResponseEntity<ResponseDTO> validateOtp(@RequestBody @Valid ValidateOtpRequest validateOtpRequest) {
        logger.info("NotificationController - Inside validateOtp method");
        return ResponseEntityUtils.get(notificationService.validateOtp(validateOtpRequest), MSG_SECURITY_CODE_VALIDATE);
    }

    @PostMapping("/otp/validate/super-admin")
    public ResponseEntity<ResponseDTO> validateOtpForSuperAdmin(@RequestBody @Valid ValidateOtpRequestForSuperAdmin validateOtpRequestForSuperAdmin) throws MessagingException {
        logger.info("NotificationController - Inside validateOtpForSuperAdmin method");
        return ResponseEntityUtils.get(notificationService.validateOtpForSuperAdmin(validateOtpRequestForSuperAdmin), MSG_PASSWORD_RESET_SUCCESSFULLY_FOR_SUPER_ADMIN);
    }

    @PostMapping("/otp/resend")
    public ResponseEntity<ResponseDTO> resendOtpOnNumber(@RequestParam String uuid) {
        logger.info("NotificationController - Inside resendOtpOnNumber method");
        return ResponseEntityUtils.get(notificationService.resendOtpOnNumber(uuid), MSG_RESEND_OTP_SUCCESSFULLY);
    }
    @GetMapping("/fetch-notifications")
    public ResponseEntity<ResponseDTO> fetchNotifications(@PageableDefault(direction = Sort.Direction.DESC, sort = "creationDate")
                                                           final Pageable pageable,HttpServletRequest request){
        logger.info("NotificationController - Inside fetchNotifications method");
        return ResponseEntityUtils.get(notificationService.fetchNotifications(pageable,CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_NOTIFICATIONS_FETCHED_SUCCESSFULLY);
    }

    @GetMapping("/count-of-notification")
    public ResponseEntity<ResponseDTO> countOfNotification(HttpServletRequest request){
        logger.info("NotificationController - Inside countOfNotification method");
        return ResponseEntityUtils.get(notificationService.countOfNotification(CommonUtils.getTokenResponse(request.getHeader(AUTHORIZATION))), MSG_COUNT_OF_NOTIFICATIONS_FETCHED_SUCCESSFULLY);
    }
}
