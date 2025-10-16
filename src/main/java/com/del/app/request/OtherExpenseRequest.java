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
public class OtherExpenseRequest {
    @NotEmpty(message = "Enter check or reference number")
    String chequeOrReferenceNumber;
    @NotEmpty
    String credit;
    @NotEmpty
    String debit;
    @NotEmpty
    String remark;
}
