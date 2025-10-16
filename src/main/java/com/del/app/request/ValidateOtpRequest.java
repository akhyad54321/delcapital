package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ValidateOtpRequest {

    @NotEmpty(message = "Enter valid UUID")
    String uuid;
    @NotNull(message = "Enter valid OTP")
    Long otp;
    @NotEmpty(message = "Enter valid notificationType")
    @Pattern(regexp = "EMAIL|SMS", message = "Invalid notificationType")
    String notificationType;
}
