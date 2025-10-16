package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChangeLoanStatusRequest {
    @NotEmpty(message = "Enter valid Id")
    @Pattern(regexp = "^(\\d{2}-){4}A\\d{4,9}-\\d{4}$", message = "Id must be in format i.e. AA-BB-CC-DD-EEEEE-FFFF, For e.g. 01-02-03-00-A0034-0001")
    String delLoanId;
    @NotEmpty(message = "Enter valid loan status")
    @Pattern(regexp = "Open|Closed|Settled", message = "Loan status should be Open or Closed or Settled")
    String loanStatus;
    String loanSubStatus;
    @NotEmpty(message = "Comments should not be empty")
    @Size(max = 1000)
    String comment;
}
