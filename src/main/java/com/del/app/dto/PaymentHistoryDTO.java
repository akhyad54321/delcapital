package com.del.app.dto;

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
public class PaymentHistoryDTO {
    String id;
    Long templateId;
    String paymentReferenceId;
    Long portLoanDetailsId;
    BigDecimal amountOutstandingBeforePayment;
    BigDecimal amountSubtractedFromAmountOutstandingOnDate;
    BigDecimal amountOutstandingAfterPayment;
    BigDecimal principalOutstandingBeforePayment;
    BigDecimal amountSubtractedFromPrincipalOutstanding;
    BigDecimal principalOutstandingAfterPayment;
    BigDecimal amount;
    Date dateOfPayment;
    List<AttachmentDTO> attachmentDTOS;
    PaymentType paymentType;
}
