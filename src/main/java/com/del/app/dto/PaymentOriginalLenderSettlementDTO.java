package com.del.app.dto;

import com.del.app.enums.PaymentStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentOriginalLenderSettlementDTO {
    String id;
    Long userId;
    Long paymentDetailsId;
    String lenderId;
    String customerName;
    Date debitDate;
    BigDecimal totalEmi;
    BigDecimal principalPaid;
    BigDecimal interestPaid;
    BigDecimal processingFee;
    BigDecimal insuranceFee;
    BigDecimal lateFee;
    String repaymentTag;
    String paymentMode;
    String customerUtr;
    Date lenderSettlementDate;
    String lenderSettlementUtr;
    String lenderLoanId;
    String lenderName;
    String originalLender;
    Boolean isReconciled;
    PaymentStatus paymentStatus;
}
