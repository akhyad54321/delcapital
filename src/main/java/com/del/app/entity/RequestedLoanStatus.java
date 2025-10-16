package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.enums.LoanStatus;
import com.del.app.enums.LoanSubStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class RequestedLoanStatus extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String delLoanId;
    Long taskRequestId;
    String applicationNo;
    @Enumerated(EnumType.STRING)
    LoanStatus loanStatus;
    @Enumerated(EnumType.STRING)
    LoanSubStatus loanSubStatus;

    public RequestedLoanStatus(String delLoanId, String applicationNo, LoanStatus loanStatus, LoanSubStatus loanSubStatus) {
        this.delLoanId = delLoanId;
        this.applicationNo = applicationNo;
        this.loanStatus = loanStatus;
        this.loanSubStatus = loanSubStatus;
    }
}
