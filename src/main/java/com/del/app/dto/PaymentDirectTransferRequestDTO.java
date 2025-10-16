package com.del.app.dto;

import com.del.app.enums.PaymentStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentDirectTransferRequestDTO {
    Long id;
    Long userId;
    String delRequestNumber;
    Date paymentDate;
    String chequeOrReferenceNumber;
    BigDecimal depositAmount;
    String originalLender;
    String lenderId;
    Boolean matchFound ;

}
