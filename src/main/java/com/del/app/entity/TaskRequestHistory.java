package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.enums.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Cascade;

import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

import static org.hibernate.annotations.CascadeType.ALL;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class TaskRequestHistory extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long taskRequestId;
    String delLoanId;
    String applicationNo;
    @NotEmpty
    String delRequestNumber;
    @Enumerated(EnumType.STRING)
    RequestType requestType;
    @Enumerated(EnumType.STRING)
    RequestSubType requestSubType;
    String description;
    @OneToMany
    @Cascade(ALL)
    List<CommentsHistory> commentsHistory;
    @OneToMany
    @Cascade(ALL)
    List<AttachmentHistory> attachmentsHistory;
    @Enumerated(EnumType.STRING)
    RequestStatusType requestStatus;
    @Enumerated(EnumType.STRING)
    ApprovalStatus approvalStatus;
    @Enumerated(EnumType.STRING)
    SeverityType severityType;
    String requestTitle;
    @NotNull
    Long assignedTo;
    Long approvalStatusChangedBy;
    Long requestStatusChangedBy; //User who Close - Reopen Request
    Boolean isCancelRequest;


    public TaskRequestHistory(Long taskRequestId, String delLoanId, String applicationNo, String delRequestNumber, RequestType requestType, RequestSubType requestSubType, String description,
                              List<CommentsHistory> commentsHistory, List<AttachmentHistory> attachmentsHistory, RequestStatusType requestStatus, ApprovalStatus approvalStatus, SeverityType severityType,
                              String requestTitle, Long assignedTo, Long approvalStatusChangedBy, Long requestStatusChangedBy,Boolean isCancelRequest) {
        this.taskRequestId = taskRequestId;
        this.delLoanId = delLoanId;
        this.applicationNo = applicationNo;
        this.delRequestNumber = delRequestNumber;
        this.requestType = requestType;
        this.requestSubType = requestSubType;
        this.description = description;
        this.commentsHistory = commentsHistory;
        this.attachmentsHistory = attachmentsHistory;
        this.requestStatus = requestStatus;
        this.approvalStatus = approvalStatus;
        this.severityType = severityType;
        this.requestTitle = requestTitle;
        this.assignedTo = assignedTo;
        this.approvalStatusChangedBy = approvalStatusChangedBy;
        this.requestStatusChangedBy = requestStatusChangedBy;
        this.isCancelRequest = isCancelRequest;
    }
}
