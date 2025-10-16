package com.del.app.service.serviceImpl.utils.async;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SendCibilReportDataInQueue implements Serializable {

    String delUniqueId;
    Long batchNo;
    Long dpd;
}
