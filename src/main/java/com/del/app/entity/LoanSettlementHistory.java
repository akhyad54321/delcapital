package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.enums.Days;
import com.del.app.enums.InstallmentType;
import com.del.app.enums.ModeOfPayment;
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
public class LoanSettlementHistory extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    Long loanSettlementId;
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
    Long taskRequestId;

    public LoanSettlementHistory(Long loanSettlementId, ModeOfPayment modeOfPayment, BigDecimal settlementAmountAgreed, Date settlementStartPeriod, Date settlementEndPeriod, Date paymentDate, BigDecimal waiverAmount, InstallmentType installmentType, Date installmentStartDate, Date installmentEndDate, Days installmentDay, Long noOfInstallment, BigDecimal installmentAmount, BigDecimal interestRate, Boolean isDelLoan, Long taskRequestId) {
        this.loanSettlementId = loanSettlementId;
        this.modeOfPayment = modeOfPayment;
        this.settlementAmountAgreed = settlementAmountAgreed;
        this.settlementStartPeriod = settlementStartPeriod;
        this.settlementEndPeriod = settlementEndPeriod;
        this.paymentDate = paymentDate;
        this.waiverAmount = waiverAmount;
        this.installmentType = installmentType;
        this.installmentStartDate = installmentStartDate;
        this.installmentEndDate = installmentEndDate;
        this.installmentDay = installmentDay;
        this.noOfInstallment = noOfInstallment;
        this.installmentAmount = installmentAmount;
        this.interestRate = interestRate;
        this.isDelLoan = isDelLoan;
        this.taskRequestId = taskRequestId;
    }
}
