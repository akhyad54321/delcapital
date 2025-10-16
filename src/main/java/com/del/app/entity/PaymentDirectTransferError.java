package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PaymentDirectTransferErrorDTO;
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
public class PaymentDirectTransferError extends Auditable<String> {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    Long paymentDetailsId;
    String date;
    @Column(columnDefinition = "TEXT")
    String narration;
    @Column(columnDefinition = "TEXT")
    String chequeReferenceNumber;
    String valueDate;
    String depositAmount;
    @Column(columnDefinition = "TEXT")
    String originalLender;
    @Column(columnDefinition = "TEXT")
    String lenderId;
    @Enumerated(EnumType.STRING)
    UploadErrorType uploadErrorType = UploadErrorType.ERROR;
    @Type(type = "json")
    @Column(columnDefinition = "TEXT")
    List<ErrorReasons> errorReasons;

    public PaymentDirectTransferError(Long paymentDetailsId, String date, String narration, String chequeReferenceNumber, String valueDate, String depositAmount, String originalLender,String lenderId,UploadErrorType uploadErrorType, String errorName, String errorReason) {
        this.paymentDetailsId = paymentDetailsId;
        this.date = date;
        this.narration = narration;
        this.chequeReferenceNumber = chequeReferenceNumber;
        this.valueDate = valueDate;
        this.depositAmount = depositAmount;
        this.originalLender = originalLender;
        this.lenderId = lenderId;
        this.uploadErrorType = uploadErrorType;
        List<ErrorReasons> errorReasonsList = new ArrayList();
        errorReasonsList.add(new ErrorReasons(errorName, errorReason));
        this.errorReasons = errorReasonsList;
    }

    public PaymentDirectTransferErrorDTO getPaymentDirectTransferErrorDTO(){
        return new PaymentDirectTransferErrorDTO(
                id, paymentDetailsId, date, narration, chequeReferenceNumber, valueDate, depositAmount, originalLender, lenderId, uploadErrorType, errorReasons
        );
    }
}
