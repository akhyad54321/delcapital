package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.enums.KycDocType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortLoanKycDetails extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String nameAsPerDocument;
    String documentNumber;
    String documentName;
    @Enumerated(EnumType.STRING)
    KycDocType kycDocType;
    String docPath;
    String vidNumber;
    Date validTill;
    String docAttachmentNo;
    String delLoanId;

    public PortLoanKycDetails(String nameAsPerDocument, String documentNumber, String documentName, KycDocType kycDocType, String docPath, String vidNumber, Date validTill, String docAttachmentNo) {
        this.nameAsPerDocument = nameAsPerDocument;
        this.documentNumber = documentNumber;
        this.documentName = documentName;
        this.kycDocType = kycDocType;
        this.docPath = docPath;
        this.vidNumber = vidNumber;
        this.validTill = validTill;
        this.docAttachmentNo = docAttachmentNo;
    }
}