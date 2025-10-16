package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PaymentAccountStatementLoanDTO;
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

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PaymentAccountStatementLoan extends Auditable<String> {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    String delLoanId;
    BigDecimal amount;
    String paymentAccountStatementManualId;

    public PaymentAccountStatementLoan(String delLoanId, BigDecimal amount) {
        this.delLoanId = delLoanId;
        this.amount = amount;
    }

    public PaymentAccountStatementLoanDTO getPaymentAccountStatementLoanDTO() {
        return new PaymentAccountStatementLoanDTO(id, delLoanId, amount, paymentAccountStatementManualId);
    }
}
