package com.del.app.response;

import com.del.app.dto.PaymentDirectTransferRequestDTO;
import com.del.app.dto.PortLoanDetailsDTO;
import com.del.app.dto.TaskRequestDTO;
import com.del.app.dto.UpdateLoanDetailsDTO;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ViewTaskResponse {
    TaskRequestDTO taskRequestDTO;
    LoanSettlementResponse loanSettlementResponse;
    PortfolioDetailsResponse portfolioDetailsResponse;
    PortLoanDetailsDTO portLoanDetailsDTO;
    UserProfileRequestResponse userProfileRequestResponse;
    AccountClosureOrSettlementDetailsResponse accountClosureOrSettlementDetailsResponse;
    PaymentDirectTransferRequestDTO paymentDirectTransferRequestDTO;
    ForgetPasswordDetailsResponse forgetPasswordDetailsResponse;
    UpdateLoanDetailsDTO updateLoanDetailsDTO;
}
