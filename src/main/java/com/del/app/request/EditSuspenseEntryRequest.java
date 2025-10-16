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
public class EditSuspenseEntryRequest {

    @NotNull(message = "SuspenseEntryIdHistory cannot be null")
    String suspenseEntryHistoryId;
    @NotEmpty(message = "Enter valid reason")
    String reason;
    @NotEmpty(message = "Enter valid portfolio name")
    @Pattern(regexp="[a-zA-Z]+", message="Portfolio Name must be alphabets only")
    String originalLender;
    @NotEmpty(message = "Enter valid portfolio number")
    @Pattern(regexp="\\d{2}", message="Portfolio Number must be of 2 digits")
    String portfolioNumber;
    @NotEmpty(message = "Enter valid lender Id")
    String lenderId;
    @NotEmpty(message = "Enter valid payment status")
    @Pattern(regexp = "Changed|Restored|Included", message = "Payment status should be Changed or Restored or Included")
    String paymentStatus;
}
