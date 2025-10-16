package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReOpenTaskRequest {
    @NotEmpty(message = "Enter valid DEL Request Number")
    @Pattern(regexp = "^DEL-\\d{8}-\\d+$", message = "Id must be in format i.e. DEL-yyyyMMdd-001 For e.g. DEL-20230312-001")
    String delRequestNumber;
    @NotEmpty(message = "Reason should not be empty")
    String reason;
}
