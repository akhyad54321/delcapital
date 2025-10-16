package com.del.app.request;

import com.del.app.enums.Days;
import com.del.app.enums.InstallmentType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.FutureOrPresent;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanSettlementModifyRequest {

    @NotEmpty(message = "Enter valid Mode of Payment")
    @Pattern(regexp = "Lumpsum|Installment|Customized|EMI", message = "Invalid Mode of Payment")
    String modeOfPayment;

    @NotNull(message = "Enter valid settlement amount agreed")
    BigDecimal settlementAmountAgreed;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @FutureOrPresent(message = "settlement start date must be in present or in future")
    LocalDate settlementStartPeriod;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @FutureOrPresent(message = "settlement end date must be in present or in future")
    LocalDate settlementEndPeriod;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @FutureOrPresent(message = "payment date must be in present or in future")
    LocalDate paymentDate;

    @NotNull(message = "Enter valid waiver amount")
    BigDecimal waiverAmount;

    @NotEmpty(message = "Write proper comments")
    String additionalComment;

    InstallmentType installmentType;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @FutureOrPresent(message = "installment start date must be in present or in future")
    LocalDate installmentStartDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @FutureOrPresent(message = "installment end date must be in present or in future")
    LocalDate installmentEndDate;

    Days installmentDay;
    Long noOfInstallment;
    BigDecimal installmentAmount;
    List<CustomizedSettlementRequest> customizedSettlement;
}
