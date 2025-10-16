package com.del.app.service;

import com.del.app.response.RolePermissionResponse;

import java.util.List;

public interface IRolePermissionService {

    List<RolePermissionResponse> getRolePermissions();
}
