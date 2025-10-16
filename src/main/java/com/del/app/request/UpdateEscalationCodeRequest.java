package com.del.app.request;


import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateEscalationCodeRequest {
    @NotEmpty(message = "Enter escalationCode")
    String escalationCode;
    @NotEmpty(message = "Enter valid delLoanId")
    List<String> delLoanIdList;
    @NotEmpty(message = "Enter comment")
    String comment;
}
