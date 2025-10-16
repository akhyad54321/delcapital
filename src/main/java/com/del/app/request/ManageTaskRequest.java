package com.del.app.request;

import com.del.app.enums.ApprovalStatus;
import com.del.app.enums.RequestStatusType;
import com.del.app.enums.RequestType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ManageTaskRequest {
    List<RequestStatusType> requestStatusTypeList;
    List<ApprovalStatus> approvalStatusList;
    String delRequestNumber;
    List<RequestType> requestTypes;
    Long userId;
    Date startDate;
    Date endDate;
    Date createdDate;
    Pageable pageable;
}
