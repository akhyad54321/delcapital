package com.del.app.entity;

import com.del.app.audit.Auditable;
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
public class CustomizedSettlementHistory extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long loanSettlementId;
    Long customizedSettlementId;

    BigDecimal firstAgreedAmount;
    Date firstPromisedDate;
    BigDecimal secondAgreedAmount;
    Date secondPromisedDate;
    BigDecimal thirdAgreedAmount;
    Date thirdPromisedDate;
    BigDecimal fourthAgreedAmount;
    Date fourthPromisedDate;
    BigDecimal fifthAgreedAmount;
    Date fifthPromisedDate;
    BigDecimal sixthAgreedAmount;
    Date sixthPromisedDate;

    public CustomizedSettlementHistory(Long loanSettlementId, Long customizedSettlementId, BigDecimal firstAgreedAmount, Date firstPromisedDate, BigDecimal secondAgreedAmount, Date secondPromisedDate, BigDecimal thirdAgreedAmount, Date thirdPromisedDate, BigDecimal fourthAgreedAmount, Date fourthPromisedDate, BigDecimal fifthAgreedAmount, Date fifthPromisedDate, BigDecimal sixthAgreedAmount, Date sixthPromisedDate) {
        this.loanSettlementId = loanSettlementId;
        this.customizedSettlementId = customizedSettlementId;
        this.firstAgreedAmount = firstAgreedAmount;
        this.firstPromisedDate = firstPromisedDate;
        this.secondAgreedAmount = secondAgreedAmount;
        this.secondPromisedDate = secondPromisedDate;
        this.thirdAgreedAmount = thirdAgreedAmount;
        this.thirdPromisedDate = thirdPromisedDate;
        this.fourthAgreedAmount = fourthAgreedAmount;
        this.fourthPromisedDate = fourthPromisedDate;
        this.fifthAgreedAmount = fifthAgreedAmount;
        this.fifthPromisedDate = fifthPromisedDate;
        this.sixthAgreedAmount = sixthAgreedAmount;
        this.sixthPromisedDate = sixthPromisedDate;
    }
}
