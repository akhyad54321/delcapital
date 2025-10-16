package com.del.app.service.serviceImpl.utils;

import com.del.app.properties.OTP;
import com.del.app.response.SMSGatewayResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Random;

import static com.del.app.constants.NotificationMsgConstants.OTP_GENERATION_HIGH_KEY;
import static com.del.app.constants.NotificationMsgConstants.OTP_GENERATION_LOW_KEY;

@Component
public class NotificationServiceUtils {
    private static final Logger logger = LogManager.getLogger(NotificationServiceUtils.class);

    @Autowired
    private OTP otpPath;

    @Autowired
    private RestTemplate restTemplate;


    protected ResponseEntity<SMSGatewayResponse> sendSMS(String smsNumber, String smsMessage) {
        logger.info("NotificationServiceUtils - Inside sendSMS method");
        ResponseEntity<SMSGatewayResponse> responseEntity = null;
        URI uri = UriComponentsBuilder.fromUriString(otpPath.getExotel().getUrl())
                .queryParam("From", otpPath.getExotel().getOutgoingNumber())
                .queryParam("&To", smsNumber)
                .queryParam("&Body", smsMessage)
                .build()
                .toUri();
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(otpPath.getExotel().getApiKey(), otpPath.getExotel().getApiToken());
        HttpEntity<String> entity = new HttpEntity<>(headers);
        responseEntity = restTemplate.postForEntity(uri, entity, SMSGatewayResponse.class);
        return responseEntity;
    }

    protected long generateOTP() {
        logger.info("NotificationServiceUtils - Inside generateOTP method");
        int low = OTP_GENERATION_LOW_KEY;
        int high = OTP_GENERATION_HIGH_KEY;
        return (long) new Random().nextInt(high - low) + low;
    }

    protected long generateOTPSMS() {
        logger.info("NotificationServiceUtils - Inside generateOTPSMS method");
        Long length = otpPath.getOtpLength();
        long min = (long) Math.pow(10, length - 1);
        long max = (long) Math.pow(10, length) - 1;
        Random rndm_method = new Random();
        long otp = min + (long) (rndm_method.nextDouble() * (max - min));
        String otpStr = Long.toString(otp);
        if (otpStr.charAt(0) == '0') {
            otpStr = otpStr.substring(1);
            otp = Long.parseLong(otpStr);
        }
        return otp;
    }
}
