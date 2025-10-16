package com.del.app.dto;

import com.del.app.entity.ErrorReasons;
import com.del.app.enums.UploadErrorType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentDirectTransferErrorDTO {
    String id;
    Long paymentDetailsId;
    String date;
    String narration;
    String chequeReferenceNumber;
    String valueDate;
    String depositAmount;
    String originalLender;
    String lenderId;
    UploadErrorType uploadErrorType;
    List<ErrorReasons> errorReasons;
}
