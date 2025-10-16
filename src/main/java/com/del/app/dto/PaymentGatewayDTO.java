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
public class PaymentGatewayDTO {
    String id;
    Long userId;
    Long paymentDetailsId;
    String lenderId;
    String originalLender;
    String platformBillId;
    String billerBillId;
    String billerId;
    String billerMcc;
    String platformBillStatus;
    BigDecimal amountTotal;
    String campaignId;
    String transactionNote;
    BigDecimal amountPaid;
    String paymentInstrument;
    Date paymentDate;
    String paymentReferenceId;
    String paymentReceipt;
    String paymentNetwork;
    String payerVpa;
    BigDecimal bpcTotal;
    BigDecimal bpcPercentage;
    BigDecimal bpcFlat;
    Float gstTotal;
    BigDecimal gstPercentage;
    BigDecimal gstFlat;
    Date settlementDate;
    String settlementUtr;
    String primaryAccountNumber;
    String primaryAccountIfsc;
    String primaryAccountName;
    BigDecimal primaryAccountSettlementAmount;
    BigDecimal totalSettlementAmount;
    String split;
    Date settlementSplit1Date;
    String settlementSplit1Utr;
    String settlementSplit1Name;
    String settlementSplit1Id;
    String settlementSplit1Ifsc;
    BigDecimal settlementSplit1Amount;
    Date settlementSplit2Date;
    String settlementSplit2Utr;
    String settlementSplit2Name;
    String settlementSplit2Id;
    String settlementSplit2Ifsc;
    BigDecimal settlementSplit2Amount;
    Date settlementSplit3Date;
    String settlementSplit3Utr;
    String settlementSplit3Name;
    String settlementSplit3Id;
    String settlementSplit3Ifsc;
    BigDecimal settlementSplit3Amount;
    Boolean isReconciled;
    PaymentStatus paymentStatus;
}
