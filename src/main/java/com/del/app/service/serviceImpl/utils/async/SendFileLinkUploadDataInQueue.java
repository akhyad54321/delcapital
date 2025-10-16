package com.del.app.service.serviceImpl.utils.async;

import com.del.app.response.TokenResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SendFileLinkUploadDataInQueue {
    Long portfolioDetailsId;
    Long portJobDetailsId;
    String portfolioName;
    TokenResponse tokenResponse;
}
