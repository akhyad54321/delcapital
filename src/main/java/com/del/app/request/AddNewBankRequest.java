package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import static com.del.app.utils.ConstantsUtils.ALPHANUMERIC_REGEX;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AddNewBankRequest {
    @NotEmpty(message = "Bank name cannot be empty")
    @Pattern(regexp = ALPHANUMERIC_REGEX, message = "Only alphanumeric characters are allowed.")
    @Size(max = 20, message = "Length must be less than or equal to 20.")
    String bankName;

}
