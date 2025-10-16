package com.del.app.properties;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotNull;

@Data
@Validated
@ConfigurationProperties("delcapital.otp")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Component
public class OTP {
    @NotNull
    Long otpLength;

    @NotNull
    Long otpExpiry;

    @NotNull
    Long noOfAttempt;

    @NotNull
    Long otpResend;

    @NotNull
    Exotel exotel = new Exotel();

    @NotNull
    Integer wrongOtpAttempt;

    @NotNull
    Long blockTime;

    @Data
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Exotel {
        @NotNull
        String url;

        @NotNull
        String apiKey;

        @NotNull
        String apiToken;

        @NotNull
        int connectTimeout;

        @NotNull
        int readTimeout;

        @NotNull
        String outgoingNumber;
    }
}
