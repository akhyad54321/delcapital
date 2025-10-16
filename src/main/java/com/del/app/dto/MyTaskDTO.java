package com.del.app.dto;

import com.del.app.enums.TaskStatus;
import com.del.app.enums.TaskType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MyTaskDTO {
    String id;
    String description;
    TaskType taskType;
    TaskStatus taskStatus;
    List<AttachmentDTO> attachmentDTOS;
    String assignedTo;
    String assignBy;
    String taskNumber;
    List<CommentsDTO> commentsDTO;
    Date creationDate;
    String createdBy;
    Date lastModifiedDate;
}
