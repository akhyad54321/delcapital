package com.del.app.dto;

import com.del.app.enums.PaymentStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentAccountStatementDTO {
    String id;
    Long userId;
    Long paymentDetailsId;
    @Temporal(TemporalType.DATE)
    Date date;
    String narration;
    String chequeOrReferenceNumber;
    @Temporal(TemporalType.DATE)
    Date valueDate;
    BigDecimal depositAmount;
    Boolean isReconciled;
    PaymentStatus paymentStatus;
}
