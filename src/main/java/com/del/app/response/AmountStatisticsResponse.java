package com.del.app.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AmountStatisticsResponse {
    BigDecimal totalAmountOutStandingOnDate = BigDecimal.ZERO;
    BigDecimal totalPrincipalOutStandingAmount = BigDecimal.ZERO;
    BigDecimal totalAmountCollected = BigDecimal.ZERO;
}
