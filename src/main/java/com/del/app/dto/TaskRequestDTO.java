package com.del.app.dto;

import com.del.app.enums.ApprovalStatus;
import com.del.app.enums.RequestStatusType;
import com.del.app.enums.RequestType;
import com.del.app.enums.SeverityType;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskRequestDTO {
    Long id;
    String delRequestNumber;
    String delLoanId;
    RequestType requestType;
    String description;
    String createdBy;
    Date creationDate;
    RequestStatusType requestStatus;
    ApprovalStatus approvalStatus;
    Long assignedTo;
    String requestTitle;
    SeverityType severityType;
    List<CommentsDTO> commentsDTO;
    List<AttachmentDTO> attachmentDTOS;
    String applicationNumber;
    Long portfolioDetailsId;
    String reason;
    Long approvalStatusChangedBy;
    Long requestStatusChangedBy; //User who Close - Reopen Request
    Boolean isFlaged;
    Boolean isCancelRequest;

    public TaskRequestDTO(Long id, String delRequestNumber, String delLoanId, RequestType requestType, String description, String createdBy, RequestStatusType requestStatus, ApprovalStatus approvalStatus,
                          Long assignedTo, List<CommentsDTO> commentsDTO, List<AttachmentDTO> attachmentDTOS ,String requestTitle, SeverityType severityType, Date creationDate,String applicationNumber,
                          String reason, Long approvalStatusChangedBy, Long requestStatusChangedBy, Boolean isFlaged, Boolean isCancelRequest) {
        this.id = id;
        this.delRequestNumber = delRequestNumber;
        this.delLoanId= delLoanId;
        this.requestType = requestType;
        this.description = description;
        this.createdBy = createdBy;
        this.creationDate = creationDate;
        this.requestStatus = requestStatus;
        this.approvalStatus = approvalStatus;
        this.assignedTo = assignedTo;
        this.commentsDTO = commentsDTO;
        this.attachmentDTOS = attachmentDTOS;
        this.requestTitle = requestTitle;
        this.severityType = severityType;
        this.applicationNumber = applicationNumber;
        this.reason = reason;
        this.approvalStatusChangedBy = approvalStatusChangedBy;
        this.requestStatusChangedBy = requestStatusChangedBy;
        this.isFlaged = isFlaged;
        this.isCancelRequest = isCancelRequest;
    }
}
