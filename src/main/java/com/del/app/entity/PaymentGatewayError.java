package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PaymentGatewayDTO;
import com.del.app.dto.PaymentGatewayErrorDTO;
import com.del.app.enums.UploadErrorType;
import com.vladmihalcea.hibernate.type.json.JsonStringType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@TypeDef(name = "json", typeClass = JsonStringType.class)
@Entity
public class PaymentGatewayError extends Auditable<String> {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    Long paymentDetailsId;
    //    excel Records
    String platformBillId;
    @Column(columnDefinition = "TEXT")
    String billerBillId;
    String billerId;
    String billerMcc;
    String platformBillStatus;
    String amountTotal;
    String campaignId;
    @Column(columnDefinition = "TEXT")
    String transactionNote;
    String amountPaid;
    String paymentInstrument;
    String paymentDate;
    String paymentReferenceId;
    @Column(columnDefinition = "TEXT")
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
    @Column(columnDefinition = "TEXT")
    String settlementUtr;
    String primaryAccountNumber;
    String primaryAccountIfsc;
    String primaryAccountName;
    String primaryAccountSettlementAmount;
    String totalSettlementAmount;
    String split;
    String settlementSplit1Date;
    @Column(columnDefinition = "TEXT")
    String settlementSplit1Utr;
    String settlementSplit1Name;
    String settlementSplit1Id;
    String settlementSplit1Ifsc;
    String settlementSplit1Amount;
    String settlementSplit2Date;
    @Column(columnDefinition = "TEXT")
    String settlementSplit2Utr;
    String settlementSplit2Name;
    String settlementSplit2Id;
    String settlementSplit2Ifsc;
    String settlementSplit2Amount;
    String settlementSplit3Date;
    @Column(columnDefinition = "TEXT")
    String settlementSplit3Utr;
    String settlementSplit3Name;
    String settlementSplit3Id;
    String settlementSplit3Ifsc;
    String settlementSplit3Amount;
    @Enumerated(EnumType.STRING)
    UploadErrorType uploadErrorType = UploadErrorType.ERROR;
    @Type(type = "json")
    @Column(columnDefinition = "TEXT")
    List<ErrorReasons> errorReasons;

    public PaymentGatewayError(Long paymentDetailsId,  String platformBillId, String billerBillId, String billerId, String billerMcc, String platformBillStatus, String amountTotal, String campaignId, String transactionNote, String amountPaid, String paymentInstrument, String paymentDate, String paymentReferenceId, String paymentReceipt, String paymentNetwork, String payerVpa, String bpcTotal, String bpcPercentage, String bpcFlat, String gstTotal, String gstPercentage, String gstFlat, String settlementDate, String settlementUtr, String primaryAccountNumber, String primaryAccountIfsc, String primaryAccountName, String primaryAccountSettlementAmount, String totalSettlementAmount, String split, String settlementSplit1Date, String settlementSplit1Utr, String settlementSplit1Name, String settlementSplit1Id, String settlementSplit1Ifsc, String settlementSplit1Amount, String settlementSplit2Date, String settlementSplit2Utr, String settlementSplit2Name, String settlementSplit2Id, String settlementSplit2Ifsc, String settlementSplit2Amount, String settlementSplit3Date, String settlementSplit3Utr, String settlementSplit3Name, String settlementSplit3Id, String settlementSplit3Ifsc, String settlementSplit3Amount, UploadErrorType uploadErrorType, String errorName, String errorReason) {
        this.paymentDetailsId = paymentDetailsId;
        this.platformBillId = platformBillId;
        this.billerBillId = billerBillId;
        this.billerId = billerId;
        this.billerMcc = billerMcc;
        this.platformBillStatus = platformBillStatus;
        this.amountTotal = amountTotal;
        this.campaignId = campaignId;
        this.transactionNote = transactionNote;
        this.amountPaid = amountPaid;
        this.paymentInstrument = paymentInstrument;
        this.paymentDate = paymentDate;
        this.paymentReferenceId = paymentReferenceId;
        this.paymentReceipt = paymentReceipt;
        this.paymentNetwork = paymentNetwork;
        this.payerVpa = payerVpa;
        this.bpcTotal = bpcTotal;
        this.bpcPercentage = bpcPercentage;
        this.bpcFlat = bpcFlat;
        this.gstTotal = gstTotal;
        this.gstPercentage = gstPercentage;
        this.gstFlat = gstFlat;
        this.settlementDate = settlementDate;
        this.settlementUtr = settlementUtr;
        this.primaryAccountNumber = primaryAccountNumber;
        this.primaryAccountIfsc = primaryAccountIfsc;
        this.primaryAccountName = primaryAccountName;
        this.primaryAccountSettlementAmount = primaryAccountSettlementAmount;
        this.totalSettlementAmount = totalSettlementAmount;
        this.split = split;
        this.settlementSplit1Date = settlementSplit1Date;
        this.settlementSplit1Utr = settlementSplit1Utr;
        this.settlementSplit1Name = settlementSplit1Name;
        this.settlementSplit1Id = settlementSplit1Id;
        this.settlementSplit1Ifsc = settlementSplit1Ifsc;
        this.settlementSplit1Amount = settlementSplit1Amount;
        this.settlementSplit2Date = settlementSplit2Date;
        this.settlementSplit2Utr = settlementSplit2Utr;
        this.settlementSplit2Name = settlementSplit2Name;
        this.settlementSplit2Id = settlementSplit2Id;
        this.settlementSplit2Ifsc = settlementSplit2Ifsc;
        this.settlementSplit2Amount = settlementSplit2Amount;
        this.settlementSplit3Date = settlementSplit3Date;
        this.settlementSplit3Utr = settlementSplit3Utr;
        this.settlementSplit3Name = settlementSplit3Name;
        this.settlementSplit3Id = settlementSplit3Id;
        this.settlementSplit3Ifsc = settlementSplit3Ifsc;
        this.settlementSplit3Amount = settlementSplit3Amount;
        this.uploadErrorType = uploadErrorType;
        List<ErrorReasons> errorReasonsList = new ArrayList();
        errorReasonsList.add(new ErrorReasons(errorName, errorReason));
        this.errorReasons = errorReasonsList;
    }

    public PaymentGatewayErrorDTO getPaymentGatewayErrorDTO() {
        return new PaymentGatewayErrorDTO(
                id, paymentDetailsId, platformBillId, billerBillId, billerId, billerMcc, platformBillStatus, amountTotal, campaignId, transactionNote, amountPaid, paymentInstrument, paymentDate, paymentReferenceId, paymentReceipt,  paymentNetwork, payerVpa, bpcTotal, bpcPercentage, bpcFlat, gstTotal, gstPercentage, gstFlat, settlementDate, settlementUtr, primaryAccountNumber, primaryAccountIfsc, primaryAccountName, primaryAccountSettlementAmount,
                totalSettlementAmount, split, settlementSplit1Date, settlementSplit1Utr, settlementSplit1Name, settlementSplit1Id, settlementSplit1Ifsc, settlementSplit1Amount, settlementSplit2Date, settlementSplit2Utr, settlementSplit2Name, settlementSplit2Id, settlementSplit2Ifsc, settlementSplit2Amount, settlementSplit3Date, settlementSplit3Utr, settlementSplit3Name, settlementSplit3Id, settlementSplit3Ifsc, settlementSplit3Amount, uploadErrorType, errorReasons
        );
    }

}
