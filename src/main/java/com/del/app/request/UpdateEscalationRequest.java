package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateEscalationRequest {

    @NotEmpty(message = "Enter valid delLoanId")
    @Pattern(regexp = "^(\\d{2}-){4}A\\d{4,9}-\\d{4}$", message = "delLoanId must be in format i.e. AA-BB-CC-DD-EEEEE-FFFF, For e.g. 01-02-03-00-A0034-0001")
    String delLoanId;

    @NotEmpty(message = "Enter valid escalation code")
    @Pattern(regexp="\\d{2}", message="Escalation Code must be of 2 digits")
    String escalation;

    @NotEmpty(message = "Comment must not be empty")
    String comment;
}
