package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UploadKycDocRequest {
    String nameAsPerDocument;
    String documentNumber;
    String documentName;
    String kycDocType;
    String vidNumber;
    String validTill;
    MultipartFile file;
    String docAttachmentNo;
}
