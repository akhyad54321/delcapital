package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PaymentDirectTransferRequestDTO;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PaymentDirectTransferRequest extends Auditable<String> implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long userId;
    String delRequestNumber;
    //html form data
    Date paymentDate;
    String chequeOrReferenceNumber;
    BigDecimal depositAmount;
    String originalLender;
    String lenderId;
    Boolean matchFound = Boolean.FALSE;

    public PaymentDirectTransferRequest(Long userId, String delRequestNumber, Date paymentDate, String chequeOrReferenceNumber, BigDecimal depositAmount, String originalLender, String lenderId) {
        this.userId = userId;
        this.delRequestNumber = delRequestNumber;
        this.paymentDate = paymentDate;
        this.chequeOrReferenceNumber = chequeOrReferenceNumber;
        this.depositAmount = depositAmount;
        this.originalLender = originalLender;
        this.lenderId = lenderId;
    }
    public PaymentDirectTransferRequestDTO getPaymentDirectTransferRequestDTO(){
        return new PaymentDirectTransferRequestDTO(
                id, userId, delRequestNumber, paymentDate,chequeOrReferenceNumber,  depositAmount,originalLender, lenderId,matchFound);
    }


}