package com.del.app.request;

import com.del.app.entity.LoanAttachment;
import com.del.app.entity.PaymentDetails;
import com.del.app.enums.PaymentType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentRequest {

    String originalLender;
    String lenderId;
    BigDecimal amountPaid;
    String utr;
    Date paymentDate;
    Long templateId;
    PaymentDetails paymentDetails;
    PaymentType paymentType;
    List<LoanAttachment> loanAttachments;
}
