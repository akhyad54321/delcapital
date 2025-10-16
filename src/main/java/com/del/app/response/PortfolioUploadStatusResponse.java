package com.del.app.response;

import com.del.app.enums.JobStatus;
import com.del.app.enums.PortUploadType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortfolioUploadStatusResponse {
    Long portjobDetailsId;
    String portfolioName;
    String portfolioNumber;
    Long portfolioDetailsId;
    Date cutOffDate;
    Date executionDate;
    String filename;
    BigDecimal version;
    Long noOfAccounts;
    Long noOfSuccessAccounts;
    Long noOfErrorAccounts;
    Long noOfDuplicateAccounts;
    JobStatus jobStatus;
    Date uploadedDate;
    PortUploadType uploadType;

}
