package com.del.app.dto;

import com.del.app.enums.KycDocType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortLoanKycDetailsTempDTO {
    Long id;
    String nameAsPerDocument;
    String documentNumber;
    String documentName;
    KycDocType kycDocType;
    String docPath;
    String vidNumber;
    Date validTill;
    String docAttachmentNo;
    Boolean kycDetailSaved;
}
