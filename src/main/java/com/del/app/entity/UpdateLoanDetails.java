package com.del.app.entity;

import com.del.app.dto.PortLoanErrorDTO;
import com.del.app.dto.UpdateLoanDetailsDTO;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.sql.Update;

import javax.persistence.*;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class UpdateLoanDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String delRequestNumber;
    /*Admin Ops*/
    @Column(length = 255)
    String borrowersName;
    Date dateOfBirth;
    String gender;
    String emailId;
    String emailId2;
    String phoneNumberAtTimeOfDisbursal;//Landline
    String currentPhoneNumber;//Primary Contact
    String officePhoneNumber;
    String otherNumber;
    String addressKycDocument;//permanent address (as per kyc)
    Long zipcode1;
    Long zipcode2;
    String currentPostalAddress;// Communication/correspondence address (IF ANY)
    Boolean moveRequest = Boolean.FALSE;

    public UpdateLoanDetails(String delRequestNumber, String borrowersName, Date dateOfBirth, String gender, String emailId, String emailId2, String phoneNumberAtTimeOfDisbursal, String currentPhoneNumber, String officePhoneNumber, String otherNumber, String addressKycDocument, Long zipcode1, Long zipcode2, String currentPostalAddress) {
        this.delRequestNumber = delRequestNumber;
        this.borrowersName = borrowersName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.emailId = emailId;
        this.emailId2 = emailId2;
        this.phoneNumberAtTimeOfDisbursal = phoneNumberAtTimeOfDisbursal;
        this.currentPhoneNumber = currentPhoneNumber;
        this.officePhoneNumber = officePhoneNumber;
        this.otherNumber = otherNumber;
        this.addressKycDocument = addressKycDocument;
        this.zipcode1 = zipcode1;
        this.zipcode2 = zipcode2;
        this.currentPostalAddress = currentPostalAddress;
    }

    public UpdateLoanDetailsDTO getUpdateLoanDetailsDTO(){
        return new UpdateLoanDetailsDTO(id, delRequestNumber, borrowersName, dateOfBirth, gender, emailId, emailId2, phoneNumberAtTimeOfDisbursal, currentPhoneNumber,
                officePhoneNumber, otherNumber, addressKycDocument, zipcode1, zipcode2, currentPostalAddress, moveRequest);
    }
}

