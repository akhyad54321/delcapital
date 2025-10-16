package com.del.app.request;

import com.del.app.enums.FamilyHouseHoldingIncome;
import com.del.app.enums.KycDocType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.lang.Nullable;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.time.LocalDate;
import java.util.List;

import static com.del.app.utils.ConstantsUtils.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DelLoansRequest {
    //basic details
    @NotEmpty(message = "Borrower Name is mandatory")
    @Pattern(regexp = CUSTOM_NAME_REGEX, message = "Enter valid Borrower Name")
    String borrowerName;
    @NotEmpty(message = "Phone Number is mandatory")
    @Pattern(regexp = PHONE_NUMBER_REGEX, message = "Enter valid Phone Number")
    String primaryContact;
    @Nullable
    String landLine;
    @NotEmpty(message = "Address Line 1 is mandatory")
    @Pattern(regexp = ALL_ASCII_CHARS_REGEX, message = "Enter valid Address Line 1")
    String addressLine1;
    @NotEmpty(message = "Address Line 2 is mandatory")
    @Pattern(regexp = ALL_ASCII_CHARS_REGEX, message = "Enter valid Address Line 2")
    String addressLine2;
    @NotEmpty(message = "City is mandatory")
    @Pattern(regexp = ALL_ASCII_CHARS_REGEX, message = "Enter valid City")
    String city;
    @NotEmpty(message = "State is mandatory")
    @Pattern(regexp = ALL_ASCII_CHARS_REGEX, message = "Enter valid State")
    String state;
    @NotNull(message = "Zipcode is mandatory")
    @Pattern(regexp = ZIPCODE_REGEX, message = "Enter valid Zipcode")
    String zipcode;
    @NotEmpty(message = "Country is mandatory")
    @Pattern(regexp = ALL_ASCII_CHARS_REGEX, message = "Enter valid Country")
    String country;
    @NotEmpty(message = "Email is mandatory")
    @Pattern(regexp = "^\\w+([-+.']\\w+)*@[A-Za-z0-9]+([-.][A-Za-z0-9]+)*\\.\\w+([-.]\\w+)*$", message = "Enter valid Country")
    String emailAddress;
    @NotEmpty(message = "Gender is mandatory")
    @Pattern(regexp = GENDER_REGEX, message = "Enter valid Gender")
    String gender;
    LocalDate dateOfBirth;
    @NotEmpty
    List<KycDocType> kycDocTypes;
    @Nullable
    String docAttachmentNo;
    FamilyHouseHoldingIncome familyHouseHoldIncome;

    //Loan Details
    EmiCalculatorRequest emiCalculatorRequest;

    //Others
    Boolean anyLegalAction;
    @NotEmpty(message = "Reason is mandatory")
    String reason;
    @Nullable
    String comments;
}
