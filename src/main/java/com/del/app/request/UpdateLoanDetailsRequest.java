package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.lang.Nullable;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateLoanDetailsRequest {

    String delLoanId;
    /*Admin Ops*/
    String borrowersName;
    LocalDate dateOfBirth;
    String gender;
    String emailId;
    String emailId2;
    String phoneNumberAtTimeOfDisbursal;//Landline
    String currentPhoneNumber;//Primary Contact
    String officePhoneNumber;
    String otherNumber;
    String addressKycDocument;//permanent address
    Long zipcode1;
    Long zipcode2;
    String currentPostalAddress;//correspondence address
    /*Admin Data*/

    @Nullable
    String docAttachmentNo;
}
