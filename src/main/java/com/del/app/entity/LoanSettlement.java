package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.LoanSettlementDTO;
import com.del.app.enums.Days;
import com.del.app.enums.InstallmentType;
import com.del.app.enums.ModeOfPayment;
import com.del.app.enums.SettlementStatus;
import com.del.app.utils.CommonUtils;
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
public class LoanSettlement extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long taskRequestId;
    String delUniqueId;
    @Enumerated(EnumType.STRING)
    SettlementStatus settlementStatus;
    @Enumerated(EnumType.STRING)
    ModeOfPayment modeOfPayment;
    BigDecimal settlementAmountAgreed;
    Date settlementStartPeriod;
    Date settlementEndPeriod;
    Date paymentDate;
    BigDecimal waiverAmount;
    @Enumerated(EnumType.STRING)
    InstallmentType installmentType;
    Date installmentStartDate;
    Date installmentEndDate;
    @Enumerated(EnumType.STRING)
    Days installmentDay;
    Long noOfInstallment;
    BigDecimal installmentAmount;
    BigDecimal interestRate;
    Boolean isDelLoan;
    String reason;

    public LoanSettlementDTO getLoanSettlementDTO() {
        return new LoanSettlementDTO(id,taskRequestId, modeOfPayment, settlementAmountAgreed, settlementStartPeriod, settlementEndPeriod, paymentDate, waiverAmount, installmentType, installmentStartDate,
                installmentEndDate, installmentDay, noOfInstallment, installmentAmount, creationDate, lastModifiedDate, CommonUtils.getUsername(createdBy), CommonUtils.getUsername(lastModifiedBy), reason,delUniqueId,settlementStatus,interestRate,isDelLoan);
    }
}
