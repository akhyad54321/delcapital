package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.AttachmentDTO;
import com.del.app.dto.PaymentHistoryDTO;
import com.del.app.enums.PaymentType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static org.hibernate.annotations.CascadeType.ALL;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PaymentHistory extends Auditable<String> implements Serializable {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    Long templateId;
    String paymentReferenceId;
    Long portLoanDetailsId;
    BigDecimal amountOutstandingBeforePayment;
    BigDecimal amountSubtractedFromAmountOutstandingOnDate;
    BigDecimal amountOutstandingAfterPayment;
    BigDecimal principalOutstandingBeforePayment;
    BigDecimal amountSubtractedFromPrincipalOutstanding;
    BigDecimal principalOutstandingAfterPayment;
    BigDecimal amount;
    Date dateOfPayment;
    @OneToMany
    @Cascade(ALL)
    List<LoanAttachment> loanAttachments;
    @Enumerated(EnumType.STRING)
    PaymentType paymentType;
    Boolean isTracked = Boolean.FALSE;  // if it is true then it means data is mapped in PaymentScheduleDetailTable

    public PaymentHistoryDTO getPaymentHistoryDTO() {
        List<AttachmentDTO> attachmentDTOList = new ArrayList<>();
        if (!loanAttachments.isEmpty())
            attachmentDTOList = this.loanAttachments.stream().map(LoanAttachment::getAttachmentDTO).collect(Collectors.toList());

        return new PaymentHistoryDTO(id, templateId, paymentReferenceId, portLoanDetailsId, amountOutstandingBeforePayment, amountSubtractedFromAmountOutstandingOnDate, amountOutstandingAfterPayment, principalOutstandingBeforePayment, amountSubtractedFromPrincipalOutstanding, principalOutstandingAfterPayment,amount,dateOfPayment,attachmentDTOList,paymentType);
    }

    }
