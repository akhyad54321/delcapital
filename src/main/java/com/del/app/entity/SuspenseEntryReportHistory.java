package com.del.app.entity;

import com.del.app.enums.PaymentStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class SuspenseEntryReportHistory {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    BigDecimal amountPaid;
    String originalLender;
    String lenderId;
    String portfolioNumber;
    @Enumerated(EnumType.STRING)
    PaymentStatus paymentStatus;
    String comments;
    String updatedBy; //userId
    @Temporal(TemporalType.DATE)
    Date paymentDate;
    String paymentReferenceId;
    String paymentAccountStatementId;
    Long templateId;

    public SuspenseEntryReportHistory(String id, BigDecimal amountPaid, String originalLender, String lenderId, String updatedBy, Date paymentDate, String paymentReferenceId, String paymentAccountStatementId, Long templateId) {
        this.id = id;
        this.amountPaid = amountPaid;
        this.originalLender = originalLender;
        this.lenderId = lenderId;
        this.updatedBy = updatedBy;
        this.paymentDate = paymentDate;
        this.paymentReferenceId = paymentReferenceId;
        this.paymentAccountStatementId = paymentAccountStatementId;
        this.templateId = templateId;
    }
}
