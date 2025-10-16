package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PortLoanKycDetailsTempDTO;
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
public class PortLoanKycDetailsTemp extends Auditable<String> {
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
    Boolean kycDetailSaved = Boolean.FALSE;
    String delRequestNumber;

    public PortLoanKycDetailsTempDTO getPortLoanKycDetailsTempDTO() {
        return new PortLoanKycDetailsTempDTO(id, nameAsPerDocument, documentNumber, documentName, kycDocType, docPath, vidNumber, validTill, docAttachmentNo, kycDetailSaved);
    }
}
