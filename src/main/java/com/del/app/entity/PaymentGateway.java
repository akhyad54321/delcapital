package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PaymentGatewayDTO;
import com.del.app.enums.PaymentStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PaymentGateway extends Auditable<String> implements Serializable {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    Long userId;
    Long paymentDetailsId;
    String lenderId;
    String originalLender;
    //    excel Records
    String platformBillId;
    @Column(columnDefinition = "TEXT")
    String billerBillId;
    String billerId;
    String billerMcc;
    String platformBillStatus;
    BigDecimal amountTotal;
    String campaignId;
    @Column(columnDefinition = "TEXT")
    String transactionNote;
    BigDecimal amountPaid;
    String paymentInstrument;
    @Temporal(TemporalType.DATE)
    Date paymentDate;
    String paymentReferenceId;
    @Column(columnDefinition = "TEXT")
    String paymentReceipt;
    String paymentNetwork;
    String payerVpa;
    BigDecimal bpcTotal;
    BigDecimal bpcPercentage;
    BigDecimal bpcFlat;
    Float gstTotal;
    BigDecimal gstPercentage;
    BigDecimal gstFlat;
    @Temporal(TemporalType.DATE)
    Date settlementDate;
    @Column(columnDefinition = "TEXT")
    String settlementUtr;
    String primaryAccountNumber;
    String primaryAccountIfsc;
    String primaryAccountName;
    BigDecimal primaryAccountSettlementAmount;
    BigDecimal totalSettlementAmount;
    String split;
    @Temporal(TemporalType.DATE)
    Date settlementSplit1Date;
    @Column(columnDefinition = "TEXT")
    String settlementSplit1Utr;
    String settlementSplit1Name;
    String settlementSplit1Id;
    String settlementSplit1Ifsc;
    BigDecimal settlementSplit1Amount;
    @Temporal(TemporalType.DATE)
    Date settlementSplit2Date;
    @Column(columnDefinition = "TEXT")
    String settlementSplit2Utr;
    String settlementSplit2Name;
    String settlementSplit2Id;
    String settlementSplit2Ifsc;
    BigDecimal settlementSplit2Amount;
    @Temporal(TemporalType.DATE)
    Date settlementSplit3Date;
    @Column(columnDefinition = "TEXT")
    String settlementSplit3Utr;
    String settlementSplit3Name;
    String settlementSplit3Id;
    String settlementSplit3Ifsc;
    BigDecimal settlementSplit3Amount;

    Boolean isReconciled = Boolean.FALSE;
    @Enumerated(EnumType.STRING)
    PaymentStatus paymentStatus = PaymentStatus.NON_SUSPICIOUS;

    public PaymentGatewayDTO getPaymentGatewayDTO() {
        return new PaymentGatewayDTO(
                id, userId, paymentDetailsId, lenderId, originalLender,platformBillId, billerBillId, billerId, billerMcc, platformBillStatus, amountTotal, campaignId, transactionNote, amountPaid, paymentInstrument, paymentDate, paymentReferenceId, paymentReceipt,  paymentNetwork, payerVpa, bpcTotal, bpcPercentage, bpcFlat, gstTotal, gstPercentage, gstFlat, settlementDate, settlementUtr, primaryAccountNumber, primaryAccountIfsc, primaryAccountName, primaryAccountSettlementAmount,
                totalSettlementAmount, split, settlementSplit1Date, settlementSplit1Utr, settlementSplit1Name, settlementSplit1Id, settlementSplit1Ifsc, settlementSplit1Amount, settlementSplit2Date, settlementSplit2Utr, settlementSplit2Name, settlementSplit2Id, settlementSplit2Ifsc, settlementSplit2Amount, settlementSplit3Date, settlementSplit3Utr, settlementSplit3Name, settlementSplit3Id, settlementSplit3Ifsc, settlementSplit3Amount, isReconciled, paymentStatus
        );
    }
}
