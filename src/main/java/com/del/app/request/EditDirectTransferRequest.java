package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EditDirectTransferRequest {

    @NotNull(message = "Direct Transfer Id cannot be null")
    Long directTransferId;
    String chequeOrReferenceNumber;
    BigDecimal depositAmount;

}
