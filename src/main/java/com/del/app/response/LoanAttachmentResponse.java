package com.del.app.response;

import com.del.app.enums.LoanAttachmentType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoanAttachmentResponse {
    String id;
    String filename;
    String filePath;
    LoanAttachmentType loanAttachmentType;
}
