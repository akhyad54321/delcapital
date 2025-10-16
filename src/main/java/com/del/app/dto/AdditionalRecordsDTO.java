package com.del.app.dto;

import com.del.app.entity.ActivityTrackerAttachments;
import com.del.app.entity.AdditionalColumns;
import com.del.app.response.TokenResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Temporal;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static javax.persistence.TemporalType.TIMESTAMP;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AdditionalRecordsDTO {
    Set<AdditionalColumns> additionalColumnsList;
}
