package com.del.app.dto;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CustomizedSettlementDTO {

    BigDecimal installmentAmount;
    LocalDate installmentDate;

    public CustomizedSettlementDTO(BigDecimal installmentAmount, LocalDate installmentDate) {
        this.installmentAmount = installmentAmount;
        this.installmentDate = installmentDate;
    }
}
