package com.del.app.response;

import com.del.app.enums.JobStatus;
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
public class PaymentUploadStatusResponse {

    Long paymentDetailsId;
    String portfolioName;
    String filename;
    Long noOfAccounts;
    Long noOfSuccessRecords;
    Long noOfErrorRecords;
    Long noOfDuplicateRecords;
    Long noOfSuspenseRecords;
    JobStatus jobStatus;
    Date uploadedDate;
    Long templateId;

}
