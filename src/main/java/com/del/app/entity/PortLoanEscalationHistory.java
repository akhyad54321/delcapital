package com.del.app.entity;

import com.del.app.audit.Auditable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortLoanEscalationHistory extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long portfolioDetailsId;
    String escalation;
    String delLoanId;
    Long escalatedBy;
    @Temporal(TemporalType.DATE)
    Date escalatedDate;

    public PortLoanEscalationHistory(Long portfolioDetailsId, String escalation, String delLoanId, Long escalatedBy, Date escalatedDate) {
        this.portfolioDetailsId = portfolioDetailsId;
        this.escalation = escalation;
        this.delLoanId = delLoanId;
        this.escalatedBy = escalatedBy;
        this.escalatedDate = escalatedDate;
    }
}
