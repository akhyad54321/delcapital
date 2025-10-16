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
public class ValidateOtpRequestForSuperAdmin {
    @NotEmpty(message = "Enter valid email UUID")
    String emailUuid;
    @NotEmpty(message = "Enter valid SMS UUID")
    String SMSUuid;
    @NotNull(message = "Enter valid email OTP")
    Long emailOtp;
    @NotNull(message = "Enter valid SMS OTP")
    Long SMSOtp;
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&+=*_])(?=\\S+$).{8,16}$",
            message = "Password must contain at least 1 Uppercase, 1 Lowercase, 1 Special character from (!@#$%^&+=*_) and 1 Digit. Password size must be min 8 and max 16.")
    @NotEmpty(message = "Enter valid Password")
    private String password;
}
