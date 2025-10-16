package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.SuspenseEntryHistoryDTO;
import com.del.app.utils.CommonUtils;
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
public class SuspenseEntryHistory extends Auditable<String> implements Serializable {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    BigDecimal amountPaid;
    String originalLender;
    String lenderId;
    String updatedBy; //userId
    @Temporal(TemporalType.DATE)
    Date paymentDate;
    String paymentReferenceId;
    Long templateId;

    public SuspenseEntryHistoryDTO getSuspenseEntryHistoryDTO(){
        return new SuspenseEntryHistoryDTO(id,amountPaid,originalLender,lenderId,CommonUtils.getUsername(updatedBy),paymentDate,paymentReferenceId, templateId,creationDate,lastModifiedDate);
    }
}
