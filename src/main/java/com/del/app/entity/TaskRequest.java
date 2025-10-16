package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.*;
import com.del.app.enums.*;
import com.del.app.utils.CommonUtils;
import com.vladmihalcea.hibernate.type.json.JsonStringType;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.TypeDef;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.hibernate.annotations.CascadeType.ALL;

@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@TypeDef(name = "json", typeClass = JsonStringType.class)
@EntityListeners(AuditingEntityListener.class)
@ToString(callSuper = true)
@Setter
@Getter
public class TaskRequest extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String delLoanId;
    String applicationNo;
    @NotEmpty
    String delRequestNumber;
    @Enumerated(EnumType.STRING)
    RequestType requestType;
    @Enumerated(EnumType.STRING)
    RequestSubType requestSubType;
    @Column(length = 1000)
    String description;
    @OneToMany
    @Cascade(ALL)
    List<Comments> comments;
    @OneToMany
    @Cascade(ALL)
    List<Attachment> attachments;
    @OneToMany
    @Cascade(ALL)
    List<LoanAttachment> loanAttachments;
    @Enumerated(EnumType.STRING)
    RequestStatusType requestStatus;
    @Enumerated(EnumType.STRING)
    ApprovalStatus approvalStatus;
    @Enumerated(EnumType.STRING)
    SeverityType severityType;
    String requestTitle;
    String reason;
    @NotNull
    Long assignedTo;
    Long alternateAdminId;
    Long approvalStatusChangedBy;
    Long requestStatusChangedBy; //User who Close - Reopen Request
    Boolean isFlaged = Boolean.FALSE;
    Boolean isCancelRequest = Boolean.FALSE;

    public TaskRequestDTO getTaskRequestDTO() {
        List<AttachmentDTO> attachmentDTOList = new ArrayList<>();
        if(!attachments.isEmpty())
          attachmentDTOList= this.attachments.stream().map(e->e.getDocumentDTO(e.getId(),e.getFilename())).collect(Collectors.toList());
        if (!loanAttachments.isEmpty())
            attachmentDTOList = this.loanAttachments.stream().map(LoanAttachment::getAttachmentDTO).collect(Collectors.toList());
      List<CommentsDTO> commentsDTOList = this.comments.stream().map(e->new CommentsDTO(e.getId(),e.getComment(), CommonUtils.getUsername(e.getCreatedBy()),e.getCreationDate())).collect(Collectors.toList());
        return new TaskRequestDTO(id, delRequestNumber, delLoanId, requestType, description, CommonUtils.getUsername(createdBy), requestStatus, approvalStatus, assignedTo, commentsDTOList,
                attachmentDTOList,requestTitle, severityType,creationDate,applicationNo,reason, approvalStatusChangedBy, requestStatusChangedBy, isFlaged, isCancelRequest);
    }

    public TaskResponseDTO getTaskResponseDTO() {
        return new TaskResponseDTO(delRequestNumber);
    }

    public TaskRequest(String requestTitle,SeverityType severityType,String delLoanId, String applicationNo, String delRequestNumber, RequestType requestType, String description,
                       List<Comments> comments, RequestStatusType requestStatus, ApprovalStatus approvalStatus,Long assignedTo, Long alternateAdmin) {
        this.requestTitle = requestTitle;
        this.severityType = severityType;
        this.delLoanId = delLoanId;
        this.applicationNo = applicationNo;
        this.delRequestNumber = delRequestNumber;
        this.requestType = requestType;
        this.description = description;
        this.comments = comments;
        this.requestStatus = requestStatus;
        this.approvalStatus = approvalStatus;
        this.assignedTo = assignedTo;
        this.alternateAdminId = alternateAdmin;
    }

    public TaskRequest(String requestTitle,SeverityType severityType,String delLoanId, String applicationNo, String delRequestNumber, RequestType requestType, String description,RequestStatusType requestStatus, ApprovalStatus approvalStatus,Long assignedTo) {
        this.requestTitle = requestTitle;
        this.severityType = severityType;
        this.delLoanId = delLoanId;
        this.applicationNo = applicationNo;
        this.delRequestNumber = delRequestNumber;
        this.requestType = requestType;
        this.description = description;
        this.requestStatus = requestStatus;
        this.approvalStatus = approvalStatus;
        this.assignedTo = assignedTo;
    }

    public TaskRequest(String requestTitle ,SeverityType severityType,String delRequestNumber, RequestType requestType, RequestSubType subRequestType, String description, RequestStatusType requestStatus, ApprovalStatus approvalStatus,
                       String applicationNo, Long assignedTo) {
        this.requestTitle = requestTitle;
        this.severityType = severityType;
        this.delRequestNumber = delRequestNumber;
        this.requestType = requestType;
        this.requestSubType = subRequestType;
        this.description = description;
        this.requestStatus = requestStatus;
        this.approvalStatus = approvalStatus;
        this.applicationNo = applicationNo;
        this.assignedTo = assignedTo;
    }

    public TaskRequest(String delRequestNumber, RequestType requestType, String description, RequestStatusType requestStatus, ApprovalStatus approvalStatus, SeverityType severityType, String requestTitle, Long assignedTo) {
        this.delRequestNumber = delRequestNumber;
        this.requestType = requestType;
        this.description = description;
        this.requestStatus = requestStatus;
        this.approvalStatus = approvalStatus;
        this.severityType = severityType;
        this.requestTitle = requestTitle;
        this.assignedTo = assignedTo;
    }

    public TaskRequest(String requestTitle ,SeverityType severityType,String delRequestNumber, RequestType requestType, String description, RequestStatusType requestStatus, ApprovalStatus approvalStatus, Long assignedTo) {
        this.requestTitle = requestTitle;
        this.severityType = severityType;
        this.delRequestNumber = delRequestNumber;
        this.requestType = requestType;
        this.description = description;
        this.requestStatus = requestStatus;
        this.approvalStatus = approvalStatus;
        this.assignedTo = assignedTo;
    }

    public TaskRequest(String createdBy, String delRequestNumber, RequestType requestType, String description, RequestStatusType requestStatus, ApprovalStatus approvalStatus, SeverityType severityType, String requestTitle, Long assignedTo) {
        this.createdBy = createdBy;
        this.delRequestNumber = delRequestNumber;
        this.requestType = requestType;
        this.description = description;
        this.requestStatus = requestStatus;
        this.approvalStatus = approvalStatus;
        this.severityType = severityType;
        this.requestTitle = requestTitle;
        this.assignedTo = assignedTo;
    }

    public TaskRequest(String delLoanId,String requestTitle ,SeverityType severityType,String delRequestNumber, RequestType requestType, RequestStatusType requestStatus, ApprovalStatus approvalStatus,String description, Long assignedTo) {
        this.requestTitle = requestTitle;
        this.severityType = severityType;
        this.delRequestNumber = delRequestNumber;
        this.requestType = requestType;
        this.delLoanId = delLoanId;
        this.requestStatus = requestStatus;
        this.approvalStatus = approvalStatus;
        this.description = description;
        this.assignedTo = assignedTo;
    }

    public TaskRequest(String requestTitle ,SeverityType severityType,String delRequestNumber, RequestType requestType, RequestStatusType requestStatus, ApprovalStatus approvalStatus,String description, Long assignedTo) {
        this.requestTitle = requestTitle;
        this.severityType = severityType;
        this.delRequestNumber = delRequestNumber;
        this.requestType = requestType;
        this.requestStatus = requestStatus;
        this.approvalStatus = approvalStatus;
        this.description = description;
        this.assignedTo = assignedTo;
    }
}