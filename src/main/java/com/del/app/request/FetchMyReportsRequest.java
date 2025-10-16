package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FetchMyReportsRequest {
    Pageable pageable;
    String lenderId;
    String delUniqueId;
    String mobileNumber;
    String panCard;
    Long aadhaarCard;
    String portfolioName;
    Date paymentDate;
    Date receivedDate;
    String referenceNumber;
    String name;
    Long requestNumber;
}
