package com.del.app.response;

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
public class UserStatisticsResponse {
    Long passwordResetRequestCount;
    Long changeProfileRequestCount;
    Long activeUserCount;
    Long inactiveUserCount;
    Long assignedUserCount;
    Long unassignedUserCount;
    List<UserRoleStatisticsResponse> userRoleStatisticsResponse;
}
