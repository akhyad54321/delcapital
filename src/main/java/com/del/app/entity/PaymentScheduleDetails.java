package com.del.app.entity;

import com.del.app.audit.Auditable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PaymentScheduleDetails extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long loanSettlementId;
    Long portLoanDetailsId;
    Date expectedDate;
    BigDecimal expectedAmount;
    Date receivedDate;
    BigDecimal receivedAmount;
    Boolean isSettled;
    Date settlementDate;

    public PaymentScheduleDetails(Long loanSettlementId, Long portLoanDetailsId, Date expectedDate, BigDecimal expectedAmount) {
        this.loanSettlementId = loanSettlementId;
        this.portLoanDetailsId = portLoanDetailsId;
        this.expectedDate = expectedDate;
        this.expectedAmount = expectedAmount;
    }
}
