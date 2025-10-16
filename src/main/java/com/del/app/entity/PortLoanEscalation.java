package com.del.app.entity;

import com.del.app.dto.PortLoanEscalationDTO;
import com.del.app.enums.Escalation;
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
public class PortLoanEscalation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long portfolioDetailsId;
    String escalation = Escalation.Zero.value();
    String delLoanId;
    String portfolioName;
    String portfolioNumber;
    Long escalatedBy;
    @Temporal(TemporalType.DATE)
    Date escalatedDate;
    @Column(columnDefinition = "TEXT")
    String comment;

    public PortLoanEscalation(Long portfolioDetailsId, String delLoanId, String portfolioName, String portfolioNumber) {
        this.portfolioDetailsId = portfolioDetailsId;
        this.delLoanId = delLoanId;
        this.portfolioName = portfolioName;
        this.portfolioNumber = portfolioNumber;
    }

    public PortLoanEscalationDTO getPortLoanEscalationDTO() {
               return new PortLoanEscalationDTO(id, portfolioDetailsId, escalation, delLoanId, portfolioName, portfolioNumber, escalatedBy,
                       escalatedDate, comment);
    }
}
