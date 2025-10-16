package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreatePaymentDirectTransferRequest {
    @NotNull(message = "Enter valid date Format")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    Date date;
    @NotNull(message = "Narration cannot be empty")
    String narration;
    @NotNull(message = "Cheque Or Reference Number cannot be empty")
    String chequeOrReferenceNumber;
    @NotNull(message = "Enter valid date Format")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    Date valueDt;
    @NotNull(message = "depositAmt cannot be empty")
    BigDecimal depositAmt;
    @NotNull(message = "originalLender cannot be empty")
    String originalLender;
    @NotNull(message = "lenderId cannot be empty")
    String lenderId;

}