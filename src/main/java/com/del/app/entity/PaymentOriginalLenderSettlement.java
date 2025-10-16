package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PaymentGatewayErrorDTO;
import com.del.app.dto.PaymentOriginalLenderSettlementDTO;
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
public class PaymentOriginalLenderSettlement extends Auditable<String> implements Serializable {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    Long userId;
    Long paymentDetailsId;

    @Column(columnDefinition = "TEXT")
    String lenderId; //mandatory
    @Column(length = 255)
    String customerName;
    @Temporal(TemporalType.DATE)
    Date debitDate; //mandatory
    BigDecimal totalEmi; //mandatory
    BigDecimal principalPaid;
    BigDecimal interestPaid;
    BigDecimal processingFee;
    BigDecimal insuranceFee;
    BigDecimal lateFee;
    String repaymentTag;
    String paymentMode;
    String customerUtr;
    @Temporal(TemporalType.DATE)
    Date lenderSettlementDate; //mandatory
    @Column(columnDefinition = "TEXT")
    String lenderSettlementUtr; //mandatory
    @Column(columnDefinition = "TEXT")
    String lenderLoanId;
    @Column(length = 255)
    String lenderName;
    @Column(columnDefinition = "TEXT")
    String originalLender;
    Boolean isReconciled = Boolean.FALSE;
    @Enumerated(EnumType.STRING)
    PaymentStatus paymentStatus = PaymentStatus.NON_SUSPICIOUS;

    public PaymentOriginalLenderSettlementDTO getPaymentOriginalLenderSettlementDTO() {
        return new PaymentOriginalLenderSettlementDTO(
                id, userId, paymentDetailsId, lenderId, customerName, debitDate,totalEmi, principalPaid, interestPaid, processingFee, insuranceFee, lateFee,
                repaymentTag, paymentMode, customerUtr, lenderSettlementDate, lenderSettlementUtr, lenderLoanId, lenderName, originalLender, isReconciled, paymentStatus
        );
    }
}
