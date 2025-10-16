package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConfirmSuspenseEntryRequest {

    @NotEmpty(message = "Enter valid portfolio name")
    @Pattern(regexp="[a-zA-Z]+", message="Portfolio Name must be alphabets only")
    String originalLender;
    @NotEmpty(message = "Enter valid portfolio number")
    @Pattern(regexp="\\d{2}", message="Portfolio Number must be of 2 digits")
    String portfolioNumber;
    @NotEmpty(message = "Enter valid lender Id")
    String lenderId;
    @NotEmpty(message = "Enter valid payment reference id")
    String paymentReferenceId;
    @NotEmpty(message = "Enter valid payment template id")
    String paymentTemplateId;
    @NotNull
    BigDecimal amount;
}
