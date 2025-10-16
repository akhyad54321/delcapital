package com.del.app.response;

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
public class MasterPortfolioResponse {
    Long id;
    String portfolioName;
    String lenderCode; //AA
    String intermediaryCode; //BB
    String portfolioNumber; //CC
    Boolean isActive;
    Date createdDate;
    String createdBy;
    Date lastModifiedDate;
    String lastModifiedBy;
    Date cutOffDate;
    Date executionDate;
}
