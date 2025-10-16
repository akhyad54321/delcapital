package com.del.app.response;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserDetailsResponse {

    String delLoanId;
    String borrowerName;
    String lenderId;
    String mobileNumber;
    String email;

    public UserDetailsResponse(String delLoanId, String borrowerName, String lenderId, String mobileNumber, String email) {
        this.delLoanId = delLoanId;
        this.borrowerName = borrowerName;
        this.lenderId = lenderId;
        this.mobileNumber = mobileNumber;
        this.email = email;
    }
}
