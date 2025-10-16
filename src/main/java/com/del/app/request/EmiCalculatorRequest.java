package com.del.app.request;

import com.del.app.enums.ModeOfPayment;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmiCalculatorRequest {
    @NotNull(message = "Mode of Payment cannot be null")
    ModeOfPayment modeOfPayment;
    @NotNull(message = "AmountDisbursed cannot be null")
    BigDecimal amountDisbursed;
    @NotNull(message = "InterestRate cannot be null")
    BigDecimal interestRate;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    LocalDate date;
    Long loanTenure;
    List<CustomizedSettlementRequest> customizedCalculatorRequestList;
}
