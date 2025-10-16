package com.del.app.service.serviceImpl.utils.async;

import com.del.app.request.AssignPortLoanToUserRequest;
import com.del.app.response.TokenResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AssignAllPortLoansInQueue {
    AssignPortLoanToUserRequest assignPortLoanToUserRequest;
    List<Long> portLoanDetailsIdList;
    Long requestUserId;
    Long tokenUserId;
    TokenResponse tokenResponse;
    Long portLoanAssigneeJobDetailsId;
}
