package com.del.app.request;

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
public class FetchPaymentHistoryRequest {
    String portfolioName;
    String portfolioNumber;
    String rangeType;
    Date fromDate;
    Date toDate;
}
