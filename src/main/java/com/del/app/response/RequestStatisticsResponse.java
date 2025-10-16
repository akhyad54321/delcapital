package com.del.app.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RequestStatisticsResponse {
    Long settlementRequest;
    Long nocRequest;
    Long accountSettlementRequest;
    Long accountClosureRequest;
    Long changeProfileRequest;
    Long forgotPasswordRequest;
    Long portfolioApprovalRequest;
    Long directTransferRequest;
    Long accountSuppressedRequest;
    Long updateLoanDetailsRequest;
}
