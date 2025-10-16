package com.del.app.request;

import com.del.app.enums.Days;
import com.del.app.enums.InstallmentType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanSettlementRequest {
    @NotEmpty(message = "Enter valid Mode of Payment")
    @Pattern(regexp = "Lumpsum|Installment|Customized|EMI", message = "Invalid Mode of Payment")
    String modeOfPayment;
    @NotEmpty(message = "Enter valid delLoanId")
    @Pattern(regexp = "^(\\d{2}-){4}A\\d{4,9}-\\d{4}$", message = "Id must be in format i.e. AA-BB-CC-DD-EEEEE-FFFF, For e.g. 01-02-03-00-A0034-0001")
    String delLoanId;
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
    @Size(max = 1000,min = 10, message = "Comments should be more than 10 characters")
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
