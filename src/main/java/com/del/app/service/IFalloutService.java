package com.del.app.service;

import com.del.app.response.TokenResponse;

public interface IFalloutService {

    void changePortJobStatus(Long portJobDetailsId, TokenResponse tokenResponse);

    void changePortLoanAssigneJobStatus(Long portLoanAssigneeJobDetailsId, TokenResponse tokenResponse);
}
