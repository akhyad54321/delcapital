package com.del.app.request;

import com.del.app.entity.Attachment;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ManualMatchRequest {
    BigDecimal amount;
    String utrNumberForPayment;
    Date createdDate;
    String remarks;
    List<MultipartFile> files;
}