package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PaymentAccountStatementErrorDTO;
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
public class PaymentAccountStatementError extends Auditable<String> {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    Long paymentDetailsId;
    String  date;
    @Column(columnDefinition = "TEXT")
    String narration;
    @Column(columnDefinition = "TEXT")
    String chequeOrReferenceNumber;
    String valueDate;
    String depositAmount;
    @Enumerated(EnumType.STRING)
    UploadErrorType uploadErrorType = UploadErrorType.ERROR;
    @Type(type = "json")
    @Column(columnDefinition = "TEXT")
    List<ErrorReasons> errorReasons;
    String bankId;

    public PaymentAccountStatementError(Long paymentDetailsId, String date, String narration, String chequeOrReferenceNumber, String valueDate, String depositAmount, UploadErrorType uploadErrorType, String errorName, String errorReason) {
        this.paymentDetailsId = paymentDetailsId;
        this.date = date;
        this.narration = narration;
        this.chequeOrReferenceNumber = chequeOrReferenceNumber;
        this.valueDate = valueDate;
        this.depositAmount = depositAmount;
        this.uploadErrorType = uploadErrorType;
        List<ErrorReasons> errorReasonsList = new ArrayList();
        errorReasonsList.add(new ErrorReasons(errorName, errorReason));
        this.errorReasons = errorReasonsList;
    }

    public PaymentAccountStatementErrorDTO getPaymentAccountStatementErrorDTO() {
        return new PaymentAccountStatementErrorDTO(
                id, paymentDetailsId, date, narration, chequeOrReferenceNumber, valueDate, depositAmount, uploadErrorType, errorReasons
        );
    }
}
