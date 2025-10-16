package com.del.app.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UnSuppressPortLoansRequest {
    List<Long> portLoanDetailsIdList;
    @NotEmpty
    String comment;
}