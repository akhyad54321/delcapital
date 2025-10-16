package com.del.app.dto;

import com.del.app.enums.Escalation;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortLoanEscalationDTO {
    Long id;
    Long portfolioDetailsId;
    String escalation = Escalation.Zero.value();
    String delLoanId;
    String portfolioName;
    String portfolioNumber;
    Long escalatedBy;
    Date escalatedDate;
    String comment;
}
