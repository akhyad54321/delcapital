package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskRequestParameter {
    String requestTitle;
    String description;
    String comments;
    @Pattern(regexp = "DATA_REQUEST|USER_CREATION_REQUEST|CHANGE_REQUEST|ACCESS_REPORT_REQUEST", message = "Invalid RequestType")
    String requestType;
    @Pattern(regexp = "LOW|MEDIUM|HIGH", message = "Invalid Severity Type")
    String severityType;

}
