package com.del.app.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateLoanDetailsDTO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String delRequestNumber;
    String borrowersName;
    Date dateOfBirth;
    String gender;
    String emailId;
    String emailId2;
    String phoneNumberAtTimeOfDisbursal;
    String currentPhoneNumber;
    String officePhoneNumber;
    String otherNumber;
    String addressKycDocument;
    Long zipcode1;
    Long zipcode2;
    String currentPostalAddress;
    Boolean moveRequest;
}
