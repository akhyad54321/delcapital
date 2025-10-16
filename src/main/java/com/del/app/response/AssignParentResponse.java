package com.del.app.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AssignParentResponse {

    Long userRoleId;
    Long userId;
    Long roleId;
    String name;
    String userName;
    Boolean status;
    String location;
    Long parentUserId;
    String parentUsername;

    public AssignParentResponse(Long userRoleId, Long userId, Long roleId,String name,String userName,Boolean status,String location) {
        this.userRoleId = userRoleId;
        this.userId = userId;
        this.roleId = roleId;
        this.name = name;
        this.userName = userName;
        this.status = status;
        this.location = location;
    }}
