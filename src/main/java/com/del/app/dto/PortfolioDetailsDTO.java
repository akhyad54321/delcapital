package com.del.app.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortfolioDetailsDTO {
    Long id;
    String portfolioNumber;
    String portfolioName;
    String fileName;
    String filePath;
    BigDecimal version;
    Date cutOffDate;
    Date executionDate;
    Long totalAccounts;
    Boolean isActive;
    @Temporal(TemporalType.TIMESTAMP)
    Date creationDate;
    @Temporal(TemporalType.TIMESTAMP)
    Date lastModifiedDate;
    String createdBy;
    String lastModifiedBy;
    Long masterPortfolioId;
}
