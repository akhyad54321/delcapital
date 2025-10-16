package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotNull;

@AllArgsConstructor
@NoArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChangeReportingManagerRequest {

    @NotNull(message = "Enter valid UserId")
    Long userId;

    @NotNull(message = "Enter valid ParentUserId")
    Long parentUserId;
}
