package com.del.app.response;

import com.del.app.enums.JobStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortJobDetailsResponse {
    Long id;
    Long portfolioDetailsId;
    String portfolioNumber;
    String portfolioName;
    @Enumerated(EnumType.STRING)
    JobStatus jobStatus;
    Long noOfAccounts;
    Long noOfSuccessAccounts;
    Long noOfErrorAccounts;
    String fileName;
    BigDecimal version;
}
