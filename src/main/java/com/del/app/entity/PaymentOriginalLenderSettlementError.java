package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PaymentOriginalLenderSettlementDTO;
import com.del.app.dto.PaymentOriginalLenderSettlementErrorDTO;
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

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Lob;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@TypeDef(name = "json", typeClass = JsonStringType.class)
@Entity
public class PaymentOriginalLenderSettlementError extends Auditable<String> {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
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

    @Enumerated(EnumType.STRING)
    UploadErrorType uploadErrorType = UploadErrorType.ERROR;
    @Type(type = "json")
    @Column(columnDefinition = "TEXT")
    List<ErrorReasons> errorReasons;

    public PaymentOriginalLenderSettlementError(Long paymentDetailsId,String lenderId, String customerName, String debitDate, String totalEmi, String principalPaid, String interestPaid, String processingFee,
    String insuranceFee,String lateFee,String repaymentTag, String paymentMode, String customerUtr, String lenderSettlementDate, String lenderSettlementUtr,String lenderLoanId,String lenderName, UploadErrorType uploadErrorType, String errorName, String errorReason) {
        this.paymentDetailsId = paymentDetailsId;
        this.lenderId = lenderId;
        this.customerName = customerName;
        this.debitDate = debitDate;
        this.totalEmi = totalEmi;
        this.principalPaid = principalPaid;
        this.interestPaid = interestPaid;
        this.processingFee = processingFee;
        this.insuranceFee = insuranceFee;
        this.lateFee = lateFee;
        this.repaymentTag = repaymentTag;
        this.paymentMode = paymentMode;
        this.customerUtr = customerUtr;
        this.lenderSettlementDate = lenderSettlementDate;
        this.lenderSettlementUtr = lenderSettlementUtr;
        this.lenderLoanId = lenderLoanId;
        this.lenderName = lenderName;
        this.uploadErrorType = uploadErrorType;
        List<ErrorReasons> errorReasonsList = new ArrayList();
        errorReasonsList.add(new ErrorReasons(errorName, errorReason));
        this.errorReasons = errorReasonsList;
    }

    public PaymentOriginalLenderSettlementErrorDTO getPaymentOriginalLenderSettlementErrorDTO() {
        return new PaymentOriginalLenderSettlementErrorDTO(
                id, paymentDetailsId, lenderId, customerName, debitDate, totalEmi, principalPaid, interestPaid, processingFee, insuranceFee, lateFee,
                repaymentTag, paymentMode, customerUtr, lenderSettlementDate, lenderSettlementUtr, lenderLoanId, lenderName, uploadErrorType, errorReasons
        );
    }
}
