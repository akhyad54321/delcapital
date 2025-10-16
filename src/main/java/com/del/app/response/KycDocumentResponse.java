package com.del.app.response;

import com.del.app.enums.KycDocType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class KycDocumentResponse {
    String id;
    String filename;
    String filepath;
    String documentNumber;
    KycDocType kycDocType;
}
