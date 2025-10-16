package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@AllArgsConstructor
@NoArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ResetPasswordRequest {

    @NotNull(message = "USERID can not be empty")
    Long userId;

    @Pattern(regexp = "^([A-Z])(?=.*[0-9])(?=.*[a-z])(?=.*[!@#$%^&+=*_])(?=\\S+$).{8,16}$",
            message = "Password must starts with Uppercase Letter, 1 Lowercase, 1 Special character from (!@#$%^&+=*_) and 1 Digit. Password size must be min 8 and max 16.")
    @NotEmpty(message = "Enter valid Password")
    String newPassword;

    @NotNull(message = "flag can not be empty")
    Boolean flag;

}
