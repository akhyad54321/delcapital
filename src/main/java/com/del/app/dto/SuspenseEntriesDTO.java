package com.del.app.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SuspenseEntriesDTO {

    String id;
    BigDecimal amountPaid;
    String originalLender;
    String lenderId;
    String portfolioNumber;
    @Temporal(TemporalType.DATE)
    Date paymentDate;
    String paymentReferenceId;
    String paymentTemplateId;
    Long templateId;
}
