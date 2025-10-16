package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PaymentAccountStatementDTO;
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
public class PaymentAccountStatement extends Auditable<String> implements Serializable {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    Long userId;
    Long paymentDetailsId;
    @Temporal(TemporalType.DATE)
    Date date;
    @Column(columnDefinition = "TEXT")
    String narration;
    @Column(columnDefinition = "TEXT")
    String chequeOrReferenceNumber;
    @Temporal(TemporalType.DATE)
    Date valueDate;
    BigDecimal depositAmount;
    Boolean isReconciled = Boolean.FALSE;
    @Enumerated(EnumType.STRING)
    PaymentStatus paymentStatus = PaymentStatus.SUSPENSE;
    String credit;
    String debit;
    String remark;
    @ManyToOne
    Bank bank;

    public PaymentAccountStatementDTO getPaymentAccountStatementDTO() {
        return new PaymentAccountStatementDTO(id, userId, paymentDetailsId, date, narration, chequeOrReferenceNumber, valueDate, depositAmount, isReconciled, paymentStatus);
    }
}
