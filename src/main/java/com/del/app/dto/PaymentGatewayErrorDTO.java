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
public class PaymentGatewayErrorDTO {
    String id;
    Long paymentDetailsId;
    String platformBillId;
    String billerBillId;
    String billerId;
    String billerMcc;
    String platformBillStatus;
    String amountTotal;
    String campaignId;
    String transactionNote;
    String amountPaid;
    String paymentInstrument;
    String paymentDate;
    String paymentReferenceId;
    String paymentReceipt;
    String paymentNetwork;
    String payerVpa;
    String bpcTotal;
    String bpcPercentage;
    String bpcFlat;
    String gstTotal;
    String gstPercentage;
    String gstFlat;
    String settlementDate;
    String settlementUtr;
    String primaryAccountNumber;
    String primaryAccountIfsc;
    String primaryAccountName;
    String primaryAccountSettlementAmount;
    String totalSettlementAmount;
    String split;
    String settlementSplit1Date;
    String settlementSplit1Utr;
    String settlementSplit1Name;
    String settlementSplit1Id;
    String settlementSplit1Ifsc;
    String settlementSplit1Amount;
    String settlementSplit2Date;
    String settlementSplit2Utr;
    String settlementSplit2Name;
    String settlementSplit2Id;
    String settlementSplit2Ifsc;
    String settlementSplit2Amount;
    String settlementSplit3Date;
    String settlementSplit3Utr;
    String settlementSplit3Name;
    String settlementSplit3Id;
    String settlementSplit3Ifsc;
    String settlementSplit3Amount;
    UploadErrorType uploadErrorType;
    List<ErrorReasons> errorReasons;
}
