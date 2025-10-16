package com.del.app.request;

import com.del.app.enums.LoanStatus;
import com.del.app.enums.LoanSubStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AdvancedReportsRequest {
    List<PortfolioNameAndNumber> portfolio;
    List<LoanStatus> loanStatuses;
    List<LoanSubStatus> loanSubStatuses;
    Long zipCodeFrom;
    Long zipCodeTo;
    BigDecimal amountFrom;
    BigDecimal amountTo;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    Date dateFrom;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    Date dateTo;

}
