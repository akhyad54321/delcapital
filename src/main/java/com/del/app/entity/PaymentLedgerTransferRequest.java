package com.del.app.entity;

import com.del.app.audit.Auditable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PaymentLedgerTransferRequest  extends Auditable<String> {


    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    String accountStatementId;
    String referenceNumber;
    BigDecimal depositAmount;
    Date paymentDate;
    String creditTo;
    String debitFrom;
    String remarks;
    String delRequestNumber;

    public PaymentLedgerTransferRequest(String accountStatementId,String referenceNumber, BigDecimal depositAmount, Date date, String creditTo, String debitFrom, String remarks, String delRequestNumber) {
        this.accountStatementId = accountStatementId;
        this.referenceNumber = referenceNumber;
        this.depositAmount = depositAmount;
        this.paymentDate=date;
        this.creditTo = creditTo;
        this.debitFrom = debitFrom;
        this.remarks = remarks;
        this.delRequestNumber = delRequestNumber;
    }
}
