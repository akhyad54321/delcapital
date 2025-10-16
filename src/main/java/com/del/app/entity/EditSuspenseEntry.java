package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.enums.ApprovalStatus;
import com.del.app.enums.PaymentStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class EditSuspenseEntry extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    BigDecimal amountPaid;
    String originalLender;
    String lenderId;
    String portfolioNumber;
    @Enumerated(EnumType.STRING)
    PaymentStatus paymentStatus;
    @Temporal(TemporalType.DATE)
    Date paymentDate;
    String paymentReferenceId;
    String paymentTemplateId;
    Long templateId;
    Long taskRequestId;
    String suspenseEntryHistoryId;

}
