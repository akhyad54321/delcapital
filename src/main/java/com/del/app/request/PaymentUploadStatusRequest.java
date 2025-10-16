package com.del.app.request;

import com.del.app.enums.JobStatus;
import com.del.app.enums.TemplateType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentUploadStatusRequest {
    List<String> portfolioNames;
    List<JobStatus> jobStatusList;
    List<TemplateType> templateTypes;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    Date fromDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    Date toDate;
    String fileName;
}
