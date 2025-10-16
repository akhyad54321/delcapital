package com.del.app.request;

import com.del.app.enums.JobStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortfolioUploadStatusRequest {
    List<PortfolioNameAndNumber> portfolioNameAndNumbers;
    List<JobStatus> jobStatusList;
}
