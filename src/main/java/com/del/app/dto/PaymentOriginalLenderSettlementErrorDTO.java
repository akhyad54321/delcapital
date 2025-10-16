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
public class PaymentOriginalLenderSettlementErrorDTO {
    String id;
    Long paymentDetailsId;
    String lenderId;
    String customerName;
    String debitDate;
    String totalEmi;
    String principalPaid;
    String interestPaid;
    String processingFee;
    String insuranceFee;
    String lateFee;
    String repaymentTag;
    String paymentMode;
    String customerUtr;
    String lenderSettlementDate;
    String lenderSettlementUtr;
    String lenderLoanId;
    String lenderName;
    UploadErrorType uploadErrorType;
    List<ErrorReasons> errorReasons;
}
