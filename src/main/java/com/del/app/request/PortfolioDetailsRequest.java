package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Date;
@NoArgsConstructor
@AllArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortfolioDetailsRequest {
    Long uploadType;
    String portfolioNumber;
    String portfolioName;
    BigDecimal version;
    Date cutOffDate;
    Date executionDate;
    Long templateId;
}
