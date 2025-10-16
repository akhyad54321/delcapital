package com.del.app.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LumpsumCalculatorResponse {
    LocalDate paymentDate;
    BigDecimal loanAmount;
    Long noOfDays;
    BigDecimal interest;
    BigDecimal totalAmount;
}
