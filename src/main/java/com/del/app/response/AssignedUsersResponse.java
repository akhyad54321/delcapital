package com.del.app.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AssignedUsersResponse {
    Long userId;
    Long roleId;
    String role;
    String fullname;
    String username;
    String location;
    List<TeamLeadUserResponse> childUserList = new ArrayList<>();
}
