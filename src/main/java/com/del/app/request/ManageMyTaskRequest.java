package com.del.app.request;

import com.del.app.enums.TaskStatus;
import com.del.app.enums.TaskType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ManageMyTaskRequest {
    TaskType taskType;
    TaskStatus taskStatus;
    String description;
    Pageable pageable;
    String taskNumber;
    Long assignedTo;
}
