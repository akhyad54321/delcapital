package com.del.app.response;

import com.del.app.dto.UserRolesDTO;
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
public class FetchUsersProfileByUserIdResponse {
    String fullname;
    String username;
    String email;
    Long mobileNumber;
    UserRolesDTO userRoleDTO;
    List<ActivityTrackerResponse> activityTrackerResponseList;
}
