package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.SuspenseEntriesDTO;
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
public class SuspenseEntries extends Auditable<String> implements Serializable {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    BigDecimal amountPaid;
    @Column(columnDefinition = "TEXT")
    String originalLender;
    @Column(columnDefinition = "TEXT")
    String lenderId;
    String portfolioNumber;
    @Temporal(TemporalType.DATE)
    Date paymentDate;
    @Column(columnDefinition = "TEXT")
    String paymentReferenceId;
    @Column(columnDefinition = "TEXT")
    String paymentTemplateId;
    Long templateId;

    public SuspenseEntries(BigDecimal amountPaid, String lenderId, String originalLender, String portfolioNumber, Date paymentDate, String paymentReferenceId, String paymentTemplateId, Long templateId) {
        this.amountPaid = amountPaid;
        this.lenderId = lenderId;
        this.originalLender = originalLender;
        this.portfolioNumber = portfolioNumber;
        this.paymentDate = paymentDate;
        this.paymentReferenceId = paymentReferenceId;
        this.paymentTemplateId = paymentTemplateId;
        this.templateId = templateId;
    }

    public SuspenseEntriesDTO getSuspenseEntriesDTO(){
        return new SuspenseEntriesDTO(id,amountPaid,originalLender,lenderId,portfolioNumber,paymentDate,paymentReferenceId,paymentTemplateId, templateId);
    }


}
