package com.del.app.service;

import com.del.app.dto.UserNotificationDTO;
import com.del.app.request.*;
import com.del.app.response.OtpResponse;
import com.del.app.response.TokenResponse;
import com.del.app.response.UserNotificationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import javax.mail.MessagingException;

public interface INotificationService {

    String sendOtpOnEmail(OtpOnEmailRequest otpOnEmailRequest) throws MessagingException;

    OtpResponse sendOtpOnNumber(OtpOnMobileNoRequest otpOnMobileNoRequest);

    String validateOtp(ValidateOtpRequest validateOtpRequest);

    String validateOtpForSuperAdmin(ValidateOtpRequestForSuperAdmin validateOtpRequestForSuperAdmin) throws MessagingException;

    OtpResponse resendOtpOnNumber(String uuid);

    Page<UserNotificationDTO> fetchNotifications(Pageable pageable, TokenResponse tokenResponse);

    UserNotificationResponse countOfNotification(TokenResponse tokenResponse);
}
