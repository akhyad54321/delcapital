package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FetchMyTeamActivityRequest {
    boolean myActivity;
    Set<Long> userIdSet;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    Date fromDate;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    Date toDate;
    String delLoanId;
    String delRequestNumber;
}
