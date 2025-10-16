package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateBankAccountDetailsRequest {
    String bankAccountNumber;
    String bankIfsc;
    String branchAddress;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    Date dateOfLoanDisbursal;
    BigDecimal amountDisbursedToLoanAccount;
    String utrNumberForPayment;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    Date loanSanctionDate;
    String bankAccountDetailsOfLoan;

}
