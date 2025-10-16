package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotEmpty;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RejectTaskRequest {
    @NotEmpty(message = "Enter delRequestNumber")
    String delRequestNumber;
    @NotEmpty(message = "Enter rejectReason")
    String rejectReason;
}
