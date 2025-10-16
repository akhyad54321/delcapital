package com.del.app.dto;

import com.del.app.entity.ErrorReasons;
import com.del.app.enums.UploadErrorType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentAccountStatementErrorDTO {
    String id;
    Long paymentDetailsId;
    String  date;
    String narration;
    String chequeOrReferenceNumber;
    String valueDate;
    String depositAmount;
    UploadErrorType uploadErrorType;
    List<ErrorReasons> errorReasons;
}
