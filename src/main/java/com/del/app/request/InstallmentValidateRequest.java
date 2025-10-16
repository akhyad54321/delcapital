package com.del.app.request;

import com.del.app.enums.InstallmentType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.FutureOrPresent;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;


@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InstallmentValidateRequest {

    @NotNull
    InstallmentType installmentType;

    @NotNull
    BigDecimal amount;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @FutureOrPresent
    LocalDate installmentStartPeriod;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @FutureOrPresent
    LocalDate installmentEndPeriod;
}
