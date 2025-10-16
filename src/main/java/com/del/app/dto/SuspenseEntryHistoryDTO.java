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
public class SuspenseEntryHistoryDTO {

    String id;
    BigDecimal amountPaid;
    String originalLender;
    String lenderId;
    String updatedBy; //userId
    @Temporal(TemporalType.DATE)
    Date paymentDate;
    String paymentReferenceId;
    Long templateId;
    Date creationDate;
    Date lastModifiedDate;
}
