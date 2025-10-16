package com.del.app.response;

import com.del.app.enums.RequestStatusType;
import com.del.app.enums.RequestType;
import com.del.app.enums.SeverityType;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;


@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RequestReportResponse {

    String delRequestNumber;
    String delLoanId;
    RequestType requestType;
    SeverityType severityType;
    RequestStatusType requestStatus;
    Long assignedTo;
    String createdBy;
    Date creationDate;
    String lenderId;
    String borrowerName;
    String portfolioName;
    String portfolioNumber;

    public RequestReportResponse(String delRequestNumber, String delLoanId, RequestType requestType, SeverityType severityType, RequestStatusType requestStatus, Long assignedTo, String createdBy, Date creationDate, String lenderId, String borrowerName, String portfolioName, String portfolioNumber) {
        this.delRequestNumber = delRequestNumber;
        this.delLoanId = delLoanId;
        this.requestType = requestType;
        this.severityType = severityType;
        this.requestStatus = requestStatus;
        this.assignedTo = assignedTo;
        this.createdBy = createdBy;
        this.creationDate = creationDate;
        this.lenderId=lenderId;
        this.borrowerName=borrowerName;
        this.portfolioName=portfolioName;
        this.portfolioNumber=portfolioNumber;
    }

    public RequestReportResponse(String delRequestNumber, String delLoanId, RequestType requestType, SeverityType severityType, RequestStatusType requestStatus, Long assignedTo, String createdBy, Date creationDate) {
        this.delRequestNumber = delRequestNumber;
        this.delLoanId = delLoanId;
        this.requestType = requestType;
        this.severityType = severityType;
        this.requestStatus = requestStatus;
        this.assignedTo = assignedTo;
        this.createdBy = createdBy;
        this.creationDate = creationDate;
    }
}
