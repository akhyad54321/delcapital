package com.del.app.service.serviceImpl.utils.async;

import com.del.app.response.TokenResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SendPaymentDataInQueue implements Serializable {
    Long paymentDetailsId;
    Long templateId;
    String originalLender;
    TokenResponse tokenResponse;
    String bankId;

    public SendPaymentDataInQueue(Long paymentDetailsId, Long templateId, TokenResponse tokenResponse) {
        this.paymentDetailsId = paymentDetailsId;
        this.templateId = templateId;
        this.tokenResponse = tokenResponse;
    }
}
