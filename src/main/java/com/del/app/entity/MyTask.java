package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.AttachmentDTO;
import com.del.app.dto.CommentsDTO;
import com.del.app.dto.MyTaskDTO;
import com.del.app.enums.TaskStatus;
import com.del.app.enums.TaskType;
import com.del.app.utils.CommonUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.stream.Collectors;

import static org.hibernate.annotations.CascadeType.ALL;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class MyTask extends Auditable<String> {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    @Column(length = 1000)
    String description;
    @Enumerated(EnumType.STRING)
    TaskType taskType;
    @Enumerated(EnumType.STRING)
    TaskStatus taskStatus;
    @OneToMany
    @Cascade(ALL)
    List<Attachment> attachments;
    Long assignedTo;
    Long assignBy;
    @NotEmpty
    String taskNumber;
    @OneToMany
    @Cascade(ALL)
    List<Comments> comments;

    public MyTaskDTO getMyTaskDTO() {
        List<AttachmentDTO> attachmentDTOList = this.attachments.stream().map(e -> e.getDocumentDTO(e.getId(), e.getFilename())).collect(Collectors.toList());
        List<CommentsDTO> commentsDTOList = this.comments.stream().map(e -> new CommentsDTO(e.getId(), e.getComment(), CommonUtils.getUsername(e.getCreatedBy()), e.getCreationDate())).collect(Collectors.toList());
        return new MyTaskDTO(id, description, taskType, taskStatus, attachmentDTOList, CommonUtils.getUsername(String.valueOf(assignedTo)), CommonUtils.getUsername(String.valueOf(assignBy)), taskNumber, commentsDTOList,creationDate,CommonUtils.getUsername(createdBy),lastModifiedDate);
    }
}