package com.del.app.dto;

import com.del.app.enums.Days;
import com.del.app.enums.InstallmentType;
import com.del.app.enums.ModeOfPayment;
import com.del.app.enums.SettlementStatus;
import com.del.app.response.SettlementDetails;
import com.del.app.utils.CommonUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanSettlementDTO {
    Long id;
    Long taskRequestId;
    ModeOfPayment modeOfPayment;
    BigDecimal settlementAmountAgreed;
    LocalDate settlementStartPeriod;
    LocalDate settlementEndPeriod;
    LocalDate paymentDate;
    BigDecimal waiverAmount;
    InstallmentType installmentType;
    LocalDate installmentStartDate;
    LocalDate installmentEndDate;
    Days installmentDay;
    Long noOfInstallment;
    BigDecimal installmentAmount;
    Date creationDate;
    Date lastModifiedDate;
    String createdBy;
    String lastModifiedBy;
    List<CustomizedSettlementDTO> customizedSettlementDTO;
    String reason;
    List<SettlementDetails> installmentSchedules; // used for installment and customized schedules
    String delUniqueId;
    SettlementStatus settlementStatus;
    BigDecimal interestRate;
    Boolean isDelLoan;

    public LoanSettlementDTO(Long id,Long taskRequestId, ModeOfPayment modeOfPayment, BigDecimal settlementAmountAgreed, Date settlementStartPeriod, Date settlementEndPeriod, Date paymentDate, BigDecimal waiverAmount, InstallmentType installmentType, Date installmentStartDate, Date installmentEndDate, Days installmentDay,Long noOfInstallment, BigDecimal installmentAmount, Date creationDate, Date lastModifiedDate, String createdBy, String lastModifiedBy,String reason,String delUniqueId,SettlementStatus settlementStatus,BigDecimal interestRate,Boolean isDelLoan) {
        this.id = id;
        this.taskRequestId = taskRequestId;
        this.modeOfPayment = modeOfPayment;
        this.settlementAmountAgreed = settlementAmountAgreed;
        this.settlementStartPeriod = CommonUtils.getLocalDate(settlementStartPeriod);
        this.settlementEndPeriod = CommonUtils.getLocalDate(settlementEndPeriod);
        this.paymentDate = CommonUtils.getLocalDate(paymentDate);
        this.waiverAmount = waiverAmount;
        this.installmentType = installmentType;
        this.installmentStartDate = CommonUtils.getLocalDate(installmentStartDate);
        this.installmentEndDate = CommonUtils.getLocalDate(installmentEndDate);
        this.installmentDay = installmentDay;
        this.noOfInstallment = noOfInstallment;
        this.installmentAmount = installmentAmount;
        this.creationDate = creationDate;
        this.lastModifiedDate = lastModifiedDate;
        this.createdBy = createdBy;
        this.lastModifiedBy = lastModifiedBy;
        this.reason = reason;
        this.delUniqueId = delUniqueId;
        this.settlementStatus = settlementStatus;
        this.interestRate = interestRate;
        this.isDelLoan = isDelLoan;
    }
}
