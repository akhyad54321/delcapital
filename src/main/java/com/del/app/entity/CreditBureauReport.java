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

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class CreditBureauReport extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    Long batchNo;
    String portfolioName;
    String portfolioNumber;
    String lenderId;
    String delLoanId;
    Long dpd;
    String panCardNo;
    BigDecimal amountOutstandingOnDate;
    BigDecimal amountCollected;

    public CreditBureauReport(Long batchNo, String portfolioName, String portfolioNumber, String lenderId, String delLoanId, Long dpd, String panCardNo, BigDecimal amountOutstandingOnDate, BigDecimal amountCollected) {
        this.batchNo = batchNo;
        this.portfolioName = portfolioName;
        this.portfolioNumber = portfolioNumber;
        this.lenderId = lenderId;
        this.delLoanId = delLoanId;
        this.dpd = dpd;
        this.panCardNo = panCardNo;
        this.amountOutstandingOnDate = amountOutstandingOnDate;
        this.amountCollected = amountCollected;
    }
}
